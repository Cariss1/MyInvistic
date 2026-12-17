package com.example.myinvistic

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.util.UUID

class TasksActivity : AppCompatActivity() {

    private lateinit var activeCharacter: CharacterManager.GameCharacter
    private val tasksList = mutableListOf<QuestTask>()
    private lateinit var tasksAdapter: TasksAdapter
    private lateinit var rvTasks: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        activeCharacter = CharacterManager.getActiveCharacter(this)

        val tasksRootLayout = findViewById<View>(R.id.tasksRootLayout)
        val tasksHeader = findViewById<View>(R.id.tasksHeader)
        rvTasks = findViewById(R.id.rvTasks)

        val initialHeaderPaddingTop = tasksHeader.paddingTop
        val initialHeaderPaddingLeft = tasksHeader.paddingLeft
        val initialHeaderPaddingRight = tasksHeader.paddingRight
        val initialRvPaddingBottom = rvTasks.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(tasksRootLayout) { _, insets ->
            val topInsets = insets.getInsets(
                WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val bottomInsets = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.ime()
            )
            val sideInsets = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )

            tasksHeader.updatePadding(
                left = initialHeaderPaddingLeft + sideInsets.left,
                top = initialHeaderPaddingTop + topInsets.top,
                right = initialHeaderPaddingRight + sideInsets.right
            )

