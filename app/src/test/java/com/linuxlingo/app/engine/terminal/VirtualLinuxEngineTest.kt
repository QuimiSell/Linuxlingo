package com.linuxlingo.app.engine.terminal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VirtualLinuxEngineTest {

    private lateinit var engine: VirtualLinuxEngine

    @Before
    fun setUp() {
        engine = VirtualLinuxEngine()
    }

    @Test
    fun testNavigationAndPwd() {
        assertEquals("/home/usuario", engine.getCurrentPath())
        assertEquals("", engine.execute("cd Documentos"))
        assertEquals("/home/usuario/Documentos", engine.getCurrentPath())
        assertEquals("", engine.execute("cd .."))
        assertEquals("/home/usuario", engine.getCurrentPath())
        assertEquals("", engine.execute("cd /etc"))
        assertEquals("/etc", engine.getCurrentPath())
        assertEquals("", engine.execute("cd -"))
        assertEquals("/home/usuario", engine.getCurrentPath())
    }

    @Test
    fun testFileRedirectionAndPipes() {
        // Test output redirection >
        engine.execute("echo 'linea alfa' > test.txt")
        var catOutput = engine.execute("cat test.txt")
        assertTrue(catOutput.contains("linea alfa"))

        // Test append redirection >>
        engine.execute("echo 'linea beta' >> test.txt")
        catOutput = engine.execute("cat test.txt")
        assertTrue(catOutput.contains("linea alfa"))
        assertTrue(catOutput.contains("linea beta"))

        // Test pipe | with grep
        val grepOutput = engine.execute("cat test.txt | grep beta")
        assertEquals("linea beta", grepOutput.trim())

        // Test pipe | with wc -l
        val wcOutput = engine.execute("cat test.txt | wc -l")
        assertEquals("2", wcOutput.trim())
    }

    @Test
    fun testProcessManagement() {
        val psOutput = engine.execute("ps aux")
        assertTrue(psOutput.contains("nginx"))
        assertTrue(psOutput.contains("rsyslogd"))

        // Kill unkillable protected process fails gracefully
        val killInit = engine.execute("kill -9 1")
        assertTrue(killInit.contains("Operation not permitted"))

        // Kill allowed process
        val killNginx = engine.execute("kill -9 620")
        assertEquals("", killNginx)
        val afterKill = engine.execute("ps aux")
        assertFalse(afterKill.contains("nginx: master process"))
    }

    @Test
    fun testChmod() {
        engine.execute("touch script.sh")
        val beforeLs = engine.execute("ls -l script.sh")
        assertTrue(beforeLs.contains("-rw-r--r--"))

        engine.execute("chmod +x script.sh")
        val afterLs = engine.execute("ls -l script.sh")
        assertTrue(afterLs.contains("-rwxr-xr-x"))

        engine.execute("chmod 600 script.sh")
        val octalLs = engine.execute("ls -l script.sh")
        assertTrue(octalLs.contains("-rw-------"))
    }

    @Test
    fun testAutocompletion() {
        val cmdSuggestions = engine.getCompletions("ch")
        assertTrue(cmdSuggestions.contains("chmod"))
        assertTrue(cmdSuggestions.contains("chown"))

        val fileSuggestions = engine.getCompletions("cat no")
        assertTrue(fileSuggestions.contains("notas.txt"))
    }

    @Test
    fun testManAndTldr() {
        val manGrep = engine.execute("man grep")
        assertTrue(manGrep.contains("NOMBRE"))
        assertTrue(manGrep.contains("grep - busca patrones"))

        val tldrLs = engine.execute("tldr ls")
        assertTrue(tldrLs.contains("TLDR"))
    }
}
