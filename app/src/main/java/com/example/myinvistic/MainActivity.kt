package com.example.myinvistic

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var activeCharacter: CharacterManager.GameCharacter
    private var emotionDrawables: List<Int> = emptyList()

    private var currentEmotionIndex = 0
    private var isFrontActive = true
    private var appliedThemeKey: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        appliedThemeKey = ThemeManager.getSavedTheme(this).key
        ThemeManager.applyTheme(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        activeCharacter = CharacterManager.getActiveCharacter(this)
        emotionDrawables = activeCharacter.emotionAnimations

        val characterContainer = findViewById<FrameLayout>(R.id.characterContainer)
        val characterImageFront = findViewById<ImageView>(R.id.characterImageView)
        val characterImageBack = findViewById<ImageView>(R.id.characterImageViewBack)
        val btnChangeCharacter = findViewById<MaterialButton>(R.id.btnChangeCharacter)
        val goToChatButton = findViewById<Button>(R.id.goToChatButton)

        // Відображаємо ім'я поточного персонажа
        btnChangeCharacter.text = "${activeCharacter.shortName} ▾"
        goToChatButton.text = "Чат з ${activeCharacter.shortName}"

        // Кнопка вибору персонажа
        btnChangeCharacter.setOnClickListener {
            CharacterManager.showCharacterPickerDialog(this) { newChar ->
                activeCharacter = newChar
                emotionDrawables = newChar.emotionAnimations
                currentEmotionIndex = 0

                btnChangeCharacter.text = "${newChar.shortName} ▾"
                goToChatButton.text = "Чат з ${newChar.shortName}"

                // Плавна анімація перемикання персонажа
                characterContainer.animate()
                    .scaleX(0.85f)
                    .scaleY(0.85f)
                    .alpha(0.3f)
                    .setDuration(150)
                    .withEndAction {
                        Glide.with(this)
                            .load(emotionDrawables[0])
                            .into(characterImageFront)
                        characterImageBack.visibility = View.GONE
                        characterImageFront.visibility = View.VISIBLE
                        characterImageFront.alpha = 1f
                        isFrontActive = true

                        characterContainer.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .alpha(1.0f)
                            .setDuration(220)
                            .start()
                    }
                    .start()
            }
        }

        // Кнопка перемикання теми
        val btnChangeTheme = findViewById<View>(R.id.btnChangeTheme)
        btnChangeTheme.setOnClickListener {
            ThemeManager.showThemePickerDialog(this) {
                recreate()
            }
        }

        val mainRootLayout = findViewById<View>(R.id.mainRootLayout)
        val initialPaddingLeft = mainRootLayout.paddingLeft
        val initialPaddingTop = mainRootLayout.paddingTop
        val initialPaddingRight = mainRootLayout.paddingRight
        val initialPaddingBottom = mainRootLayout.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(mainRootLayout) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            v.updatePadding(
                left = initialPaddingLeft + bars.left,
                top = initialPaddingTop + bars.top,
                right = initialPaddingRight + bars.right,
                bottom = initialPaddingBottom + bars.bottom
            )
            insets
        }

        // Завантажуємо початкову анімацію персонажа
        Glide.with(this)
            .load(emotionDrawables[currentEmotionIndex])
            .into(characterImageFront)

        // Натискання на персонажа — плавна зміна емоції
        characterContainer.setOnClickListener {
            characterContainer.animate()
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(120)
                .withEndAction {
                    characterContainer.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(180)
                        .start()
                }
                .start()

            switchEmotion(characterImageFront, characterImageBack)
        }

        // Довге натискання на персонажа відкриває чат
        characterContainer.setOnLongClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            startActivity(intent)
            true
        }

        // Кнопка переходу до чату
        goToChatButton.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            startActivity(intent)
        }

        // 2. Кнопка переходу до завдань
        val goToTasksButton = findViewById<Button>(R.id.goToTasksButton)
        goToTasksButton.setOnClickListener {
            val intent = Intent(this, TasksActivity::class.java)
            startActivity(intent)
        }
    }

    private fun switchEmotion(front: ImageView, back: ImageView) {
        // Обираємо іншу емоцію з пулу (випадково, крім поточної)
        var nextIndex: Int
        do {
            nextIndex = emotionDrawables.indices.random()
        } while (nextIndex == currentEmotionIndex && emotionDrawables.size > 1)
        currentEmotionIndex = nextIndex

        val nextDrawable = emotionDrawables[currentEmotionIndex]
        val currentView = if (isFrontActive) front else back
        val nextView = if (isFrontActive) back else front

        // Завантажуємо нову емоцію у неактивний ImageView
        Glide.with(this)
            .load(nextDrawable)
            .into(nextView)

        nextView.visibility = View.VISIBLE
        nextView.alpha = 0f

        // Плавний перехресний перехід (crossfade) між емоціями
        nextView.animate()
            .alpha(1f)
            .setDuration(350)
            .start()

        currentView.animate()
            .alpha(0f)
            .setDuration(350)
            .withEndAction {
                currentView.visibility = View.GONE
            }
            .start()

        isFrontActive = !isFrontActive
    }

    // Оновлення прогресу та історії при поверненні на екран
    override fun onResume() {
        super.onResume()

        val currentThemeKey = ThemeManager.getSavedTheme(this).key
        if (appliedThemeKey != null && appliedThemeKey != currentThemeKey) {
            recreate()
            return
        }

        val latestCharacter = CharacterManager.getActiveCharacter(this)
        if (::activeCharacter.isInitialized && latestCharacter != activeCharacter) {
            activeCharacter = latestCharacter
            emotionDrawables = latestCharacter.emotionAnimations
            currentEmotionIndex = 0

            val btnChangeCharacter = findViewById<MaterialButton>(R.id.btnChangeCharacter)
            val goToChatButton = findViewById<Button>(R.id.goToChatButton)
            val characterImageFront = findViewById<ImageView>(R.id.characterImageView)
            val characterImageBack = findViewById<ImageView>(R.id.characterImageViewBack)

            btnChangeCharacter.text = "${latestCharacter.shortName} ▾"
            goToChatButton.text = "Чат з ${latestCharacter.shortName}"

            Glide.with(this)
                .load(emotionDrawables[0])
                .into(characterImageFront)
            characterImageBack.visibility = View.GONE
            characterImageFront.visibility = View.VISIBLE
            characterImageFront.alpha = 1f
            isFrontActive = true
        }

        // Завантажуємо найсвіжіші дані з пам'яті
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        val currentLevel = sharedPref.getInt("LEVEL", 1)
        val currentXp = sharedPref.getInt("XP", 0)
        val xpToNextLevel = sharedPref.getInt("XP_TO_NEXT", 100)

        // Знаходимо текстові поля та шкалу
        val levelText = findViewById<TextView>(R.id.levelTextView)
        val xpText = findViewById<TextView>(R.id.xpTextView)
        val xpProgressBar = findViewById<ProgressBar>(R.id.xpProgressBar)

        // Оновлюємо цифри та шкалу на екрані
        levelText.text = "Рівень: $currentLevel"
        xpText.text = "Досвід: $currentXp / $xpToNextLevel"
        xpProgressBar.max = xpToNextLevel
        xpProgressBar.progress = currentXp

        // Завантажуємо та нарізаємо історію
        val historyString = sharedPref.getString("HISTORY", "") ?: ""
        val historyList = if (historyString.isNotEmpty()) {
            historyString.split(";;;").toList()
        } else {
            emptyList()
        }

        // Знаходимо RecyclerView і підключаємо Адаптер
        val recyclerView = findViewById<RecyclerView>(R.id.historyRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = HistoryAdapter(historyList)
    }
}
