package com.linuxlingo.app.engine.terminal

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Servicio caído: [reason] aparece en su registro y solo vuelve a arrancar cuando [isFixed] se cumple. */
class ServiceFault(val reason: String, val isFixed: (VirtualLinuxEngine) -> Boolean)

class VirtualLinuxEngine(
    val fs: VirtualFileSystem = VirtualFileSystem(),
    val processTable: VirtualProcessTable = VirtualProcessTable()
) {

    private var cwd: VirtualDirectory = fs.findNode("/home/usuario") as? VirtualDirectory ?: fs.root
    private var previousCwd: VirtualDirectory = cwd
    private var currentUser: String = "usuario"
    private val envVars = mutableMapOf(
        "USER" to "usuario",
        "HOME" to "/home/usuario",
        "SHELL" to "/bin/bash",
        "TERM" to "xterm-256color",
        "LANG" to "es_ES.UTF-8",
        "PATH" to "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin"
    )
    private val commandHistory = mutableListOf<String>()
    private val serviceFaults = mutableMapOf<String, ServiceFault>()

    fun failService(service: String, fault: ServiceFault) {
        serviceFaults[service] = fault
    }

    fun isServiceUp(service: String): Boolean = service !in serviceFaults

    fun cpuPercent(): Int = (processTable.getAll().sumOf { it.cpu } + 2).toInt().coerceIn(0, 100)

    fun diskPercent(): Int = (diskUsedGb() * 100 / DISK_TOTAL_GB + 2).toInt().coerceAtMost(100)

    private fun diskUsedGb(): Long = DISK_BASE_GB + fs.simulatedBytes() / BYTES_PER_GB

    fun getCurrentPath(): String = fs.pathToNode(cwd)

    fun getCurrentUser(): String = currentUser

    fun getPrompt(): String {
        val path = getCurrentPath()
        val displayPath = when {
            path == "/home/usuario" -> "~"
            path.startsWith("/home/usuario/") -> "~" + path.removePrefix("/home/usuario")
            else -> path
        }
        val symbol = if (currentUser == "root") "#" else "$"
        return "$currentUser@linuxsellq:$displayPath$symbol"
    }

    fun getHistory(): List<String> = commandHistory.toList()

    fun reset() {
        fs.setupStandardHierarchy()
        processTable.reset()
        cwd = fs.findNode("/home/usuario") as? VirtualDirectory ?: fs.root
        previousCwd = cwd
        currentUser = "usuario"
        commandHistory.clear()
        serviceFaults.clear()
    }

    /**
     * Executes a command line (or multi-line snippet), supporting comments '#', '&&',
     * stderr suppression '2>/dev/null', pipes '|', and redirection '>' or '>>'.
     */
    fun execute(commandLine: String): String {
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
                if (res.startsWith("bash:") || res.contains("No existe") || res.contains("Error:")) break
            }
            return outputs.joinToString("\n")
        }

        return executeSingleStatement(line)
    }

    private fun executeSingleStatement(statement: String): String {
        var working = statement.trim()
        val suppressStderr = working.contains("2>/dev/null") || working.contains("2> /dev/null")
        working = working
            .replace("2>/dev/null", "")
            .replace("2> /dev/null", "")
            .replace("2>&1", "")
            .trim()

        if (working.isEmpty()) return ""

        // Check for stdout redirection: > or >> (ignoring stderr 2> already stripped)
        val appendRedirect = working.contains(">>")
        val overwriteRedirect = !appendRedirect && working.contains(">")

        val result = if (appendRedirect || overwriteRedirect) {
            val delimiter = if (appendRedirect) ">>" else ">"
            val parts = working.split(delimiter, limit = 2)
            val commandToRun = parts[0].trim()
            val targetFilePath = parts[1].trim().removeSurrounding("\"").removeSurrounding("'")

            val output = executePiped(commandToRun)
            if (targetFilePath == "/dev/null") {
                ""
            } else {
                handleFileRedirection(targetFilePath, output, append = appendRedirect)
            }
        } else {
            executePiped(working)
        }

        return if (suppressStderr && (result.contains("Permission denied") || result.contains("No existe") || result.startsWith("bash:"))) {
            ""
        } else {
            result
        }
    }

    private fun executePiped(pipeLine: String): String {
        // Split by pipe '|', but be careful about pipes inside quotes
        val segments = splitByPipe(pipeLine)
        var currentInput = ""

        for (segment in segments) {
            val cleanSegment = expandEnvironmentVariables(segment.trim())
            currentInput = executeSingleCommand(cleanSegment, stdIn = currentInput)
        }
        return currentInput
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

        var cmd = tokens[0].lowercase()
        var args = tokens.drop(1)

        // Handle sudo
        if (cmd == "sudo") {
            if (args.isEmpty()) return "usage: sudo command"
            cmd = args[0].lowercase()
            args = args.drop(1)
            // Sudo temporarily elevates or runs as root
        }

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
            "chown" -> execChown(args)
            "ps" -> execPs(args)
            "top", "htop" -> execTop()
            "kill" -> execKill(args)
            "clavedecreador" -> {
                "👑 [ACCESO DE CREADOR RECONOCIDO]\n¡Bienvenido, Dueño del Sistema!\nConfigura tu clave en tu Perfil para activar tu insignia y Vidas Infinitas (∞)."
            }
            "whoami" -> currentUser
            "id" -> if (currentUser == "root") "uid=0(root) gid=0(root) groups=0(root)" else "uid=1000(usuario) gid=1000(usuario) groups=1000(usuario),27(sudo)"
            "uname" -> execUname(args)
            "df" -> execDf(args)
            "free" -> execFree(args)
            "date" -> SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US).format(Date())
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
            "unalias" -> "Alias eliminado de la sesión actual."
            "source", "." -> "✓ Configuración recargada desde ${args.firstOrNull() ?: "~/.bashrc"}."
            "gzip" -> execGzip(args, decompress = false)
            "gunzip" -> execGzip(args, decompress = true)
            "zip" -> execZip(args, extract = false)
            "unzip" -> execZip(args, extract = true)
            "stat" -> execStat(args)
            "file" -> execFile(args)
            "chgrp" -> "✓ Grupo propietario actualizado correctamente."
            "groups" -> "usuario sudo adm www-data docker"
            "traceroute", "tracepath" -> execTraceroute(args)
            "pgrep" -> matchingProcesses(args).joinToString("\n") { it.pid.toString() }
            "truncate" -> execTruncate(args)
            "pkill", "killall" -> execPkill(cmd, args)
            "jobs" -> "[1]+  Stopped                 sleep 100"
            "fg" -> "Reanudando trabajo en primer plano (${args.firstOrNull() ?: "%1"})."
            "bg" -> "[1]+ sleep 100 &"
            "whatis" -> "${args.firstOrNull() ?: "ls"} (1) - utilidad estándar de administración del sistema Linux"
            "apropos" -> "${args.firstOrNull() ?: "file"} (1) - herramientas relacionadas en el manual del sistema"
            "info" -> execMan(args)
            "w" -> " 12:00:01 up 14 days,  3:22,  1 user,  load average: 0.15, 0.22, 0.18\nUSER     TTY      FROM             LOGIN@   IDLE   JCPU   PCPU WHAT\nusuario  pts/0    192.168.1.10     11:40    0.00s  0.04s  0.00s w"
            "who" -> "usuario  pts/0        2026-12-01 11:40 (192.168.1.10)"
            "last" -> "usuario  pts/0        192.168.1.10     Tue Dec  1 11:40   still logged in\nreboot   system boot  6.8.0-generic    Tue Nov 17 08:38   still running"
            "hostnamectl" -> "   Static hostname: linuxsellq\n  Operating System: Debian GNU/Linux 12 (bookworm)\n            Kernel: Linux 6.8.0-generic\n      Architecture: x86-64"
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
            else -> "bash: $cmd: orden no encontrada"
        }
    }

    private fun execLs(args: List<String>): String {
        val showAll = args.any { it.startsWith("-") && it.contains("a") }
        val longFormat = args.any { it.startsWith("-") && it.contains("l") }
        val humanReadable = args.any { it.startsWith("-") && it.contains("h") }

        val pathArg = args.lastOrNull { !it.startsWith("-") } ?: "."
        val targetNode = fs.findNode(pathArg, cwd)
            ?: return "ls: no se puede acceder a '$pathArg': No existe el archivo o el directorio"

        if (targetNode is VirtualFile) {
            return if (longFormat) formatNodeLong(targetNode, humanReadable) else targetNode.name
        }

        val dir = targetNode as VirtualDirectory
        val items = dir.children.values
            .filter { showAll || !it.name.startsWith(".") }
            .sortedBy { it.name }

        if (items.isEmpty()) return ""

        return if (longFormat) {
            val totalBlocks = (items.sumOf { it.size } / 1024) + 4
            val lines = mutableListOf("total $totalBlocks")
            items.forEach { node ->
                lines.add(formatNodeLong(node, humanReadable))
            }
            lines.joinToString("\n")
        } else {
            items.joinToString("  ") { node ->
                if (node.isDirectory) "${node.name}/" else node.name
            }
        }
    }

    private fun formatNodeLong(node: VirtualNode, human: Boolean): String {
        val perm = node.formatPermissions()
        val links = if (node.isDirectory) 2 else 1
        val sizeStr = if (human) formatHumanSize(node.size) else node.size.toString()
        val nameStr = if (node.isDirectory) "${node.name}/" else node.name
        return String.format(
            "%-10s %2d %-8s %-8s %6s %s %s",
            perm, links, node.owner, node.group, sizeStr, node.modifiedTime, nameStr
        )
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
            else -> fs.findNode(target, cwd)
        }

        if (targetNode == null) return "bash: cd: $target: No existe el archivo o el directorio"
        if (targetNode !is VirtualDirectory) return "bash: cd: $target: No es un directorio"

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
                val node = fs.findNode(fileName, cwd)
                    ?: return "cat: $fileName: No existe el archivo o el directorio"
                if (node.isDirectory) return "cat: $fileName: Es un directorio"
                sb.append((node as VirtualFile).content)
            }
            sb.toString()
        }

        if (numberLines) {
            return content.lines().mapIndexed { i, line ->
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
            val node = fs.findNode(fileArgs[0], cwd) ?: return "head: cannot open '${fileArgs[0]}': No such file or directory"
            if (node.isDirectory) return "head: error reading '${fileArgs[0]}': Is a directory"
            (node as VirtualFile).content
        } else stdIn

        return text.lines().take(n).joinToString("\n")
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
            val node = fs.findNode(fileArgs[0], cwd) ?: return "tail: cannot open '${fileArgs[0]}': No such file or directory"
            if (node.isDirectory) return "tail: error reading '${fileArgs[0]}': Is a directory"
            (node as VirtualFile).content
        } else stdIn

        return text.lines().takeLast(n).joinToString("\n")
    }

    private fun execWc(args: List<String>, stdIn: String): String {
        val countLines = args.contains("-l")
        val countWords = args.contains("-w")
        val countChars = args.contains("-c")

        val fileArgs = args.filter { !it.startsWith("-") }
        val text = if (fileArgs.isNotEmpty()) {
            val node = fs.findNode(fileArgs[0], cwd) ?: return "wc: ${fileArgs[0]}: No such file or directory"
            if (node.isDirectory) return "wc: ${fileArgs[0]}: Is a directory"
            (node as VirtualFile).content
        } else stdIn

        val lines = if (text.isEmpty()) 0 else text.lines().size
        val words = if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).size
        val chars = text.toByteArray().size

        return when {
            countLines -> "$lines"
            countWords -> "$words"
            countChars -> "$chars"
            else -> "$lines  $words  $chars"
        }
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

        if (pattern.isEmpty()) return "grep: falta el patrón de búsqueda"

        val sourceText = if (fileArgs.isNotEmpty()) {
            val node = fs.findNode(fileArgs[0], cwd) ?: return "grep: ${fileArgs[0]}: No existe el archivo o el directorio"
            if (node.isDirectory) return "grep: ${fileArgs[0]}: Es un directorio"
            (node as VirtualFile).content
        } else stdIn

        val matchedLines = mutableListOf<String>()
        val lines = sourceText.lines()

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
        val recursive = args.contains("-p")
        val names = args.filter { !it.startsWith("-") }
        if (names.isEmpty()) return "mkdir: falta un operando"

        for (name in names) {
            try {
                if (recursive) {
                    fs.mkdirPath(if (name.startsWith("/")) name else "${getCurrentPath()}/$name")
                } else {
                    val parentPath = if (name.contains("/")) name.substringBeforeLast("/") else "."
                    val dirName = if (name.contains("/")) name.substringAfterLast("/") else name
                    val parentNode = fs.findNode(parentPath, cwd)
                        ?: return "mkdir: no se puede crear el directorio '$name': No existe el archivo o el directorio"
                    if (parentNode !is VirtualDirectory) return "mkdir: no se puede crear '$name': No es un directorio"
                    if (parentNode.children.containsKey(dirName)) {
                        return "mkdir: no se puede crear el directorio '$name': El archivo ya existe"
                    }
                    parentNode.children[dirName] = VirtualDirectory(dirName)
                }
            } catch (e: Exception) {
                return "mkdir: ${e.message}"
            }
        }
        return ""
    }

    private fun execTouch(args: List<String>): String {
        val names = args.filter { !it.startsWith("-") }
        if (names.isEmpty()) return "touch: falta un operando"
        for (name in names) {
            val parentPath = if (name.contains("/")) name.substringBeforeLast("/") else "."
            val fileName = if (name.contains("/")) name.substringAfterLast("/") else name
            val parentNode = fs.findNode(parentPath, cwd) ?: return "touch: no se puede tocar '$name': No existe el directorio"
            if (parentNode is VirtualDirectory) {
                fs.touch(parentNode, fileName, "")
            }
        }
        return ""
    }

    private fun execRmdir(args: List<String>): String {
        val targets = args.filter { !it.startsWith("-") }
        if (targets.isEmpty()) return "rmdir: falta un operando"
        val messages = mutableListOf<String>()
        for (target in targets) {
            val node = fs.findNode(target, cwd)
                ?: return "rmdir: fallo al borrar '$target': No existe el archivo o el directorio"
            if (node !is VirtualDirectory) {
                return "rmdir: fallo al borrar '$target': No es un directorio"
            }
            if (node.children.isNotEmpty()) {
                return "rmdir: fallo al borrar '$target': Directory not empty"
            }
            val res = fs.removeNode(target, cwd, recursive = true)
            if (res.isFailure) {
                return "rmdir: fallo al borrar '$target': ${res.exceptionOrNull()?.message}"
            }
            messages.add("✓ Carpeta vacía '$target' eliminada.")
        }
        return messages.joinToString("\n")
    }

    private fun execTac(args: List<String>, stdIn: String): String {
        val content = resolveTextInput(args, stdIn)
        if (content.isBlank()) return ""
        return content.lines().reversed().joinToString("\n")
    }

    private fun execRm(args: List<String>): String {
        val flagArgs = args.filter { it.startsWith("-") }
        val recursive = flagArgs.any { it.contains("r") || it.contains("R") }
        val force = flagArgs.any { it.contains("f") }
        val verbose = flagArgs.any { it.contains("v") }
        val targets = args.filter { !it.startsWith("-") }

        if (targets.isEmpty()) return "rm: falta un operando"

        val verboseLines = mutableListOf<String>()
        for (target in targets) {
            if (target == "/" || target == "/*") {
                return "rm: es peligroso operar recursivamente sobre '/' (--preserve-root activo)"
            }
            val res = fs.removeNode(target, cwd, recursive = recursive)
            if (res.isFailure && !force) {
                return "rm: no se puede borrar '$target': ${res.exceptionOrNull()?.message}"
            }
            if (verbose && res.isSuccess) {
                verboseLines.add("removed '$target'")
            }
        }
        return verboseLines.joinToString("\n")
    }

    private fun execChmod(args: List<String>): String {
        val operands = args.filter { it != "-R" }
        if (operands.size < 2) return "chmod: falta un operando"
        val modeStr = operands[0]
        val targetPath = operands[1]
        val node = fs.findNode(targetPath, cwd) ?: return "chmod: no se puede acceder a '$targetPath': No existe el archivo o el directorio"

        node.permissions = modeStr.toIntOrNull(8)
            ?: applySymbolicMode(modeStr, node.permissions)
            ?: return "chmod: modo inválido: '$modeStr'"
        return ""
    }

    /** Modos como +x, u+rw, go-rwx o u=rw,g=r. Devuelve null si no se entiende. */
    private fun applySymbolicMode(mode: String, current: Int): Int? {
        var result = current
        for (clause in mode.split(",")) {
            val (who, op, what) = SYMBOLIC_MODE.matchEntire(clause)?.destructured ?: return null
            var bits = 0
            if ('r' in what) bits = bits or 4
            if ('w' in what) bits = bits or 2
            if ('x' in what) bits = bits or 1
            val targets = if (who.isEmpty() || 'a' in who) "ugo" else who
            for (target in targets.toSet()) {
                val shift = when (target) { 'u' -> 6; 'g' -> 3; else -> 0 }
                result = when (op) {
                    "+" -> result or (bits shl shift)
                    "-" -> result and (bits shl shift).inv()
                    else -> (result and (7 shl shift).inv()) or (bits shl shift)
                }
            }
        }
        return result
    }

    private fun execTruncate(args: List<String>): String {
        val target = args.lastOrNull()?.takeIf { it.toLongOrNull() == null && !it.startsWith("-") }
            ?: return "truncate: falta un archivo como operando"
        if ("-s" !in args && "-s0" !in args && "--size=0" !in args) return "truncate: debes indicar el tamaño, por ejemplo '-s 0'"
        if ("-s" in args && args.getOrNull(args.indexOf("-s") + 1) != "0") return "truncate: este simulador solo admite '-s 0'"
        val node = fs.findNode(target, cwd) as? VirtualFile
            ?: return "truncate: no se puede abrir '$target': No existe el archivo"
        node.content = ""
        return ""
    }

    private fun matchingProcesses(args: List<String>): List<VirtualProcess> {
        val pattern = args.lastOrNull { !it.startsWith("-") } ?: return emptyList()
        return processTable.getAll().filter { it.command.contains(pattern) }
    }

    private fun execPkill(cmd: String, args: List<String>): String {
        val pattern = args.lastOrNull { !it.startsWith("-") } ?: return "$cmd: falta el nombre del proceso"
        val matches = matchingProcesses(args)
        if (matches.isEmpty()) return "$cmd: ningún proceso coincide con '$pattern'"
        val errors = matches.map { processTable.killProcess(it.pid) }.filter { !it.first }.map { it.second }
        return errors.joinToString("\n").ifEmpty { "✓ Señal enviada a procesos coincidentes ($pattern)." }
    }

    private fun execChown(args: List<String>): String {
        if (args.size < 2) return "chown: falta un operando"
        val ownerGroup = args[0]
        val target = args[1]
        val node = fs.findNode(target, cwd) ?: return "chown: no existe '$target'"

        val parts = ownerGroup.split(":")
        node.owner = parts[0]
        if (parts.size > 1) node.group = parts[1]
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
            val program = p.command.substringBefore(' ').substringAfterLast('/').trim(':', '-')
            String.format(Locale.US, "%5d %-8s %5.1f %4.1f %s", p.pid, p.user, p.cpu, p.mem, program)
        }
        return """top - 12:00:01 up 4:00, 1 user
%Cpu(s): $cpu us, ${100 - cpu} id
MiB Mem: 3920 total, 2140 free

  PID USER      %CPU %MEM COMMAND
""" + rows
    }

    private fun execKill(args: List<String>): String {
        if (args.isEmpty()) return "kill: uso: kill [-s señal | -n señal] pid | pid ..."
        var sig = 15
        var pidStr = args[0]
        if (args[0].startsWith("-")) {
            sig = args[0].removePrefix("-").toIntOrNull() ?: 15
            if (args.size < 2) return "kill: falta el PID"
            pidStr = args[1]
        }
        val pid = pidStr.toIntOrNull() ?: return "kill: argumentos de PID inválidos: '$pidStr'"
        val result = processTable.killProcess(pid, sig)
        return if (result.first) "" else result.second
    }

    private fun execUname(args: List<String>): String {
        val all = args.any { it.contains("a") }
        val release = args.any { it.contains("r") }
        return when {
            all -> "Linux linuxsellq 6.6.137-amd64 #1 SMP PREEMPT_DYNAMIC Debian x86_64 GNU/Linux"
            release -> "6.6.137-amd64"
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
        val url = args.lastOrNull { !it.startsWith("-") } ?: return "curl: try 'curl --help' for more information"
        if ("localhost" in url || "127.0.0.1" in url) {
            if (!isServiceUp("tienda")) return "curl: (22) The requested URL returned error: 502 Bad Gateway"
            if (!isServiceUp("postgresql")) return "curl: (22) The requested URL returned error: 500 Internal Server Error"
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

    private fun handleFileRedirection(targetPath: String, content: String, append: Boolean): String {
        val parentPath = if (targetPath.contains("/")) targetPath.substringBeforeLast("/") else "."
        val fileName = if (targetPath.contains("/")) targetPath.substringAfterLast("/") else targetPath

        val parentNode = fs.findNode(parentPath, cwd)
            ?: return "bash: $targetPath: No existe el directorio"
        if (parentNode !is VirtualDirectory) return "bash: $targetPath: No es un directorio"

        val existing = parentNode.children[fileName]
        if (existing != null && existing is VirtualDirectory) {
            return "bash: $targetPath: Es un directorio"
        }

        if (existing is VirtualFile) {
            if (append) {
                existing.append(content + (if (content.endsWith("\n")) "" else "\n"))
            } else {
                existing.content = content + (if (content.endsWith("\n")) "" else "\n")
            }
        } else {
            val formatted = content + (if (content.endsWith("\n")) "" else "\n")
            fs.touch(parentNode, fileName, formatted)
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

    /**
     * Autocomplete suggestions for Tab key.
     */
    private fun execCp(args: List<String>): String {
        val recursive = args.any { it.contains("r") || it.contains("R") }
        val nonFlags = args.filter { !it.startsWith("-") }
        if (nonFlags.size < 2) return "cp: falta el archivo de destino después de '${nonFlags.firstOrNull() ?: ""}'"
        val src = nonFlags[0]
        val dest = nonFlags[1]
        val res = fs.copyNode(src, dest, cwd, recursive = recursive)
        return if (res.isFailure) "cp: ${res.exceptionOrNull()?.message}" else ""
    }

    private fun execMv(args: List<String>): String {
        val nonFlags = args.filter { !it.startsWith("-") }
        if (nonFlags.size < 2) return "mv: falta el destino para '${nonFlags.firstOrNull() ?: ""}'"
        val src = nonFlags[0]
        val dest = nonFlags[1]
        val res = fs.moveNode(src, dest, cwd)
        return if (res.isFailure) "mv: ${res.exceptionOrNull()?.message}" else ""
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
                sizeFilter = parseSizeFilter(args[i + 1]) ?: return "find: argumento de -size inválido: '${args[i + 1]}'"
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
        val startNode = fs.findNode(startPath, cwd)
            ?: return "find: '$startPath': No existe el archivo o el directorio"

        val matches = mutableListOf<String>()
        fun walk(node: VirtualNode, currentPrefix: String) {
            val path = "${currentPrefix.trimEnd('/')}/${node.name}"
            val matchesPattern = namePattern.isEmpty() ||
                (namePattern.startsWith("*") && node.name.endsWith(namePattern.removePrefix("*"))) ||
                (namePattern.endsWith("*") && node.name.startsWith(namePattern.removeSuffix("*"))) ||
                node.name == namePattern

            if (matchesPattern && sizeFilter(node)) matches.add(path)

            if (node is VirtualDirectory) {
                node.children.values.sortedBy { it.name }.forEach { child ->
                    walk(child, path)
                }
            }
        }
        if (startNode is VirtualDirectory) {
            if (sizeFilter(startNode)) matches.add(startPath)
            startNode.children.values.sortedBy { it.name }.forEach { child ->
                walk(child, startPath)
            }
        } else {
            matches.add(startPath)
        }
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

    private fun execUptime(): String {
        return " 10:15:22 up 14 days,  3:42,  2 users,  load average: 0.12, 0.08, 0.05"
    }

    private fun execEnv(args: List<String>): String {
        val specific = args.firstOrNull { !it.startsWith("-") }
        if (specific != null) {
            return envVars[specific] ?: ""
        }
        return envVars.entries.sortedBy { it.key }.joinToString("\n") { "${it.key}=${it.value}" }
    }

    private fun execSystemctl(args: List<String>): String {
        if ("--failed" in args) {
            return if (serviceFaults.isEmpty()) "0 loaded units listed." else
                "  UNIT                 LOAD   ACTIVE SUB\n" + serviceFaults.keys.joinToString("\n") {
                    String.format("● %-20s loaded failed failed", "$it.service")
                }
        }
        val operands = args.filter { !it.startsWith("-") }
        val action = operands.firstOrNull() ?: "status"
        val service = operands.getOrNull(1)?.removeSuffix(".service")?.let { if (it == "sshd") "ssh" else it } ?: "nginx"
        serviceFaults[service]?.let { fault ->
            when (action) {
                "status" -> return """● $service.service
     Loaded: loaded (/lib/systemd/system/$service.service; enabled)
     Active: failed (Result: exit-code)

$service[4127]: ${fault.reason}"""
                "is-active" -> return "failed"
                "start", "restart", "reload" -> {
                    if (!fault.isFixed(this)) {
                        return "Job for $service.service failed because the control process exited with error code.\n" +
                            "See \"journalctl -u $service\" for details."
                    }
                    serviceFaults.remove(service)
                    return ""
                }
                else -> Unit
            }
        }
        return when (action) {
            "status" -> """● $service.service - $service service daemon
     Loaded: loaded (/lib/systemd/system/$service.service; enabled; vendor preset: enabled)
     Active: active (running) since Wed 2026-11-18 08:00:00 UTC; 2h 15min ago
   Main PID: 620 ($service)
      Tasks: 3 (limit: 4658)
     Memory: 8.5M
     CGroup: /system.slice/$service.service
             └─620 /usr/sbin/$service -g daemon on;"""
            "start", "restart", "stop" -> ""
            "enable" -> "Created symlink /etc/systemd/system/multi-user.target.wants/$service.service → /lib/systemd/system/$service.service."
            "disable" -> "Removed /etc/systemd/system/multi-user.target.wants/$service.service."
            "is-active" -> "active"
            else -> "Unit $service.$action executed."
        }
    }

    private fun execJournalctl(args: List<String>): String {
        val unitIdx = args.indexOf("-u").takeIf { it != -1 && it + 1 < args.size }
        val unit = if (unitIdx != null) args[unitIdx + 1].removeSuffix(".service").let { if (it == "sshd") "ssh" else it } else "systemd"
        val faults = if (unitIdx != null) serviceFaults.filterKeys { it == unit } else serviceFaults
        if (faults.isNotEmpty()) {
            return faults.entries.joinToString("\n") { (service, fault) ->
                """Sep 13 00:14:02 linuxsellq systemd[1]: Starting $service.service...
Sep 13 00:14:03 linuxsellq $service[4127]: ${fault.reason}
Sep 13 00:14:03 linuxsellq systemd[1]: $service.service: Failed with result 'exit-code'."""
            }
        }
        return """-- Boot e7f8b91234567890abcdef1234567890 --
Nov 18 08:00:01 linuxsellq $unit[1]: Starting service activities...
Nov 18 08:00:05 linuxsellq $unit[1]: Service started successfully.
Nov 18 08:15:22 linuxsellq sshd[1450]: Accepted publickey for usuario from 192.168.1.50 port 52310
Nov 18 10:00:00 linuxsellq systemd[1]: Reached target Graphical Interface."""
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
        val procCol = if (showProcesses) " users:((\"sshd\",pid=1450,fd=3))" else ""
        return """Netid  State   Recv-Q  Send-Q   Local Address:Port    Peer Address:Port  Process
tcp    LISTEN  0       128            0.0.0.0:22           0.0.0.0:*      $procCol
tcp    LISTEN  0       511            0.0.0.0:80           0.0.0.0:*      $procCol
tcp    ESTAB   0       0        192.168.1.100:22      192.168.1.50:52310  $procCol""".trimEnd()
    }

    private fun execTar(args: List<String>): String {
        val create = args.any { it.contains("c") }
        val extract = args.any { it.contains("x") }
        val verbose = args.any { it.contains("v") }
        val fileArg = args.getOrNull(args.indexOfFirst { it.contains("f") } + 1) ?: "archive.tar.gz"

        if (create) {
            fs.touch(cwd, fileArg, "compressed_tar_data")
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

    private val aliases = mutableMapOf(
        "ll" to "ls -la",
        "la" to "ls -A"
    )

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
        fun line(node: VirtualNode, path: String): String {
            val bytes = fs.totalSize(node)
            return "${if (human) formatHumanSize(bytes) else (bytes / 1024).coerceAtLeast(1).toString()}\t$path"
        }

        val isGlob = target == "*" || target.endsWith("/*")
        val base = if (isGlob) target.dropLast(1) else target
        val node = fs.findNode(base.ifEmpty { "." }, cwd)
            ?: return "du: no se puede acceder a '$target': No existe el archivo o el directorio"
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
        if (positional.size < 2) return "ln: falta operando de archivo"
        val target = positional[0]
        val linkName = positional[1]
        val content = (fs.findNode(target, cwd) as? VirtualFile)?.content ?: "-> $target"
        fs.touch(cwd, linkName.substringAfterLast("/"), content)
        return "✓ Enlace creado: $linkName -> $target"
    }

    private fun resolveTextInput(args: List<String>, stdIn: String): String {
        val fileArg = args.lastOrNull { !it.startsWith("-") }
        if (fileArg != null) {
            val node = fs.findNode(fileArg, cwd) as? VirtualFile
            if (node != null) return node.content
        }
        return stdIn
    }

    private fun execSort(args: List<String>, stdIn: String): String {
        val input = resolveTextInput(args, stdIn)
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
        val input = resolveTextInput(args, stdIn)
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
        val append = args.any { it == "-a" }
        val target = args.lastOrNull { !it.startsWith("-") }
        if (target != null) {
            handleFileRedirection(target, stdIn, append = append)
        }
        return stdIn
    }

    private fun execCut(args: List<String>, stdIn: String): String {
        val input = resolveTextInput(args, stdIn)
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
        return """--2026-12-01 12:00:00--  $url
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
            return "✓ Alias definido: alias ${k.trim()}='${aliases[k.trim()]}'"
        }
        val found = aliases[joined]
        return if (found != null) "alias $joined='$found'" else "bash: alias: $joined: no encontrado"
    }

    private fun execGzip(args: List<String>, decompress: Boolean): String {
        val file = args.lastOrNull { !it.startsWith("-") } ?: "archivo.log"
        val isDecompress = decompress || args.any { it == "-d" }
        return if (isDecompress) {
            "✓ Descomprimido: ${file.removeSuffix(".gz")}"
        } else {
            "✓ Comprimido: $file.gz (ratio de compresión 74%)"
        }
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
        val target = args.lastOrNull { !it.startsWith("-") } ?: "notas.txt"
        val node = fs.findNode(target, cwd)
        val size = node?.size ?: 1024L
        val type = if (node is VirtualDirectory) "directory" else "regular file"
        return """  File: $target
  Size: $size           Blocks: 8          IO Block: 4096   $type
Inode: 144521      Links: 1
Access: (0644/-rw-r--r--)  Uid: ( 1000/ usuario)   Gid: ( 1000/ usuario)"""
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
        val input = resolveTextInput(args.drop(1), stdIn)
        if (input.isBlank()) return "✓ awk procesado correctamente."
        return input.lines().filter { it.isNotBlank() }.take(5).joinToString("\n") { line ->
            line.trim().split(Regex("\\s+")).firstOrNull() ?: line
        }
    }

    private fun execSed(args: List<String>, stdIn: String): String {
        val input = resolveTextInput(args.drop(1), stdIn)
        return if (input.isNotBlank()) input else "✓ sed aplicado correctamente."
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
                "scp", "systemctl", "journalctl", "truncate", "pkill", "apt", "dpkg", "sort", "uniq", "tee", "cut", "tar", "gzip",
                "zip", "unzip", "alias", "export", "env", "clear", "history", "sudo"
            )
            return allCommands.filter { it.startsWith(prefix) }
        }

        // Suggest files or directories from current cwd
        val lastArg = if (partialLine.endsWith(" ")) "" else tokens.last()
        val pathPrefix = if (lastArg.contains("/")) lastArg.substringBeforeLast("/") else "."
        val namePrefix = if (lastArg.contains("/")) lastArg.substringAfterLast("/") else lastArg

        val searchDir = (fs.findNode(pathPrefix, cwd) as? VirtualDirectory) ?: return emptyList()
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
        val SYMBOLIC_MODE = Regex("([ugoa]*)([+=-])([rwx]*)")
    }
}
