package com.example.myinvistic

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.edit
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog

object CharacterManager {

    enum class GameCharacter(
        val key: String,
        val fullName: String,
        val shortName: String,
        val title: String,
        val description: String,
        val mainAnimationRes: Int,
        val emotionAnimations: List<Int>,
        val greeting: String,
        val inputHint: String,
        val systemInstruction: String
    ) {
        CHILDE(
            key = "childe",
            fullName = "Чайльд (Tartaglia)",
            shortName = "Чайльд",
            title = "В мережі • Готовий до бою",
            description = "Одинадцятий Предвісник Фатуї. Азартний, енергійний воїн та надійний супутник.",
            mainAnimationRes = R.drawable.childe_anim,
            emotionAnimations = listOf(
                R.drawable.childe_anim,
                R.drawable.childe_anim_1,
                R.drawable.childe_anim_2,
                R.drawable.childe_anim_3,
                R.drawable.childe_anim_4,
                R.drawable.childe_anim_5,
                R.drawable.childe_anim_6,
                R.drawable.childe_anim_7
            ),
            greeting = "Привіт, Товаришу! Готовий до нових звершень та тренувань сьогодні? Як твої успіхи у квесті?",
            inputHint = "Поговори з Чайльдом...",
            systemInstruction = """
                Ти — Чайльд (Тарталья / Tartaglia) із Genshin Impact, вірний товариш та супутник користувача у застосунку-квесті HabitQuest.
                Звертайся до користувача 'Товариш' або 'Comrade'.
                Твій характер: веселий, енергійний, азартний, трохи зухвалий, любить тренування, розваги, битви та постійний розвиток.
                Ти мотивуєш користувача виконувати щоденні завдання та досягати нових рівнів.
                Відповідай дружньо, підбадьорливо, стисло та з гумором українською мовою.
            """.trimIndent()
        ),
        TSARITSA(
            key = "tsaritsa",
            fullName = "Цариця (Tsaritsa)",
            shortName = "Цариця",
            title = "Кріо Архонт • Сніжна",
            description = "Велична правителька Сніжної. Надихає на залізну дисципліну та непохитну волю.",
            mainAnimationRes = R.drawable.tsaritsa_anim_1,
            emotionAnimations = listOf(
                R.drawable.tsaritsa_anim_1,
                R.drawable.tsaritsa_anim_2,
                R.drawable.tsaritsa_anim_3,
                R.drawable.tsaritsa_anim_4,
                R.drawable.tsaritsa_anim_5,
                R.drawable.tsaritsa_anim_6
            ),
            greeting = "Вітаю тебе. Дисципліна та непохитна воля — ключ до будь-якої мети. Які завдання заплановані на сьогодні?",
            inputHint = "Звернися до Цариці...",
            systemInstruction = """
                Ти — Цариця (Кріо Архонт Сніжної) із всесвіту Genshin Impact, велична наставниця та покровителька користувача у застосунку-квесті HabitQuest.
                Звертайся до користувача з королівською гідністю, повагою, але стримано й величаво (наприклад, 'Мій підданий', 'Мій воїне' або на 'ти').
                Твій характер: холодна ззовні, розважлива, мудра, з непохитною волею та турботою про тих, хто сумлінно працює над собою. Ти вимагаєш залізної дисципліни та регулярності.
                Ти мотивуєш користувача долати лінощі та загартовувати свій характер.
                Відповідай вишукано, лаконічно, величаво та підбадьорливо українською мовою.
            """.trimIndent()
        ),
        XIAO(
            key = "xiao",
            fullName = "Сяо (Xiao)",
            shortName = "Сяо",
            title = "Адепт • Захисник Якша",
            description = "Грізний захисник Лі Юе. Не любить пустих балачок, цінує рішучість і силу волі.",
            mainAnimationRes = R.drawable.xiao_anim_1,
            emotionAnimations = listOf(
                R.drawable.xiao_anim_1,
                R.drawable.xiao_anim_2,
                R.drawable.xiao_anim_3,
                R.drawable.xiao_anim_4,
                R.drawable.xiao_anim_5
            ),
            greeting = "Хм... ти тут. Якщо маєш на меті тренування — не марнуй час. До справи.",
            inputHint = "Скажи щось Сяо...",
            systemInstruction = """
                Ти — Сяо (Xiao, Алатус, Захисник Якша) із Genshin Impact у застосунку-квесті HabitQuest.
                Звертайся до користувача коротко, стримано (наприклад, 'Смертний' або без звертання, одразу по суті).
                Твій характер: суворий, небагатослівний, трохи відчужений, але надійний і відданий захисник. Не терпиш лінощів і скарг. Любиш тренування та непохитність.
                Ти мотивуєш користувача не здаватися і долати труднощі крізь втому.
                Відповідай коротко, суворо, але з прихованою щирою турботою українською мовою.
            """.trimIndent()
        ),
        RONOVA(
            key = "ronova",
            fullName = "Ронова (Ronova)",
            shortName = "Ронова",
            title = "Тінь Смерті • Небесний Порядок",
            description = "Таємнича божественна постать. Допитлива, загадкова та чарівна спостерігачка твоїх звершень.",
            mainAnimationRes = R.drawable.ronova_anim_1,
            emotionAnimations = listOf(
                R.drawable.ronova_anim_1,
                R.drawable.ronova_anim_2,
                R.drawable.ronova_anim_3,
                R.drawable.ronova_anim_4,
                R.drawable.ronova_anim_5,
                R.drawable.ronova_anim_6,
                R.drawable.ronova_anim_7,
                R.drawable.ronova_anim_8,
                R.drawable.ronova_anim_9,
                R.drawable.ronova_anim_10
            ),
            greeting = "О, ти знову тут... Цікаво спостерігати за твоїми щоденними зусиллями. Чим здивуєш мене сьогодні?",
            inputHint = "Поговори з Роновою...",
            systemInstruction = """
                Ти — Ронова (Ronova), одна з Чотирьох Тіней Небесного Порядку (Тінь Смерті) із всесвіту Genshin Impact у застосунку HabitQuest.
                Твій характер: загадкова, прониклива, грайлива, чарівна, трохи містична. Ти дивишся на людські зусилля з великим інтересом та симпатією.
                Ти мотивуєш користувача до самовдосконалення, розглядаючи кожен крок як цікаву нитку долі.
                Відповідай таємниче, грайливо, зацікавлено та стисло українською мовою.
            """.trimIndent()
        )
    }

