package com.linuxlingo.app.data

import com.linuxlingo.app.engine.terminal.ServiceFault
import com.linuxlingo.app.engine.terminal.VirtualFile
import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import com.linuxlingo.app.engine.terminal.VirtualProcess
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.random.Random

enum class IncidentKind { RUNAWAY_PROCESS, DISK_FULL, BROKEN_PERMISSIONS }

enum class ServiceState { UP, SLOW, DOWN }

/** Lo que muestra el panel del servidor en cada momento. */
data class IncidentVitals(val cpu: Int, val disk: Int, val service: ServiceState) {
    val healthy: Boolean
        get() = cpu < DailyIncidents.CPU_ALERT && disk < DailyIncidents.DISK_ALERT && service == ServiceState.UP
}

/**
 * Avería generada a partir de la fecha. El jugador solo ve [symptom]: la causa se descubre en la terminal.
 * [solution] es una secuencia de comandos que la resuelve; la usan los tests y el informe final.
 */
data class DailyIncident(
    val date: LocalDate,
    val kind: IncidentKind,
    val title: String,
    /** Qué enseña. Revela la causa: solo se muestra al elegir lección para grabar. */
    val topic: String,
    val symptom: String,
    val service: String,
    val hints: List<String>,
    val explanation: String,
    val solution: List<String>,
    val setup: (VirtualLinuxEngine) -> Unit,
    private val causeFixed: (VirtualLinuxEngine) -> Boolean,
    /** Daños que el jugador causó por el camino. No impiden resolver, pero bajan el rango. */
    val collateral: (VirtualLinuxEngine) -> List<String>
) {
    fun isResolved(engine: VirtualLinuxEngine): Boolean = causeFixed(engine) && engine.isServiceUp(service)

    fun vitals(engine: VirtualLinuxEngine): IncidentVitals {
        val cpu = engine.cpuPercent()
        return IncidentVitals(
            cpu = cpu,
            disk = engine.diskPercent(),
            service = when {
                !engine.isServiceUp(service) -> ServiceState.DOWN
                cpu >= DailyIncidents.CPU_ALERT -> ServiceState.SLOW
                else -> ServiceState.UP
            }
        )
    }
}

enum class IncidentRank(val xp: Int) { S(60), A(50), B(40), C(30) }

data class IncidentReport(
    val date: LocalDate,
    val rank: IncidentRank,
    val seconds: Long,
    val commands: Int,
    val hints: Int,
    val collateral: List<String>
) {
    val duration: String get() = if (seconds < 60) "$seconds s" else "${seconds / 60} min ${seconds % 60} s"

    /** Texto para compartir: no revela la causa, porque el incidente es el mismo para todos ese día. */
    fun shareText(): String = buildString {
        appendLine("🐧 LinuxSellQ · Incidente del ${date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}")
        appendLine("Rango ${rank.name} · servidor recuperado")
        appendLine("⏱ $duration · ⌨ $commands comandos · 💡 $hints pistas")
        append(if (collateral.isEmpty()) "🛡 Sin daños colaterales" else "⚠ Daños colaterales: ${collateral.size}")
    }

    companion object {
        fun of(date: LocalDate, seconds: Long, commands: Int, hints: Int, collateral: List<String>): IncidentReport {
            val points = 100 - hints * 15 - collateral.size * 25 -
                ((commands - 10).coerceAtLeast(0) * 2).coerceAtMost(20) -
                (seconds / 60 - 5).coerceIn(0, 15).toInt()
            val rank = when {
                points >= 90 -> IncidentRank.S
                points >= 75 -> IncidentRank.A
                points >= 55 -> IncidentRank.B
                else -> IncidentRank.C
            }
            return IncidentReport(date, rank, seconds, commands, hints, collateral)
        }
    }
}

object DailyIncidents {
    const val CPU_ALERT = 85
    const val DISK_ALERT = 90
    private const val GB = 1024L * 1024 * 1024

    /** Todas las averías posibles, una vez cada una, para grabar lecciones sin esperar a su día. */
    val library: List<DailyIncident> by lazy {
        generateSequence(LocalDate.of(2026, 1, 1)) { it.plusDays(1) }
            .map(::forDate).distinctBy { it.topic }
            .take(culprits.size + hogs.size + badModes.size)
            .sortedBy { it.kind }.toList()
    }

