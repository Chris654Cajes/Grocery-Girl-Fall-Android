package com.grocerygirlfall.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.data.entity.Quest
import com.grocerygirlfall.app.databinding.ItemQuestBinding
import java.util.Locale

private val ICON_MAP = mapOf(
    "quest" to R.drawable.ic_quest,
    "check_circle" to R.drawable.ic_check_circle,
    "star" to R.drawable.ic_star_filled,
    "import" to R.drawable.ic_import,
    "export" to R.drawable.ic_export,
    "alarm" to R.drawable.ic_alarm
)

class QuestAdapter(
    private val onClaim: (Quest) -> Unit
) : ListAdapter<Quest, QuestAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQuestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onClaim)
    }

    class ViewHolder(private val binding: ItemQuestBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(quest: Quest, onClaim: (Quest) -> Unit) {
            val typeStr = quest.type.name.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase() }
            binding.textQuestTitle.text = "[$typeStr] ${quest.title}"
            binding.textQuestDesc.text =
                "${quest.description} \u00b7 ${quest.currentValue}/${quest.targetValue}"
            binding.textQuestReward.text =
                "+${quest.xpReward} XP \u00b7 +${quest.coinReward} coins"

            binding.imageQuestIcon.setImageResource(ICON_MAP[quest.iconKey] ?: R.drawable.ic_quest)

            when {
                quest.isClaimed -> {
                    binding.questRoot.setBackgroundResource(R.drawable.quest_row_background_complete)
                    binding.buttonClaimQuest.text = binding.root.context.getString(R.string.quest_claimed)
                    binding.buttonClaimQuest.isEnabled = false
                    binding.buttonClaimQuest.alpha = 0.6f
                }
                quest.isCompleted -> {
                    binding.questRoot.setBackgroundResource(R.drawable.quest_row_background_complete)
                    binding.buttonClaimQuest.text = binding.root.context.getString(R.string.quest_claim)
                    binding.buttonClaimQuest.isEnabled = true
                    binding.buttonClaimQuest.alpha = 1.0f
                }
                else -> {
                    binding.questRoot.setBackgroundResource(R.drawable.quest_row_background)
                    binding.buttonClaimQuest.text = binding.root.context.getString(R.string.quest_claim)
                    binding.buttonClaimQuest.isEnabled = false
                    binding.buttonClaimQuest.alpha = 0.4f
                }
            }

            binding.buttonClaimQuest.setOnClickListener {
                if (quest.isCompleted && !quest.isClaimed) onClaim(quest)
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Quest>() {
        override fun areItemsTheSame(oldItem: Quest, newItem: Quest) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Quest, newItem: Quest) = oldItem == newItem
    }
}
