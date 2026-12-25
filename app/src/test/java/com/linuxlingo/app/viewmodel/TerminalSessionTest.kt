package com.linuxlingo.app.viewmodel

import com.linuxlingo.app.data.CustomLesson
import com.linuxlingo.app.data.DailyIncidents
import com.linuxlingo.app.data.IncidentAttempt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TerminalSessionTest {
    private val today = DailyIncidents.forDate(LocalDate.of(2026, 12, 24))
    private val session = TerminalSession()

    private fun play(commands: Int, hints: Int) = session.activeIncident!!.let {
        it.commands += commands
        it.hintsUsed += hints
    }

    @Test
    fun leavingAndComingBackKeepsHintsCommandsAndTime() {
        session.startIncident(today)
        val started = session.activeIncident!!.attempt.startedAtMs
        play(commands = 9, hints = 2)
        session.leaveIncident()
        assertNull(session.activeIncident)
        Thread.sleep(5)
        session.startIncident(today)
        assertEquals(IncidentAttempt(today.date.toString(), started, 9, 2), session.activeIncident!!.attempt)
    }

    @Test
    fun missionsTakesAndResetsDoNotEraseTheAttempt() {
        session.startIncident(today)
        play(commands = 4, hints = 3)
        session.startTake(RecordingTake(today))
        session.endTake()
        session.reset()
        session.startIncident(today)
        assertEquals(3, session.activeIncident!!.hintsUsed)
        assertEquals(4, session.activeIncident!!.commands)
    }

    @Test
    fun theAttemptSurvivesClosingTheApp() {
        session.startIncident(today)
        play(commands = 5, hints = 1)
        val saved = IncidentAttempt.decode(session.activeIncident!!.attempt.encode())!!
        val reopened = TerminalSession()
        reopened.startIncident(today, saved)
        assertEquals(saved, reopened.activeIncident!!.attempt)
        assertNull(IncidentAttempt.decode(""))
        assertNull(IncidentAttempt.decode("2026-12-24|x|1|1"))
    }

    @Test
    fun anotherDayOrARepeatStartsFromZero() {
        session.startIncident(today)
        play(commands = 5, hints = 3)
        session.startIncident(DailyIncidents.forDate(today.date.plusDays(1)))
        assertEquals(0, session.activeIncident!!.hintsUsed)
        val solved = IncidentAttempt(today.date.toString(), 1L, 8, 3)
        session.startIncident(today, solved, isRepeat = true)
        assertEquals(0, session.activeIncident!!.hintsUsed)
        assertTrue(session.activeIncident!!.isRepeat)
    }

    @Test
    fun everyTakeStartsOnACleanMachine() {
        val lesson = CustomLesson.of("Archivos", "touch nuevo\nls")!!
        session.engine.execute("touch basura.txt")
        session.engine.execute("export X=1")
        session.startTake(RecordingTake(lesson))
        assertNull(session.engine.fs.findNode("/home/usuario/basura.txt"))
        assertTrue(session.engine.getHistory().isEmpty())
        assertNull(session.activeIncident)

        session.activeTake!!.steps.forEach { session.engine.execute(it) }
        session.activeTake!!.nextStep = 2
        assertNotNull(session.engine.fs.findNode("/home/usuario/nuevo"))
        session.startTake(session.activeTake!!.again())
        assertEquals(0, session.activeTake!!.nextStep)
        assertNull(session.engine.fs.findNode("/home/usuario/nuevo"))
    }

    @Test
    fun anIncidentTakeIsBrokenAgainEachTime() {
        DailyIncidents.library.forEach { incident ->
            repeat(2) {
                session.startTake(RecordingTake(incident))
                assertTrue(!incident.isResolved(session.engine))
                session.activeTake!!.steps.forEach { session.engine.execute(it) }
                assertTrue(incident.topic, incident.isResolved(session.engine))
            }
        }
        session.endTake()
        assertNull(session.activeTake)
        assertTrue(session.engine.isServiceUp("postgresql"))
    }
}
