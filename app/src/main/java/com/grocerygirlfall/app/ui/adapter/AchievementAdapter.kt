// File: ui/adapter/AchievementAdapter.kt
package com.grocerygirlfall.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.data.entity.Achievement
import com.grocerygirlfall.app.databinding.ItemAchievementBinding

private val ICON_MAP = mapOf(
    "quest" to R.drawable.ic_quest,
    "trophy" to R.drawable.ic_trophy,
    "check_circle" to R.drawable.ic_check_circle,
    "star" to R.drawable.ic_star_filled,
    "import" to R.drawable.ic_import,
    "flame" to R.drawable.ic_flame,
    "alarm" to R.drawable.ic_alarm,
    "export" to R.drawable.ic_export
)

class AchievementAdapter : ListAdapter<Achievement, AchievementAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAchievementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemAchievementBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(achievement: Achievement) {
            binding.textAchievementTitle.text = achievement.title
            binding.textAchievementDesc.text = achievement.description

            val iconRes = ICON_MAP[achievement.iconKey] ?: R.drawable.ic_trophy
            binding.imageAchievementBadge.setImageResource(iconRes)

            if (achievement.isUnlocked) {
                binding.imageAchievementBadge.setBackgroundResource(R.drawable.achievement_badge_unlocked)
                binding.root.alpha = 1.0f
                binding.textAchievementReward.text = "\u2713"
            } else {
                binding.imageAchievementBadge.setBackgroundResource(R.drawable.achievement_badge_locked)
                binding.root.alpha = 0.75f
                binding.textAchievementReward.text = "+${achievement.xpReward} XP"
            }

            val progress = if (achievement.targetValue > 0) {
                ((achievement.currentValue.toFloat() / achievement.targetValue.toFloat()) * 100).toInt().coerceIn(0, 100)
            } else 0
            binding.progressAchievement.progress = if (achievement.isUnlocked) 100 else progress
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Achievement>() {
        override fun areItemsTheSame(oldItem: Achievement, newItem: Achievement) = oldItem.key == newItem.key
        override fun areContentsTheSame(oldItem: Achievement, newItem: Achievement) = oldItem == newItem
    }
}
