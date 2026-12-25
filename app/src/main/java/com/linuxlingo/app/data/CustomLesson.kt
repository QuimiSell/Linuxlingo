package com.linuxlingo.app.data

import android.content.SharedPreferences
import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Lección escrita por el autor: la app teclea [commands] en una máquina recién encendida. */
data class CustomLesson(val id: String, val title: String, val commands: List<String>) {
    /** Los comandos tal como se editan, uno por línea. */
    val script: String get() = commands.joinToString("\n")

    companion object {
        /** Programas cuya salida es un ejemplo fijo o aproximado: en un vídeo no reflejarían lo que hace el comando. */
        private val SCRIPTED = setOf(
            "sed", "awk", "tar", "zip", "unzip", "nano", "vim", "vi", "ssh", "scp", "ssh-keygen", "docker", "kubectl",
            "ansible", "ansible-playbook", "apt", "apt-get", "dpkg", "crontab", "logrotate", "iptables", "ufw", "nmap",
            "lsof", "visudo", "bc", "jobs", "fg", "bg", "setenforce", "aureport", "ausearch", "fail2ban-client"
        )

        /** Devuelve null si falta el título o no hay ningún comando. */
        fun of(title: String, script: String, id: String = UUID.randomUUID().toString()): CustomLesson? {
            val name = title.trim()
            val commands = script.lines().map { it.trim() }.filter { it.isNotEmpty() }
            return if (name.isEmpty() || commands.isEmpty()) null else CustomLesson(id, name, commands)
        }

        /** Comandos del guion que la terminal simulada no conoce, para avisar antes de grabar. */
        fun unknownCommands(script: String): List<String> {
            val engine = VirtualLinuxEngine()
            return script.lines().map { it.trim() }.filter { it.isNotEmpty() }
                .filter { engine.execute(it).contains("orden no encontrada") }
        }

        /** Programas del guion que solo muestran una salida de ejemplo. */
        fun scriptedPrograms(script: String): List<String> =
            script.lines().map { it.trim() }.filter { !it.startsWith("#") }
                .flatMap { it.split("|", "&&") }
                .mapNotNull { part -> part.trim().removePrefix("sudo ").trim().substringBefore(' ').takeIf { it in SCRIPTED } }
                .distinct()
    }
}

/** Lecciones propias, guardadas en el almacenamiento local junto al progreso. */
object CustomLessons {
    private const val KEY = "custom_lessons"

    fun load(prefs: SharedPreferences): List<CustomLesson> = decode(prefs.getString(KEY, null).orEmpty())

    /** Añade la lección o sustituye la que tenga el mismo id, sin cambiarla de sitio. */
    fun save(prefs: SharedPreferences, lesson: CustomLesson) = store(prefs, merge(load(prefs), listOf(lesson)))

    fun delete(prefs: SharedPreferences, id: String) = store(prefs, load(prefs).filter { it.id != id })

    fun store(prefs: SharedPreferences, lessons: List<CustomLesson>) {
        prefs.edit().putString(KEY, toJson(lessons).toString()).apply()
    }

    fun merge(current: List<CustomLesson>, incoming: List<CustomLesson>): List<CustomLesson> {
        val byId = incoming.associateBy { it.id }
        return current.map { byId[it.id] ?: it } + incoming.filter { lesson -> current.none { it.id == lesson.id } }
    }

    fun toJson(lessons: List<CustomLesson>): JSONArray = JSONArray().apply {
        lessons.forEach {
            put(JSONObject().put("id", it.id).put("title", it.title).put("commands", JSONArray(it.commands)))
        }
    }

    /** Ignora las entradas dañadas en vez de perderlas todas. */
    fun fromJson(array: JSONArray): List<CustomLesson> = (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        val commands = item.optJSONArray("commands") ?: return@mapNotNull null
        val script = (0 until commands.length()).joinToString("\n") { commands.optString(it) }
        val id = item.optString("id").ifBlank { UUID.randomUUID().toString() }
        CustomLesson.of(item.optString("title"), script, id)
    }.distinctBy { it.id }

    private fun decode(raw: String): List<CustomLesson> =
        if (raw.isBlank()) emptyList() else runCatching { fromJson(JSONArray(raw)) }.getOrDefault(emptyList())
}
