package com.example.myinvistic

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

object ProgressManager {

    private const val PREF_NAME = "HabitQuestData"
    private const val LEGACY_KEY_LEVEL = "LEVEL"
    private const val LEGACY_KEY_XP = "XP"
    private const val LEGACY_KEY_XP_TO_NEXT = "XP_TO_NEXT"
    private const val LEGACY_KEY_HISTORY = "HISTORY"

    private fun keyLevel(charKey: String) = "LEVEL_$charKey"
    private fun keyXp(charKey: String) = "XP_$charKey"
    private fun keyXpToNext(charKey: String) = "XP_TO_NEXT_$charKey"
    private fun keyHistory(charKey: String) = "HISTORY_$charKey"

    data class UserProgress(
        val characterKey: String,
        val level: Int,
        val xp: Int,
        val xpToNext: Int,
        val historyList: List<String>
    )

    data class AddXpResult(
        val characterKey: String,
        val newLevel: Int,
        val newXp: Int,
        val xpToNext: Int,
        val leveledUp: Boolean,
        val amountAdded: Int,
        val taskName: String
    )

    data class UndoResult(
        val success: Boolean,
        val undoneTaskName: String?,
        val undoneXp: Int,
        val newLevel: Int,
        val newXp: Int,
        val xpToNext: Int
    )

    private fun resolveCharKey(context: Context, characterKey: String?): String {
        return characterKey ?: CharacterManager.getActiveCharacter(context).key
    }

    fun getProgress(context: Context, characterKey: String? = null): UserProgress {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val charKey = resolveCharKey(context, characterKey)

        val level = if (sp.contains(keyLevel(charKey))) {
            sp.getInt(keyLevel(charKey), 1)
        } else if (charKey == CharacterManager.GameCharacter.CHILDE.key) {
            sp.getInt(LEGACY_KEY_LEVEL, 1)
        } else {
            1
        }

        val xp = if (sp.contains(keyXp(charKey))) {
            sp.getInt(keyXp(charKey), 0)
        } else if (charKey == CharacterManager.GameCharacter.CHILDE.key) {
            sp.getInt(LEGACY_KEY_XP, 0)
        } else {
            0
        }

        val xpToNext = if (sp.contains(keyXpToNext(charKey))) {
            sp.getInt(keyXpToNext(charKey), 100)
        } else if (charKey == CharacterManager.GameCharacter.CHILDE.key) {
            sp.getInt(LEGACY_KEY_XP_TO_NEXT, 100)
        } else {
            100
        }

        val historyString = if (sp.contains(keyHistory(charKey))) {
            sp.getString(keyHistory(charKey), "") ?: ""
        } else if (charKey == CharacterManager.GameCharacter.CHILDE.key) {
            sp.getString(LEGACY_KEY_HISTORY, "") ?: ""
        } else {
            ""
        }

        val historyList = if (historyString.isNotEmpty()) historyString.split(";;;") else emptyList()
        return UserProgress(charKey, level, xp, xpToNext, historyList)
    }

    fun addXp(context: Context, amount: Int, taskName: String, characterKey: String? = null): AddXpResult {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val charKey = resolveCharKey(context, characterKey)
        val current = getProgress(context, charKey)

        var level = current.level
        var xp = current.xp
        var xpToNext = current.xpToNext

        xp += amount
        var leveledUp = false

        while (xp >= xpToNext) {
            level++
            xp -= xpToNext
            xpToNext += 50
            leveledUp = true
        }

        val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        val newEntry = "$taskName (+$amount XP)|$currentDate"

        val oldHistory = if (current.historyList.isNotEmpty()) current.historyList.joinToString(";;;") else ""
        val newHistory = if (oldHistory.isEmpty()) newEntry else "$newEntry;;;$oldHistory"

        sp.edit().apply {
            putInt(keyLevel(charKey), level)
            putInt(keyXp(charKey), xp)
            putInt(keyXpToNext(charKey), xpToNext)
            putString(keyHistory(charKey), newHistory)
            // Також оновлюємо legacy-ключі для Чайльда
            if (charKey == CharacterManager.GameCharacter.CHILDE.key) {
                putInt(LEGACY_KEY_LEVEL, level)
                putInt(LEGACY_KEY_XP, xp)
                putInt(LEGACY_KEY_XP_TO_NEXT, xpToNext)
                putString(LEGACY_KEY_HISTORY, newHistory)
            }
            apply()
        }

        return AddXpResult(charKey, level, xp, xpToNext, leveledUp, amount, taskName)
    }

    fun undoLastAction(context: Context, characterKey: String? = null): UndoResult {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val charKey = resolveCharKey(context, characterKey)
        val current = getProgress(context, charKey)

        if (current.historyList.isEmpty()) {
            return UndoResult(
                success = false,
                undoneTaskName = null,
                undoneXp = 0,
                newLevel = current.level,
                newXp = current.xp,
                xpToNext = current.xpToNext
            )
        }

        val historyList = current.historyList.toMutableList()
        val lastEntry = historyList.removeAt(0)

        // Формат запису: "Назва завдання (+XX XP)|16 Nov, 19:05"
        val taskPart = lastEntry.substringBefore("|")
        val pattern = Pattern.compile("\\+(\\d+)\\s*XP")
        val matcher = pattern.matcher(taskPart)
        val xpToDeduct = if (matcher.find()) {
            matcher.group(1)?.toIntOrNull() ?: 0
        } else {
            0
        }

        var level = current.level
        var xp = current.xp

        xp -= xpToDeduct
        while (xp < 0 && level > 1) {
            level--
            val prevXpToNext = 100 + (level - 1) * 50
            xp += prevXpToNext
        }
        if (level == 1 && xp < 0) {
            xp = 0
        }
        val xpToNext = 100 + (level - 1) * 50

        val newHistory = historyList.joinToString(";;;")

        sp.edit().apply {
            putInt(keyLevel(charKey), level)
            putInt(keyXp(charKey), xp)
            putInt(keyXpToNext(charKey), xpToNext)
            putString(keyHistory(charKey), newHistory)
            if (charKey == CharacterManager.GameCharacter.CHILDE.key) {
                putInt(LEGACY_KEY_LEVEL, level)
                putInt(LEGACY_KEY_XP, xp)
                putInt(LEGACY_KEY_XP_TO_NEXT, xpToNext)
                putString(LEGACY_KEY_HISTORY, newHistory)
            }
            apply()
        }

        val cleanTaskName = taskPart.substringBeforeLast("(+").trim()

        return UndoResult(
            success = true,
            undoneTaskName = cleanTaskName.ifEmpty { taskPart },
            undoneXp = xpToDeduct,
            newLevel = level,
            newXp = xp,
            xpToNext = xpToNext
        )
    }

    fun resetProgress(context: Context, characterKey: String? = null) {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val charKey = resolveCharKey(context, characterKey)

        sp.edit().apply {
            putInt(keyLevel(charKey), 1)
            putInt(keyXp(charKey), 0)
            putInt(keyXpToNext(charKey), 100)
            putString(keyHistory(charKey), "")
            if (charKey == CharacterManager.GameCharacter.CHILDE.key) {
                putInt(LEGACY_KEY_LEVEL, 1)
                putInt(LEGACY_KEY_XP, 0)
                putInt(LEGACY_KEY_XP_TO_NEXT, 100)
                putString(LEGACY_KEY_HISTORY, "")
            }
            apply()
        }
    }
}
