package com.example

import com.example.data.ImeiValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImeiValidatorTest {

    @Test
    fun validImei_passesLuhnCheck() {
        // Known valid GSMA test IMEI: 490154203237518
        val result = ImeiValidator.analyze("490154203237518")
        assertTrue(result.isValidLength)
        assertTrue(result.isLuhnValid)
        assertEquals("49015420", result.tac)
        assertEquals("323751", result.snr)
        assertEquals(8, result.actualCheckDigit)
        assertEquals(8, result.expectedCheckDigit)
        assertEquals("49", result.rbiCode)
    }

    @Test
    fun invalidCheckDigit_failsLuhnAndSuggestsExpectedDigit() {
        val result = ImeiValidator.analyze("490154203237519")
        assertTrue(result.isValidLength)
        assertFalse(result.isLuhnValid)
        assertEquals(9, result.actualCheckDigit)
        assertEquals(8, result.expectedCheckDigit)
    }

    @Test
    fun shortImei_reportsInvalidLength() {
        val result = ImeiValidator.analyze("35693803")
        assertFalse(result.isValidLength)
        assertFalse(result.isLuhnValid)
    }

    @Test
    fun sanitizeInput_stripsSpacesAndDashesAndCapsAt15() {
        val cleaned = ImeiValidator.sanitizeInput("35-6938 03-5643-80999")
        assertEquals("356938035643809", cleaned)
    }
}
