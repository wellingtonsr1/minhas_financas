package br.com.minhasfinancas.accounts.format

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatTest {

    @Test
    fun `converte virgula para centavos`() {
        assertEquals(12_345L, MoneyFormat.parseCents("123,45"))
    }

    @Test
    fun `converte valor com milhar`() {
        assertEquals(123_456L, MoneyFormat.parseCents("1.234,56"))
    }

    @Test
    fun `recusa valor invalido`() {
        assertNull(MoneyFormat.parseCents("abc"))
    }

    @Test
    fun `formata centavos em real`() {
        assertEquals("R$ 123,45", MoneyFormat.format(12_345))
        assertEquals("-R$ 5,00", MoneyFormat.format(-500))
    }

    @Test
    fun `formata e le data`() {
        val date = LocalDate.of(2026, 12, 25)
        assertEquals("25/12/2026", DateFormat.format(date))
        assertEquals(date, DateFormat.parse("25/12/2026"))
        assertNull(DateFormat.parse("31/02/2026"))
    }
}
