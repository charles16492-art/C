package com.docflow.app

import kotlin.random.Random
import java.time.LocalDate

data class DocForm(
    var firstName: String = "",
    var lastName: String = "",
    var sex: String = "M",
    var docNumber: String = randomDocId(),
    var dob: String = "",           // MM/DD/YYYY display
    var issueDate: String = "",     // MM/DD/YYYY
    var expiryDate: String = "",    // auto issue + 10y
    var address: String = "",
    var placeOfBirth: String = "",  // "NEW YORK, U.S.A."
    var backSerial: String = randomBackSerial(),
    var backCode: String = randomBackCode(),
    var passSystemNum: String = randomPassNum(),
    var cornerCode: String = randomCorner()
) {
    companion object {
        fun randomDocId(): String {
            val n = (10000000..99999999).random()
            return "C$n"
        }
        fun randomBackSerial(): String {
            val letters = listOf("0C", "2C", "1C", "3C")
            val line2 = listOf("L3", "V1", "L1", "V2", "L2")
            return "${letters.random()}\n${line2.random()}"
        }
        fun randomBackCode(): String = String.format("%.2f", Random.nextDouble(100.0, 299.0))
        fun randomPassNum(): String = "B${(10000000..99999999).random()}"
        fun randomCorner(): String {
            val a = listOf("0", "1", "2", "3").random()
            val b = listOf("C", "V", "L").random()
            val c = (1..9).random()
            return "$a $b\nL $c"
        }
        fun randomDobAdult(): Triple<Int, Int, Int> {
            // age 21..55
            val year = (1970..2004).random()
            val month = (1..12).random()
            val day = (1..28).random()
            return Triple(month, day, year)
        }
        fun randomIssue(): Triple<Int, Int, Int> {
            val year = (2019..LocalDate.now().year).random()
            val month = (1..12).random()
            val day = (1..28).random()
            return Triple(month, day, year)
        }
        fun fmt(m: Int, d: Int, y: Int) = "%02d/%02d/%04d".format(m, d, y)
        fun expiryFromIssue(m: Int, d: Int, y: Int) = fmt(m, d, y + 10)
        fun autoFill(): DocForm {
            val (bm, bd, by) = randomDobAdult()
            val (im, id, iy) = randomIssue()
            val states = US_STATES
            val st = states.random()
            val firsts = listOf("Alex", "Jordan", "Taylor", "Morgan", "Casey", "Riley", "Avery", "Quinn")
            val lasts = listOf("Rivera", "Brooks", "Hayes", "Coleman", "Foster", "Bennett", "Reed", "Hughes")
            return DocForm(
                firstName = firsts.random(),
                lastName = lasts.random(),
                sex = listOf("M", "F").random(),
                docNumber = randomDocId(),
                dob = fmt(bm, bd, by),
                issueDate = fmt(im, id, iy),
                expiryDate = expiryFromIssue(im, id, iy),
                address = listOf(
                    "1247 Oak Street", "88 Maple Ave", "301 Pine Road", "15 Cedar Lane"
                ).random(),
                placeOfBirth = "$st, U.S.A.",
                backSerial = randomBackSerial(),
                backCode = randomBackCode(),
                passSystemNum = randomPassNum(),
                cornerCode = randomCorner()
            )
        }
    }
}

val US_STATES = listOf(
    "ALABAMA", "ALASKA", "ARIZONA", "ARKANSAS", "CALIFORNIA", "COLORADO",
    "CONNECTICUT", "DELAWARE", "FLORIDA", "GEORGIA", "HAWAII", "IDAHO",
    "ILLINOIS", "INDIANA", "IOWA", "KANSAS", "KENTUCKY", "LOUISIANA",
    "MAINE", "MARYLAND", "MASSACHUSETTS", "MICHIGAN", "MINNESOTA",
    "MISSISSIPPI", "MISSOURI", "MONTANA", "NEBRASKA", "NEVADA",
    "NEW HAMPSHIRE", "NEW JERSEY", "NEW MEXICO", "NEW YORK",
    "NORTH CAROLINA", "NORTH DAKOTA", "OHIO", "OKLAHOMA", "OREGON",
    "PENNSYLVANIA", "RHODE ISLAND", "SOUTH CAROLINA", "SOUTH DAKOTA",
    "TENNESSEE", "TEXAS", "UTAH", "VERMONT", "VIRGINIA", "WASHINGTON",
    "WEST VIRGINIA", "WISCONSIN", "WYOMING", "DISTRICT OF COLUMBIA"
)

enum class Country(val label: String, val flag: String) {
    US("United States", "🇺🇸")
}

enum class DocType(val label: String) {
    PASSPORT("Passport Card"),
    DRIVING_LICENCE("Driving Licence")
}

enum class Tool(val title: String, val subtitle: String) {
    DOCUMENT("Document", "Create ID documents"),
    VIRTUAL_CAMERA("Virtual Camera", "Camera source tools"),
    DEEPFAKE("Deepfake AI", "Face tools"),
    OBS_CONNECT("OBS Connect", "Stream bridge")
}

fun lettersOnly(s: String): Boolean = s.isEmpty() || s.all { it.isLetter() || it == ' ' || it == '\'' || it == '-' }
