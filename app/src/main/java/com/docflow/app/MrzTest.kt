package com.docflow.app

import org.junit.Assert.assertEquals
import org.junit.Test

class MrzTest {

    @Test fun checkDigitKnownVectors() {
        // ICAO Doc 9303 Appendix A test vectors
        assertEquals('7', Mrz.checkDigit("D23145890"))
        assertEquals('2', Mrz.checkDigit("740812"))
        assertEquals('9', Mrz.checkDigit("120415"))
    }

    @Test fun td1UtopiaIdCard() {
        val mrz = Mrz.td1(
            docNumber = "D23145890",
            dob = "740812",
            sex = "F",
            expiry = "120415",
            nationality = "UTO",
            surname = "ERIKSSON",
            givenNames = "ANNA MARIA",
            optionalData = "",
        )
        assertEquals(3, mrz.size)
        mrz.forEach { assertEquals(30, it.length) }
        assertEquals("I<UTOD231458907<<<<<<<<<<<<<<<", mrz[0])
        assertEquals("7408122F1204159UTO<<<<<<<<<<<6", mrz[1])
        assertEquals("ERIKSSON<<ANNA<MARIA<<<<<<<<<<", mrz[2])
    }

    @Test fun nonAlphanumericBecomesFiller() {
        val mrz = Mrz.td1(
            docNumber = "C12345678",
            dob = "900101",
            sex = "M",
            expiry = "300101",
            nationality = "USA",
            surname = "O'CONNOR-SMITH",
            givenNames = "JEAN PAUL",
            optionalData = "B98765432",
        )
        assertEquals("OCONNOR<SMITH<<JEAN<PAUL<<<<<<<", mrz[2])
    }
}
