package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

object FormatUtils {
    private val localeEsMx = Locale("es", "MX")

    fun todayIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun tomorrowIsoDate(): String {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun isoDateFromMillis(utcMillis: Long): String {
        // Material3 DatePicker returns UTC midnight millis; extract UTC Y/M/D to avoid off-by-one day in Mexico timezones
        val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val year = utcCal.get(Calendar.YEAR)
        val month = utcCal.get(Calendar.MONTH) + 1
        val day = utcCal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun utcMillisFromIsoDate(isoDate: String?): Long? {
        val parts = isoDate?.split("-") ?: return null
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(y, m - 1, d, 0, 0, 0)
        }.timeInMillis
    }

    fun parseLocalDateCalendar(isoDate: String?): Calendar? {
        val parts = isoDate?.split("-") ?: return null
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            clear()
            set(y, m - 1, d, 0, 0, 0)
        }
    }

    fun parseAppointmentDateTimeMillis(isoDate: String?, hhMm: String?): Long? {
        val cal = parseLocalDateCalendar(isoDate) ?: return null
        val timeParts = hhMm?.split(":") ?: return null
        if (timeParts.size != 2) return null
        val hour = timeParts[0].toIntOrNull() ?: return null
        val minute = timeParts[1].toIntOrNull() ?: return null
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun formatShortDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "Sin fecha"
        if (isoDate == todayIsoDate()) return "Hoy"
        if (isoDate == tomorrowIsoDate()) return "Mañana"
        val cal = parseLocalDateCalendar(isoDate) ?: return isoDate
        val sdf = SimpleDateFormat("EEE d MMM", localeEsMx)
        return sdf.format(cal.time).replaceFirstChar { it.uppercase(localeEsMx) }
    }

    fun formatFullSpanishDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "fecha por confirmar"
        val cal = parseLocalDateCalendar(isoDate) ?: return isoDate
        val sdf = SimpleDateFormat("EEEE d 'de' MMMM", localeEsMx)
        return sdf.format(cal.time)
    }

    fun formatTimeLabel(hhMm: String?): String {
        if (hhMm.isNullOrBlank()) return "Hora por confirmar"
        val parts = hhMm.split(":")
        if (parts.size != 2) return hhMm
        val h = parts[0].toIntOrNull() ?: return hhMm
        val m = parts[1].toIntOrNull() ?: return hhMm
        val suffix = if (h < 12) "a.m." else "p.m."
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, suffix)
    }

    fun formatMxn(amount: Double): String {
        if (amount <= 0.0) return "Sin monto"
        val formatter = NumberFormat.getCurrencyInstance(localeEsMx).apply {
            maximumFractionDigits = 0
        }
        return "${formatter.format(amount.roundToLong())} MXN"
    }

    fun monthTitle(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
        }
        val sdf = SimpleDateFormat("MMMM yyyy", localeEsMx)
        return sdf.format(cal.time).replaceFirstChar { it.uppercase(localeEsMx) }
    }

    /**
     * Returns 42 (or 35) calendar cells starting Monday as the first day of week.
     * Null entries are leading/trailing padding days.
     */
    fun buildMonthCells(year: Int, monthZeroBased: Int): List<String?> {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
        }
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2 ... Sat=7
        val leadingBlanks = (firstDayOfWeek - Calendar.MONDAY + 7) % 7
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = MutableList<String?>(leadingBlanks) { null }
        for (day in 1..daysInMonth) {
            cells.add(String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day))
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    /**
     * Returns the 7 ISO dates (Monday..Sunday) containing the given anchor ISO date.
     */
    fun buildWeekDates(anchorIsoDate: String): List<String> {
        val cal = parseLocalDateCalendar(anchorIsoDate) ?: Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val offsetToMonday = (dow - Calendar.MONDAY + 7) % 7
        cal.add(Calendar.DAY_OF_MONTH, -offsetToMonday)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return (0 until 7).map { index ->
            val dayIso = sdf.format(cal.time)
            if (index < 6) cal.add(Calendar.DAY_OF_MONTH, 1)
            dayIso
        }
    }

    fun shiftIsoDateDays(isoDate: String, deltaDays: Int): String {
        val cal = parseLocalDateCalendar(isoDate) ?: Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun dayNumberFromIso(isoDate: String): String {
        return isoDate.split("-").getOrNull(2)?.toIntOrNull()?.toString() ?: ""
    }

    fun shortWeekdayLabel(isoDate: String): String {
        val cal = parseLocalDateCalendar(isoDate) ?: return ""
        return SimpleDateFormat("EEE", localeEsMx).format(cal.time)
            .replace(".", "")
            .take(3)
            .replaceFirstChar { it.uppercase(localeEsMx) }
    }
}
