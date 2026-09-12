package com.linuxlingo.app.engine.terminal

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        return "$currentUser@linuxlingo:$displayPath$symbol"
    }

    fun getHistory(): List<String> = commandHistory.toList()

    fun reset() {
        fs.setupStandardHierarchy()
        processTable.reset()
        cwd = fs.findNode("/home/usuario") as? VirtualDirectory ?: fs.root
        previousCwd = cwd
        currentUser = "usuario"
        commandHistory.clear()
    }

    /**
     * Executes a command line, supporting pipes '|' and redirection '>' or '>>'.
     */
    fun execute(commandLine: String): String {
        val trimmed = commandLine.trim()
        if (trimmed.isEmpty()) return ""

        commandHistory.add(trimmed)

        // Check for redirection: > or >>
        val appendRedirect = trimmed.contains(">>")
        val overwriteRedirect = !appendRedirect && trimmed.contains(">")

        if (appendRedirect || overwriteRedirect) {
            val delimiter = if (appendRedirect) ">>" else ">"
            val parts = trimmed.split(delimiter, limit = 2)
            val commandToRun = parts[0].trim()
            val targetFilePath = parts[1].trim().removeSurrounding("\"").removeSurrounding("'")

            val output = executePiped(commandToRun)
            return handleFileRedirection(targetFilePath, output, append = appendRedirect)
        }

        return executePiped(trimmed)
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

    private fun splitByPipe(cmd: String): List<String> {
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
            "touch" -> execTouch(args)
            "rm" -> execRm(args)
            "chmod" -> execChmod(args)
            "chown" -> execChown(args)
            "ps" -> execPs(args)
            "top", "htop" -> execTop()
            "kill" -> execKill(args)
            "whoami" -> currentUser
            "id" -> if (currentUser == "root") "uid=0(root) gid=0(root) groups=0(root)" else "uid=1000(usuario) gid=1000(usuario) groups=1000(usuario),27(sudo)"
            "uname" -> execUname(args)
            "df" -> execDf(args)
            "free" -> execFree(args)
            "date" -> SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US).format(Date())
            "hostname" -> "linuxlingo"
            "history" -> execHistory()
            "man" -> execMan(args)
            "tldr" -> execTldr(args)
            "ping" -> execPing(args)
            "curl" -> execCurl(args)
            "clear" -> "\u001B[CLEAR]"
            "help" -> execHelp()
            "export" -> execExport(args)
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
        return String.format(Locale.US, "%.1fM", mb)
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
        return args.joinToString(" ")
            .removeSurrounding("\"")
            .removeSurrounding("'")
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

    private fun execRm(args: List<String>): String {
        val recursive = args.any { it.contains("r") || it.contains("R") }
        val force = args.any { it.contains("f") }
        val targets = args.filter { !it.startsWith("-") }

        if (targets.isEmpty()) return "rm: falta un operando"

        for (target in targets) {
            val res = fs.removeNode(target, cwd, recursive = recursive)
            if (res.isFailure && !force) {
                return "rm: no se puede borrar '$target': ${res.exceptionOrNull()?.message}"
            }
        }
        return ""
    }

    private fun execChmod(args: List<String>): String {
        if (args.size < 2) return "chmod: falta un operando"
        val modeStr = args[0]
        val targetPath = args[1]
        val node = fs.findNode(targetPath, cwd) ?: return "chmod: no se puede acceder a '$targetPath': No existe el archivo o el directorio"

        val octal = modeStr.toIntOrNull(8)
        if (octal != null) {
            node.permissions = octal
            return ""
        }
        if (modeStr == "+x") {
            node.permissions = node.permissions or 0x49 // set x bit for u, g, o
            return ""
        }
        if (modeStr == "-x") {
            node.permissions = node.permissions and 0x1B6 // clear x bit
            return ""
        }
        return "chmod: modo inválido: '$modeStr'"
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

    private fun execTop(): String {
        return """top - 12:00:01 up 4:00, 1 user, load average: 0.12, 0.08, 0.05
Tasks: 7 total, 1 running, 6 sleeping, 0 stopped, 0 zombie
%Cpu(s):  1.5 us,  0.8 sy,  0.0 ni, 97.4 id,  0.2 wa,  0.0 hi,  0.1 si
MiB Mem :   3920.4 total,   2140.2 free,    850.1 used,    930.1 buff/cache
MiB Swap:   2048.0 total,   2048.0 free,      0.0 used.   2870.3 avail Mem

    PID USER      PR  NI    VIRT    RES    SHR S  %CPU  %MEM     TIME+ COMMAND
    621 www-data  20   0   55100  14200   9100 S   0.2   0.6   0:03.12 nginx
    340 root      20   0  224100   5200   3400 S   0.1   0.2   0:01.05 rsyslogd
   1010 usuario   20   0   18500   9500   4200 S   0.0   0.4   0:00.45 bash
      1 root      20   0  168240  11520   8100 S   0.0   0.4   0:02.10 systemd
"""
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
            all -> "Linux linuxlingo 6.6.137-amd64 #1 SMP PREEMPT_DYNAMIC Debian x86_64 GNU/Linux"
            release -> "6.6.137-amd64"
            else -> "Linux"
        }
    }

    private fun execDf(args: List<String>): String {
        val human = args.any { it.contains("h") }
        return if (human) {
            """Filesystem      Size  Used Avail Use% Mounted on
udev            1.9G     0  1.9G   0% /dev
tmpfs           392M  1.2M  391M   1% /run
/dev/sda1        49G   14G   33G  30% /
tmpfs           1.9G     0  1.9G   0% /dev/shm
"""
        } else {
            """Filesystem     1K-blocks      Used Available Use% Mounted on
udev             1994116         0   1994116   0% /dev
tmpfs             401452      1204    400248   1% /run
/dev/sda1       51464384  14238720  34588264  30% /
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
        return """<!DOCTYPE html>
<html>
<head><title>LinuxLingo Service</title></head>
<body>
<h1>200 OK</h1>
<p>Servicio web respondiendo en $url</p>
</body>
</html>
"""
    }

    private fun execHelp(): String {
        return """LinuxLingo Virtual Terminal Shell (Bash 5.2)
Comandos disponibles:
  ls, cd, pwd, cat, head, tail, wc, grep, echo, mkdir, touch, rm
  chmod, chown, ps, top, kill, whoami, id, uname, df, free
  date, hostname, ping, curl, man, tldr, clear, history, export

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
                existing.content += content + (if (content.endsWith("\n")) "" else "\n")
            } else {
                existing.content = content + (if (content.endsWith("\n")) "" else "\n")
            }
        } else {
            val formatted = content + (if (content.endsWith("\n")) "" else "\n")
            fs.touch(parentNode, fileName, formatted)
        }
        return ""
    }

    private fun expandEnvironmentVariables(input: String): String {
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
    fun getCompletions(partialLine: String): List<String> {
        val trimmed = partialLine.trimStart()
        if (trimmed.isEmpty()) return emptyList()

        val tokens = trimmed.split(Regex("\\s+"))
        if (tokens.size <= 1 && !partialLine.endsWith(" ")) {
            // Suggest commands
            val prefix = tokens.first().lowercase()
            val allCommands = listOf(
                "ls", "cd", "pwd", "cat", "head", "tail", "wc", "grep", "echo",
                "mkdir", "touch", "rm", "chmod", "chown", "ps", "top", "kill",
                "whoami", "uname", "df", "free", "date", "man", "tldr", "ping",
                "curl", "clear", "history", "export", "sudo"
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
}
