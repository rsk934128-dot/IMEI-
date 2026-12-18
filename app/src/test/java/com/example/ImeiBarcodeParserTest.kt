package com.example

import com.example.data.ImeiBarcodeParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImeiBarcodeParserTest {

    private val validImei = "490154203237518"
    private val validImei2 = "356938035643809"

    @Test
    fun extractsExact15DigitBarcode() {
        assertEquals(validImei, ImeiBarcodeParser.extractImei(validImei))
    }

    @Test
    fun extractsFormattedImeiWithHyphensAndPrefix() {
        val raw = "IMEI1: 49-015420-323751-8"
        assertEquals(validImei, ImeiBarcodeParser.extractImei(raw))
    }

    @Test
    fun prefersLuhnValidCandidateAmongMultiple() {
        val invalid15 = "123456789012345"
        val result = ImeiBarcodeParser.extractImei(listOf(invalid15, "SN: $validImei2"))
        assertEquals(validImei2, result)
    }

    @Test
    fun extractsFromQrKeyValueString() {
        val qr = "MODEL:X1;SERIAL:ABC123;IMEI:$validImei;WARRANTY:1Y"
        assertEquals(validImei, ImeiBarcodeParser.extractImei(qr))
    }

    @Test
    fun returnsNullForShortOrNonImeiBarcode() {
        assertNull(ImeiBarcodeParser.extractImei("8901234567890")) // 13-digit EAN
        assertNull(ImeiBarcodeParser.extractImei("ABCDEF12345"))
        assertNull(ImeiBarcodeParser.extractImei(""))
    }

    @Test
    fun rejects16OrMoreConsecutiveDigits() {
        assertNull(ImeiBarcodeParser.extractImei("1234567890123456"))
    }

    @Test
    fun extractsMultipleDistinctImeisWithValidFirst() {
        val invalid15 = "123456789012345"
        val result = ImeiBarcodeParser.extractAllImeis(
            listOf("REF: $invalid15", "IMEI 1: $validImei\nIMEI 2: $validImei2", validImei)
        )
        assertEquals(listOf(validImei, validImei2, invalid15), result)
    }
}
