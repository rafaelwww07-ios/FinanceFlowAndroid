package com.rafaelmukhametov.financeflow.util

import java.text.NumberFormat
import java.util.*

object CurrencyFormatter {
    fun format(amount: Double, currencyCode: String = "USD", maximumFractionDigits: Int = 2): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
        formatter.currency = Currency.getInstance(currencyCode)
        formatter.maximumFractionDigits = maximumFractionDigits
        return formatter.format(amount)
    }
}


