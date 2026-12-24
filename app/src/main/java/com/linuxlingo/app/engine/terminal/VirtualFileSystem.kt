package com.linuxlingo.app.engine.terminal

/**
 * Representation of a node in the virtual Linux filesystem.
 */
sealed class VirtualNode(
    open var name: String,
    open var permissions: Int = 0x1ED, // 0755 octal (rwxr-xr-x)
    open var owner: String = "usuario",
    open var group: String = "usuario",
    open var modifiedTime: String = "Sep 12 12:00"
) {
    /** Big O Optimization: Parent pointer allows O(1) ancestor resolution instead of O(V) full tree search */
    var parent: VirtualDirectory? = null

    abstract val isDirectory: Boolean
    abstract val size: Long

    fun formatPermissions(): String {
        val typeChar = if (isDirectory) 'd' else '-'
        fun triplet(octal: Int): String {
            val r = if (octal and 4 != 0) 'r' else '-'
            val w = if (octal and 2 != 0) 'w' else '-'
            val x = if (octal and 1 != 0) 'x' else '-'
            return "$r$w$x"
        }
        val u = triplet((permissions shr 6) and 7)
        val g = triplet((permissions shr 3) and 7)
        val o = triplet(permissions and 7)
        return "$typeChar$u$g$o"
    }
}

class VirtualFile(
    name: String,
    content: String = "",
    permissions: Int = 0x1A4, // 0644 octal (rw-r--r--)
    owner: String = "usuario",
    group: String = "usuario",
    modifiedTime: String = "Sep 12 12:00"
) : VirtualNode(name, permissions, owner, group, modifiedTime) {
    override val isDirectory: Boolean = false

    /** Tamaño simulado para archivos enormes, sin ocupar esa memoria. Reescribir el contenido lo anula. */
    var reportedSize: Long? = null

    var content: String = content
        set(value) {
            field = value
            reportedSize = null
        }

    /** Añadir texto no reduce un archivo enorme. */
    fun append(text: String) {
        val simulated = reportedSize
        content += text
        reportedSize = simulated?.plus(text.length)
    }

    override val size: Long get() = reportedSize ?: content.toByteArray().size.toLong()
}

class VirtualDirectory(
    name: String,
    permissions: Int = 0x1ED, // 0755 octal (rwxr-xr-x)
    owner: String = "usuario",
    group: String = "usuario",
    modifiedTime: String = "Sep 12 12:00"
) : VirtualNode(name, permissions, owner, group, modifiedTime) {
    override val isDirectory: Boolean = true
    override val size: Long get() = 4096L
    val children: MutableMap<String, VirtualNode> = mutableMapOf()
}

/**
 * An in-memory realistic Linux Virtual File System.
 */
class VirtualFileSystem {

    val root = VirtualDirectory("/", permissions = 0x1ED, owner = "root", group = "root")

    init {
        setupStandardHierarchy()
    }

