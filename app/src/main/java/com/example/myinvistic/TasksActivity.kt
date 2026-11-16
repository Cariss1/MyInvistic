package com.example.myinvistic

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TasksActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        val tasksRootLayout = findViewById<View>(R.id.tasksRootLayout)
        val initialPaddingLeft = tasksRootLayout.paddingLeft
        val initialPaddingTop = tasksRootLayout.paddingTop
        val initialPaddingRight = tasksRootLayout.paddingRight
        val initialPaddingBottom = tasksRootLayout.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(tasksRootLayout) { v, insets ->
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

        // Знаходимо кнопки
        val btnRun = findViewById<Button>(R.id.btnTaskRun)
        val btnPushups = findViewById<Button>(R.id.btnTaskPushups)
        val btnFood = findViewById<Button>(R.id.btnTaskFood)
        val btnBack = findViewById<Button>(R.id.btnBack)

        // Кнопка назад просто закриває цей екран
        btnBack.setOnClickListener {
            finish() // Закриває TasksActivity і повертає на MainActivity
        }

        // Кнопки тепер передають і назву завдання
        btnRun.setOnClickListener { addXp(30, "Пробігти 3 км") }
        btnPushups.setOnClickListener { addXp(50, "Віджатися 10 разів") }
        btnFood.setOnClickListener { addXp(100, "Приготувати їжу") }
    }

    private fun addXp(amount: Int, taskName: String) {
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)

        var currentLevel = sharedPref.getInt("LEVEL", 1)
        var currentXp = sharedPref.getInt("XP", 0)
        var xpToNextLevel = sharedPref.getInt("XP_TO_NEXT", 100)

        // Додаємо досвід
        currentXp += amount

        // Перевіряємо рівень (використовуємо while, якщо досвіду дали дуже багато)
        while (currentXp >= xpToNextLevel) {
            currentLevel++
            currentXp -= xpToNextLevel
            xpToNextLevel += 50
        }

        // Отримуємо поточний час
        val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        // Створюємо новий запис
        val newEntry = "$taskName (+$amount XP)|$currentDate"

        // Беремо стару історію і додаємо новий запис на самий початок (через розділювач ;;;)
        val oldHistory = sharedPref.getString("HISTORY", "") ?: ""
        val newHistory = if (oldHistory.isEmpty()) newEntry else "$newEntry;;;$oldHistory"

        // Зберігаємо
        val editor = sharedPref.edit()
        editor.putString("HISTORY", newHistory)
        editor.putInt("LEVEL", currentLevel)
        editor.putInt("XP", currentXp)
        editor.putInt("XP_TO_NEXT", xpToNextLevel)
        editor.apply()

        // Знаходимо головний екран, щоб прив'язати до нього сповіщення
        val rootView = findViewById<View>(android.R.id.content)

        // Створюємо Snackbar
        val snackbar = Snackbar.make(rootView, "Отримано +$amount XP!", Snackbar.LENGTH_SHORT)

        // Фарбуємо фон у колір картки поточної теми, а текст — у світлий акцент
        val cardBg = ThemeManager.getThemeColor(this, R.attr.appBgCard)
        val textLight = ThemeManager.getThemeColor(this, R.attr.appAccentLight)
        snackbar.view.backgroundTintList = android.content.res.ColorStateList.valueOf(cardBg)
        snackbar.setTextColor(textLight)

        // Показуємо на екрані
        snackbar.show()
    }
}