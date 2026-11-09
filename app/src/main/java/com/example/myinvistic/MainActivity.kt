package com.example.myinvistic

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var currentLevel = 1
    private var currentXp = 0
    private var xpToNextLevel = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val levelText = findViewById<TextView>(R.id.levelTextView)
        val xpText = findViewById<TextView>(R.id.xpTextView)
        val taskButton = findViewById<Button>(R.id.taskButton)

        // 1. Завантажуємо збережені дані при старті додатка
        // "HabitQuestData" - це назва нашого невидимого файлу збережень
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        currentLevel = sharedPref.getInt("LEVEL", 1) // 1 - це значення за замовчуванням
        currentXp = sharedPref.getInt("XP", 0)
        xpToNextLevel = sharedPref.getInt("XP_TO_NEXT", 100)

        // Одразу виводимо завантажені дані на екран
        levelText.text = "Рівень: $currentLevel"
        xpText.text = "Досвід: $currentXp / $xpToNextLevel"

        taskButton.setOnClickListener {
            currentXp += 50

            if (currentXp >= xpToNextLevel) {
                currentLevel++
                currentXp -= xpToNextLevel
                xpToNextLevel += 50
            }

            levelText.text = "Рівень: $currentLevel"
            xpText.text = "Досвід: $currentXp / $xpToNextLevel"

            // 2. Зберігаємо нові дані після кожної зміни
            val editor = sharedPref.edit()
            editor.putInt("LEVEL", currentLevel)
            editor.putInt("XP", currentXp)
            editor.putInt("XP_TO_NEXT", xpToNextLevel)
            editor.apply() // .apply() зберігає дані у фоновому режимі
        }
    }
}