    /** La misma fecha da siempre el mismo incidente. El tipo rota para no repetirse dos días seguidos. */
    fun forDate(date: LocalDate): DailyIncident {
        val day = date.toEpochDay()
        val random = Random(day)
        return when (IncidentKind.entries[Math.floorMod(day, IncidentKind.entries.size.toLong()).toInt()]) {
            IncidentKind.RUNAWAY_PROCESS -> runawayProcess(date, random)
            IncidentKind.DISK_FULL -> diskFull(date, random)
            IncidentKind.BROKEN_PERMISSIONS -> brokenPermissions(date, random)
        }
    }

    private fun nightHour(random: Random) = "%02d:%02d a. m.".format(random.nextInt(1, 6), random.nextInt(60))

    private fun octal(mode: String) = mode.toInt(8)

    private fun VirtualLinuxEngine.write(path: String, content: String, owner: String = "root", mode: String = "644"): VirtualFile {
        val dir = fs.mkdirPath(path.substringBeforeLast("/"), owner = "root", group = "root")
        return fs.touch(dir, path.substringAfterLast("/"), content, octal(mode), owner, owner)
    }

    private fun VirtualLinuxEngine.logLine(line: String) {
        val syslog = fs.findNode("/var/log/syslog") as? VirtualFile ?: return
        syslog.content = syslog.content.trimEnd('\n') + "\n" + line + "\n"
    }

    // ---------- Proceso descontrolado ----------

    private class Culprit(val topic: String, val user: String, val command: String, val log: String, val explanation: String)

    private val culprits = listOf(
        Culprit(
            "Un reporte en bucle", "usuario", "python3 /home/usuario/proyectos/reporte_ventas.py",
            "CRON: reporte_ventas.py lleva 6 h en marcha; lo normal son 2 min",
            "Un reporte programado se quedó en un bucle. Conviene lanzarlo con 'timeout' para que no pueda pasarse de su tiempo."
        ),
        Culprit(
            "Reintentos sin pausa", "www-data", "node /srv/tienda/worker.js",
            "worker.js: reintento 48213 sin espera entre intentos",
            "El worker reintentaba sin pausa. Los reintentos necesitan una espera creciente y un máximo de intentos."
        ),
        Culprit(
            "Un minero oculto", "nobody", "/tmp/.cache/kdevtmpfsi",
            "CRON: (nobody) CMD (/tmp/.cache/kdevtmpfsi)",
            "Era un minero de criptomonedas que imita el nombre de un proceso del kernel. Tras matarlo hay que buscar por dónde entró."
        )
    )

    private fun runawayProcess(date: LocalDate, random: Random): DailyIncident {
        val culprit = culprits.random(random)
        val pid = random.nextInt(2000, 5000)
        val decoyPid = random.nextInt(5000, 9000)
        val cpu = random.nextInt(660, 740) / 10.0
        val decoyCpu = random.nextInt(200, 260) / 10.0
        val needed = mapOf(decoyPid to "el mantenimiento de PostgreSQL", 340 to "rsyslogd", 450 to "sshd", 620 to "nginx", 621 to "un worker de nginx")

        fun process(pid: Int, user: String, cpu: Double, command: String) = VirtualProcess(
            pid, user, cpu, 6.0, 412000, 98000, "?", "R", "00:12", "214:07", command
        )

        return DailyIncident(
            date = date,
            kind = IncidentKind.RUNAWAY_PROCESS,
            title = "La tienda va lentísima",
            topic = culprit.topic,
            symptom = "${nightHour(random)} Las páginas tardan 40 segundos en cargar y los clientes abandonan el carrito. Nadie ha desplegado nada hoy.",
            service = "nginx",
            hints = listOf(
                "Si todo va lento, mira primero qué está consumiendo la máquina: 'top' ordena los procesos por uso de CPU.",
                "Hay dos procesos exigentes y uno es trabajo legítimo. Lee /var/log/syslog para distinguirlos.",
                "El culpable es el PID $pid. Termínalo con 'kill $pid'."
            ),
            explanation = culprit.explanation,
            solution = listOf("top", "tail /var/log/syslog", "kill $pid"),
            setup = { engine ->
                engine.processTable.addProcess(process(pid, culprit.user, cpu, culprit.command))
                engine.processTable.addProcess(process(decoyPid, "postgres", decoyCpu, "postgres: autovacuum worker tienda"))
                engine.logLine("Sep 13 00:10:02 linuxsellq postgres[$decoyPid]: autovacuum programado en curso, termina solo")
                engine.logLine("Sep 13 00:12:41 linuxsellq ${culprit.log}")
            },
            causeFixed = { it.processTable.findByPid(pid) == null },
            collateral = { engine ->
                needed.filterKeys { engine.processTable.findByPid(it) == null }.values.map { "Mataste $it, que era necesario" }
            }
        )
    }

