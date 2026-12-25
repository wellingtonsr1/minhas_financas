package br.com.minhasfinancas.accounts.format

import kotlin.math.abs

object MoneyFormat {

    fun parseCents(input: String): Long? {
        var cleaned = input.trim().replace("R$", "").replace(" ", "")
        cleaned = cleaned.replace("\u00A0", "")
        if (cleaned.isEmpty()) return null
        if (cleaned.contains(',')) {
            cleaned = cleaned.replace(".", "").replace(',', '.')
        }
        val value = cleaned.toBigDecimalOrNull() ?: return null
        return try {
            value.movePointRight(2).longValueExact()
        } catch (_: ArithmeticException) {
            null
        }
    }

    fun format(cents: Long): String {
        val absCents = abs(cents)
        val units = absCents / 100
        val remainder = absCents % 100
        val grouped = units.toString()
            .reversed()
            .chunked(3)
            .joinToString(".")
            .reversed()
        val text = "R$ $grouped,${remainder.toString().padStart(2, '0')}"
        return if (cents < 0) "-$text" else text
    }
}
