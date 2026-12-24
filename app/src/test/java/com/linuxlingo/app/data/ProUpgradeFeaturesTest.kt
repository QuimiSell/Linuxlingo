package com.linuxlingo.app.data

import com.linuxlingo.app.ui.util.computeWindowInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProUpgradeFeaturesTest {

    @Test
    fun testCommandAnatomyParsesSudoAndFlagsAndPipes() {
        val sudoTokens = CommandAnatomyParser.parse("sudo apt update")
        assertEquals(3, sudoTokens.size)
        assertEquals(TokenRole.PRIVILEGE, sudoTokens[0].role)
        assertEquals(TokenRole.COMMAND, sudoTokens[1].role)
        assertEquals(TokenRole.PATH_OR_ARG, sudoTokens[2].role)

        val pipeTokens = CommandAnatomyParser.parse("cat /etc/os-release | grep PRETTY_NAME")
        assertEquals(5, pipeTokens.size)
        assertEquals(TokenRole.COMMAND, pipeTokens[0].role)
        assertEquals(TokenRole.PATH_OR_ARG, pipeTokens[1].role)
        assertEquals(TokenRole.OPERATOR, pipeTokens[2].role)
        assertEquals(TokenRole.COMMAND, pipeTokens[3].role)

        val chmodTokens = CommandAnatomyParser.parse("chmod 600 ~/.ssh/id_rsa")
        assertEquals(3, chmodTokens.size)
        assertEquals(TokenRole.COMMAND, chmodTokens[0].role)
        assertEquals(TokenRole.FLAG, chmodTokens[1].role)
        assertEquals(TokenRole.PATH_OR_ARG, chmodTokens[2].role)
    }

    @Test
    fun testExpressSessionKeepsRegularLessonsWithinThreeMinuteBudget() {
        val regularLessons = CourseData.getAllLessons().filter { it.type == LessonType.REGULAR }
        assertTrue(regularLessons.isNotEmpty())

        regularLessons.forEach { lesson ->
            val express = InteractiveLessonEngine.buildExpressSession(lesson)
            assertTrue(
                "Express session for ${lesson.id} should be <= 9 steps (was ${express.questions.size})",
                express.questions.size <= 9
            )
            assertTrue(
                "Express session for ${lesson.id} should preserve theory",
                express.questions.any { it.type == QuestionType.THEORY }
            )
            assertTrue(
                "Express session for ${lesson.id} should include interactive exercises",
                express.questions.any { it.type != QuestionType.THEORY }
            )
        }
    }

    @Test
    fun testExpressSessionKeepsCheckpointsFullLength() {
        val checkpoint = CourseData.getAllLessons().first { it.type == LessonType.CHECKPOINT }
        val enhanced = InteractiveLessonEngine.enhanceLesson(checkpoint)
        val express = InteractiveLessonEngine.buildExpressSession(checkpoint)
        assertEquals(enhanced.questions.size, express.questions.size)
    }

    @Test
    fun testExtractKeyCommandsFindsLessonCommands() {
        val lesson = CourseData.getLessonById("basic_intro_1")!!
        val commands = InteractiveLessonEngine.extractKeyCommands(lesson)
        assertTrue("Expected key commands for basic_intro_1", commands.isNotEmpty())
        assertTrue("Should cap key commands at 4", commands.size <= 4)
    }

    @Test
    fun testVerticalTabletScalingAndTikTokSafeCorridor() {
        // 10-inch portrait tablet (10:16)
        val tab10 = computeWindowInfo(screenWidthDp = 800, screenHeightDp = 1280)
        assertTrue(tab10.isTabletPortrait)
        assertFalse("Portrait tablet should use centered bottom bar, not left rail", tab10.useNavigationRail)
        assertTrue("Portrait tablet should scale UI up for readability", tab10.uiScale >= 1.25f)
        val rawWidth10 = tab10.contentMaxWidth.value * tab10.uiScale
        val nineSixteenWidth10 = 1280f * 9f / 16f // 720dp
        assertTrue(
            "Centered width ($rawWidth10) must stay safely inside 9:16 crop ($nineSixteenWidth10)",
            rawWidth10 < nineSixteenWidth10
        )

        // 4:3 portrait tablet (heavy TikTok side crop)
        val tab43 = computeWindowInfo(screenWidthDp = 768, screenHeightDp = 1024)
        assertTrue(tab43.isTabletPortrait)
        assertFalse(tab43.useNavigationRail)
        val rawWidth43 = tab43.contentMaxWidth.value * tab43.uiScale
        val nineSixteenWidth43 = 1024f * 9f / 16f // 576dp
        assertTrue(
            "Centered width ($rawWidth43) must stay safely inside 9:16 crop ($nineSixteenWidth43)",
            rawWidth43 < nineSixteenWidth43
        )

        // Landscape tablet keeps NavigationRail
        val tabLand = computeWindowInfo(screenWidthDp = 1280, screenHeightDp = 800)
        assertTrue(tabLand.isTabletLandscape)
        assertTrue(tabLand.useNavigationRail)

        // Portrait phone stays 1.0x with subtle safe side buffer
        val phone = computeWindowInfo(screenWidthDp = 411, screenHeightDp = 915)
        assertFalse(phone.isTablet)
        assertEquals(1.0f, phone.uiScale, 0.001f)
        assertTrue(phone.contentMaxWidth.value < 411f)
    }

    @Test
    fun testVirtualLinuxEngineSupportsModules2Through16Commands() {
        val commands = listOf(
            "find / -name notas.txt 2>/dev/null",
            "pwd\nls\ncd /var/log",
            "export APP_ENV=production && env | grep APP_ENV",
            "lspci",
            "lsusb",
            "lshw",
            "du -sh .",
            "dpkg -l",
            "wget https://example.com/app.tar.gz",
            "dig linux.org +short",
            "ssh usuario@servidor",
            "scp notas.txt usuario@servidor:/tmp/",
            "alias ll='ls -la'",
            "echo -e 'b\na\na' | sort | uniq",
            "echo hola | tee salida.txt",
            "gzip notas.txt",
            "zip backup.zip notas.txt",
            "unzip backup.zip",
            "rmdir vacia",
            "rm -rf /",
            "tac notas.txt"
        )
        commands.forEach { cmd ->
            val out = TerminalSimulator.runCommand(cmd, "dir:/home/usuario/vacia")
            assertFalse(
                "Command '$cmd' should be supported in VirtualLinuxEngine (got: $out)",
                out.contains("orden no encontrada")
            )
        }
        assertTrue(TerminalSimulator.runCommand("rm -rf /").contains("preserve-root"))
    }

    @Test
    fun testModule2AndModule3QualityAndContextAudit() {
        val m2AndM3Ids = listOf(
            "basic_nav_1", "basic_nav_2", "basic_nav_3", "basic_nav_4",
            "basic_nav_5", "basic_nav_6", "basic_nav_7", "basic_nav_8",
            "basic_file_ops_1", "basic_file_ops_2", "basic_file_ops_3",
            "basic_file_ops_4", "basic_file_ops_5", "basic_file_ops_6", "basic_file_ops_7"
        )

        m2AndM3Ids.forEach { id ->
            val raw = CourseData.getLessonById(id)!!
            val enhanced = InteractiveLessonEngine.enhanceLesson(raw)

            // Verify all theory snippets run cleanly without unknown-command errors
            enhanced.questions.filter { it.type == QuestionType.THEORY && it.theoryCode.isNotBlank() }.forEach { t ->
                val out = TerminalSimulator.runCommand(t.theoryCode, t.simulationContext)
                assertFalse(
                    "Theory snippet '${t.theoryCode}' in $id failed with unknown command: $out",
                    out.contains("orden no encontrada")
                )
            }
        }

        // Verify the previously ambiguous find 2>/dev/null question now states file & path explicitly
        val nav7 = CourseData.getLessonById("basic_nav_7")!!
        val devNullQ = nav7.questions.first { q -> q.acceptedCommands.any { it.contains("2>/dev/null") } }
        assertTrue("Prompt must mention notas.txt", devNullQ.text.contains("notas.txt"))
        assertTrue("Prompt must mention /dev/null", devNullQ.text.contains("/dev/null"))
    }

    @Test
    fun testNoFillFlagLeaksAnswerAsPrefixAcrossAll140Lessons() {
        CourseData.getAllLessons().forEach { lesson ->
            lesson.questions.filter { it.type == QuestionType.FILL_FLAG }.forEach { q ->
                val expected = q.acceptedCommands.firstOrNull()?.trim().orEmpty()
                val prefix = q.fillFlagPrefix.trim()
                if (expected.isNotBlank() && prefix.isNotBlank()) {
                    assertFalse(
                        "FILL_FLAG in ${lesson.id} ('${q.text}') leaks answer '$expected' as prefix '$prefix'",
                        prefix.equals(expected, ignoreCase = true) || prefix.endsWith(expected)
                    )
                }
            }
        }
    }

    @Test
    fun testAllCommandsBecomeTactileBlocksWithQuotedTokensPreserved() {
        val nav7 = CourseData.getLessonById("basic_nav_7")!!
        val enhanced = InteractiveLessonEngine.enhanceLesson(nav7)
        val remainingTyped = enhanced.questions.filter { it.type == QuestionType.TYPE_COMMAND }
        assertEquals("All standard commands in basic_nav_7 should convert to tactile blocks", 0, remainingTyped.size)

        val quotedTokens = InteractiveLessonEngine.tokenizeCommand("grep -c \"HTTP/1.1 200\" access.log")
        assertEquals(listOf("grep", "-c", "\"HTTP/1.1 200\"", "access.log"), quotedTokens)

        // Verify FILL_FLAG generates 4 tactile choices including the right answer
        val flagQ = nav7.questions.first { it.type == QuestionType.FILL_FLAG }
        val choices = InteractiveLessonEngine.generateFlagChoices(flagQ)
        assertEquals(4, choices.size)
        assertTrue(choices.contains(flagQ.acceptedCommands.first()))
    }
}
