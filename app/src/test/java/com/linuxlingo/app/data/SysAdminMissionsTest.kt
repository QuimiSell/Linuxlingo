package com.linuxlingo.app.data

import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SysAdminMissionsTest {

    private lateinit var engine: VirtualLinuxEngine

    @Before
    fun setUp() {
        engine = VirtualLinuxEngine()
    }

    @Test
    fun testNginxLockMission() {
        val mission = SysAdminMissions.getById("mission_nginx_lock")!!
        mission.setup(engine)
        assertFalse(mission.isResolved(engine))

        engine.execute("sudo rm /tmp/nginx.lock")
        assertTrue(mission.isResolved(engine))
    }

    @Test
    fun testRogueMinerMission() {
        val mission = SysAdminMissions.getById("mission_rogue_miner")!!
        mission.setup(engine)
        assertFalse(mission.isResolved(engine))

        // Process 777 exists
        val ps = engine.execute("ps aux")
        assertTrue(ps.contains("xmrig_miner"))

        engine.execute("sudo kill -9 777")
        assertTrue(mission.isResolved(engine))
    }

    @Test
    fun testShadowPermissionsMission() {
        val mission = SysAdminMissions.getById("mission_shadow_permissions")!!
        mission.setup(engine)
        assertFalse(mission.isResolved(engine))

        engine.execute("sudo chmod 600 /etc/shadow")
        assertTrue(mission.isResolved(engine))
    }

    @Test
    fun testMissionsNeedSudoOnlyWhereTheObjectiveSaysSo() {
        val solutions = mapOf(
            "mission_nginx_lock" to "rm /tmp/nginx.lock",
            "mission_disk_full" to "truncate -s 0 /var/log/crash_dump.log",
            "mission_rogue_miner" to "kill -9 777",
            "mission_shadow_permissions" to "chmod 600 /etc/shadow",
            "mission_deploy_script" to "chmod +x proyectos/deploy.sh",
            "mission_hidden_ssh_key" to "rm /tmp/.stolen_key"
        )
        SysAdminMissions.allMissions.forEach { mission ->
            val command = solutions.getValue(mission.id)
            val needsSudo = mission.id != "mission_deploy_script"
            engine.reset()
            mission.setup(engine)
            engine.execute(command)
            assertTrue(mission.id, mission.isResolved(engine) != needsSudo)
            assertTrue(mission.id, "sudo" in mission.objective + mission.hint == needsSudo)
            engine.execute("sudo $command")
            assertTrue(mission.id, mission.isResolved(engine))
        }
    }

    @Test
    fun testAcceptedCourseAnswersNeverShowAPermissionError() {
        CourseData.getAllLessons().forEach { lesson ->
            lesson.questions.filter { it.type == QuestionType.TYPE_COMMAND || it.type == QuestionType.ASSEMBLE_COMMAND }.forEach { question ->
                question.acceptedCommands.forEach { command ->
                    val result = CompositeAnswerEvaluator().evaluate(question, null, command, command.split(" "))
                    assertTrue(command, result.isCorrect)
                    listOf("denegado", "no permitida", "authentication required", "inválido: '").forEach {
                        assertFalse("${lesson.id}: $command -> ${result.terminalOutput}", it in result.terminalOutput)
                    }
                }
            }
        }
    }
}
