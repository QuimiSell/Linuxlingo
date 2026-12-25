package com.linuxlingo.app.engine.terminal

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Fechas con el formato que usa cada herramienta. El día va con espacio delante, no con cero: "Sep  4". */
private val LS_TIME = DateTimeFormatter.ofPattern("MMM ppd HH:mm", Locale.US)
private val LOG_TIME = DateTimeFormatter.ofPattern("MMM ppd HH:mm:ss", Locale.US)

fun LocalDateTime.toLogTime(): String = format(LOG_TIME)

/**
 * Representation of a node in the virtual Linux filesystem.
 */
sealed class VirtualNode(
    open var name: String,
    open var permissions: Int = 0x1ED, // 0755 octal (rwxr-xr-x)
    open var owner: String = "usuario",
    open var group: String = "usuario",
    var modifiedAt: LocalDateTime = LocalDateTime.now()
) {
    /** Big O Optimization: Parent pointer allows O(1) ancestor resolution instead of O(V) full tree search */
    var parent: VirtualDirectory? = null

    /** Fecha tal como la muestra 'ls -l'. */
    val modifiedTime: String get() = modifiedAt.format(LS_TIME)

    abstract val isDirectory: Boolean
    abstract val size: Long

    fun formatPermissions(): String {
        val typeChar = if (isDirectory) 'd' else '-'
        fun triplet(octal: Int, special: Boolean, letter: Char): String {
            val r = if (octal and 4 != 0) 'r' else '-'
            val w = if (octal and 2 != 0) 'w' else '-'
            val executable = octal and 1 != 0
            val x = if (special) { if (executable) letter else letter.uppercaseChar() } else if (executable) 'x' else '-'
            return "$r$w$x"
        }
        val u = triplet((permissions shr 6) and 7, permissions and SETUID != 0, 's')
        val g = triplet((permissions shr 3) and 7, permissions and SETGID != 0, 's')
        val o = triplet(permissions and 7, permissions and STICKY != 0, 't')
        return "$typeChar$u$g$o"
    }

    companion object {
        const val SETUID = 0x800
        const val SETGID = 0x400
        const val STICKY = 0x200
    }
}

class VirtualFile(
    name: String,
    content: String = "",
    permissions: Int = 0x1A4, // 0644 octal (rw-r--r--)
    owner: String = "usuario",
    group: String = "usuario",
    modifiedAt: LocalDateTime = LocalDateTime.now()
) : VirtualNode(name, permissions, owner, group, modifiedAt) {
    override val isDirectory: Boolean = false

    /** Tamaño simulado para archivos enormes, sin ocupar esa memoria. Reescribir el contenido lo anula. */
    var reportedSize: Long? = null

    /** Contenido original cuando este archivo es un .gz. */
    var gzipped: VirtualFile? = null

    var content: String = content
        set(value) {
            field = value
            reportedSize = null
            gzipped = null
        }

    /** Añadir texto no reduce un archivo enorme. */
    fun append(text: String) {
        val simulated = reportedSize
        content += text
        reportedSize = simulated?.plus(text.length)
    }

    /** Sustituye el contenido por el de [other], con su tamaño simulado y su original si está comprimido. */
    fun copyContentFrom(other: VirtualFile) {
        content = other.content
        reportedSize = other.reportedSize
        gzipped = other.gzipped
    }

    override val size: Long get() = reportedSize ?: content.toByteArray().size.toLong()
}

class VirtualDirectory(
    name: String,
    permissions: Int = 0x1ED, // 0755 octal (rwxr-xr-x)
    owner: String = "usuario",
    group: String = "usuario",
    modifiedAt: LocalDateTime = LocalDateTime.now()
) : VirtualNode(name, permissions, owner, group, modifiedAt) {
    override val isDirectory: Boolean = true
    override val size: Long get() = 4096L
    val children: MutableMap<String, VirtualNode> = mutableMapOf()
}

/**
 * An in-memory realistic Linux Virtual File System.
 */
class VirtualFileSystem {

    /** Reloj de la máquina: de aquí salen las fechas de archivos y registros. */
    var clock: () -> LocalDateTime = LocalDateTime::now

    val root = VirtualDirectory("/", permissions = 0x1ED, owner = "root", group = "root")

    init {
        setupStandardHierarchy()
    }

    /** Sistema recién instalado hace un mes y encendido ayer, según [now]. */
    fun setupStandardHierarchy(now: LocalDateTime = clock()) {
        val realClock = clock
        clock = { now.toLocalDate().minusDays(30).atTime(12, 0) }
        try {
            createStandardHierarchy(now.toLocalDate().minusDays(1).atStartOfDay())
        } finally {
            clock = realClock
        }
    }

