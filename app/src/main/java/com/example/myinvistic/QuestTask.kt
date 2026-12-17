package com.example.myinvistic

import org.json.JSONObject

data class QuestTask(
    val id: String,
    val title: String,
    val xp: Int,
    val isCustom: Boolean = false,
    val aiReason: String? = null
) {
    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id)
            put("title", title)
            put("xp", xp)
            put("isCustom", isCustom)
            put("aiReason", aiReason ?: "")
        }
    }

    companion object {
        fun fromJson(json: JSONObject): QuestTask {
            return QuestTask(
                id = json.optString("id", ""),
                title = json.optString("title", ""),
                xp = json.optInt("xp", 30),
                isCustom = json.optBoolean("isCustom", false),
                aiReason = json.optString("aiReason", "").ifEmpty { null }
            )
        }

        fun getDefaultTasks(): List<QuestTask> {
            return listOf(
                QuestTask("task_default_1", "Пробігти 3 км", 30, isCustom = false),
                QuestTask("task_default_2", "Віджатися 10 разів", 50, isCustom = false),
                QuestTask("task_default_3", "Приготувати їжу", 100, isCustom = false)
            )
        }
    }
}
