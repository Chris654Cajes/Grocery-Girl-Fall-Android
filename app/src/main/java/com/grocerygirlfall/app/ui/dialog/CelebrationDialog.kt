// File: ui/dialog/CelebrationDialog.kt
package com.grocerygirlfall.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.databinding.DialogCelebrationBinding

class CelebrationDialog(
    context: Context,
    private val title: String,
    private val message: String,
    private val rewardText: String? = null,
    private val iconRes: Int = R.drawable.ic_trophy
) : Dialog(context) {

    private lateinit var binding: DialogCelebrationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogCelebrationBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.85).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        binding.imageCelebration.setImageResource(iconRes)
        binding.textCelebrationTitle.text = title
        binding.textCelebrationMessage.text = message

        if (!rewardText.isNullOrBlank()) {
            binding.textCelebrationReward.text = rewardText
            binding.textCelebrationReward.visibility = View.VISIBLE
        }

        binding.buttonCelebrationClose.setOnClickListener { dismiss() }
    }
}
