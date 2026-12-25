package com.linuxlingo.app.data

import android.content.SharedPreferences
import org.json.JSONObject

object ProgressBackup {

    fun exportToJson(prefs: SharedPreferences): String {
        val json = JSONObject()
        json.put("version", 1)
        json.put("exportedAt", System.currentTimeMillis())
        json.put("xp", prefs.getInt("xp", 0))
        json.put("level", prefs.getInt("level", 1))
        json.put("streak", prefs.getInt("streak", 0))
        json.put("hearts", prefs.getInt("hearts", ProgressRepository.MAX_HEARTS))
        json.put("nextHeartRegenMs", prefs.getLong("next_heart_regen_ms", 0L))
        json.put("lastActivityDate", prefs.getString("last_activity_date", "") ?: "")
        json.put("dailyXp", prefs.getInt("daily_xp", 0))
        json.put("dailyXpDate", prefs.getString("daily_xp_date", "") ?: "")
        json.put("perfectLessons", prefs.getInt("perfect_lessons", 0))
        json.put("correctCommands", prefs.getInt("correct_commands", 0))
        json.put("hasCompletedOnboarding", prefs.getBoolean("has_completed_onboarding", false))
        json.put("placementScore", prefs.getInt("placement_score", 0))
        json.put("username", prefs.getString("username", "Linux Learner") ?: "Linux Learner")

        val completed = prefs.getStringSet("completed_lessons", emptySet()) ?: emptySet()
        json.put("completedLessons", org.json.JSONArray(completed.toList()))

        val crowns = prefs.getStringSet("lesson_crowns", emptySet()) ?: emptySet()
        json.put("lessonCrowns", org.json.JSONArray(crowns.toList()))

        val achievements = prefs.getStringSet("achievements", emptySet()) ?: emptySet()
        json.put("achievements", org.json.JSONArray(achievements.toList()))

        val unlocked = prefs.getStringSet("unlocked_levels", setOf(CourseData.LEVEL_BASIC)) ?: setOf(CourseData.LEVEL_BASIC)
        json.put("unlockedLevels", org.json.JSONArray(unlocked.toList()))

        val missions = prefs.getStringSet("completed_missions", emptySet()) ?: emptySet()
        json.put("completedMissions", org.json.JSONArray(missions.toList()))

        json.put("lastIncidentDate", prefs.getString("last_incident_date", "") ?: "")
        json.put("lastIncidentRank", prefs.getString("last_incident_rank", "") ?: "")
        json.put("incidentsSolved", prefs.getInt("incidents_solved", 0))

        json.put("customLessons", CustomLessons.toJson(CustomLessons.load(prefs)))

        return json.toString(2)
    }

    fun importFromJson(prefs: SharedPreferences, jsonString: String): Boolean {
        return try {
            val json = JSONObject(jsonString)
            if (!json.has("xp")) return false
            val editor = prefs.edit()
            editor.putInt("xp", json.optInt("xp", 0))
            editor.putInt("level", json.optInt("level", 1))
            editor.putInt("streak", json.optInt("streak", 0))
            editor.putInt("hearts", json.optInt("hearts", ProgressRepository.MAX_HEARTS).coerceIn(0, ProgressRepository.MAX_HEARTS))
            editor.putLong("next_heart_regen_ms", json.optLong("nextHeartRegenMs", 0L))
            editor.putString("last_activity_date", json.optString("lastActivityDate", ""))
            editor.putInt("daily_xp", json.optInt("dailyXp", 0))
            editor.putString("daily_xp_date", json.optString("dailyXpDate", ""))
            editor.putInt("perfect_lessons", json.optInt("perfectLessons", 0))
            editor.putInt("correct_commands", json.optInt("correctCommands", 0))
            editor.putBoolean("has_completed_onboarding", json.optBoolean("hasCompletedOnboarding", true))
            editor.putInt("placement_score", json.optInt("placementScore", 0))
            editor.putString("username", json.optString("username", "Linux Learner"))

            editor.putStringSet("completed_lessons", jsonArrayToSet(json.optJSONArray("completedLessons")))
            editor.putStringSet("lesson_crowns", jsonArrayToSet(json.optJSONArray("lessonCrowns")))
            editor.putStringSet("achievements", jsonArrayToSet(json.optJSONArray("achievements")))
            editor.putStringSet(
                "unlocked_levels",
                jsonArrayToSet(json.optJSONArray("unlockedLevels")).ifEmpty { setOf(CourseData.LEVEL_BASIC) }
            )
            if (json.has("incidentsSolved")) {
                editor.putString("last_incident_date", json.optString("lastIncidentDate", ""))
                editor.putString("last_incident_rank", json.optString("lastIncidentRank", ""))
                editor.putInt("incidents_solved", json.optInt("incidentsSolved", 0))
            }
            // Los respaldos antiguos no incluían las misiones: en ese caso se conservan las actuales
            if (json.has("completedMissions")) {
                editor.putStringSet("completed_missions", jsonArrayToSet(json.optJSONArray("completedMissions")))
            }
            editor.apply()
            // Se suman a las que ya haya: importar una copia nunca borra una lección escrita después.
            // Los respaldos antiguos no traen ninguna
            json.optJSONArray("customLessons")?.let { array ->
                CustomLessons.store(prefs, CustomLessons.merge(CustomLessons.load(prefs), CustomLessons.fromJson(array)))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun jsonArrayToSet(array: org.json.JSONArray?): Set<String> {
        if (array == null) return emptySet()
        return (0 until array.length()).map { array.getString(it) }.toSet()
    }
}
