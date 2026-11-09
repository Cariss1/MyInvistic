package com.example.myinvistic


import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class TasksActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        // Знаходимо кнопки
        val btnRun = findViewById<Button>(R.id.btnTaskRun)
        val btnPushups = findViewById<Button>(R.id.btnTaskPushups)
        val btnFood = findViewById<Button>(R.id.btnTaskFood)
        val btnBack = findViewById<Button>(R.id.btnBack)

        // Кнопка назад просто закриває цей екран
        btnBack.setOnClickListener {
            finish() // Закриває TasksActivity і повертає на MainActivity
        }

        // Вішаємо логіку на завдання
        btnRun.setOnClickListener { addXp(30) }
        btnPushups.setOnClickListener { addXp(50) }
        btnFood.setOnClickListener { addXp(100) }
    }

    // Спеціальна функція, щоб не дублювати код для кожної кнопки
    private fun addXp(amount: Int) {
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

        // Зберігаємо нові дані
        val editor = sharedPref.edit()
        editor.putInt("LEVEL", currentLevel)
        editor.putInt("XP", currentXp)
        editor.putInt("XP_TO_NEXT", xpToNextLevel)
        editor.apply()

        // Показуємо повідомлення користувачу
        Toast.makeText(this, "Отримано +$amount XP!", Toast.LENGTH_SHORT).show()
    }
}