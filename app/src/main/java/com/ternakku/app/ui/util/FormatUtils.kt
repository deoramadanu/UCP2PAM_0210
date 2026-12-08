package com.ternakku.app.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FormatUtils {
    private val rupiahLocale = Locale("in", "ID")

    fun formatRupiah(amount: Int): String {
        val formatter = NumberFormat.getCurrencyInstance(rupiahLocale)
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun formatMillisToIsoDate(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(millis))
    }

    fun formatDisplayDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "Tidak tercatat"
        return try {
            val clean = isoDate.take(10)
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val display = SimpleDateFormat("dd MMM yyyy", rupiahLocale)
            val date = parser.parse(clean)
            if (date != null) display.format(date) else clean
        } catch (_: Exception) {
            isoDate.take(10)
        }
    }
}
