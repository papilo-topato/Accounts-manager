package com.example.accounts_manager.util

import java.math.RoundingMode

fun Double.toIndianCurrency(): String {
    val roundedAmount = toBigDecimal().setScale(2, RoundingMode.HALF_UP).toPlainString()
    val parts = roundedAmount.split('.')
    val whole = parts[0]
    val decimal = parts.getOrElse(1) { "00" }.padEnd(2, '0').take(2)
    val sign = if (whole.startsWith('-')) "-" else ""
    val digits = whole.removePrefix("-")

    if (digits.length <= 3) {
        return "$sign₹$digits.$decimal"
    }

    val lastThree = digits.takeLast(3)
    val leading = digits.dropLast(3)
    val groupedLeading = leading.reversed()
        .chunked(2)
        .joinToString(",")
        .reversed()

    return "$sign₹$groupedLeading,$lastThree.$decimal"
}