    fun setupStandardHierarchy() {
        root.children.clear()

        // /bin
        val bin = mkdirPath("/bin", owner = "root", group = "root")
        val binaries = listOf(
            "bash", "sh", "ls", "cat", "cd", "pwd", "mkdir", "rm", "cp", "mv",
            "touch", "grep", "chmod", "chown", "ps", "top", "kill", "head",
            "tail", "wc", "df", "free", "uname", "whoami", "echo", "curl", "ping"
        )
        binaries.forEach { touch(bin, it, "", permissions = 0x1ED, owner = "root", group = "root") }

        // /etc
        val etc = mkdirPath("/etc", owner = "root", group = "root")
        touch(etc, "hostname", "linuxsellq\n", permissions = 0x1A4, owner = "root", group = "root")
        touch(
            etc, "os-release",
            """NAME="LinuxSellQ OS"
VERSION="3.0 (Debian GNU/Linux 12 bookworm)"
ID=linuxsellq
ID_LIKE=debian
HOME_URL="https://linuxsellq.app"
""".trimIndent(),
            permissions = 0x1A4, owner = "root", group = "root"
        )
        touch(
            etc, "passwd",
            """root:x:0:0:root:/root:/bin/bash
daemon:x:1:1:daemon:/usr/sbin:/usr/sbin/nologin
bin:x:2:2:bin:/bin:/usr/sbin/nologin
sys:x:3:3:sys:/dev:/usr/sbin/nologin
sync:x:4:65534:sync:/bin:/bin/sync
www-data:x:33:33:www-data:/var/www:/usr/sbin/nologin
usuario:x:1000:1000:Usuario LinuxSellQ,,,:/home/usuario:/bin/bash
""".trimIndent(),
            permissions = 0x1A4, owner = "root", group = "root"
        )
        touch(
            etc, "shadow",
            """root:${'$'}6${'$'}saltsalt${'$'}hashedpassroot:19800:0:99999:7:::
usuario:${'$'}6${'$'}saltsalt${'$'}hashedpassuser:19800:0:99999:7:::
""".trimIndent(),
            permissions = 0x180, owner = "root", group = "shadow" // 0600
        )
        touch(etc, "hosts", "127.0.0.1 localhost\n127.0.1.1 linuxlingo\n", permissions = 0x1A4, owner = "root", group = "root")

        val sshDir = mkdirPath("/etc/ssh", owner = "root", group = "root")
        touch(
            sshDir, "sshd_config",
            """# OpenSSH daemon configuration
Port 22
PermitRootLogin no
PasswordAuthentication yes
PubkeyAuthentication yes
MaxAuthTries 3
Subsystem sftp /usr/lib/openssh/sftp-server
""".trimIndent(),
            permissions = 0x1A4, owner = "root", group = "root"
        )

        val nginxDir = mkdirPath("/etc/nginx", owner = "root", group = "root")
        touch(
            nginxDir, "nginx.conf",
            """events { worker_connections 1024; }
http {
    server {
        listen 80;
        server_name localhost;
        location / {
            root /var/www/html;
            index index.html;
        }
    }
}
""".trimIndent(),
            permissions = 0x1A4, owner = "root", group = "root"
        )

        // /home/usuario
        val home = mkdirPath("/home/usuario", owner = "usuario", group = "usuario")
        touch(
            home, ".bashrc",
            """# ~/.bashrc: executed by bash for non-login shells.
export PATH=${'$'}PATH:/usr/local/bin:~/.local/bin
export PS1='\[\033[01;32m\]\u@\h\[\033[00m\]:\[\033[01;34m\]\w\[\033[00m\]\$ '
alias ll='ls -la'
alias la='ls -A'
alias l='ls -CF'
""".trimIndent(),
            permissions = 0x1A4, owner = "usuario", group = "usuario"
        )
        touch(
            home, "notas.txt",
            """Bienvenido a LinuxLingo! 🐧
Comandos esenciales:
- ls -la : ver archivos con detalles
- cat /etc/os-release : ver distro
- ps aux : ver procesos
- man <comando> : manual del comando
- chmod +x <script> : dar permisos de ejecución
""".trimIndent(),
            permissions = 0x1A4, owner = "usuario", group = "usuario"
        )
        touch(home, "readme.txt", "LinuxSellQ v3.0 - Terminal Playground Activo\n", permissions = 0x1A4, owner = "usuario", group = "usuario")

        val docs = mkdirPath("/home/usuario/Documentos", owner = "usuario", group = "usuario")
        touch(docs, "cheatsheet.txt", "Linux CheatSheet: pipes |, redirecciones >, grep, sed, awk\n", owner = "usuario")
        mkdirPath("/home/usuario/Descargas", owner = "usuario", group = "usuario")

        val proyectos = mkdirPath("/home/usuario/proyectos", owner = "usuario", group = "usuario")
        touch(
            proyectos, "app.py",
            """#!/usr/bin/env python3
import time

def main():
    print("Iniciando servicio LinuxLingo Backend...")
    while True:
        time.sleep(1)

if __name__ == "__main__":
    main()
""".trimIndent(),
            permissions = 0x1ED, owner = "usuario", group = "usuario"
        )

        // /var/log
        val varLog = mkdirPath("/var/log", owner = "root", group = "root")
        touch(
            varLog, "syslog",
            """Sep 12 08:00:01 linuxlingo CRON[1020]: (root) CMD (test -x /usr/sbin/anacron || ( cd / && run-parts --report /etc/cron.daily ))
Sep 12 08:15:20 linuxlingo systemd[1]: Starting Daily apt download activities...
Sep 12 08:15:22 linuxlingo systemd[1]: Finished Daily apt download activities.
Sep 12 10:00:00 linuxlingo systemd[1]: Reached target Graphical Interface.
""".trimIndent(),
            permissions = 0x1A4, owner = "root", group = "adm"
        )
        touch(
            varLog, "auth.log",
            """Sep 12 09:30:11 linuxlingo sshd[1450]: Accepted publickey for usuario from 192.168.1.50 port 52310 ssh2
Sep 12 09:30:11 linuxlingo sshd[1450]: pam_unix(sshd:session): session opened for user usuario by (uid=0)
Sep 12 10:45:02 linuxlingo sudo: usuario : TTY=pts/0 ; PWD=/home/usuario ; USER=root ; COMMAND=/bin/systemctl status nginx
""".trimIndent(),
            permissions = 0x180, owner = "root", group = "adm"
        )
        val nginxLogs = mkdirPath("/var/log/nginx", owner = "root", group = "adm")
        touch(nginxLogs, "access.log", "192.168.1.100 - - [12/Sep/2026:10:55:00 +0000] \"GET / HTTP/1.1\" 200 612\n", owner = "www-data")
        touch(nginxLogs, "error.log", "2026/09/12 10:50:00 [notice] 620#620: using the \"epoll\" event method\n", owner = "www-data")

        // /tmp
        val tmp = mkdirPath("/tmp", owner = "root", group = "root")
        touch(tmp, "session_482.tmp", "temp_data_cache\n", permissions = 0x1ED, owner = "usuario")

        // /proc
        mkdirPath("/proc", owner = "root", group = "root")
    }

