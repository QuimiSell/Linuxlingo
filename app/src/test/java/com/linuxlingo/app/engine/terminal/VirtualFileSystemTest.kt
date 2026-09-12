package com.linuxlingo.app.engine.terminal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VirtualFileSystemTest {

    private lateinit var fs: VirtualFileSystem

    @Before
    fun setUp() {
        fs = VirtualFileSystem()
    }

    @Test
    fun testStandardHierarchyCreated() {
        assertNotNull(fs.findNode("/etc"))
        assertNotNull(fs.findNode("/etc/passwd"))
        assertNotNull(fs.findNode("/home/usuario"))
        assertNotNull(fs.findNode("/home/usuario/.bashrc"))
        assertNotNull(fs.findNode("/var/log/syslog"))
    }

    @Test
    fun testFilePermissionsFormatting() {
        val etcPasswd = fs.findNode("/etc/passwd")
        assertNotNull(etcPasswd)
        // 0644 octal -> -rw-r--r--
        assertEquals("-rw-r--r--", etcPasswd!!.formatPermissions())

        val home = fs.findNode("/home/usuario")
        assertNotNull(home)
        // 0755 octal directory -> drwxr-xr-x
        assertEquals("drwxr-xr-x", home!!.formatPermissions())
    }

    @Test
    fun testPathResolution() {
        val home = fs.findNode("/home/usuario") as VirtualDirectory
        val docs = fs.findNode("Documentos", home)
        assertNotNull(docs)
        assertTrue(docs!!.isDirectory)

        // Test relative traversal with ..
        val parent = fs.findNode("..", home)
        assertEquals("/home", fs.pathToNode(parent!!))
    }

    @Test
    fun testCreateAndRemoveNode() {
        val home = fs.findNode("/home/usuario") as VirtualDirectory
        fs.touch(home, "test_file.txt", "Contenido de prueba")

        val file = fs.findNode("/home/usuario/test_file.txt")
        assertNotNull(file)
        assertEquals("Contenido de prueba", (file as VirtualFile).content)

        val result = fs.removeNode("test_file.txt", home)
        assertTrue(result.isSuccess)
        assertEquals(null, fs.findNode("/home/usuario/test_file.txt"))
    }
}
