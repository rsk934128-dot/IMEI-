package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class CheckStatus {
    PASS,
    WARNING,
    FAIL
}

enum class MatchVerdict(val titleBn: String, val subtitleBn: String) {
    PERFECT_MATCH(
        titleBn = "সবকিছু হুবহু মিলেছে",
        subtitleBn = "ফোন এবং বক্স/রসিদের IMEI নম্বর ও Luhn চেকসাম সম্পূর্ণ সঠিক।"
    ),
    MATCH_WITH_WARNING(
        titleBn = "সতর্কতাসহ মিলেছে",
        subtitleBn = "নম্বর মিললেও কিছু অসঙ্গতি রয়েছে—নিচের প্রতিটি পয়েন্ট ভালো করে দেখুন।"
    ),
    MISMATCH_FOUND(
        titleBn = "গুরুতর অমিল পাওয়া গেছে!",
        subtitleBn = "ফোন ও বক্সের তথ্যে অমিল বা ত্রুটি আছে—কেনার আগে যাচাই করুন।"
    ),
    INCOMPLETE(
        titleBn = "তথ্য অসম্পূর্ণ",
        subtitleBn = "তুলনা করার জন্য অন্তত ফোনের ও বক্সের ১৫-ডিজিট IMEI 1 লিখুন।"
    )
}

data class MatchCheckRow(
    val title: String,
    val detail: String,
    val status: CheckStatus
)

data class BoxMatchReport(
    val verdict: MatchVerdict,
    val phoneImei1: String,
    val phoneImei2: String,
    val boxImei1: String,
    val boxImei2: String,
    val checks: List<MatchCheckRow>,
    val mismatchedPositionsImei1: List<Int> = emptyList(),
    val mismatchedPositionsImei2: List<Int> = emptyList()
) {
    val canSaveToRecord: Boolean
        get() = phoneImei1.length == 15

    fun toShareableReport(): String {
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        return buildString {
            appendLine("IMEI চেকার — বক্স ও ডুয়াল-সিম ম্যাচ রিপোর্ট")
            appendLine("তারিখ: $dateStr")
            appendLine("ফলাফল: ${verdict.titleBn}")
            appendLine("──────────────────")
            appendLine("ফোন IMEI 1: ${phoneImei1.ifBlank { "—" }}")
            appendLine("বক্স IMEI 1: ${boxImei1.ifBlank { "—" }}")
            if (phoneImei2.isNotBlank() || boxImei2.isNotBlank()) {
                appendLine("ফোন IMEI 2: ${phoneImei2.ifBlank { "—" }}")
                appendLine("বক্স IMEI 2: ${boxImei2.ifBlank { "—" }}")
            }
            appendLine("──────────────────")
            checks.forEach { check ->
                val icon = when (check.status) {
                    CheckStatus.PASS -> "✓"
                    CheckStatus.WARNING -> "!"
                    CheckStatus.FAIL -> "✗"
                }
                appendLine("$icon ${check.title}: ${check.detail}")
            }
        }.trim()
    }
}

object BoxMatchChecker {

