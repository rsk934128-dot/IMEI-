package com.example.data

/**
 * Extracts a 15-digit IMEI candidate from raw barcode/QR/receipt payloads.
 * Prefers Luhn-valid 15-digit tokens when multiple candidates appear.
 */
object ImeiBarcodeParser {

    private val exact15Regex = Regex("""(?<!\d)\d{15}(?!\d)""")
    private val grouped15Regex = Regex("""(?<!\d)(\d[\s\-/]?){14}\d(?!\d)""")

    fun extractAllImeis(rawValues: List<String>): List<String> {
        val candidates = mutableListOf<String>()

        for (raw in rawValues) {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) continue

            // Direct exact 15 digits
            if (trimmed.length == 15 && trimmed.all { it.isDigit() }) {
                candidates.add(trimmed)
                continue
            }

            // Embedded standalone 15-digit tokens (common in QR / GS1 / receipt strings)
            exact15Regex.findAll(trimmed).forEach { match ->
                candidates.add(match.value)
            }

            // Formatted/spaced IMEI like "35-693803-564380-9" or "35 693803 564380 9"
            grouped15Regex.findAll(trimmed).forEach { match ->
                val digits = match.value.filter { it.isDigit() }
                if (digits.length == 15) {
                    candidates.add(digits)
                }
            }

            // Fallback: strip non-digits only if the entire payload is essentially an IMEI
            val onlyDigits = trimmed.filter { it.isDigit() }
            if (onlyDigits.length == 15) {
                candidates.add(onlyDigits)
            }
        }

        val unique = candidates.distinct()
        if (unique.isEmpty()) return emptyList()

        // Sort so Luhn-valid 15-digit IMEIs come first, preserving discovery order within each group
        return unique.sortedByDescending { ImeiValidator.analyze(it).isLuhnValid }
    }

    fun extractImei(rawValues: List<String>): String? = extractAllImeis(rawValues).firstOrNull()

    fun extractImei(rawValue: String): String? = extractImei(listOf(rawValue))
}
