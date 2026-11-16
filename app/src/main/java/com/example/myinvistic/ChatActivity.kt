package com.example.myinvistic

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.ai.client.generativeai.Chat
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.content
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatActivity : AppCompatActivity() {

    private lateinit var activeCharacter: CharacterManager.GameCharacter

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var chatAdapter: ChatAdapter
    private val messagesList = mutableListOf<ChatMessage>()

    private lateinit var ivHeaderAvatar: ImageView
    private lateinit var tvHeaderTitle: TextView
    private lateinit var tvHeaderSubtitle: TextView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: MaterialButton
    private lateinit var tvTypingIndicator: TextView

    private var chatSession: Chat? = null

    // Початковий ключ Gemini від користувача
    private val defaultApiKey = "AQ.Ab8RN6J-FTrY7LD0qpmcy5nf2Sbt8GpxJgrwmpaa5v96wXfYTA"

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        activeCharacter = CharacterManager.getActiveCharacter(this)

        val chatRootLayout = findViewById<View>(R.id.chatRootLayout)
        val chatHeader = findViewById<View>(R.id.chatHeader)
        val chatBottomPanel = findViewById<View>(R.id.chatBottomPanel)

        val initialHeaderPaddingLeft = chatHeader.paddingLeft
        val initialHeaderPaddingTop = chatHeader.paddingTop
        val initialHeaderPaddingRight = chatHeader.paddingRight

        val initialBottomPaddingLeft = chatBottomPanel.paddingLeft
        val initialBottomPaddingRight = chatBottomPanel.paddingRight
        val initialBottomPaddingBottom = chatBottomPanel.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(chatRootLayout) { _, insets ->
            val topInsets = insets.getInsets(
                WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val bottomInsets = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.ime()
            )
            val sideInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )

            chatHeader.updatePadding(
                left = initialHeaderPaddingLeft + sideInsets.left,
                top = initialHeaderPaddingTop + topInsets.top,
                right = initialHeaderPaddingRight + sideInsets.right
            )

            chatBottomPanel.updatePadding(
                left = initialBottomPaddingLeft + sideInsets.left,
                right = initialBottomPaddingRight + sideInsets.right,
                bottom = initialBottomPaddingBottom + bottomInsets.bottom
            )

            if (messagesList.isNotEmpty()) {
                chatRecyclerView.post {
                    chatRecyclerView.scrollToPosition(messagesList.size - 1)
                }
            }

            insets
        }

        // Аватарка та заголовки у шапці
        ivHeaderAvatar = findViewById(R.id.ivHeaderAvatar)
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle)
        val chatHeaderTitleLayout = findViewById<View>(R.id.chatHeaderTitleLayout)

        updateCharacterUI()

        // Натискання на аватарку або заголовок дозволяє змінити персонажа
        val openCharacterPickerListener = View.OnClickListener {
            CharacterManager.showCharacterPickerDialog(this) { newChar ->
                switchCharacter(newChar)
            }
        }
        ivHeaderAvatar.setOnClickListener(openCharacterPickerListener)
        chatHeaderTitleLayout.setOnClickListener(openCharacterPickerListener)

        // Кнопка Назад
        val btnBack = findViewById<ImageButton>(R.id.btnBackChat)
        btnBack.setOnClickListener {
            finish()
        }

        // Кнопка зміни теми
        val btnTheme = findViewById<ImageButton>(R.id.btnThemeChat)
        btnTheme.setOnClickListener {
            ThemeManager.showThemePickerDialog(this) {
                recreate()
            }
        }

        // Кнопка очищення історії чату
        val btnClear = findViewById<ImageButton>(R.id.btnClearChat)
        btnClear.setOnClickListener {
            showClearChatDialog()
        }

        // Завантажуємо збережену історію чату для активного персонажа
        val savedMessages = loadChatHistory()
        messagesList.clear()
        messagesList.addAll(savedMessages)

        // RecyclerView та адаптер
        chatRecyclerView = findViewById(R.id.chatRecyclerView)
        chatAdapter = ChatAdapter(messagesList, activeCharacter.mainAnimationRes)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        chatRecyclerView.layoutManager = layoutManager
        chatRecyclerView.adapter = chatAdapter

        etMessage = findViewById(R.id.etChatMessage)
        btnSend = findViewById(R.id.btnSendChat)
        tvTypingIndicator = findViewById(R.id.tvTypingIndicator)

        etMessage.hint = activeCharacter.inputHint
        tvTypingIndicator.text = "${activeCharacter.shortName} набирає повідомлення..."

        // Якщо повідомлень ще немає взагалі — додаємо початкове привітання від персонажа
        if (messagesList.isEmpty()) {
            addCharacterGreeting()
        } else {
            chatRecyclerView.scrollToPosition(messagesList.size - 1)
        }

        // Ініціалізація Gemini з передачею збереженого контексту бесіди
        initGeminiChat()

        // Обробка відправки
        btnSend.setOnClickListener {
            sendMessage()
        }
    }

    private fun updateCharacterUI() {
        Glide.with(this)
            .load(activeCharacter.mainAnimationRes)
            .into(ivHeaderAvatar)

        tvHeaderTitle.text = activeCharacter.fullName
        tvHeaderSubtitle.text = activeCharacter.title
    }

    private fun switchCharacter(newChar: CharacterManager.GameCharacter) {
        if (newChar == activeCharacter) return

        // Зберігаємо історію поточного персонажа
        saveChatHistory()

        activeCharacter = newChar
        updateCharacterUI()

        etMessage.hint = activeCharacter.inputHint
        tvTypingIndicator.text = "${activeCharacter.shortName} набирає повідомлення..."

        chatAdapter.characterAvatarRes = activeCharacter.mainAnimationRes

        // Завантажуємо історію для нового персонажа
        messagesList.clear()
        val savedMessages = loadChatHistory()
        messagesList.addAll(savedMessages)

        if (messagesList.isEmpty()) {
            addCharacterGreeting()
        } else {
            chatAdapter.notifyDataSetChanged()
            chatRecyclerView.scrollToPosition(messagesList.size - 1)
        }

        initGeminiChat()
    }

    override fun onPause() {
        super.onPause()
        saveChatHistory()
    }

    private fun buildGeminiHistory(): List<Content> {
        val history = mutableListOf<Content>()
        // Gemini API вимагає, щоб перший елемент історії мав роль 'user'
        val firstUserIndex = messagesList.indexOfFirst { it.isUser }
        if (firstUserIndex == -1) return emptyList()

        var expectingUser = true
        for (i in firstUserIndex until messagesList.size) {
            val msg = messagesList[i]
            if (msg.isUser == expectingUser) {
                history.add(content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                })
                expectingUser = !expectingUser
            }
        }

        // Якщо останнім є повідомлення користувача (незавершена пара), прибираємо його
        if (history.isNotEmpty() && history.last().role == "user") {
            history.removeAt(history.size - 1)
        }

        // Обмежуємо історію для контексту Gemini останніми 20 повідомленнями
        return if (history.size > 20) {
            val trimmed = history.takeLast(20).toMutableList()
            while (trimmed.isNotEmpty() && trimmed.first().role != "user") {
                trimmed.removeAt(0)
            }
            trimmed
        } else {
            history
        }
    }

    private fun initGeminiChat() {
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        val apiKey = sharedPref.getString("GEMINI_API_KEY", defaultApiKey) ?: defaultApiKey

        try {
            val generativeModel = GenerativeModel(
                modelName = "gemini-3.5-flash-lite",
                apiKey = apiKey,
                systemInstruction = content { text(activeCharacter.systemInstruction) }
            )

            val history = buildGeminiHistory()
            chatSession = generativeModel.startChat(history = history)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun addCharacterGreeting() {
        val time = getCurrentTime()
        val greeting = activeCharacter.greeting
        val initialMessage = ChatMessage(greeting, isUser = false, time = time)
        chatAdapter.addMessage(initialMessage)
        saveChatHistory()
        chatRecyclerView.scrollToPosition(messagesList.size - 1)
    }

    private fun sendMessage() {
        val userText = etMessage.text.toString().trim()
        if (userText.isEmpty()) return

        val time = getCurrentTime()
        val userMessage = ChatMessage(userText, isUser = true, time = time)
        chatAdapter.addMessage(userMessage)
        saveChatHistory()
        etMessage.text.clear()
        chatRecyclerView.smoothScrollToPosition(messagesList.size - 1)

        // Показуємо індикатор друку
        tvTypingIndicator.text = "${activeCharacter.shortName} набирає повідомлення..."
        tvTypingIndicator.visibility = View.VISIBLE
        btnSend.isEnabled = false

        lifecycleScope.launch(Dispatchers.IO) {
            var replyText: String
            val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
            val apiKey = sharedPref.getString("GEMINI_API_KEY", defaultApiKey) ?: defaultApiKey

            if (chatSession == null) {
                initGeminiChat()
            }

            try {
                val session = chatSession
                if (session != null) {
                    val response = session.sendMessage(userText)
                    replyText = response.text ?: "Хм, щось завадило мені відповісти. Спробуймо ще раз!"
                } else {
                    val directModel = GenerativeModel(
                        modelName = "gemini-3.5-flash-lite",
                        apiKey = apiKey,
                        systemInstruction = content { text(activeCharacter.systemInstruction) }
                    )
                    val directResponse = directModel.generateContent(userText)
                    replyText = directResponse.text ?: "Хм, спробуймо ще раз!"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Спроба резервної моделі, якщо 3.5-flash-lite недоступна
                try {
                    val fallbackModel = GenerativeModel(
                        modelName = "gemini-3.5-flash",
                        apiKey = apiKey,
                        systemInstruction = content { text(activeCharacter.systemInstruction) }
                    )
                    val fallbackResponse = fallbackModel.generateContent(userText)
                    replyText = fallbackResponse.text ?: "Здається, зв'язок трохи перервався!"
                } catch (fallbackEx: Exception) {
                    fallbackEx.printStackTrace()
                    replyText = "Схоже на тимчасові негаразди зі зв'язком або сервером. Спробуй ще раз за мить!"
                }
            }

            withContext(Dispatchers.Main) {
                tvTypingIndicator.visibility = View.GONE
                btnSend.isEnabled = true

                val companionReply = ChatMessage(replyText, isUser = false, time = getCurrentTime())
                chatAdapter.addMessage(companionReply)
                saveChatHistory()
                chatRecyclerView.smoothScrollToPosition(messagesList.size - 1)
            }
        }
    }

    private fun getHistoryPrefKey(): String = "CHAT_HISTORY_${activeCharacter.key}"

    private fun loadChatHistory(): List<ChatMessage> {
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        val prefKey = getHistoryPrefKey()
        var jsonString = sharedPref.getString(prefKey, null)

        // Зворотна сумісність для Чайльда з попередньо збереженої загальної історії
        if (jsonString == null && activeCharacter == CharacterManager.GameCharacter.CHILDE) {
            jsonString = sharedPref.getString("CHAT_HISTORY", null)
        }

        if (jsonString == null) return emptyList()

        val list = mutableListOf<ChatMessage>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    ChatMessage(
                        text = obj.getString("text"),
                        isUser = obj.getBoolean("isUser"),
                        time = obj.optString("time", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun saveChatHistory() {
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        try {
            val jsonArray = JSONArray()
            for (msg in messagesList) {
                val obj = JSONObject().apply {
                    put("text", msg.text)
                    put("isUser", msg.isUser)
                    put("time", msg.time)
                }
                jsonArray.put(obj)
            }
            sharedPref.edit().putString(getHistoryPrefKey(), jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showClearChatDialog() {
        AlertDialog.Builder(this)
            .setTitle("Очистити чат")
            .setMessage("Ти дійсно хочеш очистити історію розмови з ${activeCharacter.shortName}?")
            .setPositiveButton("Очистити") { _, _ ->
                messagesList.clear()
                val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
                sharedPref.edit()
                    .remove(getHistoryPrefKey())
                    .apply()
                if (activeCharacter == CharacterManager.GameCharacter.CHILDE) {
                    sharedPref.edit().remove("CHAT_HISTORY").apply()
                }
                chatAdapter.notifyDataSetChanged()
                addCharacterGreeting()
                initGeminiChat()
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}
