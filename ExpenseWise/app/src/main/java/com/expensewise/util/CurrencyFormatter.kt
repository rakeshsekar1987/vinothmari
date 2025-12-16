package com.expensewise.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object CurrencyFormatter {
    
    private val indianLocale = Locale("en", "IN")
    private val indianFormat = NumberFormat.getCurrencyInstance(indianLocale).apply {
        currency = Currency.getInstance("INR")
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }
    
    fun format(amount: Double, showSymbol: Boolean = true): String {
        return if (showSymbol) {
            indianFormat.format(amount)
        } else {
            formatNumber(amount)
        }
    }
    
    fun formatCompact(amount: Double): String {
        return when {
            amount >= 10000000 -> String.format("%.1fCr", amount / 10000000)
            amount >= 100000 -> String.format("%.1fL", amount / 100000)
            amount >= 1000 -> String.format("%.1fK", amount / 1000)
            else -> format(amount)
        }
    }
    
    fun formatNumber(number: Double): String {
        val format = NumberFormat.getInstance(indianLocale)
        format.maximumFractionDigits = 2
        format.minimumFractionDigits = 0
        return format.format(number)
    }
    
    fun formatWithSign(amount: Double, isExpense: Boolean): String {
        val sign = if (isExpense) "-" else "+"
        return "$sign${format(kotlin.math.abs(amount))}"
    }
    
    fun parseAmount(amountString: String): Double? {
        return amountString
            .replace(",", "")
            .replace("₹", "")
            .replace("Rs", "")
            .replace("INR", "")
            .trim()
            .toDoubleOrNull()
    }
}
