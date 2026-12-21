package com.docflow.app

/**
 * ICAO 9303 TD1 (3-line × 30-char) MRZ builder with real check digits.
 * Weights 7-3-1 over A=10..Z=35, digits 0..9, '<'=0. See Doc 9303 Part 5.
 */
object Mrz {

    private val WEIGHTS = intArrayOf(7, 3, 1)

    fun checkDigit(input: String): Char {
        var sum = 0
        for (i in input.indices) {
            sum += weight(input[i]) * WEIGHTS[i % 3]
        }
        return '0' + (sum % 10)
    }

    private fun weight(c: Char): Int = when (c) {
        in '0'..'9' -> c - '0'
        in 'A'..'Z' -> c - 'A' + 10
        else -> 0
    }

    /** Uppercase, map any non-alphanumeric (space, apostrophe, hyphen) to filler '<'. */
    private fun pad(s: String, width: Int): String {
        val cleaned = buildString(s.length) {
            for (c in s.uppercase()) {
                append(if (c in 'A'..'Z' || c in '0'..'9') c else '<')
            }
        }
        return cleaned.padEnd(width, '<').take(width)
    }

    fun td1(
        docNumber: String,
        dob: String,
        sex: String,
        expiry: String,
        nationality: String,
        surname: String,
        givenNames: String,
        optionalData: String = "",
    ): List<String> {
        val docF = pad(docNumber, 9)
        val docC = checkDigit(docF)
        val line1 = "I<" + pad(nationality, 3) + docF + docC + "<".repeat(30 - 2 - 3 - 9 - 1)

        val dobF = pad(dob, 6)
        val dobC = checkDigit(dobF)
        val sexF = when (sex.uppercase()) {
            "M", "F" -> sex.uppercase()
            else -> "<"
        }
        val expF = pad(expiry, 6)
        val expC = checkDigit(expF)
        val natF = pad(nationality, 3)
        val optF = pad(optionalData, 11)

        val composite = checkDigit(docF + docC + dobF + dobC + expF + expC + optF)
        val line2 = dobF + dobC + sexF + expF + expC + natF + optF + composite

        val line3 = pad("$surname<<$givenNames", 30)

        return listOf(line1, line2, line3)
    }
}
