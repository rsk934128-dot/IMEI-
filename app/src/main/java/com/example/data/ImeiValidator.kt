package com.example.data

data class LuhnStep(
    val position: Int,
    val originalDigit: Int,
    val doubled: Boolean,
    val transformedValue: Int
)

data class ImeiAnalysisResult(
    val cleanedDigits: String,
    val isValidLength: Boolean,
    val isLuhnValid: Boolean,
    val tac: String,
    val snr: String,
    val actualCheckDigit: Int?,
    val expectedCheckDigit: Int?,
    val luhnSumWithoutCheck: Int,
    val rbiCode: String,
    val rbiAuthority: String,
    val luhnSteps: List<LuhnStep>,
    val errorMessageBn: String? = null
) {
    val formattedImei: String
        get() = if (cleanedDigits.length == 15) {
            "${cleanedDigits.substring(0, 2)} ${cleanedDigits.substring(2, 8)} ${cleanedDigits.substring(8, 14)} ${cleanedDigits.substring(14)}"
        } else cleanedDigits
}

object ImeiValidator {

    private val rbiMap: Map<String, String> = mapOf(
        "01" to "PTCRB (যুক্তরাষ্ট্র / উত্তর আমেরিকা)",
        "10" to "DECT ফোরাম",
        "30" to "Iridium / বিশ্বব্যাপী",
        "33" to "DGPT (ফ্রান্স)",
        "35" to "BABT / TUV (যুক্তরাজ্য / ইউরোপ — সবচেয়ে প্রচলিত)",
        "44" to "BABT (যুক্তরাজ্য)",
        "45" to "NTA (ডেনমার্ক)",
        "49" to "BAPT (জার্মানি)",
        "50" to "BZT (জার্মানি)",
        "51" to "Cetecom ICT (জার্মানি)",
        "52" to "Cetecom (জার্মানি)",
        "53" to "TÜV (জার্মানি)",
        "54" to "Phoenix Test Lab (জার্মানি)",
        "86" to "TAF (চীন — Xiaomi, OnePlus, Oppo ইত্যাদি)",
        "91" to "MSAI (ভারত — ভারতে অ্যাসেম্বলকৃত)",
        "98" to "BABT (যুক্তরাজ্য)",
        "99" to "GCF (বৈশ্বিক / মাল্টি-নেটওয়ার্ক)"
    )

    fun sanitizeInput(raw: String): String {
        return raw.filter { it.isDigit() }.take(15)
    }

    fun formatForDisplay(raw: String): String {
        val cleaned = raw.filter { it.isDigit() }
        return if (cleaned.length == 15) {
            "${cleaned.substring(0, 2)} ${cleaned.substring(2, 8)} ${cleaned.substring(8, 14)} ${cleaned.substring(14)}"
        } else {
            cleaned
        }
    }

    fun analyze(rawInput: String): ImeiAnalysisResult {
        val cleaned = rawInput.filter { it.isDigit() }

        if (cleaned.isEmpty()) {
            return ImeiAnalysisResult(
                cleanedDigits = "",
                isValidLength = false,
                isLuhnValid = false,
                tac = "",
                snr = "",
                actualCheckDigit = null,
                expectedCheckDigit = null,
                luhnSumWithoutCheck = 0,
                rbiCode = "",
                rbiAuthority = "",
                luhnSteps = emptyList(),
                errorMessageBn = "অনুগ্রহ করে ১৫ ডিজিটের একটি IMEI নম্বর লিখুন।"
            )
        }

        if (cleaned.length != 15) {
            return ImeiAnalysisResult(
                cleanedDigits = cleaned,
                isValidLength = false,
                isLuhnValid = false,
                tac = cleaned.take(8),
                snr = if (cleaned.length > 8) cleaned.substring(8, minOf(14, cleaned.length)) else "",
                actualCheckDigit = null,
                expectedCheckDigit = null,
                luhnSumWithoutCheck = 0,
                rbiCode = cleaned.take(2),
                rbiAuthority = lookupRbi(cleaned.take(2)),
                luhnSteps = emptyList(),
                errorMessageBn = "IMEI নম্বর অবশ্যই ঠিক ১৫ ডিজিটের হতে হবে (বর্তমানে ${cleaned.length} ডিজিট রয়েছে)।"
            )
        }

        val steps = mutableListOf<LuhnStep>()
        var sum = 0

        for (index in 0 until 14) {
            val digit = cleaned[index].digitToInt()
            // From left to right (0-based), odd indices (1,3,5,...,13) are doubled in standard IMEI Luhn
            val shouldDouble = (index % 2 == 1)
            val transformed = if (shouldDouble) {
                val doubledVal = digit * 2
                if (doubledVal > 9) doubledVal - 9 else doubledVal
            } else {
                digit
            }
            sum += transformed
            steps.add(
                LuhnStep(
                    position = index + 1,
                    originalDigit = digit,
                    doubled = shouldDouble,
                    transformedValue = transformed
                )
            )
        }

        val expectedCheckDigit = (10 - (sum % 10)) % 10
        val actualCheckDigit = cleaned[14].digitToInt()
        val isValid = (expectedCheckDigit == actualCheckDigit)

        val tac = cleaned.substring(0, 8)
        val snr = cleaned.substring(8, 14)
        val rbiCode = cleaned.substring(0, 2)

        return ImeiAnalysisResult(
            cleanedDigits = cleaned,
            isValidLength = true,
            isLuhnValid = isValid,
            tac = tac,
            snr = snr,
            actualCheckDigit = actualCheckDigit,
            expectedCheckDigit = expectedCheckDigit,
            luhnSumWithoutCheck = sum,
            rbiCode = rbiCode,
            rbiAuthority = lookupRbi(rbiCode),
            luhnSteps = steps,
            errorMessageBn = if (isValid) null else "শেষ ডিজিটটি ($actualCheckDigit) Luhn চেকসামের সাথে মেলেনি। সঠিক চেক ডিজিট হওয়া উচিত $expectedCheckDigit।"
        )
    }

    private fun lookupRbi(prefix: String): String {
        return rbiMap[prefix] ?: if (prefix.length == 2) {
            "GSMA অনুমোদিত কোড ($prefix)"
        } else {
            "অনির্ধারিত"
        }
    }
}
