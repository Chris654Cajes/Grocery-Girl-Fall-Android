// File: ui/dialog/ExportDialog.kt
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
import android.widget.TextView
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.databinding.DialogExportBinding
import com.grocerygirlfall.app.util.DateRangeResolver
import com.grocerygirlfall.app.util.ExportFormat
import com.grocerygirlfall.app.util.RangePreset
import java.time.LocalDate

class ExportDialog(
    context: Context,
    private val onGenerate: (RangePreset, LocalDate?, LocalDate?, ExportFormat) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogExportBinding

    private var selectedPreset = RangePreset.DAILY
    private var selectedFormat = ExportFormat.PDF
    private var customStart: LocalDate? = null
    private var customEnd: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogExportBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        updateRangeLabel()
        refreshRangeChips()
        refreshFormatChips()

        binding.chipDaily.setOnClickListener { selectPreset(RangePreset.DAILY) }
        binding.chipWeekly.setOnClickListener { selectPreset(RangePreset.WEEKLY) }
        binding.chipMonthly.setOnClickListener { selectPreset(RangePreset.MONTHLY) }
        binding.chipYearly.setOnClickListener { selectPreset(RangePreset.YEARLY) }
        binding.chipCustom.setOnClickListener { selectPreset(RangePreset.CUSTOM) }

        binding.chipFormatPdf.setOnClickListener { selectFormat(ExportFormat.PDF) }
        binding.chipFormatPng.setOnClickListener { selectFormat(ExportFormat.PNG) }
        binding.chipFormatBoth.setOnClickListener { selectFormat(ExportFormat.BOTH) }

        binding.buttonPickCustomRange.setOnClickListener { showCustomRangePicker() }

        binding.buttonCancelExport.setOnClickListener { dismiss() }
        binding.buttonGenerateReport.setOnClickListener {
            if (selectedPreset == RangePreset.CUSTOM && (customStart == null)) {
                showCustomRangePicker()
                return@setOnClickListener
            }
            onGenerate(selectedPreset, customStart, customEnd, selectedFormat)
            dismiss()
        }
    }

    private fun selectPreset(preset: RangePreset) {
        selectedPreset = preset
        binding.buttonPickCustomRange.visibility =
            if (preset == RangePreset.CUSTOM) View.VISIBLE else View.GONE
        refreshRangeChips()
        updateRangeLabel()
    }

    private fun selectFormat(format: ExportFormat) {
        selectedFormat = format
        refreshFormatChips()
    }

    private fun showCustomRangePicker() {
        GameCalendarDialog(
            context = context,
            mode = CalendarMode.RANGE,
            initialMonth = LocalDate.now(),
            onConfirmRange = { start, end ->
                customStart = start
                customEnd = end
                updateRangeLabel()
            }
        ).show()
    }

    private fun updateRangeLabel() {
        val label = if (selectedPreset == RangePreset.CUSTOM) {
            if (customStart != null && customEnd != null) {
                DateRangeResolver.resolve(RangePreset.CUSTOM, customStart, customEnd).label
            } else {
                context.getString(R.string.select_date_range)
            }
        } else {
            DateRangeResolver.resolve(selectedPreset).label
        }
        binding.textSelectedRangeLabel.text = label
    }

    private fun refreshRangeChips() {
        val chips = mapOf(
            RangePreset.DAILY to binding.chipDaily,
            RangePreset.WEEKLY to binding.chipWeekly,
            RangePreset.MONTHLY to binding.chipMonthly,
            RangePreset.YEARLY to binding.chipYearly,
            RangePreset.CUSTOM to binding.chipCustom
        )
        chips.forEach { (preset, chip: TextView) ->
            chip.setBackgroundResource(
                if (preset == selectedPreset) R.drawable.chip_background_selected
                else R.drawable.chip_background_unselected
            )
        }
    }

    private fun refreshFormatChips() {
        val chips = mapOf(
            ExportFormat.PDF to binding.chipFormatPdf,
            ExportFormat.PNG to binding.chipFormatPng,
            ExportFormat.BOTH to binding.chipFormatBoth
        )
        chips.forEach { (format, chip: TextView) ->
            chip.setBackgroundResource(
                if (format == selectedFormat) R.drawable.chip_background_selected
                else R.drawable.chip_background_unselected
            )
        }
    }
}
