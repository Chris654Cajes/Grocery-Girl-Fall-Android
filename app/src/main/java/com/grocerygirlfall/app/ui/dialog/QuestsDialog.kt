// File: ui/dialog/QuestsDialog.kt
package com.grocerygirlfall.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import com.grocerygirlfall.app.data.entity.DailyQuest
import com.grocerygirlfall.app.databinding.DialogQuestsBinding
import com.grocerygirlfall.app.ui.adapter.QuestAdapter

class QuestsDialog(
    context: Context,
    private val initialQuests: List<DailyQuest>,
    private val onClaim: (DailyQuest) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogQuestsBinding
    private val adapter = QuestAdapter { quest -> onClaim(quest) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogQuestsBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.94).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        binding.recyclerViewQuests.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewQuests.adapter = adapter
        binding.buttonCloseQuests.setOnClickListener { dismiss() }

        submitList(initialQuests)
    }

    fun submitList(quests: List<DailyQuest>) {
        adapter.submitList(quests)
    }
}
