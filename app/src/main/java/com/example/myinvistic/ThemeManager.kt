package com.example.myinvistic

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.AttrRes
import androidx.core.content.edit
import com.google.android.material.bottomsheet.BottomSheetDialog

object ThemeManager {

    enum class AppTheme(
        val key: String,
        val displayName: String,
        val subtitle: String,
        val themeResId: Int,
        val accentColor: Int,
        val bgDarkColor: Int,
        val bgCardColor: Int
    ) {
        SAKURA(
            key = "sakura",
            displayName = "🌸 Сакура (Dark Sakura)",
            subtitle = "Ніжні рожеві пелюстки та темний асфальт",
            themeResId = R.style.Theme_MyInvistic_Sakura,
            accentColor = Color.parseColor("#C28799"),
            bgDarkColor = Color.parseColor("#1F1D20"),
            bgCardColor = Color.parseColor("#2F2B2F")
        ),
        OCEAN(
            key = "ocean",
            displayName = "🌊 Гідро (Ocean Hydro)",
            subtitle = "Стихія Чайльда — аквамарин та глибина моря",
            themeResId = R.style.Theme_MyInvistic_Ocean,
            accentColor = Color.parseColor("#4EA8DE"),
            bgDarkColor = Color.parseColor("#121A24"),
            bgCardColor = Color.parseColor("#1D2837")
        ),
        VIOLET(
            key = "violet",
            displayName = "⚡ Електро (Neon Violet)",
            subtitle = "Неоновий аметист та містичний нічний пурпур",
            themeResId = R.style.Theme_MyInvistic_Violet,
            accentColor = Color.parseColor("#B565D8"),
            bgDarkColor = Color.parseColor("#191424"),
            bgCardColor = Color.parseColor("#261E36")
        ),
        EMERALD(
            key = "emerald",
            displayName = "🌿 Смарагд (Emerald Forest)",
            subtitle = "Шляхетний нефрит та свіжа лісова зелень",
            themeResId = R.style.Theme_MyInvistic_Emerald,
            accentColor = Color.parseColor("#52B788"),
            bgDarkColor = Color.parseColor("#131E17"),
            bgCardColor = Color.parseColor("#1E2D23")
        ),
        AMBER(
            key = "amber",
            displayName = "🔥 Бурштин (Crimson Amber)",
            subtitle = "Теплий вогонь, карамель та затишне світло",
            themeResId = R.style.Theme_MyInvistic_Amber,
            accentColor = Color.parseColor("#E76F51"),
            bgDarkColor = Color.parseColor("#221915"),
            bgCardColor = Color.parseColor("#32251E")
        ),
        MIDNIGHT(
            key = "midnight",
            displayName = "🖤 Опівнічний (Midnight Stealth)",
            subtitle = "Глибокий чорний AMOLED та чисте срібло",
            themeResId = R.style.Theme_MyInvistic_Midnight,
            accentColor = Color.parseColor("#E0E0E0"),
            bgDarkColor = Color.parseColor("#121212"),
            bgCardColor = Color.parseColor("#222224")
        )
    }

    /**
     * Застосовує збережену тему для активності.
     * Має викликатися ПЕРЕД super.onCreate() або перед setContentView().
     */
    fun applyTheme(activity: Activity) {
        val theme = getSavedTheme(activity)
        activity.setTheme(theme.themeResId)
    }

    fun getSavedTheme(context: Context): AppTheme {
        val sp = context.getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        val key = sp.getString("APP_THEME", AppTheme.SAKURA.key)
        return AppTheme.entries.find { it.key == key } ?: AppTheme.SAKURA
    }

    fun setSavedTheme(context: Context, theme: AppTheme) {
        val sp = context.getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        sp.edit { putString("APP_THEME", theme.key) }
    }

    fun getThemeColor(context: Context, @AttrRes attrRes: Int): Int {
        val typedValue = TypedValue()
        context.theme.resolveAttribute(attrRes, typedValue, true)
        return typedValue.data
    }

    /**
     * Показує сучасну елегантну нижню шторку (BottomSheet) для вибору теми.
     */
    fun showThemePickerDialog(activity: Activity, onThemeSelected: () -> Unit) {
        val currentTheme = getSavedTheme(activity)
        val themes = AppTheme.entries

        val dialog = BottomSheetDialog(activity)
        dialog.setContentView(R.layout.dialog_theme_picker)

        // Робимо фон контейнера прозорим, щоб відображались закруглені верхні кути
        dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
            setBackgroundColor(Color.TRANSPARENT)
        }

        val container = dialog.findViewById<LinearLayout>(R.id.llThemeOptionsContainer) ?: return
        val btnClose = dialog.findViewById<ImageButton>(R.id.btnCloseThemePicker)
        btnClose?.setOnClickListener {
            dialog.dismiss()
        }

        val textColor = getThemeColor(activity, R.attr.appAccentLight)
        val density = activity.resources.displayMetrics.density

        for (theme in themes) {
            val isSelected = (theme == currentTheme)
            val itemView = LayoutInflater.from(activity).inflate(R.layout.item_theme_option, container, false)

            val rootLayout = itemView.findViewById<LinearLayout>(R.id.llThemeItemRoot)
            val colorView = itemView.findViewById<View>(R.id.viewThemeColor)
            val tvTitle = itemView.findViewById<TextView>(R.id.tvThemeTitle)
            val tvDesc = itemView.findViewById<TextView>(R.id.tvThemeDesc)
            val ivCheck = itemView.findViewById<ImageView>(R.id.ivThemeCheck)

            // Стилізуємо фон картки (акцентна рамка для обраної)
            rootLayout.setBackgroundResource(
                if (isSelected) R.drawable.bg_theme_item_selected else R.drawable.bg_theme_item
            )

            // Стилізуємо кольоровий кружечок теми
            colorView.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(theme.accentColor)
                setStroke((2 * density).toInt(), Color.parseColor("#33FFFFFF"))
            }

            // Назва та опис
            tvTitle.text = theme.displayName
            tvTitle.setTextColor(if (isSelected) theme.accentColor else textColor)
            tvDesc.text = theme.subtitle

            // Галочка для поточної теми
            if (isSelected) {
                ivCheck.visibility = View.VISIBLE
                ivCheck.setImageResource(R.drawable.ic_check_circle)
                ivCheck.imageTintList = ColorStateList.valueOf(theme.accentColor)
            } else {
                ivCheck.visibility = View.GONE
            }

            rootLayout.setOnClickListener {
                if (theme != currentTheme) {
                    setSavedTheme(activity, theme)
                    dialog.dismiss()
                    onThemeSelected()
                } else {
                    dialog.dismiss()
                }
            }

            container.addView(itemView)
        }

        dialog.show()
    }
}
