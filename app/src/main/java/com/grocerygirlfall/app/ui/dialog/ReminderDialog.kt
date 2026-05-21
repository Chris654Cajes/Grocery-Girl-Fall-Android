package com.grocerygirlfall.app.ui.dialog

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import com.grocerygirlfall.app.databinding.DialogReminderBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderDialog(
    context: Context,
    private val onSchedule: (triggerAtMs: Long, displayText: String) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogReminderBinding

    private val selectedCalendar = Calendar.getInstance()
    private var dateSelected = false
    private var timeSelected = false

    private val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogReminderBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        // Transparent window chrome so only our rounded drawable shows
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        binding.buttonPickDate.setOnClickListener { showDatePicker() }
        binding.buttonPickTime.setOnClickListener { showTimePicker() }
        binding.buttonCancelReminder.setOnClickListener { dismiss() }

        binding.buttonScheduleReminder.setOnClickListener {
            if (!dateSelected) {
                binding.buttonPickDate.error = "Please select a date"
                return@setOnClickListener
            }
            if (!timeSelected) {
                selectedCalendar.set(Calendar.HOUR_OF_DAY, 9)
                selectedCalendar.set(Calendar.MINUTE, 0)
                selectedCalendar.set(Calendar.SECOND, 0)
                selectedCalendar.set(Calendar.MILLISECOND, 0)
            }
            val triggerMs = selectedCalendar.timeInMillis
            val displayText = "${dateFormat.format(selectedCalendar.time)} at ${timeFormat.format(selectedCalendar.time)}"
            onSchedule(triggerMs, displayText)
            dismiss()
        }
    }

    private fun showDatePicker() {
        val now = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                selectedCalendar.set(Calendar.YEAR, year)
                selectedCalendar.set(Calendar.MONTH, month)
                selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                dateSelected = true
                val display = dateFormat.format(selectedCalendar.time)
                binding.buttonPickDate.text = display
                binding.textViewSelectedDate.text = display
                binding.textViewSelectedDate.visibility = View.GONE
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.minDate = System.currentTimeMillis()
            show()
        }
    }

    private fun showTimePicker() {
        val now = Calendar.getInstance()
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedCalendar.set(Calendar.MINUTE, minute)
                selectedCalendar.set(Calendar.SECOND, 0)
                selectedCalendar.set(Calendar.MILLISECOND, 0)
                timeSelected = true
                val display = timeFormat.format(selectedCalendar.time)
                binding.buttonPickTime.text = display
                binding.textViewSelectedTime.text = display
            },
            now.get(Calendar.HOUR_OF_DAY),
            now.get(Calendar.MINUTE),
            false
        ).show()
    }
}