    fun mkdirPath(path: String, permissions: Int = 0x1ED, owner: String = "usuario", group: String = "usuario"): VirtualDirectory {
        val parts = normalizePath(path).split("/").filter { it.isNotEmpty() }
        var current = root
        for (part in parts) {
            val child = current.children[part]
            if (child == null) {
                val newDir = VirtualDirectory(part, permissions = permissions, owner = owner, group = group)
                newDir.parent = current
                current.children[part] = newDir
                current = newDir
            } else if (child is VirtualDirectory) {
                child.parent = current
                current = child
            } else {
                throw IllegalStateException("'$part' exists and is not a directory")
            }
        }
        return current
    }

    fun findNode(path: String, cwd: VirtualDirectory = root): VirtualNode? {
        val normalized = normalizePath(path)
        if (normalized == "/" || normalized.isEmpty()) return root

        val parts = normalized.split("/").filter { it.isNotEmpty() }
        var current: VirtualNode = if (path.startsWith("/")) root else cwd

        for (part in parts) {
            if (part == ".") continue
            if (part == "..") {
                current = getParent(current) ?: root
                continue
            }
            if (current !is VirtualDirectory) return null
            current = current.children[part] ?: return null
        }
        return current
    }

    /**
     * Big O Optimization:
     * - O(1) direct parent pointer resolution.
     * - O(V) DFS fallback only if node was dynamically detached.
     */
    fun getParent(target: VirtualNode): VirtualDirectory? {
        if (target === root) return null
        target.parent?.let { return it }

        fun search(dir: VirtualDirectory): VirtualDirectory? {
            for (child in dir.children.values) {
                if (child === target) {
                    target.parent = dir
                    return dir
                }
                if (child is VirtualDirectory) {
                    val found = search(child)
                    if (found != null) return found
                }
            }
            return null
        }
        return search(root)
    }

    /**
     * Big O Optimization:
     * - Reduces complexity from O(D * V) tree traversals to O(D) pointer ascents.
     * - Replaces O(D^2) ArrayList.add(0, ...) with O(D) append + asReversed().
     */
    fun pathToNode(node: VirtualNode): String {
        if (node === root) return "/"
        val segments = mutableListOf<String>()
        var curr: VirtualNode? = node
        while (curr != null && curr !== root) {
            segments.add(curr.name)
            curr = curr.parent ?: getParent(curr)
        }
        return "/" + segments.asReversed().joinToString("/")
    }

    fun touch(
        parent: VirtualDirectory,
        name: String,
        content: String = "",
        permissions: Int = 0x1A4,
        owner: String = "usuario",
        group: String = "usuario"
    ): VirtualFile {
        val existing = parent.children[name]
        if (existing is VirtualFile) {
            existing.content = content
            return existing
        }
        val file = VirtualFile(name, content, permissions = permissions, owner = owner, group = group)
        file.parent = parent
        parent.children[name] = file
        return file
    }

