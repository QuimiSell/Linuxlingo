package com.linuxlingo.app.engine.terminal

import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Servicio caído: [reason] aparece en su registro y solo vuelve a arrancar cuando [isFixed] se cumple. */
class ServiceFault(val reason: (VirtualLinuxEngine) -> String, val isFixed: (VirtualLinuxEngine) -> Boolean)

class VirtualLinuxEngine(
    val fs: VirtualFileSystem = VirtualFileSystem(),
    val processTable: VirtualProcessTable = VirtualProcessTable()
) {

    private var cwd: VirtualDirectory = fs.findNode("/home/usuario") as? VirtualDirectory ?: fs.root
    private var previousCwd: VirtualDirectory = cwd
    private val currentUser: String = "usuario"

    /** Identidad del comando en curso: 'sudo' la cambia solo mientras dura ese comando. */
    private var user: String = currentUser
    private val stderr = StringBuilder()
    private var failed = false

    /** El último comando falló sin producir ningún resultado: la consola lo pinta como error. */
    var lastCommandFailed = false
        private set

    /** El último comando chocó con un permiso que le faltaba. */
    var lackedPrivileges = false
        private set

    /** Hora simulada al encender la máquina; null usa la hora real. */
    private var startedAt: LocalDateTime? = null
    private var realStart: LocalDateTime = LocalDateTime.now()
    private val envVars = DEFAULT_ENV.toMutableMap()
    private val commandHistory = mutableListOf<String>()
    private val serviceFaults = mutableMapOf<String, ServiceFault>()
    private val stoppedServices = mutableSetOf<String>()
    /** Último cambio de estado de cada servicio; los demás siguen como al encender. */
    private val serviceSince = mutableMapOf<String, LocalDateTime>()
    private val journal = mutableListOf<JournalLine>()

    private class JournalLine(val time: LocalDateTime, val service: String, val text: String)

    init {
        fs.clock = ::now
        processTable.reset(bootTime(), now())
    }

    /** Hora de la máquina: avanza con el reloj real desde la hora en que se encendió. */
    fun now(): LocalDateTime =
        startedAt?.plus(Duration.between(realStart, LocalDateTime.now())) ?: LocalDateTime.now()

    /** La máquina se encendió ayer a las ocho. */
    private fun bootTime(): LocalDateTime = (startedAt ?: realStart).toLocalDate().minusDays(1).atTime(8, 0)

    /** El servicio cayó hace [minutesAgo] minutos. */
    fun failService(service: String, fault: ServiceFault, minutesAgo: Long = 12) {
        serviceFaults[service] = fault
        processesOf(service).forEach { processTable.remove(it.pid) }
        logFailedStart(service, fault, now().minusMinutes(minutesAgo))
    }

    private fun logFailedStart(service: String, fault: ServiceFault, time: LocalDateTime) {
        serviceSince[service] = time
        journal += JournalLine(time.minusSeconds(1), service, "systemd[1]: Starting $service.service...")
        journal += JournalLine(time, service, "$service[4127]: ${fault.reason(this)}")
        journal += JournalLine(time, service, "systemd[1]: $service.service: Failed with result 'exit-code'.")
    }

    fun isServiceUp(service: String): Boolean = service !in serviceFaults && service !in stoppedServices &&
        MAIN_PROCESS[service].let { it == null || processesOf(service).any { p -> p.pid == it.pid } }

    private fun processesOf(service: String): List<VirtualProcess> {
        val program = MAIN_PROCESS[service]?.program ?: return emptyList()
        return processTable.getAll().filter { it.program == program }
    }
    fun cpuPercent(): Int = (processTable.getAll().sumOf { it.cpu } + 2).toInt().coerceIn(0, 100)

    fun diskPercent(): Int = (diskUsedGb() * 100 / DISK_TOTAL_GB + 2).toInt().coerceAtMost(100)

    private fun diskUsedGb(): Long = DISK_BASE_GB + fs.simulatedBytes() / BYTES_PER_GB

    private fun diskFreeBytes(): Long =
        ((DISK_TOTAL_GB - DISK_BASE_GB - 2) * BYTES_PER_GB - fs.simulatedBytes()).coerceAtLeast(0)

    fun getCurrentPath(): String = fs.pathToNode(cwd)

    fun getCurrentUser(): String = currentUser

    fun getPrompt(): String {
        val path = getCurrentPath()
        val displayPath = when {
            path == "/home/usuario" -> "~"
            path.startsWith("/home/usuario/") -> "~" + path.removePrefix("/home/usuario")
            else -> path
        }
        return "$currentUser@linuxsellq:$displayPath$"
    }

    fun getHistory(): List<String> = commandHistory.toList()

    /** Máquina recién encendida. [startAt] fija la hora simulada; sin ella sigue la real. */
    fun reset(startAt: LocalDateTime? = null) {
        startedAt = startAt
        realStart = LocalDateTime.now()
        fs.setupStandardHierarchy(now())
        processTable.reset(bootTime(), now())
        cwd = fs.findNode("/home/usuario") as? VirtualDirectory ?: fs.root
        previousCwd = cwd
        commandHistory.clear()
        serviceFaults.clear()
        stoppedServices.clear()
        serviceSince.clear()
        journal.clear()
        envVars.clear()
        envVars.putAll(DEFAULT_ENV)
        aliases.clear()
        aliases.putAll(DEFAULT_ALIASES)
    }

    /**
     * Executes a command line (or multi-line snippet), supporting comments '#', '&&',
     * pipes '|', and redirections '<', '>', '>>', '2>' and '2>&1'.
     */
    fun execute(commandLine: String): String {
        lastCommandFailed = false
        lackedPrivileges = false
        val trimmed = commandLine.trim()
        if (trimmed.isEmpty()) return ""

        // Handle multi-line snippets (splitting only on newlines outside quotes)
        val scriptLines = splitLinesOutsideQuotes(trimmed)
        if (scriptLines.size > 1) {
            val outputs = mutableListOf<String>()
            for (rawLine in scriptLines) {
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                val res = executeSingleLine(line)
                if (res.isNotBlank() && res != "\u001B[CLEAR]") {
                    outputs.add(res)
                }
            }
            return outputs.joinToString("\n")
        }

        val single = scriptLines.firstOrNull()?.trim().orEmpty()
        if (single.isEmpty() || single.startsWith("#")) return ""
        return executeSingleLine(single)
    }

    private fun splitLinesOutsideQuotes(input: String): List<String> {
        if (!input.contains('\n')) return listOf(input)
        val lines = mutableListOf<String>()
        val sb = StringBuilder()
        var quoteChar: Char? = null
        for (ch in input) {
            when {
                quoteChar != null -> {
                    sb.append(ch)
                    if (ch == quoteChar) quoteChar = null
                }
                ch == '"' || ch == '\'' -> {
                    quoteChar = ch
                    sb.append(ch)
                }
                ch == '\n' -> {
                    lines.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(ch)
            }
        }
        if (sb.isNotEmpty()) lines.add(sb.toString())
        return lines
    }

    private fun executeSingleLine(line: String): String {
        commandHistory.add(line)

        // Support chaining with &&
        if (line.contains("&&")) {
            val subCommands = line.split("&&").map { it.trim() }.filter { it.isNotEmpty() }
            val outputs = mutableListOf<String>()
            for (sub in subCommands) {
                val res = executeSingleStatement(sub)
                if (res.isNotBlank()) outputs.add(res)
                if (failed || res.contains("Error:")) break
            }
            return outputs.joinToString("\n")
        }

        return executeSingleStatement(line)
    }

    /** Los errores van aparte de la salida: ni atraviesan las tuberías ni acaban en los archivos redirigidos. */
    private fun executeSingleStatement(statement: String): String {
        stderr.clear()
        failed = false
        val stdout = executePiped(statement.trim())
        lastCommandFailed = failed && stdout.isBlank()
        return listOf(stderr.toString(), stdout).filter { it.isNotEmpty() }.joinToString("\n")
    }

    private fun executePiped(pipeLine: String): String =
        splitByPipe(pipeLine).fold("") { input, segment ->
            runWithRedirections(expandEnvironmentVariables(segment.trim()), input)
        }

    /** [fd]: '0' entrada, '1' salida, '2' errores, '&' salida y errores. */
    private class Redirection(val fd: Char, val append: Boolean, val target: String)

    /** Separa el comando de sus redirecciones, sin tocar los '>' que van entre comillas. */
    private fun splitRedirections(segment: String): Pair<String, List<Redirection>> {
        if ('>' !in segment && '<' !in segment) return segment to emptyList()
        val command = StringBuilder()
        val redirections = mutableListOf<Redirection>()
        var quote: Char? = null
        var i = 0
        while (i < segment.length) {
            val c = segment[i]
            // '<<' y '<<<' no son archivos: se dejan en el comando
            if (quote == null && segment.startsWith("<<", i)) {
                val run = segment.drop(i).takeWhile { it == '<' }
                command.append(run)
                i += run.length
                continue
            }
            val startsHere = c == '>' || c == '<' || i == 0 || segment[i - 1].isWhitespace()
            val match = if (quote == null && startsHere) REDIRECTION.matchAt(segment, i) else null
            if (match != null) {
                val (fd, operator, target) = match.destructured
                redirections += Redirection(
                    fd = fd.firstOrNull() ?: if (operator == "<") '0' else '1',
                    append = operator == ">>",
                    target = target.removeSurrounding("\"").removeSurrounding("'")
                )
                i = match.range.last + 1
                continue
            }
            when (quote) {
                null -> if (c == '"' || c == '\'') quote = c
                c -> quote = null
                else -> Unit
            }
            command.append(c)
            i++
        }
        return command.toString().trim() to redirections
    }

    /**
     * La shell abre los archivos antes de ejecutar el comando y con la identidad del usuario:
     * por eso 'sudo echo x > /etc/hosts' falla aunque lleve sudo.
     */
    private fun runWithRedirections(segment: String, stdIn: String): String {
        val (command, redirections) = splitRedirections(segment)
        failed = false
        var input = stdIn
        var output: VirtualFile? = null
        var errors: VirtualFile? = null
        var errorsToOutput = false
        for (redirection in redirections) {
            val target = redirection.target
            when {
                target.isEmpty() -> return err("bash: error de sintaxis cerca del elemento inesperado 'newline'")
                target == "&1" -> { errors = output; errorsToOutput = output == null }
                target == "&2" -> Unit
                redirection.fd == '0' -> input = openForReading("bash", target)?.content ?: return ""
                else -> {
                    val file = openForWriting("bash", target, redirection.append) ?: return ""
                    if (redirection.fd != '2') output = file
                    if (redirection.fd != '1') { errors = file; errorsToOutput = false }
                }
            }
        }
        if (command.isEmpty()) return ""

        val earlierErrors = stderr.toString()
        stderr.clear()
        var stdout = executeSingleCommand(command, input)
        val newErrors = stderr.toString()
        stderr.clear()
        stderr.append(earlierErrors)
        when {
            newErrors.isEmpty() -> Unit
            errors != null -> appendTo(errors, newErrors)
            errorsToOutput -> stdout = listOf(newErrors, stdout).filter { it.isNotEmpty() }.joinToString("\n")
            else -> addError(newErrors)
        }
        if (output == null) return stdout
        appendTo(output, stdout)
        return ""
    }

    private fun addError(message: String) {
        if (stderr.isNotEmpty()) stderr.append('\n')
        stderr.append(message)
    }

    /** Escribe en la salida de errores. Devuelve la salida normal vacía para poder terminar con 'return err(...)'. */
    private fun err(message: String): String {
        failed = true
        addError(message)
        return ""
    }

    private fun denied(message: String): String {
        lackedPrivileges = true
        return err(message)
    }

    // ---------- Usuarios y permisos ----------

    private fun accountLines(path: String): List<List<String>> =
        (fs.findNode(path) as? VirtualFile)?.content.orEmpty().lines().filter { ':' in it }.map { it.split(":") }

    private fun findUser(nameOrId: String): List<String>? =
        accountLines("/etc/passwd").find { it[0] == nameOrId || it.getOrNull(2) == nameOrId }

    private fun findGroup(nameOrId: String): List<String>? =
        accountLines("/etc/group").find { it[0] == nameOrId || it.getOrNull(2) == nameOrId }

    private fun primaryGroup(name: String): String =
        findUser(name)?.getOrNull(3)?.let(::findGroup)?.get(0) ?: name

    /** El grupo principal primero, como en 'id' y 'groups'. */
    private fun groupsOf(name: String): List<String> =
        listOf(primaryGroup(name)) + accountLines("/etc/group").filter { name in it.getOrNull(3).orEmpty().split(",") }.map { it[0] }

    /** root pasa siempre; el resto usa el primer trío que le toque: dueño, grupo u otros. */
    private fun canAccess(node: VirtualNode, bits: Int): Boolean {
        if (user == "root") return true
        val shift = when {
            node.owner == user -> 6
            node.group in groupsOf(user) -> 3
            else -> 0
        }
        return (node.permissions shr shift) and bits == bits
    }

    private var pathError = NOT_FOUND

    /** Busca una ruta con los permisos del usuario. Si falla, [pathError] dice por qué. */
    private fun locate(path: String): VirtualNode? {
        // Escribir en /dev/null descarta y leerlo no da nada: basta un archivo suelto que nadie guarda
        if (path == "/dev/null") return VirtualFile("null", "", 0x1B6, "root", "root")
        pathError = NOT_FOUND
        return fs.findNode(path, cwd) { directory ->
            canAccess(directory, EXECUTE).also { if (!it) pathError = DENIED }
        }
    }

    private fun parentPath(path: String): String =
        path.trimEnd('/').let { if ('/' in it) it.substringBeforeLast('/').ifEmpty { "/" } else "." }

    private fun baseName(path: String): String = path.trimEnd('/').substringAfterLast('/')

    /** Error de una ruta que [locate] no encontró. */
    private fun pathFailure(message: String): String = if (pathError == DENIED) denied(message) else err(message)

    private fun openForReading(cmd: String, path: String, describe: (String) -> String = { "$cmd: $path: $it" }): VirtualFile? {
        val node = locate(path)
        when {
            node == null -> pathFailure(describe(pathError))
            node !is VirtualFile -> err(describe("Es un directorio"))
            !canAccess(node, READ) -> denied(describe(DENIED))
            else -> return node
        }
        return null
    }

    /** Abre o crea un archivo; sin [append] lo vacía. */
    private fun openForWriting(cmd: String, path: String, append: Boolean): VirtualFile? {
        val node = locate(path)
        if (node == null) {
            if (pathError == DENIED) denied("$cmd: $path: $DENIED") else return createFile(path) { "$cmd: $path: $it" }
            return null
        }
        when {
            node !is VirtualFile -> err("$cmd: $path: Es un directorio")
            !canAccess(node, WRITE) -> denied("$cmd: $path: $DENIED")
            else -> {
                if (!append) node.content = ""
                node.modifiedAt = now()
                return node
            }
        }
        return null
    }

    private fun createFile(path: String, describe: (String) -> String): VirtualFile? {
        val parent = locate(parentPath(path))
        when {
            parent == null -> pathFailure(describe(pathError))
            parent !is VirtualDirectory -> err(describe("No es un directorio"))
            !canAccess(parent, WRITE or EXECUTE) -> denied(describe(DENIED))
            else -> return fs.touch(parent, baseName(path), owner = user, group = primaryGroup(user))
        }
        return null
    }

    private fun appendTo(file: VirtualFile, text: String) {
        if (text.isEmpty()) return
        file.append(if (text.endsWith("\n")) text else text + "\n")
        file.modifiedAt = now()
    }

    /** Borrar o mover depende del directorio, no del archivo. En uno con el bit 't' solo pueden su dueño y el del archivo. */
    private fun removalProblem(node: VirtualNode): String? {
        val parent = fs.getParent(node) ?: return DENIED
        return when {
            !canAccess(parent, WRITE or EXECUTE) -> DENIED
            parent.permissions and VirtualNode.STICKY != 0 && user != "root" && node.owner != user && parent.owner != user -> NOT_PERMITTED
            else -> null
        }
    }

    /** Aplica [action] a [node] y, si es recursivo, a todo lo que contiene. */
    private fun walk(cmd: String, node: VirtualNode, path: String, recursive: Boolean, action: (VirtualNode, String) -> Unit) {
        val readable = canAccess(node, READ or EXECUTE)
        action(node, path)
        if (!recursive || node !is VirtualDirectory) return
        if (!readable) {
            denied("$cmd: no se puede leer el directorio '$path': $DENIED")
            return
        }
        node.children.values.toList().forEach { walk(cmd, it, "${path.trimEnd('/')}/${it.name}", true, action) }
    }

    /** Big O Optimization: O(1) early exit if no pipe character exists */
    private fun splitByPipe(cmd: String): List<String> {
        if (!cmd.contains('|')) return listOf(cmd)
        val result = mutableListOf<String>()
        var inQuotes = false
        var quoteChar = ' '
        val sb = StringBuilder()

        for (char in cmd) {
            when {
                (char == '"' || char == '\'') && !inQuotes -> {
                    inQuotes = true
                    quoteChar = char
                    sb.append(char)
                }
                char == quoteChar && inQuotes -> {
                    inQuotes = false
                    sb.append(char)
                }
                char == '|' && !inQuotes -> {
                    result.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(char)
            }
        }
        if (sb.isNotEmpty()) result.add(sb.toString())
        return result
    }

    private fun executeSingleCommand(commandStr: String, stdIn: String = ""): String {
        val tokens = parseArgs(commandStr)
        if (tokens.isEmpty()) return stdIn
        return if (tokens[0].lowercase() == "sudo") execSudo(tokens.drop(1), stdIn)
        else dispatch(tokens[0].lowercase(), tokens.drop(1), stdIn)
    }

    /** 'sudo' eleva únicamente el comando que lo sigue. */
    private fun execSudo(args: List<String>, stdIn: String): String {
        var command = args
        var target = "root"
        if (args.firstOrNull() == "-u" && args.size > 1) {
            target = args[1]
            command = args.drop(2)
            if (findUser(target) == null) return err("sudo: usuario desconocido: $target")
        }
        val name = command.firstOrNull()?.lowercase() ?: return err("usage: sudo command")
        return when {
            name == "-l" -> "El usuario $currentUser puede ejecutar los siguientes comandos en linuxsellq:\n    (ALL : ALL) ALL"
            name.startsWith("-") || name == "su" -> err("bash: sudo: este simulador solo admite 'sudo [-u usuario] <comando>'")
            name in SHELL_ONLY -> err("sudo: $name: orden no encontrada")
            else -> {
                val previous = user
                user = target
                try {
                    dispatch(name, command.drop(1), stdIn, notFoundPrefix = "sudo")
                } finally {
                    user = previous
                }
            }
        }
    }

    private fun dispatch(cmd: String, args: List<String>, stdIn: String, notFoundPrefix: String = "bash"): String {
        return when (cmd) {
            "ls" -> execLs(args)
            "cd" -> execCd(args)
            "pwd" -> getCurrentPath()
            "cat" -> execCat(args, stdIn)
            "head" -> execHead(args, stdIn)
            "tail" -> execTail(args, stdIn)
            "wc" -> execWc(args, stdIn)
            "grep" -> execGrep(args, stdIn)
            "echo" -> execEcho(args)
            "mkdir" -> execMkdir(args)
            "rmdir" -> execRmdir(args)
            "touch" -> execTouch(args)
            "rm" -> execRm(args)
            "tac" -> execTac(args, stdIn)
            "chmod" -> execChmod(args)
            "chown", "chgrp" -> execChown(cmd, args)
            "ps" -> execPs(args)
            "top", "htop" -> execTop()
            "kill" -> execKill(args)
            "whoami" -> user
            "id" -> execId(args)
            "uname" -> execUname(args)
            "df" -> execDf(args)
            "free" -> execFree(args)
            "date" -> zoned(now(), "EEE MMM dd HH:mm:ss z yyyy")
            "hostname" -> "linuxsellq"
            "history" -> execHistory()
            "man" -> execMan(args)
            "tldr" -> execTldr(args)
            "ping" -> execPing(args)
            "curl" -> execCurl(args)
            "clear" -> "\u001B[CLEAR]"
            "help" -> execHelp()
            "export" -> execExport(args)
            "cp" -> execCp(args)
            "mv" -> execMv(args)
            "find" -> execFind(args)
            "which" -> execWhich(args)
            "whereis" -> execWhereis(args)
            "type" -> execType(args)
            "uptime" -> execUptime()
            "env", "printenv" -> execEnv(args)
            "systemctl" -> execSystemctl(args)
            "journalctl" -> execJournalctl(args)
            "ufw" -> execUfw(args)
            "docker" -> execDocker(args)
            "ip" -> execIp(args)
            "ss", "netstat" -> execSs(args)
            "tar" -> execTar(args)
            "lscpu" -> execLscpu()
            "lsblk" -> execLsblk()
            "lspci" -> execLspci()
            "lsusb" -> execLsusb()
            "lshw" -> execLshw()
            "du" -> execDu(args)
            "ln" -> execLn(args)
            "less", "more" -> execCat(args, stdIn)
            "sort" -> execSort(args, stdIn)
            "uniq" -> execUniq(args, stdIn)
            "tee" -> execTee(args, stdIn)
            "cut" -> execCut(args, stdIn)
            "tr" -> execTr(args, stdIn)
            "dpkg" -> execDpkg(args)
            "wget" -> execWget(args)
            "dig", "nslookup" -> execDig(args)
            "ssh" -> execSsh(args)
            "scp" -> execScp(args)
            "alias" -> execAlias(args)
            "unalias" -> {
                args.forEach { aliases.remove(it) }
                ""
            }
            "source", "." -> ""
            "gzip" -> execGzip(args, decompress = false)
            "gunzip" -> execGzip(args, decompress = true)
            "zip" -> execZip(args, extract = false)
            "unzip" -> execZip(args, extract = true)
            "stat" -> execStat(args)
            "file" -> execFile(args)
            "groups" -> args.firstOrNull()?.let { name ->
                if (findUser(name) == null) err("groups: '$name': no existe ese usuario") else "$name : ${groupsOf(name).joinToString(" ")}"
            } ?: groupsOf(user).joinToString(" ")
            "traceroute", "tracepath" -> execTraceroute(args)
            "pgrep" -> execPgrep(args)
            "truncate" -> execTruncate(args)
            "pkill", "killall" -> execPkill(cmd, args)
            "jobs" -> "[1]+  Stopped                 sleep 100"
            "fg" -> "Reanudando trabajo en primer plano (${args.firstOrNull() ?: "%1"})."
            "bg" -> "[1]+ sleep 100 &"
            "whatis" -> "${args.firstOrNull() ?: "ls"} (1) - utilidad estándar de administración del sistema Linux"
            "apropos" -> "${args.firstOrNull() ?: "file"} (1) - herramientas relacionadas en el manual del sistema"
            "info" -> execMan(args)
            "w" -> "${uptimeLine()}\nUSER     TTY      FROM             LOGIN@   IDLE   JCPU   PCPU WHAT\nusuario  pts/0    192.168.1.50     ${zoned(loginTime(), "HH:mm")}    0.00s  0.04s  0.00s w"
            "who" -> "usuario  pts/0        ${zoned(loginTime(), "yyyy-MM-dd HH:mm")} (192.168.1.50)"
            "last" -> "usuario  pts/0        192.168.1.50     ${zoned(loginTime(), "EEE MMM ppd HH:mm")}   still logged in\nreboot   system boot  $KERNEL    ${zoned(bootTime(), "EEE MMM ppd HH:mm")}   still running"
            "hostnamectl" -> "   Static hostname: linuxsellq\n  Operating System: Debian GNU/Linux 12 (bookworm)\n            Kernel: Linux $KERNEL\n      Architecture: x86-64"
            "watch" -> if (args.isNotEmpty()) executeSingleCommand(args.filter { !it.startsWith("-") && it.toIntOrNull() == null }.joinToString(" ")) else "Usage: watch <command>"
            "awk" -> execAwk(args, stdIn)
            "sed" -> execSed(args, stdIn)
            "kubectl" -> execKubectl(args)
            "ansible", "ansible-playbook" -> execAnsible(cmd, args)
            "crontab" -> if (args.contains("-l")) "0 3 * * * /usr/local/bin/backup.sh" else "✓ Editor crontab simulado ejecutado."
            "fail2ban-client" -> "Status for the jail: sshd\n|- Filter: Currently failed: 2\n`- Actions: Currently banned: 1"
            "logrotate" -> "✓ Rotación de logs ejecutada correctamente (${args.lastOrNull() ?: "/etc/logrotate.conf"})."
            "getenforce" -> "Enforcing"
            "setenforce" -> "✓ Modo SELinux actualizado temporalmente (${args.firstOrNull() ?: "0"})."
            "aureport" -> "Summary Report\n======================\nNumber of failed logins: 3\nNumber of AVC denials: 1"
            "ausearch" -> "type=AVC msg=audit(1733080000.123:42): avc: denied { read } for pid=1042 comm=\"nginx\""
            "nmap" -> "Starting Nmap 7.94\nPORT    STATE SERVICE\n22/tcp  open  ssh\n80/tcp  open  http\n443/tcp open  https"
            "lsof" -> "COMMAND PID    USER   FD   TYPE DEVICE SIZE/OFF NODE NAME\nnginx   620 www-data   6u  IPv4  18421      0t0  TCP *:http (LISTEN)"
            "visudo" -> "✓ /etc/sudoers abierto en modo verificado seguro."
            "ssh-keygen" -> "Generating public/private ed25519 key pair.\nYour identification has been saved in ~/.ssh/id_ed25519\nYour public key has been saved in ~/.ssh/id_ed25519.pub"
            "iptables" -> "Chain INPUT (policy ACCEPT)\ntarget     prot opt source               destination\nACCEPT     tcp  --  anywhere             anywhere             tcp dpt:ssh"
            "bc" -> "10"
            "apt", "apt-get" -> execApt(args)
            "nano", "vim", "vi" -> "Simulador interactivo: orden '$cmd' ejecutada. En un entorno interactivo completo presiona Ctrl+O/Ctrl+X o :wq para salir."
            else -> err("$notFoundPrefix: $cmd: orden no encontrada")
        }
    }

    private fun zoned(time: LocalDateTime, pattern: String): String =
        time.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern(pattern, Locale.US))

    /** La sesión se abrió al encender la consola. */
    private fun loginTime(): LocalDateTime = startedAt ?: realStart

    private fun execId(args: List<String>): String {
        val name = args.firstOrNull { !it.startsWith("-") } ?: user
        val account = findUser(name) ?: return err("id: '$name': no existe ese usuario")
        val groups = groupsOf(name).map { "${findGroup(it)?.getOrNull(2)}($it)" }
        return "uid=${account[2]}($name) gid=${groups.first()} groups=${groups.joinToString(",")}"
    }

    private fun execLs(args: List<String>): String {
        val showAll = args.any { it.startsWith("-") && it.contains("a") }
        val longFormat = args.any { it.startsWith("-") && it.contains("l") }
        val humanReadable = args.any { it.startsWith("-") && it.contains("h") }

        val pathArg = args.lastOrNull { !it.startsWith("-") } ?: "."
        val targetNode = locate(pathArg)
            ?: return pathFailure("ls: no se puede acceder a '$pathArg': $pathError")

        // Como el ls real, un archivo (o un directorio con -d) se nombra tal como se pidió
        if (targetNode is VirtualFile || args.any { it.startsWith("-") && !it.startsWith("--") && 'd' in it }) {
            return if (longFormat) formatLong(listOf(targetNode), humanReadable, pathArg) else pathArg
        }

        val dir = targetNode as VirtualDirectory
        if (!canAccess(dir, READ)) return denied("ls: no se puede abrir el directorio '$pathArg': $DENIED")
        val items = dir.children.values
            .filter { showAll || !it.name.startsWith(".") }
            .sortedBy { it.name }

        if (items.isEmpty()) return ""

        return if (longFormat) {
            val totalBlocks = (items.sumOf { it.size } / 1024) + 4
            "total $totalBlocks\n${formatLong(items, humanReadable)}"
        } else {
            items.joinToString("  ") { node ->
                if (node.isDirectory) "${node.name}/" else node.name
            }
        }
    }

    /** Como el ls real, cada columna es tan ancha como su valor más largo. */
    private fun formatLong(nodes: List<VirtualNode>, human: Boolean, shownName: String? = null): String {
        val rows = nodes.map { node ->
            listOf(
                node.formatPermissions(), if (node.isDirectory) "2" else "1", node.owner, node.group,
                if (human) formatHumanSize(node.size) else node.size.toString(), node.modifiedTime,
                shownName ?: if (node.isDirectory) "${node.name}/" else node.name
            )
        }
        val widths = List(5) { column -> rows.maxOf { it[column].length } }
        return rows.joinToString("\n") { row ->
            row.mapIndexed { i, cell ->
                when (i) {
                    1, 4 -> cell.padStart(widths[i])
                    2, 3 -> cell.padEnd(widths[i])
                    else -> cell
                }
            }.joinToString(" ")
        }
    }

    private fun formatHumanSize(bytes: Long): String {
        if (bytes < 1024) return "${bytes}B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale.US, "%.1fK", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(Locale.US, "%.1fM", mb)
        return String.format(Locale.US, "%.1fG", mb / 1024.0)
    }

    private fun execCd(args: List<String>): String {
        val target = args.firstOrNull() ?: "~"
        val targetNode = when (target) {
            "~", "" -> fs.findNode("/home/usuario")
            "-" -> previousCwd
            else -> locate(target)
        }

        if (targetNode == null) return pathFailure("bash: cd: $target: $pathError")
        if (targetNode !is VirtualDirectory) return err("bash: cd: $target: No es un directorio")
        if (!canAccess(targetNode, EXECUTE)) return denied("bash: cd: $target: $DENIED")

        previousCwd = cwd
        cwd = targetNode
        envVars["PWD"] = getCurrentPath()
        return ""
    }

    private fun execCat(args: List<String>, stdIn: String): String {
        val numberLines = args.any { it == "-n" }
        val fileArgs = args.filter { !it.startsWith("-") }

        val content = if (fileArgs.isEmpty()) {
            stdIn
        } else {
            val sb = StringBuilder()
            for (fileName in fileArgs) {
                openForReading("cat", fileName)?.let { sb.append(it.content) }
            }
            sb.toString()
        }

        if (content.isEmpty()) return ""
        if (numberLines) {
            return content.removeSuffix("\n").lines().mapIndexed { i, line ->
                String.format("%6d  %s", i + 1, line)
            }.joinToString("\n")
        }
        return content.trimEnd('\n')
    }

    private fun execHead(args: List<String>, stdIn: String): String {
        var n = 10
        val fileArgs = mutableListOf<String>()
        var i = 0
        while (i < args.size) {
            if (args[i] == "-n" && i + 1 < args.size) {
                n = args[i + 1].toIntOrNull() ?: 10
                i += 2
            } else if (args[i].startsWith("-n")) {
                n = args[i].removePrefix("-n").toIntOrNull() ?: 10
                i++
            } else if (!args[i].startsWith("-")) {
                fileArgs.add(args[i])
                i++
            } else {
                i++
            }
        }

        val text = if (fileArgs.isNotEmpty()) {
            openForReading("head", fileArgs[0]) { "head: no se puede abrir '${fileArgs[0]}' para lectura: $it" }?.content ?: return ""
        } else stdIn

        return text.removeSuffix("\n").lines().take(n).joinToString("\n")
    }

    private fun execTail(args: List<String>, stdIn: String): String {
        var n = 10
        val fileArgs = mutableListOf<String>()
        var i = 0
        while (i < args.size) {
            if (args[i] == "-n" && i + 1 < args.size) {
                n = args[i + 1].toIntOrNull() ?: 10
                i += 2
            } else if (args[i].startsWith("-n")) {
                n = args[i].removePrefix("-n").toIntOrNull() ?: 10
                i++
            } else if (!args[i].startsWith("-")) {
                fileArgs.add(args[i])
                i++
            } else {
                i++
            }
        }

        val text = if (fileArgs.isNotEmpty()) {
            openForReading("tail", fileArgs[0]) { "tail: no se puede abrir '${fileArgs[0]}' para lectura: $it" }?.content ?: return ""
        } else stdIn

        return text.removeSuffix("\n").lines().takeLast(n).joinToString("\n")
    }

    private fun execWc(args: List<String>, stdIn: String): String {
        val countLines = args.contains("-l")
        val countWords = args.contains("-w")
        val countChars = args.contains("-c")

        val fileArgs = args.filter { !it.startsWith("-") }
        val text = if (fileArgs.isNotEmpty()) {
            openForReading("wc", fileArgs[0])?.content ?: return ""
        } else stdIn

        val lines = if (text.isEmpty()) 0 else text.removeSuffix("\n").lines().size
        val words = if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).size
        val chars = text.toByteArray().size

        val counts = when {
            countLines -> "$lines"
            countWords -> "$words"
            countChars -> "$chars"
            else -> "$lines  $words  $chars"
        }
        return if (fileArgs.isEmpty()) counts else "$counts ${fileArgs[0]}"
    }

    private fun execGrep(args: List<String>, stdIn: String): String {
        var ignoreCase = false
        var invert = false
        var lineNumbers = false
        var pattern = ""
        val fileArgs = mutableListOf<String>()

        for (arg in args) {
            if (arg.startsWith("-") && arg.length > 1) {
                if (arg.contains("i")) ignoreCase = true
                if (arg.contains("v")) invert = true
                if (arg.contains("n")) lineNumbers = true
            } else if (pattern.isEmpty()) {
                pattern = arg.removeSurrounding("\"").removeSurrounding("'")
            } else {
                fileArgs.add(arg)
            }
        }

        if (pattern.isEmpty()) return err("grep: falta el patrón de búsqueda")

        val sourceText = if (fileArgs.isNotEmpty()) {
            openForReading("grep", fileArgs[0])?.content ?: return ""
        } else stdIn

        val matchedLines = mutableListOf<String>()
        val lines = sourceText.removeSuffix("\n").lines()

        for ((index, line) in lines.withIndex()) {
            val matches = line.contains(pattern, ignoreCase = ignoreCase)
            val shouldInclude = if (invert) !matches else matches
            if (shouldInclude) {
                if (lineNumbers) {
                    matchedLines.add("${index + 1}:$line")
                } else {
                    matchedLines.add(line)
                }
            }
        }
        return matchedLines.joinToString("\n")
    }

    private fun execEcho(args: List<String>): String {
        val interpretEscapes = args.firstOrNull() == "-e"
        val contentArgs = if (interpretEscapes) args.drop(1) else args
        val raw = contentArgs.joinToString(" ")
            .removeSurrounding("\"")
            .removeSurrounding("'")
        return if (interpretEscapes) {
            raw.replace("\\n", "\n").replace("\\t", "\t")
        } else raw
    }

    private fun execMkdir(args: List<String>): String {
        val withParents = args.any { it == "-p" || it == "--parents" }
        val names = args.filter { !it.startsWith("-") }
        if (names.isEmpty()) return err("mkdir: falta un operando")
        names.forEach { makeDirectory(it, withParents) }
        return ""
    }

    private fun makeDirectory(path: String, withParents: Boolean): VirtualDirectory? {
        fun problem(reason: String) = "mkdir: no se puede crear el directorio '$path': $reason"
        val existing = locate(path)
        if (existing is VirtualDirectory && withParents) return existing
        if (existing != null) {
            err(problem("El archivo ya existe"))
            return null
        }
        if (pathError == DENIED) {
            denied(problem(DENIED))
            return null
        }
        val parent = locate(parentPath(path)) ?: if (withParents) makeDirectory(parentPath(path), true) ?: return null else null
        when {
            parent == null -> pathFailure(problem(pathError))
            parent !is VirtualDirectory -> err(problem("No es un directorio"))
            !canAccess(parent, WRITE or EXECUTE) -> denied(problem(DENIED))
            else -> return addDirectory(parent, baseName(path))
        }
        return null
    }

    private fun addDirectory(parent: VirtualDirectory, name: String, permissions: Int = 0x1ED): VirtualDirectory =
        VirtualDirectory(name, permissions, user, primaryGroup(user), now()).also {
            it.parent = parent
            parent.children[name] = it
        }

    private fun execTouch(args: List<String>): String {
        val names = args.filter { !it.startsWith("-") }
        if (names.isEmpty()) return err("touch: falta un operando")
        for (name in names) {
            fun problem(reason: String) = "touch: no se puede efectuar 'touch' sobre '$name': $reason"
            val existing = locate(name)
            when {
                existing == null && pathError == DENIED -> denied(problem(DENIED))
                existing == null -> createFile(name, ::problem)
                existing.owner == user || canAccess(existing, WRITE) -> existing.modifiedAt = now()
                else -> denied(problem(DENIED))
            }
        }
        return ""
    }

    private fun execRmdir(args: List<String>): String {
        val targets = args.filter { !it.startsWith("-") }
        if (targets.isEmpty()) return err("rmdir: falta un operando")
        for (target in targets) {
            fun problem(reason: String) = "rmdir: fallo al borrar '$target': $reason"
            val node = locate(target)
            val obstacle = node?.let(::removalProblem)
            when {
                node == null -> pathFailure(problem(pathError))
                node !is VirtualDirectory -> err(problem("No es un directorio"))
                node.children.isNotEmpty() -> err(problem("El directorio no está vacío"))
                obstacle != null -> denied(problem(obstacle))
                else -> fs.getParent(node)?.children?.remove(node.name)
            }
        }
        return ""
    }

    private fun execTac(args: List<String>, stdIn: String): String {
        val content = resolveTextInput("tac", args, stdIn)
        if (content.isBlank()) return ""
        return content.removeSuffix("\n").lines().reversed().joinToString("\n")
    }

    private fun execRm(args: List<String>): String {
        val flagArgs = args.filter { it.startsWith("-") }
        val recursive = flagArgs.any { it.contains("r") || it.contains("R") }
        val force = flagArgs.any { it.contains("f") }
        val verbose = flagArgs.any { it.contains("v") }
        val targets = args.filter { !it.startsWith("-") }

        if (targets.isEmpty()) return err("rm: falta un operando")

        val verboseLines = mutableListOf<String>()
        for (target in targets) {
            if (target == "/" || target == "/*") {
                return err("rm: es peligroso operar recursivamente sobre '/' (--preserve-root activo)")
            }
            val node = locate(target)
            when {
                node == null && pathError == NOT_FOUND && force -> Unit
                node == null -> pathFailure("rm: no se puede borrar '$target': $pathError")
                node is VirtualDirectory && !recursive -> err("rm: no se puede borrar '$target': Es un directorio")
                removeTree(node, target) && verbose -> verboseLines.add("removed '$target'")
            }
        }
        return verboseLines.joinToString("\n")
    }

    /** Vacía cada directorio antes de borrarlo; lo que no se puede borrar se queda, con su aviso. */
    private fun removeTree(node: VirtualNode, path: String): Boolean {
        if (node is VirtualDirectory && node.children.isNotEmpty()) {
            if (!canAccess(node, READ or EXECUTE)) {
                denied("rm: no se puede borrar '$path': $DENIED")
                return false
            }
            val emptied = node.children.values.toList().map { removeTree(it, "${path.trimEnd('/')}/${it.name}") }.all { it }
            if (!emptied) return false
        }
        removalProblem(node)?.let {
            denied("rm: no se puede borrar '$path': $it")
            return false
        }
        fs.getParent(node)?.children?.remove(node.name)
        return true
    }

    private fun execChmod(args: List<String>): String {
        val flags = setOf("-R", "-v", "-c", "-f", "--recursive")
        val operands = args.filter { it !in flags }
        if (operands.size < 2) return err("chmod: falta un operando")
        val mode = operands[0]
        val recursive = args.any { it == "-R" || it == "--recursive" }
        if (newMode(mode, 0, false) == null) return err("chmod: modo inválido: '$mode'")
        for (target in operands.drop(1)) {
            val node = locate(target)
            if (node == null) {
                pathFailure("chmod: no se puede acceder a '$target': $pathError")
                continue
            }
            walk("chmod", node, target, recursive) { item, path ->
                if (user == "root" || item.owner == user) {
                    item.permissions = newMode(mode, item.permissions, item.isDirectory) ?: item.permissions
                } else denied("chmod: cambiando los permisos de '$path': $NOT_PERMITTED")
            }
        }
        return ""
    }

    private fun newMode(mode: String, current: Int, isDirectory: Boolean): Int? =
        if (OCTAL_MODE.matches(mode)) mode.toInt(8) else applySymbolicMode(mode, current, isDirectory)

    /** Modos como +x, u+rw, go-rwx o u=rw,g=r. Devuelve null si no se entiende. */
    private fun applySymbolicMode(mode: String, current: Int, isDirectory: Boolean): Int? {
        var result = current
        for (clause in mode.split(",")) {
            val (who, op, what) = SYMBOLIC_MODE.matchEntire(clause)?.destructured ?: return null
            var bits = 0
            if ('r' in what) bits = bits or READ
            if ('w' in what) bits = bits or WRITE
            if ('x' in what || ('X' in what && (isDirectory || current and 0x49 != 0))) bits = bits or EXECUTE
            val targets = if (who.isEmpty() || 'a' in who) "ugo" else who
            var mask = 0
            var change = 0
            for (target in targets.toSet()) {
                val shift = when (target) { 'u' -> 6; 'g' -> 3; else -> 0 }
                mask = mask or (7 shl shift)
                change = change or (bits shl shift)
                if ('s' in what && target == 'u') change = change or VirtualNode.SETUID
                if ('s' in what && target == 'g') change = change or VirtualNode.SETGID
                if ('t' in what && target == 'o') change = change or VirtualNode.STICKY
            }
            // Sin u, g, o ni a manda la umask 022: '+w' solo da escritura al dueño
            if (who.isEmpty()) change = change and UMASK.inv()
            result = when (op) {
                "+" -> result or change
                "-" -> result and change.inv()
                else -> (result and mask.inv()) or change
            }
        }
        return result
    }

    private fun execTruncate(args: List<String>): String {
        val target = args.lastOrNull()?.takeIf { it.toLongOrNull() == null && !it.startsWith("-") }
            ?: return err("truncate: falta un archivo como operando")
        if ("-s" !in args && "-s0" !in args && "--size=0" !in args) return err("truncate: debes indicar el tamaño, por ejemplo '-s 0'")
        if ("-s" in args && args.getOrNull(args.indexOf("-s") + 1) != "0") return err("truncate: este simulador solo admite '-s 0'")
        val node = locate(target)
        when {
            node == null -> pathFailure("truncate: no se puede abrir '$target' para escritura: $pathError")
            node !is VirtualFile -> err("truncate: no se puede abrir '$target' para escritura: Es un directorio")
            !canAccess(node, WRITE) -> denied("truncate: no se puede abrir '$target' para escritura: $DENIED")
            else -> {
                node.content = ""
                node.modifiedAt = now()
            }
        }
        return ""
    }

    // ---------- Señales y procesos ----------

    /** Número de una señal escrita como '9', 'KILL' o 'SIGKILL'. */
    private fun signalNumber(name: String): Int? =
        name.toIntOrNull()?.takeIf { it in 0..64 } ?: (SIGNALS.indexOf(name.uppercase().removePrefix("SIG")) + 1).takeIf { it > 0 }

    /** Entrega la señal si el proceso es del usuario o si va con sudo. Devuelve si pudo. */
    private fun sendSignal(process: VirtualProcess, signal: Int): Boolean {
        if (user != "root" && process.user != user) return false
        // init, el kernel y la shell de esta sesión ignoran las señales
        if (!process.isProtected) processTable.signal(process, signal)
        // Al terminar con orden, el proceso maestro de nginx se lleva a su worker
        if (process.pid == 620 && signal in setOf(2, 3, 15)) processTable.remove(NGINX_WORKER.pid)
        return true
    }

    private class ProcessQuery(val signal: Int, val list: Boolean, val full: Boolean, val matches: List<VirtualProcess>)

    /** Opciones comunes de pgrep, pkill y killall. Devuelve null si ya informó de un error. */
    private fun queryProcesses(cmd: String, args: List<String>): ProcessQuery? {
        var signal = 15
        var owner: String? = null
        var full = false
        var exact = cmd == "killall"
        var list = false
        var listFull = false
        val patterns = mutableListOf<String>()
        var i = 0
        while (i < args.size) {
            val arg = args[i]
            when {
                arg == "-u" || arg == "-U" -> owner = args.getOrNull(++i)
                arg == "-s" || arg == "--signal" -> signal = signalNumber(args.getOrNull(++i).orEmpty()) ?: signal
                arg == "-f" -> full = true
                arg == "-x" -> exact = true
                arg == "-l" -> list = true
                arg == "-a" -> listFull = true
                arg.startsWith("-") -> signal = signalNumber(arg.drop(1)) ?: signal
                else -> patterns += arg
            }
            i++
        }
        if (patterns.isEmpty() && owner == null) {
            err("$cmd: falta el nombre del proceso")
            return null
        }
        val pattern = patterns.lastOrNull()
        val regex = pattern?.let { runCatching { Regex(it) }.getOrElse { _ -> Regex(Regex.escape(pattern)) } }
        val matches = processTable.getAll().filter { process ->
            val text = if (full) process.command else process.program
            (owner == null || process.user == owner) &&
                (regex == null || if (exact) regex.matches(text) else regex.containsMatchIn(text))
        }
        return ProcessQuery(signal, list || listFull, listFull, matches)
    }

    private fun execPgrep(args: List<String>): String {
        val query = queryProcesses("pgrep", args) ?: return ""
        failed = query.matches.isEmpty()
        return query.matches.joinToString("\n") { if (query.list) "${it.pid} ${if (query.full) it.command else it.program}" else "${it.pid}" }
    }

    /** Como los reales, no dicen nada cuando funcionan. 'pkill' tampoco avisa si no encuentra a nadie; 'killall' sí. */
    private fun execPkill(cmd: String, args: List<String>): String {
        val query = queryProcesses(cmd, args) ?: return ""
        if (query.matches.isEmpty()) {
            failed = true
            return if (cmd == "killall") err("${args.lastOrNull { !it.startsWith("-") }}: proceso no encontrado") else ""
        }
        query.matches.filterNot { sendSignal(it, query.signal) }.forEach {
            denied(
                if (cmd == "killall") "${it.program}(${it.pid}): $NOT_PERMITTED"
                else "pkill: fallo al matar el pid ${it.pid}: $NOT_PERMITTED"
            )
        }
        return ""
    }

    /** 'chown dueño[:grupo]' y 'chgrp grupo', con -R y varios destinos. */
    private fun execChown(cmd: String, args: List<String>): String {
        val operands = args.filter { !it.startsWith("-") }
        if (operands.size < 2) return err("$cmd: falta un operando")
        val spec = operands[0]
        val ownerName = if (cmd == "chgrp") "" else spec.substringBefore(":")
        val groupName = when {
            cmd == "chgrp" -> spec
            spec.endsWith(":") && ownerName.isNotEmpty() -> primaryGroup(ownerName)
            else -> spec.substringAfter(":", "")
        }
        val newOwner = if (ownerName.isEmpty()) null else findUser(ownerName)?.get(0) ?: return err("$cmd: usuario inválido: '$spec'")
        val newGroup = if (groupName.isEmpty()) null else findGroup(groupName)?.get(0) ?: return err("$cmd: grupo inválido: '$spec'")
        val recursive = args.any { it == "--recursive" || (it.startsWith("-") && !it.startsWith("--") && 'R' in it) }

        for (target in operands.drop(1)) {
            val node = locate(target)
            if (node == null) {
                pathFailure("$cmd: no se puede acceder a '$target': $pathError")
                continue
            }
            walk(cmd, node, target, recursive) { item, path ->
                // Regalar un archivo es cosa de root; el dueño solo puede pasarlo a otro de sus propios grupos
                val ownsIt = item.owner == user
                val allowed = user == "root" || (ownsIt && (newOwner == null || newOwner == user) &&
                    (newGroup == null || newGroup == item.group || newGroup in groupsOf(user)))
                if (allowed) {
                    newOwner?.let { item.owner = it }
                    newGroup?.let { item.group = it }
                } else denied("$cmd: cambiando el ${if (newOwner == null) "grupo" else "propietario"} de '$path': $NOT_PERMITTED")
            }
        }
        return ""
    }

    private fun execPs(args: List<String>): String {
        val aux = args.any { it.contains("aux") || it == "-ef" }
        return processTable.formatPs(aux)
    }

    /** Columnas justas para la pantalla de un teléfono; como el top real, muestra solo el nombre del programa. */
    private fun execTop(): String {
        val cpu = cpuPercent()
        val rows = processTable.getAll().sortedByDescending { it.cpu }.joinToString("\n") { p ->
            String.format(Locale.US, "%5d %-8s %5.1f %4.1f %s", p.pid, p.user, p.cpu, p.mem, p.program)
        }
        return """top - ${zoned(now(), "HH:mm:ss")} up ${uptime()}, 1 user
%Cpu(s): $cpu us, ${100 - cpu} id
MiB Mem: 3920 total, 2140 free

  PID USER      %CPU %MEM COMMAND
""" + rows
    }

    private fun execKill(args: List<String>): String {
        if (args.isEmpty()) return err("kill: uso: kill [-s señal | -n señal] pid | pid ...")
        if (args[0] == "-l" || args[0] == "-L") {
            return SIGNALS.withIndex().chunked(5).joinToString("\n") { row ->
                row.joinToString(" ") { (index, name) -> String.format("%2d) %-11s", index + 1, "SIG$name") }.trimEnd()
            }
        }
        // La shell trae su propio 'kill'; con sudo se ejecuta el programa /bin/kill
        val builtin = user == currentUser
        fun problem(pid: Int, reason: String) = if (builtin) "bash: kill: ($pid) - $reason" else "kill: ($pid): $reason"

        val signalName = when {
            args[0] == "-s" || args[0] == "-n" -> args.getOrNull(1).orEmpty()
            args[0].startsWith("-") -> args[0].drop(1)
            else -> null
        }
        val signal = if (signalName == null) 15 else signalNumber(signalName)
            ?: return err("bash: kill: $signalName: especificación de señal inválida")
        val pids = args.drop(when { signalName == null -> 0; args[0] == "-s" || args[0] == "-n" -> 2; else -> 1 })
        if (pids.isEmpty()) return err("kill: falta el PID")
        for (raw in pids) {
            val pid = raw.toIntOrNull()
            val process = pid?.let(processTable::findByPid)
            when {
                pid == null -> err("bash: kill: $raw: los argumentos deben ser identificadores de proceso o de trabajo")
                process == null -> err(problem(pid, "No existe el proceso"))
                !sendSignal(process, signal) -> denied(problem(pid, NOT_PERMITTED))
            }
        }
        return ""
    }

    private fun execUname(args: List<String>): String {
        val all = args.any { it.contains("a") }
        val release = args.any { it.contains("r") }
        return when {
            all -> "Linux linuxsellq $KERNEL #1 SMP PREEMPT_DYNAMIC Debian x86_64 GNU/Linux"
            release -> KERNEL
            else -> "Linux"
        }
    }

    private fun execDf(args: List<String>): String {
        val human = args.any { it.contains("h") }
        val usedGb = diskUsedGb().coerceAtMost(DISK_TOTAL_GB)
        val percent = diskPercent()
        val freeGb = if (percent >= 100) 0 else (DISK_TOTAL_GB - usedGb - 2).coerceAtLeast(0)
        val rootHuman = String.format("/dev/sda1        49G  %3dG  %3dG %3d%% /", usedGb, freeGb, percent)
        val rootBlocks = String.format("/dev/sda1       51464384 %9d %9d %3d%% /", usedGb * 1048576, freeGb * 1048576, percent)
        return if (human) {
            """Filesystem      Size  Used Avail Use% Mounted on
udev            1.9G     0  1.9G   0% /dev
tmpfs           392M  1.2M  391M   1% /run
$rootHuman
tmpfs           1.9G     0  1.9G   0% /dev/shm
"""
        } else {
            """Filesystem     1K-blocks      Used Available Use% Mounted on
udev             1994116         0   1994116   0% /dev
tmpfs             401452      1204    400248   1% /run
$rootBlocks
tmpfs            2007256         0   2007256   0% /dev/shm
"""
        }
    }

    private fun execFree(args: List<String>): String {
        val human = args.any { it.contains("h") }
        return if (human) {
            """               total        used        free      shared  buff/cache   available
Mem:           3.8Gi       830Mi       2.1Gi        18Mi       930Mi       2.8Gi
Swap:          2.0Gi          0B       2.0Gi
"""
        } else {
            """               total        used        free      shared  buff/cache   available
Mem:            3920         850        2140          18         930        2870
Swap:           2048           0        2048
"""
        }
    }

    private fun execHistory(): String {
        return commandHistory.mapIndexed { idx, cmd ->
            String.format("%5d  %s", idx + 1, cmd)
        }.joinToString("\n")
    }

    private fun execMan(args: List<String>): String {
        if (args.isEmpty()) return "¿Qué página de manual desea? (Ejemplo: man ls)"
        val cmd = args[0]
        return LinuxManualPages.getManual(cmd) ?: "No hay entrada de manual para $cmd"
    }

    private fun execTldr(args: List<String>): String {
        if (args.isEmpty()) return "Uso: tldr <comando> (Ejemplo: tldr grep)"
        val cmd = args[0]
        return LinuxManualPages.getTldr(cmd) ?: "No hay tldr disponible para $cmd. Prueba con 'man $cmd'"
    }

    private fun execPing(args: List<String>): String {
        val host = args.lastOrNull { !it.startsWith("-") } ?: "localhost"
        return """PING $host (127.0.0.1) 56(84) bytes of data.
64 bytes from 127.0.0.1: icmp_seq=1 ttl=64 time=0.042 ms
64 bytes from 127.0.0.1: icmp_seq=2 ttl=64 time=0.038 ms
64 bytes from 127.0.0.1: icmp_seq=3 ttl=64 time=0.041 ms

--- $host ping statistics ---
3 packets transmitted, 3 received, 0% packet loss, time 2048ms
rtt min/avg/max/mdev = 0.038/0.040/0.042/0.002 ms
"""
    }

    private fun execCurl(args: List<String>): String {
        val url = args.lastOrNull { !it.startsWith("-") } ?: return err("curl: try 'curl --help' for more information")
        if ("localhost" in url || "127.0.0.1" in url) {
            if (!isServiceUp("nginx")) return err("curl: (7) Failed to connect to localhost port 80: Conexión rehusada")
            if (!isServiceUp("tienda")) return err("curl: (22) The requested URL returned error: 502")
            if (!isServiceUp("postgresql")) return err("curl: (22) The requested URL returned error: 500")
        }
        return """<!DOCTYPE html>
<html>
<head><title>LinuxSellQ Service</title></head>
<body>
<h1>200 OK</h1>
<p>Servicio web respondiendo en $url</p>
</body>
</html>
"""
    }

    private fun execHelp(): String {
        return """LinuxSellQ Virtual Terminal Shell (Bash 5.2)
Comandos disponibles:
  ls, cd, pwd, cat, head, tail, wc, grep, echo, mkdir, touch, rm
  chmod, chown, ps, top, kill, whoami, id, uname, df, free
  date, hostname, ping, curl, man, tldr, clear, history, export
  find, du, truncate, pkill, systemctl, journalctl

Características avanzadas:
  - Tuberías:   cat /etc/passwd | grep usuario | wc -l
  - Redirección: echo "texto" > archivo.txt   (sobrescribe)
  - Anexar:      echo "texto" >> archivo.txt  (agrega)
  - Manuales:    man <comando> o tldr <comando>
"""
    }

    private fun execExport(args: List<String>): String {
        if (args.isEmpty()) {
            return envVars.entries.joinToString("\n") { "declare -x ${it.key}=\"${it.value}\"" }
        }
        for (arg in args) {
            if (arg.contains("=")) {
                val (k, v) = arg.split("=", limit = 2)
                envVars[k] = v.removeSurrounding("\"")
            }
        }
        return ""
    }

    /** Big O Optimization: O(1) fast path avoids 12 string allocations if no '$' exists */
    private fun expandEnvironmentVariables(input: String): String {
        if (!input.contains('$')) return input
        var expanded = input
        envVars.forEach { (k, v) ->
            expanded = expanded.replace("$$k", v)
            expanded = expanded.replace("\${$k}", v)
        }
        return expanded
    }

    private fun parseArgs(commandStr: String): List<String> {
        val tokens = mutableListOf<String>()
        var inQuotes = false
        var quoteChar = ' '
        val sb = StringBuilder()

        for (c in commandStr.trim()) {
            when {
                (c == '"' || c == '\'') && !inQuotes -> {
                    inQuotes = true
                    quoteChar = c
                }
                c == quoteChar && inQuotes -> {
                    inQuotes = false
                }
                c.isWhitespace() && !inQuotes -> {
                    if (sb.isNotEmpty()) {
                        tokens.add(sb.toString())
                        sb.clear()
                    }
                }
                else -> sb.append(c)
            }
        }
        if (sb.isNotEmpty()) tokens.add(sb.toString())
        return tokens
    }

    /** Copia o mueve cada origen a su destino: dentro de él si es un directorio, o con ese nombre si no. */
    private fun transfer(cmd: String, operands: List<String>, action: (VirtualNode, String, VirtualDirectory, String, String) -> Unit) {
        val dest = operands.last()
        val destNode = locate(dest)
        if (destNode == null && pathError == DENIED) {
            denied("$cmd: fallo al acceder a '$dest': $DENIED")
            return
        }
        if (operands.size > 2 && destNode !is VirtualDirectory) {
            err("$cmd: el objetivo '$dest' no es un directorio")
            return
        }
        for (source in operands.dropLast(1)) {
            val node = locate(source)
            if (node == null) {
                pathFailure("$cmd: no se puede efectuar 'stat' sobre '$source': $pathError")
                continue
            }
            val inside = destNode is VirtualDirectory
            val name = if (inside) node.name else baseName(dest)
            val path = if (inside) "${dest.trimEnd('/')}/$name" else dest
            val dir = if (inside) destNode else locate(parentPath(dest))
            when {
                dir !is VirtualDirectory -> err("$cmd: no se puede crear '$dest': $NOT_FOUND")
                dir.children[name] === node -> err("$cmd: '$source' y '$path' son el mismo archivo")
                node is VirtualDirectory && generateSequence(dir) { fs.getParent(it) }.any { it === node } ->
                    err("$cmd: no se puede ${if (cmd == "cp") "copiar" else "mover"} un directorio, '$source', dentro de sí mismo, '$path'")
                else -> action(node, source, dir, name, path)
            }
        }
    }

    private fun execCp(args: List<String>): String {
        val flags = args.filter { it.startsWith("-") && !it.startsWith("--") }.joinToString("")
        val recursive = flags.any { it in "rRa" } || "--recursive" in args
        val preserve = flags.any { it in "pa" }
        val operands = args.filter { !it.startsWith("-") }
        if (operands.size < 2) return err("cp: falta el archivo de destino después de '${operands.firstOrNull() ?: ""}'")
        transfer("cp", operands) { node, source, dir, name, path ->
            if (node is VirtualDirectory && !recursive) err("cp: -r no especificado; se omite el directorio '$source'")
            else copyTree(node, source, dir, name, path, preserve)
        }
        return ""
    }

    /** La copia es de quien copia y respeta la umask, salvo con -p o -a. */
    private fun copyTree(node: VirtualNode, source: String, dir: VirtualDirectory, name: String, path: String, preserve: Boolean) {
        val existing = dir.children[name]
        val copy: VirtualNode
        if (node is VirtualDirectory) {
            when {
                !canAccess(node, READ or EXECUTE) -> { denied("cp: no se puede acceder a '$source': $DENIED"); return }
                existing is VirtualFile -> { err("cp: no se puede sobrescribir '$path', que no es un directorio"); return }
                existing == null && !canAccess(dir, WRITE or EXECUTE) -> { denied("cp: no se puede crear el directorio '$path': $DENIED"); return }
            }
            val children = node.children.values.toList()
            copy = existing as? VirtualDirectory ?: addDirectory(dir, name, node.permissions and UMASK.inv())
            children.forEach { copyTree(it, "${source.trimEnd('/')}/${it.name}", copy as VirtualDirectory, it.name, "$path/${it.name}", preserve) }
        } else {
            node as VirtualFile
            when {
                !canAccess(node, READ) -> { denied("cp: no se puede abrir '$source' para lectura: $DENIED"); return }
                existing is VirtualDirectory -> { err("cp: no se puede sobrescribir el directorio '$path' con algo que no lo es"); return }
                existing != null && !canAccess(existing, WRITE) || existing == null && !canAccess(dir, WRITE or EXECUTE) -> {
                    denied("cp: no se puede crear el archivo regular '$path': $DENIED")
                    return
                }
                (node.reportedSize ?: 0) > diskFreeBytes() -> { err("cp: error al escribir '$path': $NO_SPACE"); return }
            }
            copy = existing as? VirtualFile ?: fs.touch(dir, name, "", node.permissions and 0x1FF and UMASK.inv(), user, primaryGroup(user))
            (copy as VirtualFile).copyContentFrom(node)
            copy.modifiedAt = now()
        }
        if (preserve) {
            copy.permissions = node.permissions
            copy.modifiedAt = node.modifiedAt
            if (user == "root") {
                copy.owner = node.owner
                copy.group = node.group
            }
        }
    }

    private fun execMv(args: List<String>): String {
        val operands = args.filter { !it.startsWith("-") }
        if (operands.size < 2) return err("mv: falta el destino para '${operands.firstOrNull() ?: ""}'")
        transfer("mv", operands) { node, source, dir, name, path ->
            val existing = dir.children[name]
            val obstacle = removalProblem(node)
                ?: DENIED.takeIf { !canAccess(dir, WRITE or EXECUTE) }
                ?: existing?.let(::removalProblem)
            when {
                obstacle != null -> denied("mv: no se puede mover '$source' a '$path': $obstacle")
                existing is VirtualDirectory && node !is VirtualDirectory -> err("mv: no se puede sobrescribir el directorio '$path' con algo que no lo es")
                existing is VirtualDirectory && existing.children.isNotEmpty() -> err("mv: no se puede mover '$source' a '$path': El directorio no está vacío")
                else -> fs.moveInto(node, dir, name)
            }
        }
        return ""
    }

    private fun execFind(args: List<String>): String {
        var startPath = "."
        var namePattern = ""
        var sizeFilter: (VirtualNode) -> Boolean = { true }
        var i = 0
        while (i < args.size) {
            if (args[i] == "-name" && i + 1 < args.size) {
                namePattern = args[i + 1].removeSurrounding("\"").removeSurrounding("'")
                i += 2
            } else if (args[i] == "-size" && i + 1 < args.size) {
                sizeFilter = parseSizeFilter(args[i + 1]) ?: return err("find: argumento de -size inválido: '${args[i + 1]}'")
                i += 2
            } else if (args[i] in setOf("-type", "-perm", "-user", "-mtime", "-maxdepth")) {
                i += 2
            } else if (!args[i].startsWith("-") && startPath == ".") {
                startPath = args[i]
                i++
            } else {
                i++
            }
        }
        val startNode = locate(startPath) ?: return pathFailure("find: '$startPath': $pathError")

        val matches = mutableListOf<String>()
        fun visit(node: VirtualNode, path: String) {
            val matchesPattern = namePattern.isEmpty() ||
                (namePattern.startsWith("*") && node.name.endsWith(namePattern.removePrefix("*"))) ||
                (namePattern.endsWith("*") && node.name.startsWith(namePattern.removeSuffix("*"))) ||
                node.name == namePattern

            if (matchesPattern && sizeFilter(node)) matches.add(path)

            if (node is VirtualDirectory) {
                if (!canAccess(node, READ or EXECUTE)) {
                    denied("find: '$path': $DENIED")
                    return
                }
                node.children.values.sortedBy { it.name }.forEach { visit(it, "${path.trimEnd('/')}/${it.name}") }
            }
        }
        visit(startNode, startPath)
        return matches.joinToString("\n")
    }

    /** "+1G" = más de 1 GB, "-10M" = menos de 10 MB. */
    private fun parseSizeFilter(raw: String): ((VirtualNode) -> Boolean)? {
        val match = Regex("([+-]?)(\\d+)([ckMG]?)").matchEntire(raw) ?: return null
        val (sign, number, unit) = match.destructured
        val scale = when (unit) { "c" -> 1L; "k" -> 1024L; "M" -> 1024L * 1024; "G" -> BYTES_PER_GB; else -> 512L }
        val bytes = number.toLong() * scale
        return { node ->
            when (sign) {
                "+" -> node.size > bytes
                "-" -> node.size < bytes
                else -> node.size == bytes
            }
        }
    }

    private fun execWhich(args: List<String>): String {
        val target = args.firstOrNull() ?: return ""
        val builtins = setOf("cd", "echo", "pwd", "history", "export", "type", "alias")
        if (target in builtins) return ""
        val binNode = fs.findNode("/bin/$target") ?: fs.findNode("/usr/bin/$target")
        return if (binNode != null) "/usr/bin/$target" else ""
    }

    private fun execWhereis(args: List<String>): String {
        val target = args.firstOrNull() ?: return ""
        return "$target: /usr/bin/$target /usr/share/man/man1/$target.1.gz"
    }

    private fun execType(args: List<String>): String {
        val target = args.firstOrNull() ?: return ""
        val builtins = setOf("cd", "echo", "pwd", "history", "export", "type", "alias", "bg", "fg")
        return if (target in builtins) "$target is a shell builtin" else "$target is /usr/bin/$target"
    }

    /** Tiempo encendida con el formato de uptime y top: "19:14" o "1 day, 7:02". */
    private fun uptime(): String {
        val up = Duration.between(bootTime(), now())
        val clock = String.format("%2d:%02d", up.toHours() % 24, up.toMinutes() % 60)
        return if (up.toDays() == 0L) clock.trim() else "${up.toDays()} ${if (up.toDays() == 1L) "day" else "days"}, $clock"
    }

    /** La carga media sigue a la CPU, contando los 4 núcleos de esta máquina. */
    private fun uptimeLine(): String {
        val load = cpuPercent() / 25.0
        return String.format(Locale.US, " %s up %s,  1 user,  load average: %.2f, %.2f, %.2f", zoned(now(), "HH:mm:ss"), uptime(), load, load * 0.96, load * 0.9)
    }

    private fun execUptime(): String = uptimeLine()

    private fun execEnv(args: List<String>): String {
        val specific = args.firstOrNull { !it.startsWith("-") }
        if (specific != null) {
            return envVars[specific] ?: ""
        }
        return envVars.entries.sortedBy { it.key }.joinToString("\n") { "${it.key}=${it.value}" }
    }

    /** "since" y antigüedad tal como los escribe systemd. */
    private fun sinceText(time: LocalDateTime): String {
        val age = Duration.between(time, now())
        val ago = when {
            age.toMinutes() < 1 -> "${age.seconds.coerceAtLeast(0)}s ago"
            age.toHours() < 1 -> "${age.toMinutes()}min ago"
            age.toDays() < 1 -> "${age.toHours()}h ${age.toMinutes() % 60}min ago"
            else -> "1 day ${age.toHours() % 24}h ago"
        }
        return "since ${zoned(time, "EEE yyyy-MM-dd HH:mm:ss zzz")}; $ago"
    }

    private fun serviceName(raw: String): String = raw.removeSuffix(".service").let { if (it == "sshd") "ssh" else it }

    private fun execSystemctl(args: List<String>): String {
        if ("--failed" in args) {
            return if (serviceFaults.isEmpty()) "0 loaded units listed." else
                "  UNIT                 LOAD   ACTIVE SUB\n" + serviceFaults.keys.joinToString("\n") {
                    String.format("● %-20s loaded failed failed", "$it.service")
                }
        }
        val operands = args.filter { !it.startsWith("-") }
        val action = operands.firstOrNull() ?: "status"
        if (user != "root" && action in ROOT_ACTIONS) return denied(systemctlRefusal(action, operands.drop(1)))
        if (action == "daemon-reload") return ""
        val services = operands.drop(1).map(::serviceName).ifEmpty { listOf("nginx") }
        return services.map { systemctl(action, it) }.filter { it.isNotEmpty() }.joinToString("\n")
    }

    /** systemctl no está traducido al español: en un servidor real este aviso también sale en inglés. */
    private fun systemctlRefusal(action: String, services: List<String>): String = when (action) {
        "daemon-reload" -> "Failed to reload daemon: Interactive authentication required."
        "enable", "disable", "mask", "unmask" -> "Failed to $action unit: Interactive authentication required."
        else -> services.map(::serviceName).joinToString("\n") {
            "Failed to $action $it.service: Interactive authentication required.\n" +
                "See system logs and 'systemctl status $it.service' for details."
        }
    }

    private fun systemctl(action: String, service: String): String {
        val fault = serviceFaults[service]
        return when (action) {
            "status" -> serviceStatus(service)
            "is-active" -> when {
                isServiceUp(service) -> "active"
                fault != null -> "failed"
                else -> "inactive"
            }
            "is-enabled" -> "enabled"
            "start", "restart", "reload" -> {
                if (fault != null && !fault.isFixed(this)) {
                    logFailedStart(service, fault, now())
                    return err(
                        "Job for $service.service failed because the control process exited with error code.\n" +
                            "See \"systemctl status $service.service\" and \"journalctl -xeu $service.service\" for details."
                    )
                }
                if (action == "restart" || !isServiceUp(service)) startService(service)
                ""
            }
            "stop" -> {
                if (service !in stoppedServices && fault == null) {
                    stoppedServices += service
                    processesOf(service).forEach { processTable.remove(it.pid) }
                    serviceSince[service] = now()
                    journal += JournalLine(now(), service, "systemd[1]: Stopped $service.service.")
                }
                ""
            }
            "enable" -> "Created symlink /etc/systemd/system/multi-user.target.wants/$service.service → /lib/systemd/system/$service.service."
            "disable" -> "Removed /etc/systemd/system/multi-user.target.wants/$service.service."
            else -> "Unit $service.$action executed."
        }
    }

    private fun startService(service: String) {
        serviceFaults.remove(service)
        stoppedServices.remove(service)
        val time = now()
        serviceSince[service] = time
        MAIN_PROCESS[service]?.let { processTable.addProcess(it.copy(start = time.toPsStart(time))) }
        if (service == "nginx" && processTable.findByPid(NGINX_WORKER.pid) == null) {
            processTable.addProcess(NGINX_WORKER.copy(start = time.toPsStart(time)))
        }
        journal += JournalLine(time, service, "systemd[1]: Starting $service.service...")
        journal += JournalLine(time, service, "systemd[1]: Started $service.service.")
    }

    private fun serviceStatus(service: String): String {
        val since = sinceText(serviceSince[service] ?: bootTime())
        val fault = serviceFaults[service]
        val process = MAIN_PROCESS[service]
        val pid = process?.pid ?: (800 + Math.floorMod(service.hashCode(), 200))
        val program = process?.program ?: service
        val header = "$service.service - $service service daemon\n" +
            "     Loaded: loaded (/lib/systemd/system/$service.service; enabled; vendor preset: enabled)\n"
        return when {
            fault != null -> "● ${header}     Active: failed (Result: exit-code) $since\n\n" +
                journal.last { it.service == service && "[4127]" in it.text }.let(::journalText)
            !isServiceUp(service) -> "○ ${header}     Active: inactive (dead)" + if (service in serviceSince) " $since" else ""
            else -> """● ${header}     Active: active (running) $since
   Main PID: $pid ($program)
      Tasks: 3 (limit: 4658)
     Memory: 8.5M
     CGroup: /system.slice/$service.service
             └─$pid ${process?.command ?: "/usr/sbin/$service"}"""
        }
    }

    private fun journalText(line: JournalLine): String = "${line.time.toLogTime()} linuxsellq ${line.text}"

    private fun execJournalctl(args: List<String>): String {
        val unitIndex = args.indexOfFirst { it.startsWith("-") && !it.startsWith("--") && it.endsWith("u") }
        val unit = args.getOrNull(unitIndex + 1)?.takeIf { unitIndex != -1 }?.let(::serviceName)
        val boot = bootTime()
        val lines = if (unit != null) {
            listOf(
                JournalLine(boot.plusSeconds(4), unit, "systemd[1]: Starting $unit.service..."),
                JournalLine(boot.plusSeconds(5), unit, "systemd[1]: Started $unit.service.")
            )
        } else {
            listOf(
                JournalLine(boot.plusSeconds(1), "", "systemd[1]: Reached target Graphical Interface."),
                JournalLine(boot.plusSeconds(5411), "", "sshd[1450]: Accepted publickey for usuario from 192.168.1.50 port 52310 ssh2")
            )
        }
        val all = (lines + journal.filter { unit == null || it.service == unit }).sortedBy { it.time }
        val limit = args.indexOf("-n").takeIf { it != -1 }?.let { args.getOrNull(it + 1)?.toIntOrNull() } ?: all.size
        return all.takeLast(limit).joinToString("\n", transform = ::journalText)
    }

    private fun execUfw(args: List<String>): String {
        val action = args.firstOrNull() ?: "status"
        return when (action) {
            "status" -> """Status: active

To                         Action      From
--                         ------      ----
22/tcp                     ALLOW       Anywhere
80/tcp                     ALLOW       Anywhere
443/tcp                    ALLOW       Anywhere
22/tcp (v6)                ALLOW       Anywhere (v6)"""
            "enable" -> "Firewall is active and enabled on system startup"
            "disable" -> "Firewall stopped and disabled on system startup"
            "allow" -> "Rule added\nRule added (v6)"
            "deny" -> "Rule added\nRule added (v6)"
            else -> "ufw: command completed"
        }
    }

    private fun execDocker(args: List<String>): String {
        val subcmd = args.firstOrNull() ?: "ps"
        return when (subcmd) {
            "ps" -> """CONTAINER ID   IMAGE          COMMAND                  CREATED         STATUS         PORTS                               NAMES
a1b2c3d4e5f6   nginx:alpine   "/docker-entrypoint.…"   2 hours ago     Up 2 hours     0.0.0.0:80->80/tcp, :::80->80/tcp   web_server
f6e5d4c3b2a1   redis:7-alpine "docker-entrypoint.s…"   5 hours ago     Up 5 hours     6379/tcp                            cache_redis"""
            "images" -> """REPOSITORY   TAG       IMAGE ID       CREATED        SIZE
nginx        alpine    9a8b7c6d5e4f   2 weeks ago    42.5MB
redis        7-alpine  1a2b3c4d5e6f   3 weeks ago    35.1MB
ubuntu       24.04     5e6f7a8b9c0d   1 month ago    77.8MB"""
            "run" -> "d8e9f0a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7"
            else -> "docker: command executed successfully"
        }
    }

    private fun execIp(args: List<String>): String {
        if (args.contains("route") || args.contains("r")) {
            return "default via 192.168.1.1 dev eth0 proto dhcp metric 100\n192.168.1.0/24 dev eth0 proto kernel scope link src 192.168.1.100 metric 100"
        }
        return """1: lo: <LOOPBACK,UP,LOWER_UP> mtu 65536 qdisc noqueue state UNKNOWN group default qlen 1000
    link/loopback 00:00:00:00:00:00 brd 00:00:00:00:00:00
    inet 127.0.0.1/8 scope host lo
       valid_lft forever preferred_lft forever
2: eth0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc fq_codel state UP group default qlen 1000
    link/ether 52:54:00:12:34:56 brd ff:ff:ff:ff:ff:ff
    inet 192.168.1.100/24 brd 192.168.1.255 scope global dynamic eth0
       valid_lft 86320sec preferred_lft 86320sec"""
    }

    private fun execSs(args: List<String>): String {
        val showProcesses = args.any { it.contains("p") }
        fun users(program: String, pid: Int) = if (showProcesses) " users:((\"$program\",pid=$pid,fd=3))" else ""
        return listOfNotNull(
            "Netid  State   Recv-Q  Send-Q   Local Address:Port    Peer Address:Port  Process",
            "tcp    LISTEN  0       128            0.0.0.0:22           0.0.0.0:*      ${users("sshd", 450)}".takeIf { isServiceUp("ssh") },
            "tcp    LISTEN  0       511            0.0.0.0:80           0.0.0.0:*      ${users("nginx", 620)}".takeIf { isServiceUp("nginx") },
            "tcp    ESTAB   0       0        192.168.1.100:22      192.168.1.50:52310  ${users("sshd", 1450)}".takeIf { isServiceUp("ssh") }
        ).joinToString("\n") { it.trimEnd() }
    }

    private fun execTar(args: List<String>): String {
        val create = args.any { it.contains("c") }
        val extract = args.any { it.contains("x") }
        val verbose = args.any { it.contains("v") }
        val fileArg = args.getOrNull(args.indexOfFirst { it.contains("f") } + 1) ?: "archive.tar.gz"

        if (create) {
            openForWriting("tar", fileArg, append = false)?.let { appendTo(it, "compressed_tar_data") } ?: return ""
            return if (verbose) "a notas.txt\na proyectos/\na proyectos/app.py" else ""
        }
        if (extract) {
            return if (verbose) "x notas.txt\nx proyectos/\nx proyectos/app.py" else ""
        }
        return ""
    }

    private fun execLscpu(): String {
        return """Architecture:             x86_64
  CPU op-mode(s):         32-bit, 64-bit
  Address sizes:          39 bits physical, 48 bits virtual
  Byte Order:             Little Endian
CPU(s):                   4
  On-line CPU(s) list:    0-3
Vendor ID:                GenuineIntel
  Model name:             Intel(R) Core(TM) i7-10750H CPU @ 2.60GHz
    Thread(s) per core:   2
    Core(s) per socket:   2
    Socket(s):            1
Virtualization features:
  Virtualization:         VT-x"""
    }

    private fun execLsblk(): String {
        return """NAME   MAJ:MIN RM   SIZE RO TYPE MOUNTPOINTS
sda      8:0    0    50G  0 disk 
├─sda1   8:1    0   512M  0 part /boot/efi
└─sda2   8:2    0  49.5G  0 part /"""
    }

    private fun execApt(args: List<String>): String {
        val action = args.firstOrNull() ?: return "apt 2.6.1 (amd64)"
        val pkg = args.drop(1).filter { !it.startsWith("-") }.joinToString(" ")
        return when (action) {
            "update" -> """Hit:1 http://deb.debian.org/debian bookworm InRelease
Get:2 http://deb.debian.org/debian bookworm-updates InRelease [55.4 kB]
Get:3 http://security.debian.org/debian-security bookworm-security InRelease [48.0 kB]
Fetched 103 kB in 1s (98.2 kB/s)
Reading package lists... Done
Building dependency tree... Done
All packages are up to date."""
            "install" -> """Reading package lists... Done
Building dependency tree... Done
The following NEW packages will be installed:
  $pkg
0 upgraded, 1 newly installed, 0 to remove and 0 not upgraded.
Need to get 1,420 kB of archives.
Unpacking $pkg (amd64) ...
Setting up $pkg ...
Processing triggers for man-db (2.11.2-2) ..."""
            else -> "apt: acción completada"
        }
    }

    private val aliases = DEFAULT_ALIASES.toMutableMap()

    private fun execLspci(): String = """00:00.0 Host bridge: Intel Corporation 10th Gen Core Processor
00:02.0 VGA compatible controller: Intel Corporation UHD Graphics
00:14.3 Network controller: Intel Corporation Wi-Fi 6 AX201
01:00.0 Non-Volatile memory controller: Samsung Electronics NVMe SSD"""

    private fun execLsusb(): String = """Bus 002 Device 001: ID 1d6b:0003 Linux Foundation 3.0 root hub
Bus 001 Device 002: ID 046d:c52b Logitech, Inc. Unifying Receiver
Bus 001 Device 001: ID 1d6b:0002 Linux Foundation 2.0 root hub"""

    private fun execLshw(): String = """linuxsellq
    description: Computer
    width: 64 bits
  *-core
     *-cpu: Intel(R) Core(TM) i7-10750H CPU @ 2.60GHz
     *-memory: 16GiB System memory
     *-disk: 50GiB NVMe SSD
     *-network: eth0 (192.168.1.42) UP"""

    private fun execDu(args: List<String>): String {
        val flags = args.filter { it.startsWith("-") && !it.startsWith("--") }
        val human = flags.any { 'h' in it }
        val summary = flags.any { 's' in it }
        val includeFiles = flags.any { 'a' in it }
        val target = args.lastOrNull { !it.startsWith("-") && it.toIntOrNull() == null } ?: "."
        fun sizeOf(node: VirtualNode, path: String): Long {
            if (node !is VirtualDirectory) return node.size
            if (!canAccess(node, READ or EXECUTE)) {
                val message = "du: no se puede leer el directorio '$path': $DENIED"
                if (message !in stderr.lines()) denied(message)
                return node.size
            }
            return node.size + node.children.values.sumOf { sizeOf(it, "${path.trimEnd('/')}/${it.name}") }
        }
        fun line(node: VirtualNode, path: String): String {
            val bytes = sizeOf(node, path)
            return "${if (human) formatHumanSize(bytes) else (bytes / 1024).coerceAtLeast(1).toString()}\t$path"
        }

        val isGlob = target == "*" || target.endsWith("/*")
        val base = if (isGlob) target.dropLast(1) else target
        val node = locate(base.ifEmpty { "." }) ?: return pathFailure("du: no se puede acceder a '$target': $pathError")
        if (node !is VirtualDirectory) return line(node, target)

        val children = node.children.values.sortedBy { it.name }
        if (isGlob) return children.filter { !it.name.startsWith(".") }.joinToString("\n") { line(it, base + it.name) }
        if (summary) return line(node, target)
        val prefix = target.trimEnd('/')
        return (children.filter { includeFiles || it.isDirectory }.map { line(it, "$prefix/${it.name}") } + line(node, target))
            .joinToString("\n")
    }

    private fun execLn(args: List<String>): String {
        val positional = args.filter { !it.startsWith("-") }
        if (positional.size < 2) return err("ln: falta operando de archivo")
        val target = positional[0]
        val linkName = positional[1]
        val content = (locate(target) as? VirtualFile)?.takeIf { canAccess(it, READ) }?.content ?: "-> $target"
        createFile(linkName) { "ln: fallo al crear el enlace '$linkName': $it" }?.content = content
        return ""
    }

    private fun resolveTextInput(cmd: String, args: List<String>, stdIn: String): String {
        val fileArg = args.lastOrNull { !it.startsWith("-") } ?: return stdIn
        // El último argumento puede ser un archivo o el valor de una opción
        if (locate(fileArg) !is VirtualFile) return if (pathError == DENIED) pathFailure("$cmd: $fileArg: $DENIED") else stdIn
        return openForReading(cmd, fileArg)?.content.orEmpty()
    }

    private fun execSort(args: List<String>, stdIn: String): String {
        val input = resolveTextInput("sort", args, stdIn)
        if (input.isBlank()) return ""
        val reverse = args.any { it.startsWith("-") && it.contains("r") }
        val numeric = args.any { it.startsWith("-") && it.contains("n") }
        val unique = args.any { it.startsWith("-") && it.contains("u") }
        var lines = input.lines().filter { it.isNotEmpty() }
        lines = if (args.any { it.startsWith("-") && it.contains("h") }) {
            lines.sortedBy { line ->
                val size = line.trim().takeWhile { it.isDigit() || it == '.' }
                val unit = line.trim().drop(size.length).firstOrNull()?.uppercaseChar()
                (size.toDoubleOrNull() ?: 0.0) * when (unit) { 'K' -> 1024.0; 'M' -> 1048576.0; 'G' -> 1073741824.0; else -> 1.0 }
            }
        } else if (numeric) {
            lines.sortedBy { it.trim().takeWhile { c -> c.isDigit() || c == '-' }.toDoubleOrNull() ?: 0.0 }
        } else {
            lines.sorted()
        }
        if (reverse) lines = lines.reversed()
        if (unique) lines = lines.distinct()
        return lines.joinToString("\n")
    }

    private fun execUniq(args: List<String>, stdIn: String): String {
        val input = resolveTextInput("uniq", args, stdIn)
        if (input.isBlank()) return ""
        val countMode = args.any { it.startsWith("-") && it.contains("c") }
        val lines = input.lines().filter { it.isNotEmpty() }
        if (lines.isEmpty()) return ""
        val grouped = mutableListOf<Pair<String, Int>>()
        for (line in lines) {
            if (grouped.isNotEmpty() && grouped.last().first == line) {
                val prev = grouped.removeAt(grouped.lastIndex)
                grouped.add(prev.first to prev.second + 1)
            } else {
                grouped.add(line to 1)
            }
        }
        return if (countMode) {
            grouped.joinToString("\n") { (text, count) -> String.format("%7d %s", count, text) }
        } else {
            grouped.joinToString("\n") { it.first }
        }
    }

    private fun execTee(args: List<String>, stdIn: String): String {
        val append = "-a" in args || "--append" in args
        args.filter { !it.startsWith("-") }.forEach { target ->
            openForWriting("tee", target, append)?.let { appendTo(it, stdIn) }
        }
        return stdIn
    }

    private fun execCut(args: List<String>, stdIn: String): String {
        val input = resolveTextInput("cut", args, stdIn)
        if (input.isBlank()) return ""
        val delimIdx = args.indexOf("-d")
        val delimiter = if (delimIdx != -1 && delimIdx + 1 < args.size) {
            args[delimIdx + 1].removeSurrounding("'").removeSurrounding("\"")
        } else {
            args.firstOrNull { it.startsWith("-d") && it.length > 2 }?.removePrefix("-d")?.removeSurrounding("'") ?: ":"
        }
        val fieldIdx = args.indexOf("-f")
        val fieldSpec = if (fieldIdx != -1 && fieldIdx + 1 < args.size) {
            args[fieldIdx + 1]
        } else {
            args.firstOrNull { it.startsWith("-f") && it.length > 2 }?.removePrefix("-f") ?: "1"
        }
        val fieldNum = (fieldSpec.split(",").firstOrNull()?.toIntOrNull() ?: 1).coerceAtLeast(1) - 1
        return input.lines().filter { it.isNotEmpty() }.joinToString("\n") { line ->
            val parts = line.split(delimiter)
            parts.getOrElse(fieldNum) { line }
        }
    }

    private fun execTr(args: List<String>, stdIn: String): String {
        if (stdIn.isBlank()) return ""
        val sets = args.filter { !it.startsWith("-") }.map { it.removeSurrounding("'").removeSurrounding("\"") }
        return if (sets.size >= 2 && sets[0].contains("a-z") && sets[1].contains("A-Z")) {
            stdIn.uppercase()
        } else if (sets.size >= 2 && sets[0].contains("A-Z") && sets[1].contains("a-z")) {
            stdIn.lowercase()
        } else stdIn
    }

    private fun execDpkg(args: List<String>): String = when {
        args.any { it == "-l" } -> """Desired=Unknown/Install/Remove/Purge/Hold
| Status=Not/Inst/Conf-files/Unpacked/halF-conf/Half-inst
||/ Name           Version         Architecture Description
+++-==============-===============-============-==============================
ii  bash           5.2.15-2+b7     amd64        GNU Bourne Again SHell
ii  curl           7.88.1-10       amd64        command line tool for URLs
ii  nginx          1.22.1-9        amd64        high performance web server"""
        args.any { it == "-i" } -> "Unpacking ${args.lastOrNull() ?: "paquete.deb"} ...\nSetting up paquete ...\n✓ Paquete instalado correctamente."
        else -> "dpkg: operación completada."
    }

    private fun execWget(args: List<String>): String {
        val url = args.lastOrNull { !it.startsWith("-") } ?: "https://example.com/archivo.tar.gz"
        val fileName = url.substringAfterLast("/").ifBlank { "index.html" }
        return """--${zoned(now(), "yyyy-MM-dd HH:mm:ss")}--  $url
Connecting to host... connected.
HTTP request sent, awaiting response... 200 OK
Saving to: '$fileName'
100%[===================>]  42.8K  --.-KB/s    in 0.1s
'$fileName' saved."""
    }

    private fun execDig(args: List<String>): String {
        val domain = args.firstOrNull { !it.startsWith("-") && !it.startsWith("+") } ?: "linux.org"
        return if (args.contains("+short")) {
            "104.26.10.228"
        } else {
            """;; ANSWER SECTION:
$domain.        300     IN      A       104.26.10.228
;; Query time: 18 msec
;; SERVER: 1.1.1.1#53(1.1.1.1)"""
        }
    }

    private fun execSsh(args: List<String>): String {
        val target = args.lastOrNull { !it.startsWith("-") } ?: "usuario@servidor"
        return "✓ Conexión SSH cifrada (ED25519) simulada con $target.\nWelcome to Ubuntu 24.04 LTS (GNU/Linux 6.8.0 x86_64)"
    }

    private fun execScp(args: List<String>): String {
        val positional = args.filter { !it.startsWith("-") }
        val src = positional.firstOrNull() ?: "archivo.txt"
        val dst = positional.getOrNull(1) ?: "usuario@servidor:/tmp/"
        return "$src                                        100%  4.2KB   1.8MB/s   00:00\n✓ Transferencia segura completada hacia $dst"
    }

    private fun execAlias(args: List<String>): String {
        if (args.isEmpty()) {
            return aliases.entries.joinToString("\n") { (k, v) -> "alias $k='$v'" }
        }
        val joined = args.joinToString(" ")
        if (joined.contains("=")) {
            val (k, v) = joined.split("=", limit = 2)
            aliases[k.trim()] = v.trim().removeSurrounding("'").removeSurrounding("\"")
            return ""
        }
        val found = aliases[joined]
        return if (found != null) "alias $joined='$found'" else "bash: alias: $joined: no encontrado"
    }

    /** Sustituye cada archivo por su versión comprimida, o al revés. Conserva el original con -k. */
    private fun execGzip(args: List<String>, decompress: Boolean): String {
        val flags = args.filter { it.startsWith("-") }
        fun has(letter: Char, long: String) = long in flags || flags.any { !it.startsWith("--") && letter in it }
        val cmd = if (decompress) "gunzip" else "gzip"
        val expand = decompress || has('d', "--decompress")
        val targets = args.filter { !it.startsWith("-") }
        if (targets.isEmpty()) return err("$cmd: falta el nombre del archivo")
        for (target in targets) {
            val source = if (expand && !target.endsWith(".gz") && locate(target) == null) "$target.gz" else target
            val node = locate(source)
            if (node is VirtualDirectory) {
                err("$cmd: $source es un directorio -- se ignora")
                continue
            }
            val file = openForReading(cmd, source) ?: continue
            val original = file.gzipped
            val result = if (expand) source.removeSuffix(".gz") else "$source.gz"
            val packedSize = file.size * 26 / 100 + 25 + file.name.length
            val needed = if (expand) original?.reportedSize else file.reportedSize?.let { packedSize }
            val obstacle = if (has('k', "--keep")) null else removalProblem(file)
            when {
                expand && !source.endsWith(".gz") -> err("$cmd: $source: sufijo desconocido -- se ignora")
                expand && original == null -> err("$cmd: $source: no está en formato gzip")
                !expand && source.endsWith(".gz") -> err("$cmd: $source ya tiene el sufijo .gz -- no se modifica")
                locate(result) != null && !has('f', "--force") -> err("$cmd: $result ya existe; usa -f para sobrescribirlo")
                obstacle != null -> denied("$cmd: $source: $obstacle")
                needed != null && needed > diskFreeBytes() -> err("$cmd: $result: $NO_SPACE")
                else -> {
                    val output = openForWriting(cmd, result, append = false) ?: continue
                    if (expand) output.copyContentFrom(original!!) else {
                        output.content = GZIP_BYTES
                        output.reportedSize = packedSize
                        output.gzipped = VirtualFile(file.name).also { it.copyContentFrom(file) }
                    }
                    output.permissions = file.permissions
                    output.modifiedAt = file.modifiedAt
                    if (user == "root") {
                        output.owner = file.owner
                        output.group = file.group
                    }
                    if (!has('k', "--keep")) fs.getParent(file)?.children?.remove(file.name)
                }
            }
        }
        return ""
    }

    private fun execZip(args: List<String>, extract: Boolean): String {
        val archive = args.firstOrNull { !it.startsWith("-") } ?: "backup.zip"
        return if (extract) {
            "Archive:  $archive\n  inflating: notas.txt\n  inflating: config.conf\n✓ Extracción completada."
        } else {
            "  adding: archivos/ (deflated 68%)\n✓ Archivo $archive creado correctamente."
        }
    }

    private fun execStat(args: List<String>): String {
        val formatIndex = args.indexOfFirst { it == "-c" || it == "--format" }
        val format = if (formatIndex != -1) args.getOrNull(formatIndex + 1) else args.find { it.startsWith("--format=") }?.substringAfter("=")
        val targets = args.filterIndexed { i, arg -> !arg.startsWith("-") && (formatIndex == -1 || i != formatIndex + 1) }
        if (targets.isEmpty()) return err("stat: falta un operando")
        return targets.mapNotNull { target ->
            val node = locate(target)
            if (node == null) {
                pathFailure("stat: no se puede efectuar 'stat' sobre '$target': $pathError")
                null
            } else if (format != null) formatStat(format, node, target) else describeStat(node, target)
        }.joinToString("\n")
    }

    private fun fileType(node: VirtualNode): String =
        if (node.isDirectory) "directory" else if (node.size == 0L) "regular empty file" else "regular file"

    private fun formatStat(format: String, node: VirtualNode, target: String): String =
        Regex("%(.)").replace(format) { match ->
            when (match.groupValues[1]) {
                "a" -> node.permissions.toString(8)
                "A" -> node.formatPermissions()
                "U" -> node.owner
                "G" -> node.group
                "u" -> findUser(node.owner)?.getOrNull(2) ?: "?"
                "g" -> findGroup(node.group)?.getOrNull(2) ?: "?"
                "s" -> node.size.toString()
                "n" -> target
                "F" -> fileType(node)
                "y" -> zoned(node.modifiedAt, STAT_TIME)
                "%" -> "%"
                else -> "?"
            }
        }

    private fun describeStat(node: VirtualNode, target: String): String {
        val uid = findUser(node.owner)?.getOrNull(2)
        val gid = findGroup(node.group)?.getOrNull(2)
        val mode = node.permissions.toString(8).padStart(4, '0')
        val inode = 131072 + Math.floorMod(fs.pathToNode(node).hashCode(), 400000)
        val time = zoned(node.modifiedAt, STAT_TIME)
        return String.format("  File: %s\n  Size: %-10d Blocks: %-10d IO Block: 4096   %s\n", target, node.size, (node.size + 4095) / 4096 * 8, fileType(node)) +
            String.format("Inode: %-11d Links: %d\n", inode, if (node.isDirectory) 2 else 1) +
            String.format("Access: (%s/%s)  Uid: (%5s/%8s)   Gid: (%5s/%8s)\n", mode, node.formatPermissions(), uid, node.owner, gid, node.group) +
            "Access: $time\nModify: $time\nChange: $time"
    }

    private fun execFile(args: List<String>): String {
        val target = args.lastOrNull { !it.startsWith("-") } ?: "archivo"
        return when {
            target.endsWith(".tar.gz") || target.endsWith(".tgz") -> "$target: gzip compressed data, from Unix"
            target.endsWith(".tar") -> "$target: POSIX tar archive (GNU)"
            target.endsWith(".zip") -> "$target: Zip archive data"
            target.endsWith(".sh") -> "$target: Bourne-Again shell script, ASCII text executable"
            else -> "$target: UTF-8 Unicode text"
        }
    }

    private fun execTraceroute(args: List<String>): String {
        val host = args.lastOrNull { !it.startsWith("-") } ?: "google.com"
        return """traceroute to $host, 30 hops max
 1  192.168.1.1  1.42 ms  1.18 ms  1.25 ms
 2  10.20.0.1    8.64 ms  8.91 ms  8.40 ms
 3  142.250.185.78  19.3 ms  19.1 ms  18.9 ms"""
    }

    private fun execAwk(args: List<String>, stdIn: String): String {
        val input = resolveTextInput("awk", args.drop(1), stdIn)
        if (input.isBlank()) return ""
        return input.lines().filter { it.isNotBlank() }.take(5).joinToString("\n") { line ->
            line.trim().split(Regex("\\s+")).firstOrNull() ?: line
        }
    }

    private fun execSed(args: List<String>, stdIn: String): String {
        return resolveTextInput("sed", args.drop(1), stdIn)
    }

    private fun execKubectl(args: List<String>): String = when (args.firstOrNull()) {
        "get" -> """NAME                      READY   STATUS    RESTARTS   AGE
nginx-deploy-7d9f8-abc12  1/1     Running   0          4d
api-backend-6c4b2-xyz89   1/1     Running   0          2d"""
        "cluster-info" -> "Kubernetes control plane is running at https://127.0.0.1:6443"
        else -> "✓ kubectl ${args.joinToString(" ")} ejecutado."
    }

    private fun execAnsible(cmd: String, args: List<String>): String = if (cmd == "ansible-playbook") {
        """PLAY [webservers] **************************************************************
TASK [Gathering Facts] *********************************************************
ok: [web01]
PLAY RECAP *********************************************************************
web01 : ok=2 changed=1 unreachable=0 failed=0"""
    } else {
        "web01 | SUCCESS => {\"ping\": \"pong\"}"
    }

    /**
     * Autocomplete suggestions for Tab key.
     */
    fun getCompletions(partialLine: String): List<String> {
        val trimmed = partialLine.trimStart()
        if (trimmed.isEmpty()) return emptyList()

        val tokens = trimmed.split(Regex("\\s+"))
        if (tokens.size <= 1 && !partialLine.endsWith(" ")) {
            // Suggest commands
            val prefix = tokens.first().lowercase()
            val allCommands = listOf(
                "ls", "cd", "pwd", "cat", "head", "tail", "wc", "grep", "echo",
                "mkdir", "touch", "rm", "cp", "mv", "ln", "find", "chmod", "chown",
                "ps", "top", "kill", "whoami", "uname", "df", "du", "free", "uptime",
                "lscpu", "lsblk", "lspci", "lsusb", "date", "man", "tldr", "which",
                "whereis", "type", "ping", "curl", "wget", "ip", "ss", "dig", "ssh",
                "scp", "systemctl", "journalctl", "truncate", "pkill", "chgrp", "stat", "gunzip", "apt", "dpkg", "sort", "uniq", "tee", "cut", "tar", "gzip",
                "zip", "unzip", "alias", "export", "env", "clear", "history", "sudo"
            )
            return allCommands.filter { it.startsWith(prefix) }
        }

        // Suggest files or directories from current cwd
        val lastArg = if (partialLine.endsWith(" ")) "" else tokens.last()
        val pathPrefix = if (lastArg.contains("/")) lastArg.substringBeforeLast("/") else "."
        val namePrefix = if (lastArg.contains("/")) lastArg.substringAfterLast("/") else lastArg

        val searchDir = (locate(pathPrefix.ifEmpty { "/" }) as? VirtualDirectory)?.takeIf { canAccess(it, READ) } ?: return emptyList()
        return searchDir.children.keys
            .filter { it.startsWith(namePrefix) }
            .map { name ->
                val child = searchDir.children[name]
                if (child is VirtualDirectory) "$name/" else name
            }
    }

    private companion object {
        const val BYTES_PER_GB = 1024L * 1024 * 1024
        const val DISK_TOTAL_GB = 49L
        const val DISK_BASE_GB = 14L
        const val KERNEL = "6.6.137-amd64"
        const val READ = 4
        const val WRITE = 2
        const val EXECUTE = 1
        const val UMASK = 0x12 // 022
        const val NOT_FOUND = "No existe el archivo o el directorio"
        const val DENIED = "Permiso denegado"
        const val NOT_PERMITTED = "Operación no permitida"
        const val NO_SPACE = "No queda espacio en el dispositivo"
        const val STAT_TIME = "yyyy-MM-dd HH:mm:ss.000000000 xx"
        const val GZIP_BYTES = "\u001F\uFFFD\b\uFFFD\uFFFDg\uFFFD\u0003\uFFFD\uFFFD\uFFFD"
        val OCTAL_MODE = Regex("[0-7]{1,4}")
        val SYMBOLIC_MODE = Regex("([ugoa]*)([+=-])([rwxXst]*)")
        val REDIRECTION = Regex("([012&]?)(>>|>|<)\\s*(&[12]|\"[^\"]*\"|'[^']*'|[^\\s<>|&]*)")
        val SHELL_ONLY = setOf("cd", "export", "alias", "unalias", "source", ".", "history", "type", "jobs", "fg", "bg")
        val ROOT_ACTIONS = setOf("start", "stop", "restart", "reload", "enable", "disable", "mask", "unmask", "daemon-reload")
        val SIGNALS = listOf(
            "HUP", "INT", "QUIT", "ILL", "TRAP", "ABRT", "BUS", "FPE", "KILL", "USR1", "SEGV", "USR2", "PIPE", "ALRM", "TERM",
            "STKFLT", "CHLD", "CONT", "STOP", "TSTP", "TTIN", "TTOU", "URG", "XCPU", "XFSZ", "VTALRM", "PROF", "WINCH", "IO", "PWR", "SYS"
        )
        val DEFAULT_ALIASES = mapOf(
            "ll" to "ls -la",
            "la" to "ls -A"
        )
        val DEFAULT_ENV = mapOf(
        "USER" to "usuario",
        "HOME" to "/home/usuario",
        "SHELL" to "/bin/bash",
        "TERM" to "xterm-256color",
        "LANG" to "es_ES.UTF-8",
        "PATH" to "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin"
        )
        /** Proceso principal de cada servicio que aparece en 'ps'. Vuelve con el servicio al arrancarlo. */
        val MAIN_PROCESS = mapOf(
            "rsyslog" to VirtualProcess(340, "root", 0.1, 0.2, 224100, 5200, "?", "Ssl", "", "0:00", "/usr/sbin/rsyslogd -n"),
            "ssh" to VirtualProcess(450, "root", 0.0, 0.3, 14800, 7100, "?", "Ss", "", "0:00", "sshd: /usr/sbin/sshd -D"),
            "nginx" to VirtualProcess(620, "root", 0.0, 0.5, 54200, 12400, "?", "Ss", "", "0:00", "nginx: master process /usr/sbin/nginx")
        )
        val NGINX_WORKER = VirtualProcess(621, "www-data", 0.2, 0.6, 55100, 14200, "?", "S", "", "0:00", "nginx: worker process")
    }
}
