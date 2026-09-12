package com.linuxlingo.app.data

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val xpBonus: Int = 0
)

object Achievements {
    val all: List<Achievement> = listOf(
        Achievement("first_lesson", "Primer paso", "Completa tu primera lección", "🎯", 10),
        Achievement("streak_3", "En racha", "Mantén una racha de 3 días", "🔥", 15),
        Achievement("streak_7", "Semana Linux", "Racha de 7 días", "🔥", 30),
        Achievement("streak_30", "Maestro constante", "Racha de 30 días", "🏆", 100),
        Achievement("level_5", "Nivel 5", "Alcanza el nivel 5", "⭐", 25),
        Achievement("level_10", "Nivel 10", "Alcanza el nivel 10", "🌟", 50),
        Achievement("basic_done", "Básico completo", "Termina el nivel Básico", "🐧", 50),
        Achievement("inter_done", "Intermedio completo", "Termina el nivel Intermedio", "💻", 75),
        Achievement("advanced_done", "Avanzado completo", "Termina el nivel Avanzado", "🚀", 75),
        Achievement("expert_done", "Experto en seguridad", "Pasa el examen Experto", "🔐", 100),
        Achievement("linux_master", "Linux Master", "Completa TODO el curso", "👑", 200),
        Achievement("crowns_10", "Coleccionista", "Obtén 3 coronas en 10 lecciones", "👑", 40),
        Achievement("commands_25", "Terminal pro", "25 comandos correctos", "⌨️", 30),
        Achievement("commands_75", "Hacker ético", "75 comandos correctos", "🛡️", 50),
        Achievement("daily_goal", "Meta del día", "Completa tu meta diaria de XP", "✅", 10),
        Achievement("checkpoint_1", "Graduado básico", "Pasa el examen Básico", "🎓", 25),
        Achievement("checkpoint_2", "Graduado intermedio", "Pasa el examen Intermedio", "🎓", 50),
        Achievement("checkpoint_3", "Graduado avanzado", "Pasa el examen Avanzado", "🎓", 75),
        Achievement("perfect_5", "Perfeccionista", "5 lecciones con 100% de aciertos", "💯", 35),
        Achievement("mission_first", "Bombero Novato", "Resuelve tu primer incidente SysAdmin", "🚨", 30),
        Achievement("missions_3", "Admin de Sistemas", "Resuelve 3 incidentes de servidor", "🚒", 60),
        Achievement("missions_all", "Hacker Legendario", "Supera todas las misiones de rescate", "🛡️", 120)
    )

    fun byId(id: String): Achievement? = all.find { it.id == id }
}