    fun copyNode(sourcePath: String, destPath: String, cwd: VirtualDirectory, recursive: Boolean = false): Result<Unit> {
        val src = findNode(sourcePath, cwd) ?: return Result.failure(IllegalArgumentException("No existe el archivo o el directorio"))
        if (src is VirtualDirectory && !recursive) {
            return Result.failure(IllegalArgumentException("omitir el directorio '$sourcePath' (-r no especificado)"))
        }

        val destNode = findNode(destPath, cwd)
        val destDir = if (destNode is VirtualDirectory) destNode else {
            val parentPath = if (destPath.contains("/")) destPath.substringBeforeLast("/") else "."
            (findNode(parentPath, cwd) as? VirtualDirectory) ?: return Result.failure(IllegalArgumentException("Directorio destino no existe"))
        }

        val destName = if (destNode is VirtualDirectory) src.name else {
            if (destPath.contains("/")) destPath.substringAfterLast("/") else destPath
        }

        if (src is VirtualFile) {
            val copy = VirtualFile(destName, src.content, src.permissions, src.owner, src.group, "Nov 18 10:00")
            copy.reportedSize = src.reportedSize
            copy.parent = destDir
            destDir.children[destName] = copy
        } else if (src is VirtualDirectory) {
            val copyDir = VirtualDirectory(destName, src.permissions, src.owner, src.group, "Nov 18 10:00")
            copyDir.parent = destDir
            destDir.children[destName] = copyDir
            fun deepCopy(source: VirtualDirectory, target: VirtualDirectory) {
                source.children.forEach { (name, child) ->
                    if (child is VirtualFile) {
                        val cf = VirtualFile(name, child.content, child.permissions, child.owner, child.group, child.modifiedTime)
                        cf.reportedSize = child.reportedSize
                        cf.parent = target
                        target.children[name] = cf
                    } else if (child is VirtualDirectory) {
                        val cd = VirtualDirectory(name, child.permissions, child.owner, child.group, child.modifiedTime)
                        cd.parent = target
                        target.children[name] = cd
                        deepCopy(child, cd)
                    }
                }
            }
            deepCopy(src, copyDir)
        }
        return Result.success(Unit)
    }

    fun moveNode(sourcePath: String, destPath: String, cwd: VirtualDirectory): Result<Unit> {
        val src = findNode(sourcePath, cwd) ?: return Result.failure(IllegalArgumentException("No existe el archivo o el directorio"))
        val srcParent = getParent(src) ?: return Result.failure(IllegalStateException("No se puede mover el nodo raíz"))

        val destNode = findNode(destPath, cwd)
        val destDir = if (destNode is VirtualDirectory) destNode else {
            val parentPath = if (destPath.contains("/")) destPath.substringBeforeLast("/") else "."
            (findNode(parentPath, cwd) as? VirtualDirectory) ?: return Result.failure(IllegalArgumentException("Directorio destino no existe"))
        }

        val destName = if (destNode is VirtualDirectory) src.name else {
            if (destPath.contains("/")) destPath.substringAfterLast("/") else destPath
        }

        srcParent.children.remove(src.name)
        src.name = destName
        src.parent = destDir
        destDir.children[destName] = src
        return Result.success(Unit)
    }

    fun removeNode(path: String, cwd: VirtualDirectory, recursive: Boolean = false): Result<Unit> {
        val node = findNode(path, cwd) ?: return Result.failure(IllegalArgumentException("No such file or directory"))
        if (node === root) return Result.failure(IllegalArgumentException("Cannot remove root directory"))
        val parent = getParent(node) ?: return Result.failure(IllegalStateException("Parent not found"))

        if (node is VirtualDirectory && node.children.isNotEmpty() && !recursive) {
            return Result.failure(IllegalArgumentException("Directory not empty"))
        }

        parent.children.remove(node.name)
        return Result.success(Unit)
    }

    /** Bytes que ocupa un nodo con todo lo que contiene. */
    fun totalSize(node: VirtualNode): Long =
        node.size + if (node is VirtualDirectory) node.children.values.sumOf { totalSize(it) } else 0L

    /** Bytes de los archivos con tamaño simulado, los únicos que pesan en el disco virtual. */
    fun simulatedBytes(node: VirtualNode = root): Long = when (node) {
        is VirtualFile -> node.reportedSize ?: 0L
        is VirtualDirectory -> node.children.values.sumOf { simulatedBytes(it) }
    }

    fun normalizePath(path: String): String {
        val trimmed = path.trim()
        if (trimmed == "~") return "/home/usuario"
        if (trimmed.startsWith("~/")) return "/home/usuario" + trimmed.removePrefix("~")
        return trimmed
    }
}
