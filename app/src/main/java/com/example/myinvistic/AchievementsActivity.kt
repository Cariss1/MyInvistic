package com.example.myinvistic

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar

class AchievementsActivity : AppCompatActivity() {

    private lateinit var viewedCharacter: CharacterManager.GameCharacter
    private lateinit var adapter: AchievementsAdapter
    private var appliedThemeKey: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        appliedThemeKey = ThemeManager.getSavedTheme(this).key
        ThemeManager.applyTheme(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_achievements)

        val root = findViewById<View>(R.id.achievementsRootLayout)
        val initialPaddingLeft = root.paddingLeft
        val initialPaddingTop = root.paddingTop
        val initialPaddingRight = root.paddingRight
        val initialPaddingBottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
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

        viewedCharacter = CharacterManager.getActiveCharacter(this)

        val btnBack = findViewById<ImageButton>(R.id.btnBackAchievements)
        btnBack.setOnClickListener { finish() }

        val btnTheme = findViewById<ImageButton>(R.id.btnThemeAchievements)
        btnTheme.setOnClickListener {
            ThemeManager.showThemePickerDialog(this) {
                recreate()
            }
        }

        val btnSwitchChar = findViewById<MaterialButton>(R.id.btnSwitchAchievementChar)
        btnSwitchChar.setOnClickListener {
            CharacterManager.showCharacterPickerDialog(this) { selectedChar ->
                viewedCharacter = selectedChar
                updateGalleryUI()
            }
        }

        val rv = findViewById<RecyclerView>(R.id.rvAchievements)
        rv.layoutManager = LinearLayoutManager(this)

        val initialLetters = AchievementManager.getLettersForCharacter(viewedCharacter)
        val currentProgress = ProgressManager.getProgress(this, viewedCharacter.key)

        adapter = AchievementsAdapter(initialLetters, currentProgress.level) { letter, isUnlocked ->
            if (isUnlocked) {
                showLetterDialog(viewedCharacter, letter)
            } else {
                val latestLevel = ProgressManager.getProgress(this, viewedCharacter.key).level
                showLockedSnackbar(viewedCharacter, letter.level, latestLevel)
            }
        }
        rv.adapter = adapter

        updateGalleryUI()
    }

    private fun updateGalleryUI() {
        val progress = ProgressManager.getProgress(this, viewedCharacter.key)
        val letters = AchievementManager.getLettersForCharacter(viewedCharacter)

        val btnSwitchChar = findViewById<MaterialButton>(R.id.btnSwitchAchievementChar)
        val ivAvatar = findViewById<ImageView>(R.id.ivAchievementCompanionAvatar)
        val tvName = findViewById<TextView>(R.id.tvAchievementCompanionName)
        val tvProgress = findViewById<TextView>(R.id.tvAchievementProgress)
        val pbLevel = findViewById<ProgressBar>(R.id.pbAchievementLevel)

        btnSwitchChar.text = "${viewedCharacter.shortName} ▾"
        tvName.text = viewedCharacter.fullName

        val unlockedCount = minOf(progress.level, 10)
        tvProgress.text = "Рівень ${progress.level} • Відкрито $unlockedCount з 10 листів"

        pbLevel.max = 10
        pbLevel.progress = unlockedCount

        Glide.with(this)
            .load(viewedCharacter.mainAnimationRes)
            .into(ivAvatar)

        adapter.updateData(letters, progress.level)
    }

    private fun showLetterDialog(character: CharacterManager.GameCharacter, letter: AchievementLetter) {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.dialog_read_letter)

        dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
            setBackgroundColor(Color.TRANSPARENT)
        }

        val tvTitle = dialog.findViewById<TextView>(R.id.tvLetterDialogTitle)
        val tvStage = dialog.findViewById<TextView>(R.id.tvLetterDialogStage)
        val ivAvatar = dialog.findViewById<ImageView>(R.id.ivLetterSenderAvatar)
        val tvSenderName = dialog.findViewById<TextView>(R.id.tvLetterSenderName)
        val tvSenderTitle = dialog.findViewById<TextView>(R.id.tvLetterSenderTitle)
        val tvBody = dialog.findViewById<TextView>(R.id.tvLetterBody)
        val tvSignature = dialog.findViewById<TextView>(R.id.tvLetterSignature)
        val btnClose = dialog.findViewById<ImageButton>(R.id.btnCloseLetter)
        val btnDone = dialog.findViewById<MaterialButton>(R.id.btnDoneLetter)

        tvTitle?.text = letter.title
        tvStage?.text = "Рівень ${letter.level} • ${letter.relationshipStage}"
        tvSenderName?.text = character.fullName
        tvSenderTitle?.text = character.title
        tvBody?.text = letter.letterText
        tvSignature?.text = letter.signOff

        if (ivAvatar != null) {
            Glide.with(dialog.context)
                .load(character.mainAnimationRes)
                .into(ivAvatar)
        }

        btnClose?.setOnClickListener { dialog.dismiss() }
        btnDone?.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    private fun showLockedSnackbar(character: CharacterManager.GameCharacter, requiredLevel: Int, currentLevel: Int) {
        val rootView = findViewById<View>(android.R.id.content)
        val snackbar = Snackbar.make(
            rootView,
            "Цей лист заблоковано. Потрібен рівень $requiredLevel (поточний у ${character.shortName}: $currentLevel)",
            Snackbar.LENGTH_SHORT
        )
        val cardBg = ThemeManager.getThemeColor(this, R.attr.appBgCard)
        val textLight = ThemeManager.getThemeColor(this, R.attr.appAccentLight)
        snackbar.view.backgroundTintList = ColorStateList.valueOf(cardBg)
        snackbar.setTextColor(textLight)
        snackbar.show()
    }

    override fun onResume() {
        super.onResume()
        val currentThemeKey = ThemeManager.getSavedTheme(this).key
        if (appliedThemeKey != null && appliedThemeKey != currentThemeKey) {
            recreate()
            return
        }
        updateGalleryUI()
    }
}
