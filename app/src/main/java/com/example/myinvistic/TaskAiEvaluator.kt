package com.example.myinvistic

import android.content.Context
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class AiEvaluationResult(
    val isValid: Boolean,
    val xp: Int,
    val reason: String
)

object TaskAiEvaluator {

    private const val DEFAULT_API_KEY = "AQ.Ab8RN6J-FTrY7LD0qpmcy5nf2Sbt8GpxJgrwmpaa5v96wXfYTA"

    suspend fun evaluateTask(
        context: Context,
        taskDescription: String,
        character: CharacterManager.GameCharacter
    ): AiEvaluationResult = withContext(Dispatchers.IO) {
        val trimmed = taskDescription.trim()

        // Попередня швидка перевірка довжини
        if (trimmed.length < 3) {
            return@withContext AiEvaluationResult(
                isValid = false,
                xp = 0,
                reason = "Опис завдання занадто короткий. Опиши дію конкретніше!"
            )
        }

        val sharedPref = context.getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        val apiKey = sharedPref.getString("GEMINI_API_KEY", DEFAULT_API_KEY) ?: DEFAULT_API_KEY

        val systemPrompt = """
            Ти — оцінювач завдань та звичок у гейміфікованому додатку саморозвитку HabitQuest.
            Користувача супроводжує персонаж: ${character.fullName} (${character.shortName}).
            
            Твоя мета:
            1. Проаналізувати запропоноване завдання: "$trimmed".
            2. Відфільтрувати безглузді, тривіальні або небажані завдання (isValid = false, xp = 0):
               - Беззмістовний набір символів чи випадкові літери (напр. "авпвап", "asdfgh", "12345", "лол").
               - Природні фізіологічні безумовні дії та звичайні рефлекси без зусиль (напр. "подихати", "дихати", "моргнути", "відкрити очі", "почухати ніс", "перевернутися на бік", "встати з ліжка").
               - Лінощі або шкідливі звички (напр. "нічого не робити", "лежати весь день", "пити пиво", "прокрастинувати").
               - Занадто примітивні побутові дрібниці, які не є корисними звичками чи викликами.
               - Деструктивні, небезпечні чи образливі речі.
            3. Схвалити справжні корисні завдання (isValid = true) та нарахувати справедливий досвід (XP) від 10 до 150:
               - Легке (5-15 хв помірних зусиль, напр. випити склянку води вранці, ранкова розминка 5 хв, заправити постіль, провітрити кімнату): 15-25 XP.
               - Середнє (15-45 хв зусиль, напр. 20 віджимань, прибирання, 20 сторінок книги, приготувати корисний обід, 15 хв англійської): 30-60 XP.
               - Складне (45+ хв або великі зусилля, напр. біг 5-10 км, 2 години навчання/програмування, генеральне прибирання, повноцінне тренування у залі): 70-150 XP.
            4. Пояснення (reason):
               - Якщо isValid = false: поясни в характері персонажа ${character.shortName}, чому це завдання безглузде і яке гідне завдання варто обрати (українською мовою).
               - Якщо isValid = true: короткий підбадьорливий коментар від ${character.shortName} українською мовою.
               
            ВІДПОВІДАЙ ВИКЛЮЧНО JSON БЕЗ ЖОДНИХ ЗВОРОТНИХ ЛАПОК ТА СЛОВА json:
            {"isValid": true, "xp": 45, "reason": "Гарна ціль! Тренування розуму робить тебе сильнішим."}
        """.trimIndent()

        // Спроба 1: gemini-3.5-flash-lite
        try {
            val model = GenerativeModel(
                modelName = "gemini-3.5-flash-lite",
                apiKey = apiKey,
                systemInstruction = content { text(systemPrompt) }
            )
            val response = model.generateContent("Оціни завдання: \"$trimmed\"")
            val text = response.text ?: ""
            parseAiResponse(text, character)?.let { return@withContext it }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Спроба 2: gemini-3.5-flash
        try {
            val fallbackModel = GenerativeModel(
                modelName = "gemini-3.5-flash",
                apiKey = apiKey,
                systemInstruction = content { text(systemPrompt) }
            )
            val fallbackResponse = fallbackModel.generateContent("Оціни завдання: \"$trimmed\"")
            val text = fallbackResponse.text ?: ""
            parseAiResponse(text, character)?.let { return@withContext it }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Локальний евристичний аналіз (якщо немає інтернету або помилка API)
        evaluateOffline(trimmed, character)
    }

    private fun parseAiResponse(rawText: String, character: CharacterManager.GameCharacter): AiEvaluationResult? {
        try {
            val startIdx = rawText.indexOf('{')
            val endIdx = rawText.lastIndexOf('}')
            if (startIdx != -1 && endIdx > startIdx) {
                val jsonStr = rawText.substring(startIdx, endIdx + 1)
                val json = JSONObject(jsonStr)
                val isValid = json.optBoolean("isValid", false)
                val xp = json.optInt("xp", 0).coerceIn(0, 150)
                val reason = json.optString("reason", "").ifEmpty {
                    if (isValid) "Завдання схвалено супутником!" else "Завдання відхилено як несуттєве."
                }
                return AiEvaluationResult(isValid = isValid, xp = if (isValid) xp.coerceAtLeast(10) else 0, reason = reason)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    private fun evaluateOffline(task: String, character: CharacterManager.GameCharacter): AiEvaluationResult {
        val lower = task.lowercase()

        // Список очевидно безглуздих дій
        val trivialPatterns = listOf(
            "дихати", "подихати", "моргнути", "поморгати", "кліпати",
            "відкрити очі", "почухати", "нічого не робити", "лежати на дивані",
            "спати", "поспати", "позіхнути", "позіхати", "встати з ліжка"
        )

        for (pattern in trivialPatterns) {
            if (lower.contains(pattern)) {
                val rejectionReason = when (character) {
                    CharacterManager.GameCharacter.CHILDE ->
                        "Гей, Товаришу! Це ж звичайна річ, а не подвиг воїна. Обери справжнє тренування!"
                    CharacterManager.GameCharacter.TSARITSA ->
                        "Ця дія не вимагає волі чи дисципліни. Сніжна не винагороджує за дрібниці."
                    CharacterManager.GameCharacter.XIAO ->
                        "Пусті балачки. Знайди щось, що вимагає зусиль."
                    CharacterManager.GameCharacter.RONOVA ->
                        "Хіба це доля великих звершень? Знайди щось більш значуще..."
                }
                return AiEvaluationResult(isValid = false, xp = 0, reason = rejectionReason)
            }
        }

        // Перевірка на беззмістовні набори літер
        val lettersOnly = lower.filter { it.isLetter() }
        if (lettersOnly.length < 3 || lower.all { it == lower[0] }) {
            return AiEvaluationResult(
                isValid = false,
                xp = 0,
                reason = "Завдання виглядає безглуздим або незрозумілим. Спробуй сформулювати чіткіше!"
            )
        }

        // Якщо офлайн і завдання схоже на реальну дію — нараховуємо базовий досвід
        val estimatedXp = when {
            lower.contains("біг") || lower.contains("тренуван") || lower.contains("проєкт") || lower.contains("год") -> 50
            lower.contains("книг") || lower.contains("прибир") || lower.contains("відтиск") || lower.contains("віджим") -> 35
            else -> 25
        }

        return AiEvaluationResult(
            isValid = true,
            xp = estimatedXp,
            reason = "Завдання прийнято! Нараховано +$estimatedXp XP."
        )
    }
}
