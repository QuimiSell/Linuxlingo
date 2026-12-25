package com.linuxlingo.app.engine.terminal

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm")
private val MONTH_DAY = DateTimeFormatter.ofPattern("MMMdd", Locale.US)

/** Columna START de 'ps': la hora, o el día si arrancó hace 24 horas o más. */
fun LocalDateTime.toPsStart(now: LocalDateTime): String =
    format(if (plusDays(1).isAfter(now)) HOUR_MINUTE else MONTH_DAY)

data class VirtualProcess(
    val pid: Int,
    val user: String,
    var cpu: Double,
    var mem: Double,
    val vsz: Int,
    val rss: Int,
    val tty: String,
    var stat: String,
    val start: String,
    val time: String,
    val command: String,
    val isProtected: Boolean = false
) {
    /** Nombre corto del programa, el que muestran 'top' y 'pgrep' y con el que comparan 'pkill' y 'killall'. */
    val program: String
        get() = command.substringBefore(' ').substringAfterLast('/').trim(':', '-', '[', ']')

    /** CPU que gastaba antes de quedar detenido con SIGSTOP. */
    var cpuBeforeStop: Double? = null
}

class VirtualProcessTable {

    private val processes = mutableListOf<VirtualProcess>()

    init {
        reset()
    }

    /** Los servicios arrancaron en [boot]; la sesión del usuario empezó en [login]. */
    fun reset(
        boot: LocalDateTime = LocalDateTime.now().minusDays(1).withHour(8).withMinute(0),
        login: LocalDateTime = LocalDateTime.now()
    ) {
        val started = boot.toPsStart(login)
        processes.clear()
        processes.addAll(
            listOf(
                VirtualProcess(1, "root", 0.0, 0.4, 168240, 11520, "?", "Ss", started, "0:02", "/sbin/init splash", isProtected = true),
                VirtualProcess(2, "root", 0.0, 0.0, 0, 0, "?", "S", started, "0:00", "[kthreadd]", isProtected = true),
                VirtualProcess(340, "root", 0.1, 0.2, 224100, 5200, "?", "Ssl", started, "0:01", "/usr/sbin/rsyslogd -n", isProtected = false),
                VirtualProcess(450, "root", 0.0, 0.3, 14800, 7100, "?", "Ss", started, "0:00", "sshd: /usr/sbin/sshd -D", isProtected = false),
                VirtualProcess(620, "root", 0.0, 0.5, 54200, 12400, "?", "Ss", started, "0:00", "nginx: master process /usr/sbin/nginx", isProtected = false),
                VirtualProcess(621, "www-data", 0.2, 0.6, 55100, 14200, "?", "S", started, "0:03", "nginx: worker process", isProtected = false),
                VirtualProcess(1010, "usuario", 0.0, 0.4, 18500, 9500, "pts/0", "Ss", login.toPsStart(login), "0:00", "-bash", isProtected = true)
            )
        )
    }

    fun getAll(): List<VirtualProcess> = processes.toList()

    fun findByPid(pid: Int): VirtualProcess? = processes.find { it.pid == pid }

    fun addProcess(process: VirtualProcess) {
        processes.removeIf { it.pid == process.pid }
        processes.add(process)
        processes.sortBy { it.pid }
    }

    fun remove(pid: Int) {
        processes.removeIf { it.pid == pid }
    }

    /** Entrega una señal ya autorizada. Solo algunas terminan el proceso: la 0 pregunta si existe y la 19 lo detiene. */
    fun signal(process: VirtualProcess, signal: Int) {
        when (signal) {
            0, SIGCHLD, SIGURG, SIGWINCH -> Unit
            SIGSTOP, SIGTSTP -> if (process.cpuBeforeStop == null) {
                process.cpuBeforeStop = process.cpu
                process.cpu = 0.0
                process.stat = "T"
            }
            SIGCONT -> process.cpuBeforeStop?.let {
                process.cpu = it
                process.cpuBeforeStop = null
                process.stat = "R"
            }
            // Los demonios releen su configuración con SIGHUP en vez de terminar
            SIGHUP -> if (process.program !in RELOAD_ON_HUP) remove(process.pid)
            else -> remove(process.pid)
        }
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

    private companion object {
        const val SIGHUP = 1
        const val SIGCHLD = 17
        const val SIGCONT = 18
        const val SIGSTOP = 19
        const val SIGTSTP = 20
        const val SIGURG = 23
        const val SIGWINCH = 28
        val RELOAD_ON_HUP = setOf("nginx", "sshd", "rsyslogd", "postgres")
    }
}
