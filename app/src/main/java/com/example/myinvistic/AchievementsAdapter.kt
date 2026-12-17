package com.example.myinvistic

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AchievementsAdapter(
    private var letters: List<AchievementLetter>,
    private var currentLevel: Int,
    private val onLetterClick: (AchievementLetter, Boolean) -> Unit
) : RecyclerView.Adapter<AchievementsAdapter.AchievementViewHolder>() {

    class AchievementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rootLayout: View = itemView.findViewById(R.id.llAchievementItemRoot)
        val ivIcon: ImageView = itemView.findViewById(R.id.ivAchievementIcon)
        val tvLevelBadge: TextView = itemView.findViewById(R.id.tvAchievementLevelBadge)
        val tvStage: TextView = itemView.findViewById(R.id.tvAchievementStage)
        val tvTitle: TextView = itemView.findViewById(R.id.tvAchievementTitle)
        val tvSnippet: TextView = itemView.findViewById(R.id.tvAchievementSnippet)
        val tvAction: TextView = itemView.findViewById(R.id.tvAchievementAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AchievementViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_achievement_letter, parent, false)
        return AchievementViewHolder(view)
    }

    override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
        val letter = letters[position]
        val isUnlocked = currentLevel >= letter.level

        val context = holder.itemView.context
        val accentColor = ThemeManager.getThemeColor(context, R.attr.appAccent)
        val mutedColor = ThemeManager.getThemeColor(context, R.attr.appTextMuted)
        val textLight = ThemeManager.getThemeColor(context, R.attr.appAccentLight)

        holder.tvLevelBadge.text = "Рівень ${letter.level}"

        if (isUnlocked) {
            holder.rootLayout.alpha = 1.0f
            holder.ivIcon.setImageResource(R.drawable.ic_envelope)
            holder.ivIcon.imageTintList = ColorStateList.valueOf(accentColor)
            holder.tvTitle.text = letter.title
            holder.tvTitle.setTextColor(textLight)
            holder.tvStage.text = letter.relationshipStage
            holder.tvStage.setTextColor(accentColor)
            holder.tvSnippet.text = letter.letterText
            holder.tvAction.text = "✉️"
        } else {
            holder.rootLayout.alpha = 0.65f
            holder.ivIcon.setImageResource(R.drawable.ic_lock)
            holder.ivIcon.imageTintList = ColorStateList.valueOf(mutedColor)
            holder.tvTitle.text = "Лист рівня ${letter.level}"
            holder.tvTitle.setTextColor(mutedColor)
            holder.tvStage.text = "Заблоковано"
            holder.tvStage.setTextColor(mutedColor)
            holder.tvSnippet.text = "Досягни рівня ${letter.level}, щоб відкрити цей лист"
            holder.tvAction.text = "🔒"
        }

        holder.rootLayout.setOnClickListener {
            holder.rootLayout.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(90)
                .withEndAction {
                    holder.rootLayout.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(120)
                        .start()
                    onLetterClick(letter, isUnlocked)
                }
                .start()
        }
    }

    override fun getItemCount(): Int = letters.size

    fun updateData(newLetters: List<AchievementLetter>, newLevel: Int) {
        letters = newLetters
        currentLevel = newLevel
        notifyDataSetChanged()
    }
}
