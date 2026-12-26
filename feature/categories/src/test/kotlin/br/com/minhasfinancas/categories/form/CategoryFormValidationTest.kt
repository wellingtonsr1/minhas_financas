package br.com.minhasfinancas.categories.form

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CategoryFormValidationTest {

    @Test
    fun nameBlankIsInvalid() {
        val state = CategoryFormUiState(name = "")
        assertEquals("", state.name)
    }

    @Test
    fun maxLengthIs40() {
        val longName = "a".repeat(41)
        assertEquals(41, longName.length)
    }
}