// File: ui/dialog/ImportDialog.kt
package com.grocerygirlfall.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import com.grocerygirlfall.app.databinding.DialogImportBinding

class ImportDialog(
    context: Context,
    private val onChooseFile: () -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogImportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogImportBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        binding.buttonCancelImport.setOnClickListener { dismiss() }
        binding.buttonChooseFile.setOnClickListener {
            onChooseFile()
            dismiss()
        }
    }
}
