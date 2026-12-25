package com.linuxlingo.app.engine.terminal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/** Qué puede hacer 'usuario' por su cuenta, qué necesita sudo y que cada comando haga lo que dice. */
class PrivilegesTest {
    private val engine = VirtualLinuxEngine()

    private fun run(command: String) = engine.execute(command)
    private fun node(path: String) = engine.fs.findNode(path)
    private fun text(path: String) = (node(path) as VirtualFile).content

    private fun assertDenied(command: String, reason: String = "Permiso denegado") {
        val output = run(command)
        assertTrue("$command -> $output", output.contains(reason))
        assertTrue(command, engine.lastCommandFailed || output.lines().size > 1)
    }

    @Test
    fun systemFilesCannotBeWrittenWithoutSudo() {
        val hosts = text("/etc/hosts")
        listOf(
            "echo x > /etc/hosts", "echo x >> /etc/hosts", "echo x | tee /etc/hosts", "truncate -s 0 /etc/hosts",
            "cp notas.txt /etc/hosts", "mv /etc/hosts .", "mv notas.txt /etc/hosts", "rm /etc/hosts", "rm -f /etc/hosts",
            "rm -rf /etc", "touch /etc/nuevo", "echo x > /etc/nuevo", "cp notas.txt /etc", "mkdir /etc/carpeta", "mkdir -p /opt/a/b",
            "touch /etc/hosts", "gzip /etc/hosts", "tar -cf /etc/copia.tar notas.txt", "ln notas.txt /etc/enlace"
        ).forEach { assertDenied(it) }
        assertEquals(hosts, text("/etc/hosts"))
        assertNull(node("/etc/nuevo"))
        assertNotNull(node("/home/usuario/notas.txt"))
        assertNotNull(node("/etc/ssh/sshd_config"))

        assertEquals("", run("sudo rm /etc/hosts"))
        assertNull(node("/etc/hosts"))
    }

    @Test
    fun redirectionRunsAsTheUserEvenWithSudo() {
        val before = text("/etc/hosts")
        assertEquals("bash: /etc/hosts: Permiso denegado", run("sudo echo 'x' > /etc/hosts"))
        assertEquals(before, text("/etc/hosts"))
        assertEquals("10.0.0.5 web", run("echo '10.0.0.5 web' | sudo tee -a /etc/hosts"))
        assertEquals(before + "10.0.0.5 web\n", text("/etc/hosts"))
    }

    @Test
    fun deletingDependsOnTheDirectoryNotTheFile() {
        run("sudo touch /home/usuario/de_root.txt")
        assertEquals("root", node("/home/usuario/de_root.txt")!!.owner)
        assertDenied("echo x > de_root.txt")
        assertEquals("", run("rm de_root.txt"))
        assertNull(node("/home/usuario/de_root.txt"))
    }

    @Test
    fun tmpIsWorldWritableButSticky() {
        assertEquals("", run("touch /tmp/mio"))
        run("sudo touch /tmp/suyo")
        assertDenied("rm /tmp/suyo", "Operación no permitida")
        assertDenied("mv /tmp/suyo /tmp/otro", "Operación no permitida")
        assertEquals("", run("rm /tmp/mio"))
        assertEquals("", run("sudo rm /tmp/suyo"))
        assertTrue(run("ls -ld /tmp").startsWith("drwxrwxrwt"))
    }

    @Test
    fun privateFilesAreOnlyReadWithSudo() {
        listOf("cat", "head", "tail", "wc -l", "grep root", "sort", "less").forEach { assertDenied("$it /etc/shadow") }
        assertDenied("cp /etc/shadow copia")
        assertNull(node("/home/usuario/copia"))
        assertTrue(run("sudo cat /etc/shadow").startsWith("root:"))
        assertDenied("ls /root")
        assertDenied("cd /root")
        // 'usuario' pertenece a adm, que sí lee los registros
        assertTrue(run("cat /var/log/auth.log").contains("sshd"))
    }

    @Test
    fun errorsDoNotTravelThroughPipesOrFiles() {
        assertEquals("cat: /etc/shadow: Permiso denegado\n0", run("cat /etc/shadow | wc -l"))
        assertEquals("cat: /etc/shadow: Permiso denegado", run("cat /etc/shadow > salida.txt"))
        assertEquals("", text("/home/usuario/salida.txt"))
        assertEquals("", run("cat /etc/shadow 2>/dev/null"))
        run("cat /etc/shadow > todo.txt 2>&1")
        assertEquals("cat: /etc/shadow: Permiso denegado\n", text("/home/usuario/todo.txt"))
        assertFalse(run("rm /etc/hosts && echo borrado").contains("borrado"))
        assertEquals("a > b", run("echo 'a > b'"))
        // '<<<' no abre un archivo
        assertFalse(run("bc <<< '2 * 5'").contains("No existe"))
    }

    @Test
    fun onlyTheOwnerChangesModesAndOnlyRootGivesFilesAway() {
        assertDenied("chmod 777 /etc/hosts", "Operación no permitida")
        assertDenied("chown usuario /etc/hosts", "Operación no permitida")
        assertDenied("chown root notas.txt", "Operación no permitida")
        assertDenied("chgrp www-data notas.txt", "Operación no permitida")
        assertEquals("", run("chgrp adm notas.txt"))
        assertEquals("adm", node("/home/usuario/notas.txt")!!.group)
        assertEquals("", run("sudo chown :www-data notas.txt"))
        assertEquals("usuario", node("/home/usuario/notas.txt")!!.owner)
        assertEquals("www-data", node("/home/usuario/notas.txt")!!.group)
        assertEquals("chown: usuario inválido: 'nadie'", run("sudo chown nadie notas.txt"))
        run("sudo chown -R www-data: proyectos")
        val script = node("/home/usuario/proyectos/app.py")!!
        assertEquals("www-data" to "www-data", script.owner to script.group)
    }

