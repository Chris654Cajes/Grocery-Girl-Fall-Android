// File: ui/dialog/GameCalendarDialog.kt
package com.grocerygirlfall.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.GridLayout
import android.widget.TextView
import com.grocerygirlfall.app.R
import com.grocerygirlfall.app.databinding.DialogCalendarBinding
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

enum class CalendarMode { SINGLE, RANGE }

/**
 * Custom arcade-styled calendar dialog supporting either a single-date pick
 * (used for scheduling shopping reminders) or an inclusive date-range pick
 * (used for custom export windows).
 */
class GameCalendarDialog(
    context: Context,
    private val mode: CalendarMode,
    private val initialMonth: LocalDate = LocalDate.now(),
    private val minDate: LocalDate? = null,
    private val onConfirmSingle: ((LocalDate) -> Unit)? = null,
    private val onConfirmRange: ((LocalDate, LocalDate) -> Unit)? = null
) : Dialog(context) {

    private lateinit var binding: DialogCalendarBinding
    private var displayedMonth: YearMonth = YearMonth.from(initialMonth)

    private var singleSelected: LocalDate? = null
    private var rangeStart: LocalDate? = null
    private var rangeEnd: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogCalendarBinding.inflate(LayoutInflater.from(context))
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        binding.textCalendarTitle.text = if (mode == CalendarMode.SINGLE) {
            context.getString(R.string.select_date)
        } else {
            context.getString(R.string.select_date_range)
        }
        binding.textRangeSummary.visibility = if (mode == CalendarMode.RANGE) View.VISIBLE else View.GONE

        buildWeekdayHeader()
        renderMonth()

        binding.buttonPrevMonth.setOnClickListener {
            displayedMonth = displayedMonth.minusMonths(1)
            renderMonth()
        }
        binding.buttonNextMonth.setOnClickListener {
            displayedMonth = displayedMonth.plusMonths(1)
            renderMonth()
        }
        binding.buttonCalendarCancel.setOnClickListener { dismiss() }
        binding.buttonCalendarConfirm.setOnClickListener { confirm() }
    }

    private fun buildWeekdayHeader() {
        binding.weekdayHeader.removeAllViews()
        val firstDow = DayOfWeek.SUNDAY
        for (i in 0..6) {
            val dow = firstDow.plus(i.toLong())
            val label = dow.getDisplayName(TextStyle.NARROW, Locale.getDefault())
            val tv = TextView(context).apply {
                text = label
                gravity = Gravity.CENTER
                setTextColor(context.getColor(R.color.text_secondary_dark))
                textSize = 12f
                layoutParams = android.widget.LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            }
            binding.weekdayHeader.addView(tv)
        }
    }

    private fun renderMonth() {
        val monthLabel = displayedMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())
        binding.textMonthYear.text = "$monthLabel ${displayedMonth.year}"

        binding.calendarGrid.removeAllViews()
        binding.calendarGrid.columnCount = 7

        val firstOfMonth = displayedMonth.atDay(1)
        // Sunday-first offset (DayOfWeek.SUNDAY.value == 7 in ISO, normalize to 0..6 with Sunday=0)
        val isoValue = firstOfMonth.dayOfWeek.value % 7 // Monday=1..Sunday=0? ISO: Mon=1..Sun=7 -> %7 makes Sun=0
        val leadingBlanks = isoValue
        val daysInMonth = displayedMonth.lengthOfMonth()
        val today = LocalDate.now()

        val cellSizePx = (context.resources.displayMetrics.widthPixels * 0.92 / 7).toInt()

        for (i in 0 until leadingBlanks) {
            val blank = View(context)
            val params = GridLayout.LayoutParams().apply {
                width = cellSizePx
                height = cellSizePx
                rowSpec = GridLayout.spec(0)
                columnSpec = GridLayout.spec(i)
            }
            blank.layoutParams = params
            binding.calendarGrid.addView(blank)
        }

        for (day in 1..daysInMonth) {
            val date = displayedMonth.atDay(day)
            val cell = buildDayCell(date, today, cellSizePx)
            val position = leadingBlanks + day - 1
            val params = GridLayout.LayoutParams().apply {
                width = cellSizePx
                height = cellSizePx
                rowSpec = GridLayout.spec(position / 7)
                columnSpec = GridLayout.spec(position % 7)
            }
            cell.layoutParams = params
            binding.calendarGrid.addView(cell)
        }

        updateRangeSummary()
    }

    private fun buildDayCell(date: LocalDate, today: LocalDate, sizePx: Int): TextView {
        val disabled = minDate != null && date.isBefore(minDate)
        val tv = TextView(context).apply {
            text = date.dayOfMonth.toString()
            gravity = Gravity.CENTER
            textSize = 14f
            setTextColor(
                if (disabled) context.getColor(R.color.text_secondary_dark)
                else context.getColor(R.color.white)
            )
            alpha = if (disabled) 0.35f else 1f
            isEnabled = !disabled
            background = backgroundFor(date, today)
            if (!disabled) {
                setOnClickListener {
                    handleDayTap(date)
                    renderMonth()
                }
            }
        }
        return tv
    }

    private fun backgroundFor(date: LocalDate, today: LocalDate): android.graphics.drawable.Drawable? {
        val isSelectedSingle = mode == CalendarMode.SINGLE && date == singleSelected
        val isRangeStart = mode == CalendarMode.RANGE && date == rangeStart
        val isRangeEnd = mode == CalendarMode.RANGE && date == rangeEnd
        val isInRange = mode == CalendarMode.RANGE && rangeStart != null && rangeEnd != null &&
            date.isAfter(rangeStart) && date.isBefore(rangeEnd)

        return when {
            isSelectedSingle || isRangeStart || isRangeEnd ->
                context.getDrawable(R.drawable.calendar_day_selected)
            isInRange ->
                context.getDrawable(R.drawable.calendar_day_in_range)
            date == today ->
                context.getDrawable(R.drawable.calendar_day_today)
            else ->
                context.getDrawable(R.drawable.calendar_day_default)
        }
    }

    private fun handleDayTap(date: LocalDate) {
        if (mode == CalendarMode.SINGLE) {
            singleSelected = date
            return
        }
        when {
            rangeStart == null || (rangeStart != null && rangeEnd != null) -> {
                rangeStart = date
                rangeEnd = null
            }
            rangeStart != null && rangeEnd == null -> {
                if (date.isBefore(rangeStart)) {
                    rangeEnd = rangeStart
                    rangeStart = date
                } else {
                    rangeEnd = date
                }
            }
        }
    }

    private fun updateRangeSummary() {
        if (mode != CalendarMode.RANGE) return
        val start = rangeStart
        val end = rangeEnd
        binding.textRangeSummary.text = when {
            start != null && end != null -> "${formatShort(start)} \u2013 ${formatShort(end)}"
            start != null -> "${formatShort(start)} \u2013 select end date"
            else -> context.getString(R.string.select_date_range)
        }
    }

    private fun formatShort(date: LocalDate): String {
        val month = date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        return "$month ${date.dayOfMonth}, ${date.year}"
    }

    private fun confirm() {
        if (mode == CalendarMode.SINGLE) {
            val selected = singleSelected ?: LocalDate.now()
            onConfirmSingle?.invoke(selected)
            dismiss()
        } else {
            val start = rangeStart
            val end = rangeEnd ?: start
            if (start != null && end != null) {
                onConfirmRange?.invoke(start, end)
                dismiss()
            }
        }
    }
}
