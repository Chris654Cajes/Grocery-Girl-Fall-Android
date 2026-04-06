// File: ui/dialog/AddEditItemDialog.kt
package com.grocerygirlfall.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.data.entity.GroceryItem
import com.grocerygirlfall.app.databinding.DialogAddEditItemBinding

/**
 * Dialog for adding or editing grocery items.
 * Supports both quantity and measurement input modes.
 */
class AddEditItemDialog(
    private val context: Context,
    private val item: GroceryItem? = null,
    private val onSave: (name: String, quantity: Int?, measurement: String?, measurementValue: Double?) -> Unit
) {

    private lateinit var binding: DialogAddEditItemBinding
    private lateinit var dialog: Dialog
    private var isMeasurementMode = false

    fun show() {
        dialog = Dialog(context)
        binding = DialogAddEditItemBinding.inflate(dialog.layoutInflater)
        dialog.setContentView(binding.root)

        // Configure dialog window with proper width constraints
        dialog.window?.apply {
            // Set dialog width to 85% of screen width
            val screenWidth = context.resources.displayMetrics.widthPixels
            val dialogWidth = (screenWidth * 0.85).toInt()
            
            setLayout(
                dialogWidth,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            
            // Set rounded background and attributes
            setBackgroundDrawableResource(R.drawable.dialog_background)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            
            // Set window attributes for better appearance
            val attributes = attributes
            attributes.dimAmount = 0.5f // Semi-transparent background
            setAttributes(attributes)
        }

        setupUI()
        setupListeners()
        dialog.show()
    }

    private fun setupUI() {
        // Set title based on mode
        binding.dialogTitle.text = if (item == null) {
            context.getString(R.string.add_new_item)
        } else {
            context.getString(R.string.edit_item)
        }

        // Populate fields if editing
        item?.let {
            binding.editTextItemName.setText(it.name)

            if (it.quantity != null && it.quantity > 0) {
                // Quantity mode
                binding.switchInputMode.isChecked = false
                binding.editTextQuantity.setText(it.quantity.toString())
                isMeasurementMode = false
                updateInputModeVisibility()
            } else if (!it.measurement.isNullOrBlank()) {
                // Measurement mode
                binding.switchInputMode.isChecked = true
                binding.autoCompleteMeasurement.setText(it.measurement, false)
                it.measurementValue?.let { value ->
                    binding.editTextMeasurementValue.setText(value.toString())
                }
                isMeasurementMode = true
                updateInputModeVisibility()
            }
        }

        // Setup measurement dropdown
        val measurementUnits = context.resources.getStringArray(R.array.measurement_units)
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, measurementUnits)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.autoCompleteMeasurement.setAdapter(adapter)
    }

    private fun setupListeners() {
        // Toggle between quantity and measurement mode
        binding.switchInputMode.setOnCheckedChangeListener { _, isChecked ->
            isMeasurementMode = isChecked
            updateInputModeVisibility()
        }

        // Save button
        binding.buttonSave.setOnClickListener {
            saveItem()
        }

        // Cancel button
        binding.buttonCancel.setOnClickListener {
            dialog.dismiss()
        }

        // Clear error when user types
        binding.editTextItemName.doAfterTextChanged {
            binding.textInputLayoutName.error = null
        }
    }

    private fun updateInputModeVisibility() {
        if (isMeasurementMode) {
            binding.textInputLayoutQuantity.visibility = android.view.View.GONE
            binding.measurementLayout.visibility = android.view.View.VISIBLE
        } else {
            binding.textInputLayoutQuantity.visibility = android.view.View.VISIBLE
            binding.measurementLayout.visibility = android.view.View.GONE
        }
    }

    private fun saveItem() {
        val name = binding.editTextItemName.text?.toString()?.trim() ?: ""

        // Validate name
        if (name.isBlank()) {
            binding.textInputLayoutName.error = context.getString(R.string.enter_item_name)
            binding.editTextItemName.requestFocus()
            return
        }

        var quantity: Int? = null
        var measurement: String? = null
        var measurementValue: Double? = null

        if (isMeasurementMode) {
            measurement = binding.autoCompleteMeasurement.text?.toString()?.trim()
            val valueText = binding.editTextMeasurementValue.text?.toString()?.trim()
            if (!valueText.isNullOrBlank()) {
                measurementValue = valueText.toDoubleOrNull()
            }
        } else {
            val quantityText = binding.editTextQuantity.text?.toString()?.trim()
            if (!quantityText.isNullOrBlank()) {
                quantity = quantityText.toIntOrNull()
            }
        }

        onSave(name, quantity, measurement, measurementValue)
        dialog.dismiss()
    }

    fun dismiss() {
        if (::dialog.isInitialized && dialog.isShowing) {
            dialog.dismiss()
        }
    }
}