package com.example.myinvistic

import android.content.Context
import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Запускаємо анімацію котика
        val catImage = findViewById<ImageView>(R.id.characterImageView)
        val animation = catImage.background as AnimationDrawable
        animation.start()

        // 2. Кнопка переходу до завдань
        val goToTasksButton = findViewById<Button>(R.id.goToTasksButton)
        goToTasksButton.setOnClickListener {
            val intent = Intent(this, TasksActivity::class.java)
            startActivity(intent)
        }
    }

    // ВАЖЛИВО: Цей блок має бути ПІД onCreate, але перед останньою фігурною дужкою
    override fun onResume() {
        super.onResume()

        // Завантажуємо найсвіжіші дані з пам'яті
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        val currentLevel = sharedPref.getInt("LEVEL", 1)
        val currentXp = sharedPref.getInt("XP", 0)
        val xpToNextLevel = sharedPref.getInt("XP_TO_NEXT", 100)

        // Знаходимо текстові поля
        val levelText = findViewById<TextView>(R.id.levelTextView)
        val xpText = findViewById<TextView>(R.id.xpTextView)

        // Оновлюємо цифри на екрані
        levelText.text = "Рівень: $currentLevel"
        xpText.text = "Досвід: $currentXp / $xpToNextLevel"

        // Завантажуємо та нарізаємо історію
        val historyString = sharedPref.getString("HISTORY", "") ?: ""
        val historyList = if (historyString.isNotEmpty()) {
            historyString.split(";;;").toList()
        } else {
            emptyList()
        }

        // Знаходимо RecyclerView і підключаємо Адаптер
        val recyclerView = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.historyRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = HistoryAdapter(historyList)
    }
}