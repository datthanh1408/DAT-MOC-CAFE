package com.example.datmoccoffee.core.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val vndFormat = NumberFormat.getNumberInstance(Locale("vi", "VN"))

    fun formatVnd(amount: Double): String {
        return "${vndFormat.format(amount.toLong())}đ"
    }
}