    private fun createStandardHierarchy(yesterday: LocalDateTime) {
        fun at(hour: Int, minute: Int, second: Int) = yesterday.withHour(hour).withMinute(minute).withSecond(second)
        root.children.clear()
        root.modifiedAt = clock()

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
""".trimIndent() + "\n",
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
postgres:x:113:118:PostgreSQL administrator,,,:/var/lib/postgresql:/bin/bash
nobody:x:65534:65534:nobody:/nonexistent:/usr/sbin/nologin
usuario:x:1000:1000:Usuario LinuxSellQ,,,:/home/usuario:/bin/bash
""".trimIndent() + "\n",
            permissions = 0x1A4, owner = "root", group = "root"
        )
        touch(
            etc, "group",
            """root:x:0:
daemon:x:1:
bin:x:2:
sys:x:3:
adm:x:4:usuario
sudo:x:27:usuario
www-data:x:33:
shadow:x:42:
postgres:x:118:
docker:x:998:usuario
usuario:x:1000:
nogroup:x:65534:
""".trimIndent() + "\n",
            permissions = 0x1A4, owner = "root", group = "root"
        )
        touch(
            etc, "shadow",
            """root:${'$'}6${'$'}saltsalt${'$'}hashedpassroot:19800:0:99999:7:::
usuario:${'$'}6${'$'}saltsalt${'$'}hashedpassuser:19800:0:99999:7:::
""".trimIndent() + "\n",
            permissions = 0x180, owner = "root", group = "shadow" // 0600
        )
        touch(etc, "hosts", "127.0.0.1 localhost\n127.0.1.1 linuxsellq\n", permissions = 0x1A4, owner = "root", group = "root")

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
""".trimIndent() + "\n",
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
""".trimIndent() + "\n",
            permissions = 0x1A4, owner = "root", group = "root"
        )

        // /root: solo entra root
        mkdirPath("/root", permissions = 0x1C0, owner = "root", group = "root")

        // /home/usuario
        mkdirPath("/home", owner = "root", group = "root")
        val home = mkdirPath("/home/usuario", owner = "usuario", group = "usuario")
        touch(
            home, ".bashrc",
            """# ~/.bashrc: executed by bash for non-login shells.
export PATH=${'$'}PATH:/usr/local/bin:~/.local/bin
export PS1='\[\033[01;32m\]\u@\h\[\033[00m\]:\[\033[01;34m\]\w\[\033[00m\]\$ '
alias ll='ls -la'
alias la='ls -A'
alias l='ls -CF'
""".trimIndent() + "\n",
            permissions = 0x1A4, owner = "usuario", group = "usuario"
        )
        touch(
            home, "notas.txt",
            """Bienvenido a LinuxSellQ! 🐧
Comandos esenciales:
- ls -la : ver archivos con detalles
- cat /etc/os-release : ver distro
- ps aux : ver procesos
- man <comando> : manual del comando
- chmod +x <script> : dar permisos de ejecución
""".trimIndent() + "\n",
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
    print("Iniciando servicio LinuxSellQ Backend...")
    while True:
        time.sleep(1)

if __name__ == "__main__":
    main()
""".trimIndent() + "\n",
            permissions = 0x1ED, owner = "usuario", group = "usuario"
        )

        // /var/log
        val varLog = mkdirPath("/var/log", owner = "root", group = "root")
        touch(
            varLog, "syslog",
            """${at(8, 0, 1).toLogTime()} linuxsellq systemd[1]: Reached target Graphical Interface.
${at(8, 5, 1).toLogTime()} linuxsellq CRON[1020]: (root) CMD (test -x /usr/sbin/anacron || ( cd / && run-parts --report /etc/cron.daily ))
${at(8, 15, 20).toLogTime()} linuxsellq systemd[1]: Starting Daily apt download activities...
${at(8, 15, 22).toLogTime()} linuxsellq systemd[1]: Finished Daily apt download activities.
""".trimIndent() + "\n",
            permissions = 0x1A4, owner = "root", group = "adm"
        ).modifiedAt = at(8, 15, 22)
        touch(
            varLog, "auth.log",
            """${at(9, 30, 11).toLogTime()} linuxsellq sshd[1450]: Accepted publickey for usuario from 192.168.1.50 port 52310 ssh2
${at(9, 30, 11).toLogTime()} linuxsellq sshd[1450]: pam_unix(sshd:session): session opened for user usuario by (uid=0)
${at(10, 45, 2).toLogTime()} linuxsellq sudo: usuario : TTY=pts/0 ; PWD=/home/usuario ; USER=root ; COMMAND=/bin/systemctl status nginx
""".trimIndent() + "\n",
            permissions = 0x1A0, owner = "root", group = "adm" // 0640: el grupo adm lee los registros
        ).modifiedAt = at(10, 45, 2)
        val nginxLogs = mkdirPath("/var/log/nginx", owner = "root", group = "adm")
        touch(nginxLogs, "access.log", "192.168.1.100 - - [${at(10, 55, 0).format(DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss", Locale.US))} +0000] \"GET / HTTP/1.1\" 200 612\n", owner = "www-data", group = "adm").modifiedAt = at(10, 55, 0)
        touch(nginxLogs, "error.log", "${at(10, 50, 0).format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"))} [notice] 620#620: using the \"epoll\" event method\n", owner = "www-data", group = "adm").modifiedAt = at(10, 55, 0)

        // /tmp
        // Cualquiera puede escribir en /tmp, pero el bit 't' impide borrar lo ajeno
        val tmp = mkdirPath("/tmp", permissions = 0x3FF, owner = "root", group = "root")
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
                val newDir = VirtualDirectory(part, permissions, owner, group, clock())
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

    /** [canEnter] decide si se puede atravesar cada directorio del camino. */
    fun findNode(
        path: String,
        cwd: VirtualDirectory = root,
        canEnter: (VirtualDirectory) -> Boolean = { true }
    ): VirtualNode? {
        val normalized = normalizePath(path)
        if (normalized == "/" || normalized.isEmpty()) return root

        val parts = normalized.split("/").filter { it.isNotEmpty() }
        var current: VirtualNode = if (normalized.startsWith("/")) root else cwd

        for (part in parts) {
            if (part == ".") continue
            if (current is VirtualDirectory && !canEnter(current)) return null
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
            existing.modifiedAt = clock()
            return existing
        }
        val file = VirtualFile(name, content, permissions, owner, group, clock())
        file.parent = parent
        parent.children[name] = file
        return file
    }

    /** Mueve [node] a [destDir] con el nombre [newName], sustituyendo lo que hubiera. */
    fun moveInto(node: VirtualNode, destDir: VirtualDirectory, newName: String) {
        getParent(node)?.children?.remove(node.name)
        node.name = newName
        node.parent = destDir
        destDir.children[newName] = node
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
