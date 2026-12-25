package com.linuxlingo.app.data

import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyIncidentTest {
    private val start = LocalDate.of(2026, 12, 24)
    private val year = (0L until 366L).map { DailyIncidents.forDate(start.plusDays(it)) }

    private fun engineFor(incident: DailyIncident) = VirtualLinuxEngine().also(incident.setup)
    private fun first(kind: IncidentKind) = year.first { it.kind == kind }
    private fun withService(service: String, title: String) = year.first { it.service == service && it.title == title }

    @Test
    fun everyDayOfTheYearStartsBrokenAndCanBeSolvedCleanly() {
        year.forEach { incident ->
            val engine = engineFor(incident)
            assertFalse("${incident.date} empieza resuelto", incident.isResolved(engine))
            assertFalse("${incident.date} empieza sano", incident.vitals(engine).healthy)
            assertTrue("${incident.date} empieza con daños", incident.collateral(engine).isEmpty())

            incident.solution.forEach { command ->
                val output = engine.execute(command)
                assertFalse("${incident.date}: '$command' -> $output", output.contains("orden no encontrada") || output.contains("No existe"))
            }
            assertTrue("${incident.date} no se resuelve", incident.isResolved(engine))
            assertTrue("${incident.date} no queda sano", incident.vitals(engine).healthy)
            assertTrue("${incident.date} deja daños", incident.collateral(engine).isEmpty())
        }
    }

    @Test
    fun sameDateGivesTheSameIncidentAndKindsRotate() {
        val again = DailyIncidents.forDate(start)
        assertEquals(year.first().symptom, again.symptom)
        assertEquals(year.first().solution, again.solution)
        year.zipWithNext { a, b -> assertTrue(a.kind != b.kind) }
        assertEquals(9, year.map { it.kind to it.explanation }.toSet().size)
    }

    @Test
    fun recordingLibraryCoversEveryFaultOnce() {
        val topics = DailyIncidents.library.map { it.topic }
        assertEquals(9, topics.size)
        assertEquals(year.map { it.topic }.toSet(), topics.toSet())
    }

    @Test
    fun theSymptomNeverRevealsTheSolution() {
        year.forEach { incident ->
            listOf("rm ", "kill", "chmod", "chown", "systemctl").forEach {
                assertFalse("${incident.date}: ${incident.symptom}", incident.symptom.contains(it))
            }
        }
    }

    @Test
    fun evidenceIsVisibleInTheTerminal() {
        val process = first(IncidentKind.RUNAWAY_PROCESS)
        val pid = process.solution.last().substringAfter("kill ")
        val firstRow = engineFor(process).execute("top").substringAfter("COMMAND\n").lines().first()
        assertTrue(firstRow, firstRow.trim().startsWith(pid))

        val disk = first(IncidentKind.DISK_FULL)
        val path = disk.solution.first { it.startsWith("sudo rm ") }.removePrefix("sudo rm ")
        val engine = engineFor(disk)
        assertTrue(engine.execute("find / -size +1G").lines().contains(path))
        assertTrue(engine.execute("du -sh /*").contains("G\t"))
        assertTrue(engine.execute("journalctl -u postgresql").contains("No space left"))
    }

    @Test
    fun restartingBeforeFixingTheCauseDoesNotHelp() {
        year.filter { it.kind != IncidentKind.RUNAWAY_PROCESS }.take(12).forEach { incident ->
            val engine = engineFor(incident)
            assertTrue(engine.execute("sudo systemctl restart ${incident.service}").contains("failed"))
            assertFalse(incident.isResolved(engine))
        }
    }

    @Test
    fun alternativeFixesAreAccepted() {
        val disk = first(IncidentKind.DISK_FULL)
        val path = disk.solution.first { it.startsWith("sudo rm ") }.removePrefix("sudo rm ")
        listOf("sudo truncate -s 0 $path", "echo '' | sudo tee $path", "sudo cp /dev/null $path").forEach { fix ->
            val engine = engineFor(disk)
            engine.execute(fix)
            engine.execute("sudo systemctl restart postgresql")
            assertTrue(fix, disk.isResolved(engine))
        }

        val ssh = withService("ssh", "Nadie puede entrar")
        val engine = engineFor(ssh)
        engine.execute("sudo chmod go-rwx /etc/ssh/ssh_host_ed25519_key && sudo systemctl restart ssh")
        assertTrue(ssh.isResolved(engine))
    }

    @Test
    fun movingOrGrowingTheFileDoesNotFreeSpace() {
        val disk = first(IncidentKind.DISK_FULL)
        val path = disk.solution.first { it.startsWith("sudo rm ") }.removePrefix("sudo rm ")
        val engine = engineFor(disk)
        engine.execute("echo hola | sudo tee -a $path")
        assertFalse(disk.isResolved(engine))
        engine.execute("sudo mv $path /home/usuario/copia.log")
        engine.execute("sudo systemctl restart postgresql")
        assertFalse(disk.isResolved(engine))
    }

    @Test
    fun carelessFixesCountAsCollateralDamage() {
        val process = first(IncidentKind.RUNAWAY_PROCESS)
        var engine = engineFor(process)
        engine.execute("sudo pkill postgres")
        engine.execute(process.solution.last())
        assertTrue(process.isResolved(engine))
        assertEquals(1, process.collateral(engine).size)

        val shop = withService("tienda", "La tienda no arranca")
        engine = engineFor(shop)
        val path = shop.solution.first { it.startsWith("ls -l") }.removePrefix("ls -l ")
        engine.execute("sudo chmod 777 $path")
        engine.execute("sudo systemctl restart tienda")
        assertTrue(shop.isResolved(engine))
        assertEquals(1, shop.collateral(engine).size)
    }

    @Test
    fun resettingTheMachineClearsTheIncident() {
        val disk = first(IncidentKind.DISK_FULL)
        val engine = engineFor(disk)
        engine.reset()
        assertTrue(engine.isServiceUp("postgresql"))
        assertEquals(30, engine.diskPercent())
    }

    @Test
    fun rankRewardsSpeedAutonomyAndCare() {
        fun rank(seconds: Long = 120, commands: Int = 6, hints: Int = 0, damage: Int = 0) =
            IncidentReport.of(start, seconds, commands, hints, List(damage) { "x" }).rank
        assertEquals(IncidentRank.S, rank())
        assertEquals(IncidentRank.A, rank(hints = 1))
        assertEquals(IncidentRank.A, rank(damage = 1))
        assertEquals(IncidentRank.B, rank(hints = 3))
        assertEquals(IncidentRank.C, rank(seconds = 3600, commands = 60, hints = 3))
    }

    private fun topic(name: String) = DailyIncidents.library.first { it.topic == name }

    /** Otra forma de arreglar cada avería, distinta de la que enseña su [DailyIncident.solution]. */
    private val otherRoutes = mapOf(
        "Un reporte en bucle" to listOf("pkill -f reporte_ventas"),
        "Reintentos sin pausa" to listOf("sudo killall -9 node"),
        "Un minero oculto" to listOf("sudo pkill -u nobody"),
        "Un log de depuración gigante" to listOf("echo '' | sudo tee /var/log/tienda/debug.log", "sudo systemctl start postgresql"),
        "Registros de Docker sin límite" to listOf("sudo truncate -s 0 /var/lib/docker/containers/web/web-json.log", "sudo systemctl start postgresql.service"),
        "Un volcado de memoria olvidado" to listOf("sudo chown usuario /tmp/core.4127", "rm -v /tmp/core.4127", "sudo systemctl restart postgresql"),
        "Un script sin permiso de ejecución" to listOf("sudo chown usuario /srv/tienda/start.sh", "chmod +x /srv/tienda/start.sh", "sudo systemctl start tienda"),
        "Una clave SSH demasiado abierta" to listOf("cd /etc/ssh", "sudo chmod u=rw,go= ssh_host_ed25519_key", "sudo systemctl restart sshd"),
        "Una configuración ilegible" to listOf("sudo chgrp www-data /etc/tienda/config.env", "sudo chmod g+r /etc/tienda/config.env", "sudo systemctl restart tienda")
    )

    @Test
    fun everyIncidentHasAnotherWayOut() {
        assertEquals(DailyIncidents.library.map { it.topic }.toSet(), otherRoutes.keys)
        otherRoutes.forEach { (name, route) ->
            val incident = topic(name)
            assertTrue(name, route.none { it in incident.solution && "systemctl" !in it })
            val engine = engineFor(incident)
            route.forEach { engine.execute(it) }
            assertTrue(name, incident.isResolved(engine))
            assertTrue(name, incident.vitals(engine).healthy)
            assertTrue(name, incident.collateral(engine).isEmpty())
        }
    }

    @Test
    fun withoutSudoNothingGetsFixed() {
        // El reporte en bucle es del propio usuario: es el único que se arregla sin sudo
        val ownProcess = "Un reporte en bucle"
        DailyIncidents.library.forEach { incident ->
            listOf(incident.solution, otherRoutes.getValue(incident.topic)).forEach { route ->
                val engine = engineFor(incident)
                route.forEach { command ->
                    val output = engine.execute(command.replace("sudo ", ""))
                    if ("sudo " in command) assertTrue(
                        "$command -> $output",
                        listOf("Permiso denegado", "Operación no permitida", "authentication required").any { it in output }
                    )
                }
                assertEquals(incident.topic, incident.topic == ownProcess, incident.isResolved(engine))
            }
        }
    }

    @Test
    fun timesAndHostAgreeInsideAnIncident() {
        year.forEach { incident ->
            val engine = engineFor(incident)
            val alert = incident.symptom.take(5)
            assertTrue(incident.symptom, engine.execute("top").startsWith("top - $alert:"))
            assertEquals(incident.date, engine.now().toLocalDate())
            val syslog = engine.execute("cat /var/log/syslog").lines()
            assertTrue(syslog.all { it.contains(" linuxsellq ") })
            // Ningún registro es posterior al aviso, y van en orden
            val year = incident.date.year
            val times = (syslog + engine.execute("journalctl -u ${incident.service}").lines()).map {
                val month = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec").indexOf(it.take(3)) + 1
                val stamp = LocalDate.of(year, month, it.substring(4, 6).trim().toInt()).atTime(java.time.LocalTime.parse(it.substring(7, 15)))
                if (stamp.isAfter(engine.now().plusDays(1))) stamp.minusYears(1) else stamp
            }
            assertTrue("${incident.date}: $times", times.all { it.isBefore(engine.now()) })
            val syslogTimes = times.take(syslog.size)
            assertEquals(syslogTimes.sorted(), syslogTimes)
        }
    }

    @Test
    fun theLogQuotesTheCurrentPermissionsAfterAHalfFix() {
        val ssh = topic("Una clave SSH demasiado abierta")
        val engine = engineFor(ssh)
        assertTrue(engine.execute("journalctl -u ssh").contains("Permissions 0666"))
        engine.execute("sudo chmod 644 /etc/ssh/ssh_host_ed25519_key")
        engine.execute("sudo systemctl restart ssh")
        assertTrue(engine.execute("journalctl -u ssh").contains("Permissions 0644"))
        assertFalse(ssh.isResolved(engine))
    }

    @Test
    fun stoppingNginxDoesNotCountAsAFix() {
        val process = first(IncidentKind.RUNAWAY_PROCESS)
        val engine = engineFor(process)
        engine.execute(process.solution.last())
        engine.execute("sudo systemctl stop nginx")
        assertFalse(process.isResolved(engine))
    }

    @Test
    fun reportsUseSingularAndPlural() {
        val one = IncidentReport.of(start, 61, 1, 1, emptyList())
        assertTrue(one.shareText(), one.shareText().contains("1 comando · 💡 1 pista\n"))
        assertEquals("2 pistas", IncidentReport.of(start, 61, 1, 2, emptyList()).hintsText)
        assertEquals("1 día", plural(1, "día", "días"))
        assertEquals("0 días", plural(0, "día", "días"))
        assertEquals("2 h 5 min", IncidentReport.of(start, 7500, 1, 0, emptyList()).duration)
    }
}
