// File: ui/dialog/AchievementsDialog.kt
package com.grocerygirlfall.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import com.grocerygirlfall.app.data.entity.Achievement
import com.grocerygirlfall.app.databinding.DialogAchievementsBinding
import com.grocerygirlfall.app.ui.adapter.AchievementAdapter

class AchievementsDialog(
    context: Context,
    private val initialAchievements: List<Achievement>
) : Dialog(context) {

    private lateinit var binding: DialogAchievementsBinding
    private val adapter = AchievementAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogAchievementsBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.94).toInt(),
            (context.resources.displayMetrics.heightPixels * 0.75).toInt()
        )

        binding.recyclerViewAchievements.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewAchievements.adapter = adapter
        binding.buttonCloseAchievements.setOnClickListener { dismiss() }

        submitList(initialAchievements)
    }

    fun submitList(achievements: List<Achievement>) {
        adapter.submitList(achievements)
        if (::binding.isInitialized) {
            binding.textNoAchievements.visibility = if (achievements.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}
