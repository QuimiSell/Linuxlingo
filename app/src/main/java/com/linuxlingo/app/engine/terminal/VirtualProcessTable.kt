package com.linuxlingo.app.engine.terminal

data class VirtualProcess(
    val pid: Int,
    val user: String,
    var cpu: Double,
    var mem: Double,
    val vsz: Int,
    val rss: Int,
    val tty: String,
    val stat: String,
    val start: String,
    val time: String,
    val command: String,
    val isProtected: Boolean = false
)

class VirtualProcessTable {

    private val processes = mutableListOf<VirtualProcess>()

    init {
        reset()
    }

    fun reset() {
        processes.clear()
        processes.addAll(
            listOf(
                VirtualProcess(1, "root", 0.0, 0.4, 168240, 11520, "?", "Ss", "08:00", "0:02", "/sbin/init splash", isProtected = true),
                VirtualProcess(2, "root", 0.0, 0.0, 0, 0, "?", "S", "08:00", "0:00", "[kthreadd]", isProtected = true),
                VirtualProcess(340, "root", 0.1, 0.2, 224100, 5200, "?", "Ssl", "08:01", "0:01", "/usr/sbin/rsyslogd -n", isProtected = false),
                VirtualProcess(450, "root", 0.0, 0.3, 14800, 7100, "?", "Ss", "08:05", "0:00", "sshd: /usr/sbin/sshd -D", isProtected = false),
                VirtualProcess(620, "root", 0.0, 0.5, 54200, 12400, "?", "Ss", "09:00", "0:00", "nginx: master process /usr/sbin/nginx", isProtected = false),
                VirtualProcess(621, "www-data", 0.2, 0.6, 55100, 14200, "?", "S", "09:00", "0:03", "nginx: worker process", isProtected = false),
                VirtualProcess(1010, "usuario", 0.0, 0.4, 18500, 9500, "pts/0", "Ss", "09:30", "0:00", "-bash", isProtected = true)
            )
        )
    }

    fun getAll(): List<VirtualProcess> = processes.toList()

    fun findByPid(pid: Int): VirtualProcess? = processes.find { it.pid == pid }

    fun addProcess(process: VirtualProcess) {
        processes.removeIf { it.pid == process.pid }
        processes.add(process)
    }

    fun killProcess(pid: Int, signal: Int = 15): Pair<Boolean, String> {
        val proc = findByPid(pid) ?: return Pair(false, "kill: ($pid) - No such process")
        if (proc.isProtected && signal != 0) {
            return Pair(false, "kill: ($pid) - Operation not permitted (protected system process)")
        }
        processes.remove(proc)
        return Pair(true, "")
    }

    fun formatPs(aux: Boolean = false): String {
        return if (aux) {
            val header = String.format("%-8s %-5s %-4s %-4s %-7s %-6s %-7s %-4s %-5s %-5s %s",
                "USER", "PID", "%CPU", "%MEM", "VSZ", "RSS", "TTY", "STAT", "START", "TIME", "COMMAND")
            val rows = processes.joinToString("\n") { p ->
                String.format("%-8s %-5d %-4.1f %-4.1f %-7d %-6d %-7s %-4s %-5s %-5s %s",
                    p.user, p.pid, p.cpu, p.mem, p.vsz, p.rss, p.tty, p.stat, p.start, p.time, p.command)
            }
            "$header\n$rows"
        } else {
            val userProcs = processes.filter { it.user == "usuario" || it.tty.startsWith("pts") }
            val header = String.format("%-5s %-7s %-8s %s", "PID", "TTY", "TIME", "CMD")
            val rows = userProcs.joinToString("\n") { p ->
                val shortCmd = p.command.substringBefore(" ")
                String.format("%-5d %-7s %-8s %s", p.pid, p.tty, p.time, shortCmd)
            }
            "$header\n$rows"
        }
    }
}
