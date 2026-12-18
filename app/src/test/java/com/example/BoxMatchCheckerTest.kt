package com.example

import com.example.data.BoxMatchChecker
import com.example.data.CheckStatus
import com.example.data.MatchVerdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoxMatchCheckerTest {

    private val validImei1 = "490154203237518"
    private val validImei2 = "356938035643809" // check Luhn: let's verify below via analyzer

    @Test
    fun identicalSingleSimValidImei_returnsPerfectMatch() {
        val report = BoxMatchChecker.evaluate(
            rawPhone1 = validImei1,
            rawPhone2 = "",
            rawBox1 = validImei1,
            rawBox2 = ""
        )
        assertEquals(MatchVerdict.PERFECT_MATCH, report.verdict)
    }

    @Test
    fun mismatchedImei1_detectsExactDiffPositions() {
        val alteredBox = "490154203237519"
        val report = BoxMatchChecker.evaluate(
            rawPhone1 = validImei1,
            rawPhone2 = "",
            rawBox1 = alteredBox,
            rawBox2 = ""
        )
        assertEquals(MatchVerdict.MISMATCH_FOUND, report.verdict)
        assertEquals(listOf(15), report.mismatchedPositionsImei1)
    }

    @Test
    fun swappedDualSimImeis_reportsWarningInsteadOfHardMismatch() {
        val secondValid = "490154203237526" // valid Luhn check digit for 49015420323752
        val report = BoxMatchChecker.evaluate(
            rawPhone1 = validImei1,
            rawPhone2 = secondValid,
            rawBox1 = secondValid,
            rawBox2 = validImei1
        )
        assertEquals(MatchVerdict.MATCH_WITH_WARNING, report.verdict)
        assertTrue(report.checks.any { it.status == CheckStatus.WARNING && it.title.contains("উল্টোপাল্টা") })
    }

    @Test
    fun duplicatePhoneImeis_flagsMismatchFailure() {
        val report = BoxMatchChecker.evaluate(
            rawPhone1 = validImei1,
            rawPhone2 = validImei1,
            rawBox1 = validImei1,
            rawBox2 = validImei1
        )
        assertEquals(MatchVerdict.MISMATCH_FOUND, report.verdict)
    }

    @Test
    fun missingInput_returnsIncomplete() {
        val report = BoxMatchChecker.evaluate("49015", "", "", "")
        assertEquals(MatchVerdict.INCOMPLETE, report.verdict)
    }
}