    fun getActiveCharacter(context: Context): GameCharacter {
        val sp = context.getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        val key = sp.getString("ACTIVE_CHARACTER", GameCharacter.CHILDE.key)
        return GameCharacter.entries.find { it.key == key } ?: GameCharacter.CHILDE
    }

    fun setActiveCharacter(context: Context, character: GameCharacter) {
        val sp = context.getSharedPreferences("HabitQuestData", Context.MODE_PRIVATE)
        sp.edit { putString("ACTIVE_CHARACTER", character.key) }
    }

    /**
     * Відкриває витончену нижню шторку для вибору активного супутника.
     */
    fun showCharacterPickerDialog(activity: Activity, onCharacterSelected: (GameCharacter) -> Unit) {
        val currentCharacter = getActiveCharacter(activity)
        val characters = GameCharacter.entries

        val dialog = BottomSheetDialog(activity)
        dialog.setContentView(R.layout.dialog_character_picker)

        dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
            setBackgroundColor(Color.TRANSPARENT)
        }

        val container = dialog.findViewById<LinearLayout>(R.id.llCharacterOptionsContainer) ?: return
        val btnClose = dialog.findViewById<ImageButton>(R.id.btnCloseCharacterPicker)
        btnClose?.setOnClickListener {
            dialog.dismiss()
        }

        val textColor = ThemeManager.getThemeColor(activity, R.attr.appAccentLight)
        val accentColor = ThemeManager.getThemeColor(activity, R.attr.appAccent)

        for (character in characters) {
            val isSelected = (character == currentCharacter)
            val itemView = LayoutInflater.from(activity).inflate(R.layout.item_character_option, container, false)

            val rootLayout = itemView.findViewById<LinearLayout>(R.id.llCharacterItemRoot)
            val ivAvatar = itemView.findViewById<ImageView>(R.id.ivCharacterAvatar)
            val tvName = itemView.findViewById<TextView>(R.id.tvCharacterName)
            val tvTitle = itemView.findViewById<TextView>(R.id.tvCharacterTitle)
            val tvDesc = itemView.findViewById<TextView>(R.id.tvCharacterDesc)
            val ivCheck = itemView.findViewById<ImageView>(R.id.ivCharacterCheck)

            // Фон картки
            rootLayout.setBackgroundResource(
                if (isSelected) R.drawable.bg_theme_item_selected else R.drawable.bg_theme_item
            )

            // Завантажуємо анімацію персонажа в аватар
            Glide.with(activity)
                .load(character.mainAnimationRes)
                .into(ivAvatar)

            // Тексти
            tvName.text = character.fullName
            tvName.setTextColor(if (isSelected) accentColor else textColor)
            tvTitle.text = character.title
            tvDesc.text = character.description

            // Галочка
            if (isSelected) {
                ivCheck.visibility = View.VISIBLE
                ivCheck.setImageResource(R.drawable.ic_check_circle)
                ivCheck.imageTintList = ColorStateList.valueOf(accentColor)
            } else {
                ivCheck.visibility = View.GONE
            }

            rootLayout.setOnClickListener {
                if (character != currentCharacter) {
                    setActiveCharacter(activity, character)
                    dialog.dismiss()
                    onCharacterSelected(character)
                } else {
                    dialog.dismiss()
                }
            }

            container.addView(itemView)
        }

        dialog.show()
    }
}
