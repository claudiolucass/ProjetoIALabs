package com.example.stockmonitor.util

import java.text.NumberFormat
import java.util.Locale

object Formatters {
    private val brLocale = Locale("pt", "BR")

    fun currency(value: Double): String =
        "R$ " + NumberFormat.getNumberInstance(brLocale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(value)

    fun number(value: Long): String =
        NumberFormat.getNumberInstance(brLocale).format(value)

    fun percent(value: Double): String =
        String.format(brLocale, "%s%.2f%%", if (value >= 0) "+" else "", value)

    fun signedCurrency(value: Double): String =
        (if (value >= 0) "+ " else "- ") + currency(kotlin.math.abs(value))
}