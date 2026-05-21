package com.grocerygirlfall.app.ui.dialog

import android.app.Dialog
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import com.grocerygirlfall.app.databinding.DialogPasteListBinding
import com.grocerygirlfall.app.util.GroceryListParser

class PasteListDialog(
    context: Context,
    private val existingNames: List<String>,
    private val onImport: (items: List<String>, skipped: Int) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogPasteListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogPasteListBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        // Transparent window chrome so only our rounded drawable shows
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        tryPasteFromClipboard()

        binding.buttonCancelPaste.setOnClickListener { dismiss() }

        binding.buttonImport.setOnClickListener {
            val rawText = binding.editTextPaste.text?.toString().orEmpty()
            if (rawText.isBlank()) {
                binding.textInputLayoutPaste.error = "Please paste or type your grocery list"
                return@setOnClickListener
            }
            binding.textInputLayoutPaste.error = null
            val (items, skipped) = GroceryListParser.parse(rawText, existingNames)
            onImport(items, skipped)
            dismiss()
        }
    }

    private fun tryPasteFromClipboard() {
        try {
            val clipboard =
                context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = clipboard?.primaryClip
            if (clip != null && clip.itemCount > 0) {
                val text = clip.getItemAt(0).coerceToText(context)?.toString()
                if (!text.isNullOrBlank()) {
                    binding.editTextPaste.setText(text)
                    binding.editTextPaste.setSelection(text.length)
                }
            }
        } catch (e: Exception) {
            // Clipboard access may fail on some devices; ignore silently
        }
    }
}
