package com.linuxlingo.app.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CustomLessonTest {
    private val prefs = FakePreferences()
    private val pipes = CustomLesson.of("Tuberías y \"comillas\"", "cat /etc/passwd | wc -l\n\n  echo 'ñandú' > a.txt  ", "a")!!
    private val perms = CustomLesson.of("Permisos", "ls -l\nchmod 600 notas.txt", "b")!!

    @Test
    fun aLessonNeedsTitleAndCommandsAndDropsBlankLines() {
        assertEquals(listOf("cat /etc/passwd | wc -l", "echo 'ñandú' > a.txt"), pipes.commands)
        assertNull(CustomLesson.of("  ", "ls"))
        assertNull(CustomLesson.of("Vacía", " \n \n"))
    }

    @Test
    fun lessonsAreCreatedEditedAndDeleted() {
        assertTrue(CustomLessons.load(prefs).isEmpty())
        CustomLessons.save(prefs, pipes)
        CustomLessons.save(prefs, perms)
        assertEquals(listOf(pipes, perms), CustomLessons.load(prefs))

        val edited = pipes.copy(title = "Tuberías", commands = listOf("ls | wc -l"))
        CustomLessons.save(prefs, edited)
        assertEquals(listOf(edited, perms), CustomLessons.load(prefs))

        CustomLessons.delete(prefs, "a")
        assertEquals(listOf(perms), CustomLessons.load(prefs))
    }

    @Test
    fun backupCarriesTheLessonsToAnotherDevice() {
        prefs.edit().putInt("xp", 120).apply()
        CustomLessons.save(prefs, pipes)
        CustomLessons.save(prefs, perms)
        val other = FakePreferences()
        assertTrue(ProgressBackup.importFromJson(other, ProgressBackup.exportToJson(prefs)))
        assertEquals(listOf(pipes, perms), CustomLessons.load(other))
        assertEquals(120, other.getInt("xp", 0))
    }

    @Test
    fun importingNeverLosesLocalLessons() {
        CustomLessons.save(prefs, pipes)
        val backup = ProgressBackup.exportToJson(prefs)
        CustomLessons.save(prefs, perms)
        assertTrue(ProgressBackup.importFromJson(prefs, backup))
        assertEquals(listOf(pipes, perms), CustomLessons.load(prefs))

        // Un respaldo anterior a esta función no trae la clave
        val old = JSONObject(backup).apply { remove("customLessons") }.toString()
        assertTrue(ProgressBackup.importFromJson(prefs, old))
        assertEquals(listOf(pipes, perms), CustomLessons.load(prefs))
        assertTrue(ProgressBackup.importFromJson(FakePreferences(), "{\"xp\": 5}"))
    }

    @Test
    fun damagedEntriesDoNotTakeTheRestWithThem() {
        val json = """{"xp":1,"customLessons":[7,{"id":"x"},{"id":"y","title":"Buena","commands":["ls"]}]}"""
        assertTrue(ProgressBackup.importFromJson(prefs, json))
        assertEquals(listOf("Buena"), CustomLessons.load(prefs).map { it.title })
        prefs.edit().putString("custom_lessons", "no es json").apply()
        assertTrue(CustomLessons.load(prefs).isEmpty())
    }

    @Test
    fun warnsAboutCommandsTheTerminalDoesNotKnow() {
        assertEquals(listOf("lz foo", "sudo emerge vim"), CustomLesson.unknownCommands("ls\nlz foo\n# nota\ncat nada\nsudo emerge vim"))
    }

    @Test
    fun warnsAboutProgramsThatOnlyShowSampleOutput() {
        val script = "ls -l\ncat notas.txt | sed 's/a/b/'\nsudo apt update && df -h\n# tar no cuenta\necho sed"
        assertEquals(listOf("sed", "apt"), CustomLesson.scriptedPrograms(script))
    }

    @Test
    fun typingSpeedsVaryButKeepTheirOrder() {
        fun total(speed: TypingSpeed) = "sudo systemctl restart nginx".sumOf { speed.delayAfter(it, Random(7)) }
        assertTrue(total(TypingSpeed.SLOW) > total(TypingSpeed.NORMAL))
        assertTrue(total(TypingSpeed.NORMAL) > total(TypingSpeed.FAST))
        val random = Random(1)
        assertFalse(List(20) { TypingSpeed.NORMAL.delayAfter('a', random) }.distinct().size == 1)
        assertEquals(TypingSpeed.NORMAL, TypingSpeed.fromName("otra"))
        assertEquals(TypingSpeed.FAST, TypingSpeed.fromName("FAST"))
    }
}