            rvTasks.updatePadding(
                left = sideInsets.left + rvTasks.paddingLeft,
                right = sideInsets.right + rvTasks.paddingRight,
                bottom = initialRvPaddingBottom + bottomInsets.bottom
            )
            insets
        }

        // Кнопка назад
        val btnBack = findViewById<ImageButton>(R.id.btnBackTasks)
        btnBack.setOnClickListener {
            finish()
        }

        // Кнопка скасування останньої виконаної дії
        val btnUndo = findViewById<ImageButton>(R.id.btnUndoTasks)
        btnUndo.setOnClickListener {
            val undoResult = ProgressManager.undoLastAction(this)
            if (undoResult.success) {
                showSnackbar("Скасовано: '${undoResult.undoneTaskName}' (-${undoResult.undoneXp} XP)")
            } else {
                showSnackbar("Історія дій порожня — нічого скасовувати")
            }
        }

        // Кнопка скидання всього прогресу до 0
        val btnReset = findViewById<ImageButton>(R.id.btnResetTasks)
        btnReset.setOnClickListener {
            showResetConfirmDialog()
        }

        // Кнопка зміни теми
        val btnTheme = findViewById<ImageButton>(R.id.btnThemeTasks)
        btnTheme.setOnClickListener {
            ThemeManager.showThemePickerDialog(this) {
                recreate()
            }
        }

        // Банер супутника
        val ivCompanionAvatar = findViewById<ImageView>(R.id.ivCompanionAvatar)
        val tvCompanionQuote = findViewById<TextView>(R.id.tvCompanionQuote)

        Glide.with(this)
            .load(activeCharacter.mainAnimationRes)
            .into(ivCompanionAvatar)

        tvCompanionQuote.text = when (activeCharacter) {
            CharacterManager.GameCharacter.CHILDE ->
                "Гей, Товаришу! Покажи цим квестам, хто тут головний, або додай новий виклик!"
            CharacterManager.GameCharacter.TSARITSA ->
                "Дисципліна та непохитна воля загартовуються у щоденних справах. Працюй старанно."
            CharacterManager.GameCharacter.XIAO ->
                "Менше пустих слів. Обери завдання та доведи справу до кінця."
            CharacterManager.GameCharacter.RONOVA ->
                "Кожна дія плете нитку твоєї долі. Які завдання обереш сьогодні?"
        }

        // Завантаження списку завдань
        loadTasks()

        // Налаштування RecyclerView
        tasksAdapter = TasksAdapter(
            tasks = tasksList,
            onTaskClick = { task ->
                addXp(task.xp, task.title)
            },
            onTaskDelete = { task ->
                showDeleteConfirmDialog(task)
            }
        )
        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = tasksAdapter

        // Кнопка додавання завдання через ШІ
        val btnAddNewTask = findViewById<MaterialButton>(R.id.btnAddNewTask)
        btnAddNewTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    private fun showResetConfirmDialog() {
        AlertDialog.Builder(this)
            .setTitle("Почати спочатку?")
            .setMessage("Весь накопичений рівень та досвід буде скинуто до 0 (Рівень 1, 0 XP), а історію дій очищено.\n\nТи дійсно хочеш скинути весь прогрес?")
            .setPositiveButton("Скинути до нуля") { _, _ ->
                ProgressManager.resetProgress(this)
                showSnackbar("Прогрес скинуто. Почни свій шлях заново!")
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun showSnackbar(message: String) {
        val rootView = findViewById<View>(android.R.id.content)
        val snackbar = Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT)
        val cardBg = ThemeManager.getThemeColor(this, R.attr.appBgCard)
        val textLight = ThemeManager.getThemeColor(this, R.attr.appAccentLight)
        snackbar.view.backgroundTintList = ColorStateList.valueOf(cardBg)
        snackbar.setTextColor(textLight)
        snackbar.show()
    }

    private fun loadTasks() {
        tasksList.clear()
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        val tasksJson = sharedPref.getString("TASKS_JSON", null)

        if (tasksJson == null) {
            val defaults = QuestTask.getDefaultTasks()
            tasksList.addAll(defaults)
            saveTasks()
        } else {
            try {
                val array = JSONArray(tasksJson)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    tasksList.add(QuestTask.fromJson(obj))
                }
            } catch (e: Exception) {
                e.printStackTrace()
                tasksList.addAll(QuestTask.getDefaultTasks())
            }
        }
    }

    private fun saveTasks() {
        val sharedPref = getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        try {
            val array = JSONArray()
            for (task in tasksList) {
                array.put(task.toJson())
            }
            sharedPref.edit().putString("TASKS_JSON", array.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showDeleteConfirmDialog(task: QuestTask) {
        AlertDialog.Builder(this)
            .setTitle("Видалити завдання")
            .setMessage("Ти дійсно хочеш видалити завдання \"${task.title}\"?")
            .setPositiveButton("Видалити") { _, _ ->
                tasksAdapter.removeTask(task)
                saveTasks()
                showSnackbar("Завдання видалено")
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun showAddTaskDialog() {
        val dialog = BottomSheetDialog(this)
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)
        dialog.setContentView(dialogView)

        dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
            setBackgroundColor(Color.TRANSPARENT)
        }

        val btnClose = dialogView.findViewById<ImageButton>(R.id.btnCloseAddTask)
        val ivAvatar = dialogView.findViewById<ImageView>(R.id.ivDialogCompanionAvatar)
        val tvTip = dialogView.findViewById<TextView>(R.id.tvDialogCompanionTip)
        val etInput = dialogView.findViewById<EditText>(R.id.etTaskInput)
        val llErrorBox = dialogView.findViewById<LinearLayout>(R.id.llAiErrorBox)
        val tvErrorMsg = dialogView.findViewById<TextView>(R.id.tvAiErrorMessage)
        val llLoadingBox = dialogView.findViewById<LinearLayout>(R.id.llAiLoadingBox)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancelAddTask)
        val btnSubmit = dialogView.findViewById<MaterialButton>(R.id.btnSubmitAddTask)

        Glide.with(this)
            .load(activeCharacter.mainAnimationRes)
            .into(ivAvatar)

        tvTip.text = when (activeCharacter) {
            CharacterManager.GameCharacter.CHILDE ->
                "Чайльд: Додай щось гідне справжнього воїна! Дрібниці я відхилю."
            CharacterManager.GameCharacter.TSARITSA ->
                "Цариця: Дисципліна вимагає реальних дій. Безглузді завдання не приймаються."
            CharacterManager.GameCharacter.XIAO ->
                "Сяо: Опиши чітке корисне завдання. Не марнуй мій час пустими словами."
            CharacterManager.GameCharacter.RONOVA ->
                "Ронова: Продемонструй справжнє прагнення до розвитку. Цікаво, що ти запропонуєш."
        }

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSubmit.setOnClickListener {
            val userText = etInput.text.toString().trim()
            if (userText.isEmpty()) {
                llErrorBox.visibility = View.VISIBLE
                tvErrorMsg.text = "Будь ласка, напиши назву або опис завдання!"
                return@setOnClickListener
            }

            llErrorBox.visibility = View.GONE
            llLoadingBox.visibility = View.VISIBLE
            btnSubmit.isEnabled = false
            btnCancel.isEnabled = false
            etInput.isEnabled = false

            lifecycleScope.launch {
                val result = TaskAiEvaluator.evaluateTask(this@TasksActivity, userText, activeCharacter)

                if (!isFinishing && !isDestroyed) {
                    llLoadingBox.visibility = View.GONE
                    btnSubmit.isEnabled = true
                    btnCancel.isEnabled = true
                    etInput.isEnabled = true

                    if (!result.isValid) {
                        llErrorBox.visibility = View.VISIBLE
                        tvErrorMsg.text = result.reason
                    } else {
                        val newTask = QuestTask(
                            id = UUID.randomUUID().toString(),
                            title = userText,
                            xp = result.xp,
                            isCustom = true,
                            aiReason = result.reason
                        )

                        tasksAdapter.addTask(newTask)
                        saveTasks()
                        rvTasks.smoothScrollToPosition(0)

                        dialog.dismiss()

                        val rootView = findViewById<View>(android.R.id.content)
                        val snackbar = Snackbar.make(
                            rootView,
                            "✨ Завдання прийнято! (+${result.xp} XP):\n${result.reason}",
                            Snackbar.LENGTH_LONG
                        )
                        val cardBg = ThemeManager.getThemeColor(this@TasksActivity, R.attr.appBgCard)
                        val textLight = ThemeManager.getThemeColor(this@TasksActivity, R.attr.appAccentLight)
                        snackbar.view.backgroundTintList = ColorStateList.valueOf(cardBg)
                        snackbar.setTextColor(textLight)
                        snackbar.show()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun addXp(amount: Int, taskName: String) {
        val result = ProgressManager.addXp(this, amount, taskName)
        val rootView = findViewById<View>(android.R.id.content)
        val message = if (result.leveledUp) {
            "🎉 Рівень підвищено до ${result.newLevel}! (+${result.amountAdded} XP)"
        } else {
            "Отримано +${result.amountAdded} XP за '${result.taskName}'!"
        }

        val snackbar = Snackbar.make(rootView, message, Snackbar.LENGTH_LONG)
        snackbar.setAction("СКАСУВАТИ") {
            val undoResult = ProgressManager.undoLastAction(this)
            if (undoResult.success) {
                showSnackbar("Скасовано: '${undoResult.undoneTaskName}' (-${undoResult.undoneXp} XP)")
            }
        }

        val cardBg = ThemeManager.getThemeColor(this, R.attr.appBgCard)
        val textLight = ThemeManager.getThemeColor(this, R.attr.appAccentLight)
        val accentColor = ThemeManager.getThemeColor(this, R.attr.appAccent)
        snackbar.view.backgroundTintList = ColorStateList.valueOf(cardBg)
        snackbar.setTextColor(textLight)
        snackbar.setActionTextColor(accentColor)
        snackbar.show()
    }
}
