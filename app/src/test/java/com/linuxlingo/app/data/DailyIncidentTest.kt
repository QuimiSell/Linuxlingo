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
        val path = disk.solution.first { it.startsWith("rm ") }.removePrefix("rm ")
        val engine = engineFor(disk)
        assertTrue(engine.execute("find / -size +1G").lines().contains(path))
        assertTrue(engine.execute("du -sh /*").contains("G\t"))
        assertTrue(engine.execute("journalctl -u postgresql").contains("No space left"))
    }

    @Test
    fun restartingBeforeFixingTheCauseDoesNotHelp() {
        year.filter { it.kind != IncidentKind.RUNAWAY_PROCESS }.take(12).forEach { incident ->
            val engine = engineFor(incident)
            assertTrue(engine.execute("systemctl restart ${incident.service}").contains("failed"))
            assertFalse(incident.isResolved(engine))
        }
    }

    @Test
    fun alternativeFixesAreAccepted() {
        val disk = first(IncidentKind.DISK_FULL)
        val path = disk.solution.first { it.startsWith("rm ") }.removePrefix("rm ")
        listOf("truncate -s 0 $path", "> $path", "echo '' > $path").forEach { fix ->
            val engine = engineFor(disk)
            engine.execute(fix)
            engine.execute("systemctl restart postgresql")
            assertTrue(fix, disk.isResolved(engine))
        }

        val ssh = withService("ssh", "Nadie puede entrar")
        val engine = engineFor(ssh)
        engine.execute("chmod go-rwx /etc/ssh/ssh_host_ed25519_key && systemctl restart ssh")
        assertTrue(ssh.isResolved(engine))
    }

    @Test
    fun movingOrGrowingTheFileDoesNotFreeSpace() {
        val disk = first(IncidentKind.DISK_FULL)
        val path = disk.solution.first { it.startsWith("rm ") }.removePrefix("rm ")
        val engine = engineFor(disk)
        engine.execute("echo hola >> $path")
        assertFalse(disk.isResolved(engine))
        engine.execute("mv $path /home/usuario/copia.log")
        engine.execute("systemctl restart postgresql")
        assertFalse(disk.isResolved(engine))
    }

    @Test
    fun carelessFixesCountAsCollateralDamage() {
        val process = first(IncidentKind.RUNAWAY_PROCESS)
        var engine = engineFor(process)
        engine.execute("pkill postgres")
        engine.execute(process.solution.last())
        assertTrue(process.isResolved(engine))
        assertEquals(1, process.collateral(engine).size)

        val shop = withService("tienda", "La tienda no arranca")
        engine = engineFor(shop)
        val path = shop.solution.first { it.startsWith("ls -l") }.removePrefix("ls -l ")
        engine.execute("chmod 777 $path")
        engine.execute("systemctl restart tienda")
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
}
