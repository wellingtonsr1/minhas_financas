package br.com.minhasfinancas.accounts.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

object DateFormat {

    private val formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT)

    fun format(date: LocalDate): String = date.format(formatter)

    fun parse(text: String): LocalDate? =
        try {
            LocalDate.parse(text.trim(), formatter)
        } catch (_: DateTimeParseException) {
            null
        }
}
