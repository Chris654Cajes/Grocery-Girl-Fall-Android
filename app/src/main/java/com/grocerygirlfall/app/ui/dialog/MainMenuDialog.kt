package com.grocerygirlfall.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import com.grocerygirlfall.app.databinding.DialogMainMenuBinding

class MainMenuDialog(
    context: Context,
    private val onAction: (Action) -> Unit
) : Dialog(context) {

    enum class Action {
        PASTE, IMPORT, EXPORT, REMINDER, QUESTS, ACHIEVEMENTS, CLEAR_ALL
    }

    private lateinit var binding: DialogMainMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogMainMenuBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.94).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        binding.buttonCloseMenu.setOnClickListener { dismiss() }

        binding.menuPaste.setOnClickListener { 
            onAction(Action.PASTE)
            dismiss()
        }
        binding.menuImport.setOnClickListener { 
            onAction(Action.IMPORT)
            dismiss()
        }
        binding.menuExport.setOnClickListener { 
            onAction(Action.EXPORT)
            dismiss()
        }
        binding.menuReminder.setOnClickListener { 
            onAction(Action.REMINDER)
            dismiss()
        }
        binding.menuQuests.setOnClickListener { 
            onAction(Action.QUESTS)
            dismiss()
        }
        binding.menuAchievements.setOnClickListener { 
            onAction(Action.ACHIEVEMENTS)
            dismiss()
        }
        binding.menuClearAll.setOnClickListener { 
            onAction(Action.CLEAR_ALL)
            dismiss()
        }
    }
}