    // ---------- Disco lleno ----------

    private class Hog(val topic: String, val path: String, val content: String, val explanation: String)

    private val hogs = listOf(
        Hog(
            "Un log de depuración gigante", "/var/log/tienda/debug.log", "DEBUG carrito: volcado completo de la sesión\n",
            "Alguien dejó el nivel DEBUG activo en producción. logrotate con un tamaño máximo lo habría contenido."
        ),
        Hog(
            "Registros de Docker sin límite", "/var/lib/docker/containers/web/web-json.log", "{\"log\":\"GET /salud 200\",\"stream\":\"stdout\"}\n",
            "Docker guarda sin límite lo que imprimen los contenedores, salvo que configures 'max-size' en su registro."
        ),
        Hog(
            "Un volcado de memoria olvidado", "/tmp/core.4127", "volcado de memoria: proceso 4127 terminado por SIGSEGV\n",
            "Un programa que falla puede volcar toda su memoria al disco. 'ulimit -c' limita esos volcados."
        )
    )

    private fun diskFull(date: LocalDate, random: Random): DailyIncident {
        val hog = hogs.random(random)
        val hogBytes = random.nextLong(30 * GB, 31 * GB)
        val dbPath = "/var/lib/postgresql/tienda.db"
        val dbBytes = 7 * GB / 2

        return DailyIncident(
            date = date,
            kind = IncidentKind.DISK_FULL,
            title = "No se puede comprar",
            topic = hog.topic,
            symptom = "${nightHour(random)} La tienda carga, pero todos los pedidos fallan al guardarse. La base de datos se detuvo sola.",
            service = "postgresql",
            hints = listOf(
                "Pregúntale al servicio por qué se detuvo: 'journalctl -u postgresql'.",
                "Busca qué ocupa tanto: 'find / -size +1G' muestra los archivos enormes. No todos sobran.",
                "Borra ${hog.path} con 'rm' y luego levanta el servicio: 'systemctl restart postgresql'."
            ),
            explanation = hog.explanation,
            solution = listOf("journalctl -u postgresql", "df -h", "find / -size +1G", "rm ${hog.path}", "systemctl restart postgresql"),
            setup = { engine ->
                engine.write(hog.path, hog.content).reportedSize = hogBytes
                engine.write(dbPath, "PostgreSQL: pedidos y clientes de la tienda\n", "postgres", "600").reportedSize = dbBytes
                engine.failService("postgresql", ServiceFault("could not write to file: No space left on device") {
                    it.diskPercent() < DISK_ALERT
                })
            },
            causeFixed = { it.diskPercent() < DISK_ALERT },
            collateral = { engine ->
                val db = engine.fs.findNode(dbPath) as? VirtualFile
                if (db?.reportedSize == dbBytes) emptyList() else listOf("Perdiste la base de datos de pedidos")
            }
        )
    }

    // ---------- Permisos rotos ----------

    private class BadMode(
        val topic: String, val path: String, val content: String, val mode: String, val service: String, val symptom: String,
        val reason: String, val fix: List<String>, val explanation: String,
        val isFixed: (VirtualFile) -> Boolean, val damage: (VirtualFile) -> String?
    )

    private fun writableByAll(file: VirtualFile): String? =
        if (file.permissions and octal("002") != 0) "Dejaste ${file.name} modificable por cualquiera" else null