    fun evaluate(
        rawPhone1: String,
        rawPhone2: String,
        rawBox1: String,
        rawBox2: String
    ): BoxMatchReport {
        val p1 = ImeiValidator.sanitizeInput(rawPhone1)
        val p2 = ImeiValidator.sanitizeInput(rawPhone2)
        val b1 = ImeiValidator.sanitizeInput(rawBox1)
        val b2 = ImeiValidator.sanitizeInput(rawBox2)

        val checks = mutableListOf<MatchCheckRow>()

        if (p1.length != 15 || b1.length != 15) {
            return BoxMatchReport(
                verdict = MatchVerdict.INCOMPLETE,
                phoneImei1 = p1,
                phoneImei2 = p2,
                boxImei1 = b1,
                boxImei2 = b2,
                checks = listOf(
                    MatchCheckRow(
                        title = "IMEI 1 ইনপুট",
                        detail = "ফোন (${p1.length}/15) ও বক্স (${b1.length}/15) উভয়ের ১৫ ডিজিট দিন।",
                        status = CheckStatus.WARNING
                    )
                )
            )
        }

        val hasPartial2 = (p2.isNotEmpty() && p2.length != 15) || (b2.isNotEmpty() && b2.length != 15)
        if (hasPartial2) {
            return BoxMatchReport(
                verdict = MatchVerdict.INCOMPLETE,
                phoneImei1 = p1,
                phoneImei2 = p2,
                boxImei1 = b1,
                boxImei2 = b2,
                checks = listOf(
                    MatchCheckRow(
                        title = "IMEI 2 অসম্পূর্ণ",
                        detail = "IMEI 2 খালি রাখুন অথবা ফোন (${p2.length}/15) ও বক্স (${b2.length}/15) উভয়ের ১৫ ডিজিট দিন।",
                        status = CheckStatus.WARNING
                    )
                )
            )
        }

        val isSwappedPair = p2.length == 15 && b2.length == 15 && p1 == b2 && p2 == b1 && p1 != p2
        val diffPos1 = findDiffPositions(p1, b1)
        val diffPos2 = if (p2.length == 15 && b2.length == 15) findDiffPositions(p2, b2) else emptyList()

        // 1. Pair comparison (Phone vs Box)
        if (isSwappedPair) {
            checks.add(
                MatchCheckRow(
                    title = "IMEI স্লট উল্টোপাল্টা (Swapped)",
                    detail = "ফোন ও বক্সের নম্বর দুটি একই, তবে IMEI 1 ও IMEI 2-এর স্থান অদলবদল করে বসানো হয়েছে।",
                    status = CheckStatus.WARNING
                )
            )
        } else {
            if (p1 == b1) {
                checks.add(
                    MatchCheckRow(
                        title = "IMEI 1 ম্যাচ",
                        detail = "ফোন এবং বক্স/রসিদের IMEI 1 হুবহু মিলেছে।",
                        status = CheckStatus.PASS
                    )
                )
            } else {
                checks.add(
                    MatchCheckRow(
                        title = "IMEI 1 অমিল!",
                        detail = "অবস্থান ${diffPos1.joinToString(", ")}-এ ডিজিট মেলেনি। ফোন ও বক্স এক নয়।",
                        status = CheckStatus.FAIL
                    )
                )
            }

            when {
                p2.isEmpty() && b2.isEmpty() -> {
                    // Single-SIM check: valid omission
                }
                p2.length == 15 && b2.length == 15 && p2 == b2 -> {
                    checks.add(
                        MatchCheckRow(
                            title = "IMEI 2 ম্যাচ",
                            detail = "ফোন এবং বক্স/রসিদের IMEI 2 হুবহু মিলেছে।",
                            status = CheckStatus.PASS
                        )
                    )
                }
                p2.length == 15 && b2.length == 15 -> {
                    checks.add(
                        MatchCheckRow(
                            title = "IMEI 2 অমিল!",
                            detail = "অবস্থান ${diffPos2.joinToString(", ")}-এ ডিজিট মেলেনি। বক্স ও ফোনের ২য় IMEI আলাদা।",
                            status = CheckStatus.FAIL
                        )
                    )
                }
                p2.isNotEmpty() && b2.isEmpty() -> {
                    checks.add(
                        MatchCheckRow(
                            title = "বক্সে IMEI 2 দেওয়া হয়নি",
                            detail = "ফোনে ডুয়াল-সিম IMEI 2 আছে, কিন্তু বক্সে এটি ফাঁকা রাখা হয়েছে—মিলিয়ে নিন।",
                            status = CheckStatus.WARNING
                        )
                    )
                }
                else -> {
                    checks.add(
                        MatchCheckRow(
                            title = "ফোনে IMEI 2 দেওয়া হয়নি",
                            detail = "বক্সে IMEI 2 লেখা আছে, কিন্তু ফোনের ২য় IMEI ঘরটি খালি।",
                            status = CheckStatus.WARNING
                        )
                    )
                }
            }
        }

        // 2. Duplicate IMEI check (dual-SIM should have 2 distinct IMEIs)
        if (p2.length == 15 && p1 == p2) {
            checks.add(
                MatchCheckRow(
                    title = "ফোনের IMEI 1 ও 2 একই!",
                    detail = "আসল ডুয়াল-সিম ফোনে দুটি আলাদা IMEI থাকা উচিত—সতর্ক থাকুন।",
                    status = CheckStatus.FAIL
                )
            )
        }
        if (b2.length == 15 && b1 == b2 && b2 != p2) {
            checks.add(
                MatchCheckRow(
                    title = "বক্সের IMEI 1 ও 2 একই!",
                    detail = "বক্সের স্টিকারে দুটি IMEI হুবহু এক—এটি অস্বাভাবিক।",
                    status = CheckStatus.FAIL
                )
            )
        }

        // 3. Luhn validation on each unique entered IMEI
        val p1Analysis = ImeiValidator.analyze(p1)
        checks.add(
            MatchCheckRow(
                title = "ফোন IMEI 1 Luhn চেক",
                detail = if (p1Analysis.isLuhnValid) "বৈধ GSMA চেকসাম (${p1Analysis.rbiAuthority})"
                else "চেকসাম মেলেনি (প্রত্যাশিত শেষ ডিজিট ${p1Analysis.expectedCheckDigit})",
                status = if (p1Analysis.isLuhnValid) CheckStatus.PASS else CheckStatus.FAIL
            )
        )

        if (b1 != p1) {
            val b1Analysis = ImeiValidator.analyze(b1)
            checks.add(
                MatchCheckRow(
                    title = "বক্স IMEI 1 Luhn চেক",
                    detail = if (b1Analysis.isLuhnValid) "বক্সের IMEI 1-এর চেকসাম বৈধ।"
                    else "বক্সের IMEI 1-এর চেকসাম মেলেনি।",
                    status = if (b1Analysis.isLuhnValid) CheckStatus.PASS else CheckStatus.FAIL
                )
            )
        }

        if (p2.length == 15) {
            val p2Analysis = ImeiValidator.analyze(p2)
            checks.add(
                MatchCheckRow(
                    title = "ফোন IMEI 2 Luhn চেক",
                    detail = if (p2Analysis.isLuhnValid) "বৈধ GSMA চেকসাম।"
                    else "চেকসাম মেলেনি (প্রত্যাশিত শেষ ডিজিট ${p2Analysis.expectedCheckDigit})",
                    status = if (p2Analysis.isLuhnValid) CheckStatus.PASS else CheckStatus.FAIL
                )
            )
        }

        // 4. Dual-SIM TAC consistency (first 8 digits usually identical)
        if (p2.length == 15 && p1 != p2) {
            val tac1 = p1.take(8)
            val tac2 = p2.take(8)
            if (tac1 == tac2) {
                checks.add(
                    MatchCheckRow(
                        title = "ডুয়াল-সিম TAC সামঞ্জস্য",
                        detail = "উভয় সিমের মডেল কোড (TAC: $tac1) একই—স্বাভাবিক।",
                        status = CheckStatus.PASS
                    )
                )
            } else {
                checks.add(
                    MatchCheckRow(
                        title = "ডুয়াল-সিম TAC ভিন্ন",
                        detail = "IMEI 1 ($tac1) এবং IMEI 2 ($tac2)-এর প্রথম ৮ ডিজিট আলাদা—কিছু মডেলে এটি হয়, তবে যাচাই করে নিন।",
                        status = CheckStatus.WARNING
                    )
                )
            }
        }

        val hasFail = checks.any { it.status == CheckStatus.FAIL }
        val hasWarning = checks.any { it.status == CheckStatus.WARNING }
        val verdict = when {
            hasFail -> MatchVerdict.MISMATCH_FOUND
            hasWarning -> MatchVerdict.MATCH_WITH_WARNING
            else -> MatchVerdict.PERFECT_MATCH
        }

        return BoxMatchReport(
            verdict = verdict,
            phoneImei1 = p1,
            phoneImei2 = p2,
            boxImei1 = b1,
            boxImei2 = b2,
            checks = checks,
            mismatchedPositionsImei1 = diffPos1,
            mismatchedPositionsImei2 = diffPos2
        )
    }

    private fun findDiffPositions(a: String, b: String): List<Int> {
        val len = minOf(a.length, b.length)
        return (0 until len).filter { a[it] != b[it] }.map { it + 1 }
    }
}