    @Test
    fun signalsRespectTheOwnerAndZeroOnlyAsks() {
        assertDenied("kill 620", "Operación no permitida")
        assertDenied("pkill nginx", "Operación no permitida")
        assertDenied("kill -0 620", "Operación no permitida")
        assertNotNull(engine.processTable.findByPid(620))

        assertEquals("", run("sudo kill -0 620"))
        assertNotNull(engine.processTable.findByPid(620))
        assertTrue(run("kill -0 9999").contains("No existe el proceso"))
        assertEquals("", run("sudo kill -HUP 620"))
        assertNotNull(engine.processTable.findByPid(620))
        assertEquals("", run("sudo pkill nginx"))
        assertNull(engine.processTable.findByPid(620))
        assertFalse(run("systemctl status nginx").contains("running"))
    }

    @Test
    fun servicesChangeStateOnlyWithSudo() {
        assertDenied("systemctl stop nginx", "Interactive authentication required")
        assertEquals("active", run("systemctl is-active nginx"))
        assertEquals("", run("sudo systemctl stop nginx"))
        assertEquals("inactive", run("systemctl is-active nginx"))
        assertFalse(run("ps aux").contains("nginx"))
        assertEquals("", run("sudo systemctl start nginx"))
        assertEquals("active", run("systemctl is-active nginx"))
        assertTrue(run("ps aux").contains("nginx: worker"))
    }

    @Test
    fun sudoLastsOneCommand() {
        assertEquals("root", run("sudo whoami"))
        assertEquals("usuario", run("whoami"))
        assertEquals("www-data", run("sudo -u www-data whoami"))
        assertDenied("sudo touch /etc/a && touch /etc/b")
        assertNotNull(node("/etc/a"))
        assertNull(node("/etc/b"))
        assertEquals("usuario@linuxsellq:~$", engine.getPrompt())
    }

    @Test
    fun gzipReplacesTheFileAndGunzipRestoresIt() {
        val original = text("/home/usuario/notas.txt")
        assertEquals("", run("gzip notas.txt"))
        assertNull(node("/home/usuario/notas.txt"))
        assertFalse(run("cat notas.txt.gz").contains("Bienvenido"))
        run("cp notas.txt.gz copia.gz")
        assertEquals("", run("gunzip notas.txt.gz"))
        assertEquals(original, text("/home/usuario/notas.txt"))
        assertNull(node("/home/usuario/notas.txt.gz"))
        run("gzip -dk copia.gz")
        assertEquals(original, text("/home/usuario/copia"))
        assertNotNull(node("/home/usuario/copia.gz"))
        assertTrue(run("gzip fantasma").contains("No existe"))
        assertTrue(run("gunzip readme.txt").contains("sufijo desconocido"))
    }

    @Test
    fun statShowsTheRealPermissions() {
        run("chmod 640 notas.txt")
        assertTrue(run("stat notas.txt").contains("(0640/-rw-r-----)  Uid: ( 1000/ usuario)"))
        assertTrue(run("stat /etc/shadow").contains("(0600/-rw-------)  Uid: (    0/    root)"))
        assertEquals("1777 root", run("stat -c '%a %U' /tmp"))
        assertTrue(run("stat fantasma").contains("No existe"))
    }

    @Test
    fun touchingAnExistingFileKeepsItsContent() {
        val before = text("/home/usuario/notas.txt")
        run("touch notas.txt")
        assertEquals(before, text("/home/usuario/notas.txt"))
    }

    @Test
    fun copiesBelongToWhoeverCopiesAndDoNotOverwriteSources() {
        run("cp /etc/hosts .")
        assertEquals("usuario", node("/home/usuario/hosts")!!.owner)
        run("cp notas.txt readme.txt Documentos")
        assertEquals(text("/home/usuario/notas.txt"), text("/home/usuario/Documentos/notas.txt"))
        assertNotNull(node("/home/usuario/Documentos/readme.txt"))
        run("cp -r proyectos copia")
        assertEquals(text("/home/usuario/proyectos/app.py"), text("/home/usuario/copia/app.py"))
        assertTrue(run("cp -r proyectos proyectos").contains("sí mismo"))
        assertTrue(run("mv notas.txt notas.txt").contains("mismo archivo"))
    }

    @Test
    fun everyClockAgreesAndTheHostHasOneName() {
        engine.reset(LocalDateTime.of(2026, 12, 4, 3, 14, 0))
        assertTrue(run("top").startsWith("top - 03:14:"))
        assertTrue(run("date").startsWith("Fri Dec 04 03:14:"))
        assertTrue(run("uptime").contains("03:14:") && run("uptime").contains("up 19:14"))
        assertTrue(run("cat /var/log/syslog").lines().all { it.startsWith("Dec  3 ") && it.contains(" linuxsellq ") })
        assertTrue(run("journalctl").lines().all { it.startsWith("Dec  3 ") })
        run("touch nuevo")
        assertTrue(run("ls -l nuevo").contains("Dec  4 03:14"))
        run("sudo systemctl restart nginx")
        assertTrue(run("journalctl -u nginx").lines().last().startsWith("Dec  4 03:14:"))
        assertFalse(run("sudo grep linuxlingo /etc/hosts").contains("linuxlingo"))
        assertTrue(run("cat /etc/hosts").contains("linuxsellq"))
    }
}