    private val badModes = listOf(
        BadMode(
            "Un script sin permiso de ejecución", "/srv/tienda/start.sh", "#!/bin/bash\nexec node /srv/tienda/server.js\n", "644", "tienda",
            "La tienda no volvió después del despliegue de esta noche. El código nuevo está copiado y completo.",
            "Failed at step EXEC spawning /srv/tienda/start.sh: Permission denied",
            listOf("chmod 755 /srv/tienda/start.sh"),
            "Al copiar el script se perdió el permiso de ejecución. Sin la 'x', Linux se niega a arrancarlo aunque el contenido sea correcto.",
            isFixed = { it.permissions and octal("111") != 0 },
            damage = ::writableByAll
        ),
        BadMode(
            "Una clave SSH demasiado abierta", "/etc/ssh/ssh_host_ed25519_key", "-----BEGIN CLAVE DE PRÁCTICA-----\n", "666", "ssh",
            "Nadie del equipo puede entrar al servidor por SSH desde el último mantenimiento. Tú tienes la consola física.",
            "Permissions 0666 for '/etc/ssh/ssh_host_ed25519_key' are too open; no hostkeys available, exiting",
            listOf("chmod 600 /etc/ssh/ssh_host_ed25519_key"),
            "SSH prefiere no arrancar antes que usar una clave privada que otros pueden leer. Debe ser 600: solo su dueño.",
            isFixed = { it.permissions and octal("077") == 0 && it.permissions and octal("400") != 0 },
            damage = { null }
        ),
        BadMode(
            "Una configuración ilegible", "/etc/tienda/config.env", "DB_HOST=localhost\nDB_NAME=tienda\n", "600", "tienda",
            "La tienda dejó de arrancar justo después de una revisión de seguridad. El programa no ha cambiado.",
            "cannot open /etc/tienda/config.env as user www-data: Permission denied",
            listOf("chown root:www-data /etc/tienda/config.env", "chmod 640 /etc/tienda/config.env"),
            "El servicio corre como www-data y no podía leer su configuración. Lo ideal es dar acceso solo a su grupo: root:www-data con 640.",
            isFixed = { file ->
                val readBit = when {
                    file.owner == "www-data" -> "400"
                    file.group == "www-data" -> "040"
                    else -> "004"
                }
                file.permissions and octal(readBit) != 0
            },
            damage = { file ->
                writableByAll(file)
                    ?: if (file.permissions and octal("004") != 0) "Dejaste la configuración legible por cualquiera" else null
            }
        )
    )

    private fun brokenPermissions(date: LocalDate, random: Random): DailyIncident {
        val bad = badModes.random(random)
        fun file(engine: VirtualLinuxEngine) = engine.fs.findNode(bad.path) as? VirtualFile
        fun fixed(engine: VirtualLinuxEngine) = file(engine)?.let(bad.isFixed) == true

        return DailyIncident(
            date = date,
            kind = IncidentKind.BROKEN_PERMISSIONS,
            title = if (bad.service == "ssh") "Nadie puede entrar" else "La tienda no arranca",
            topic = bad.topic,
            symptom = "${nightHour(random)} ${bad.symptom}",
            service = bad.service,
            hints = listOf(
                "Averigua qué servicio falló con 'systemctl --failed' y lee su registro con 'journalctl -u ${bad.service}'.",
                "El registro nombra un archivo. Mira sus permisos y su dueño: 'ls -l ${bad.path}'.",
                "Ejecuta: ${bad.fix.joinToString(" y luego ") { "'$it'" }}. Después, 'systemctl restart ${bad.service}'."
            ),
            explanation = bad.explanation,
            solution = listOf("systemctl --failed", "journalctl -u ${bad.service}", "ls -l ${bad.path}") +
                bad.fix + "systemctl restart ${bad.service}",
            setup = { engine ->
                engine.write(bad.path, bad.content, mode = bad.mode)
                engine.logLine("Sep 13 00:05:10 linuxsellq kernel: usb 1-1: reset high-speed USB device")
                engine.failService(bad.service, ServiceFault(bad.reason, ::fixed))
            },
            causeFixed = ::fixed,
            collateral = { engine -> listOfNotNull(file(engine)?.let(bad.damage)) }
        )
    }
}
