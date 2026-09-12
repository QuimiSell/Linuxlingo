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

        engine.execute("rm /tmp/nginx.lock")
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

        engine.execute("kill -9 777")
        assertTrue(mission.isResolved(engine))
    }

    @Test
    fun testShadowPermissionsMission() {
        val mission = SysAdminMissions.getById("mission_shadow_permissions")!!
        mission.setup(engine)
        assertFalse(mission.isResolved(engine))

        engine.execute("chmod 600 /etc/shadow")
        assertTrue(mission.isResolved(engine))
    }
}
