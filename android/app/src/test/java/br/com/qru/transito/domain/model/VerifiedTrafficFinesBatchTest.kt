package br.com.qru.transito.domain.model

import org.junit.Assert.*
import org.junit.Test

class VerifiedTrafficFinesBatchTest {
    @Test fun articles244And249Through252UseTheirSpecificLegalSeverity() {
        val expected = mapOf(
            FineSeverity.MEDIA to listOf("712-92", "712-93", "768-41", "768-42", "771-41", "771-42", "722-61", "722-62", "723-40", "724-21", "724-22", "725-00", "726-90", "772-20", "728-50", "729-30", "730-70", "731-50", "732-31", "732-32", "732-33", "733-10", "734-00", "735-80", "736-61", "736-62", "759-50"),
            FineSeverity.GRAVISSIMA to listOf("703-01", "703-03", "704-81", "704-83", "705-61", "707-21", "707-22", "775-71", "775-72", "763-31", "763-32"),
            FineSeverity.GRAVE to listOf("708-00", "709-91", "710-21", "710-23", "755-21", "755-22")
        )
        assertEquals(44, expected.values.flatten().toSet().size)
        expected.forEach { (severity, codes) ->
            codes.forEach { code ->
                val entry = VerifiedTrafficFines.catalog.lookup(code)
                assertTrue("Missing fixed fine for $code", entry is TrafficFineEntry.Fixed)
                val fine = (entry as TrafficFineEntry.Fixed).fine
                assertEquals("Wrong severity for $code", severity, fine.severity)
                assertEquals("Wrong amount for $code", severity.baseCents, fine.amountCents)
                assertNull("Unexpected recurrence for $code", fine.recurrenceAmountCents)
                assertTrue(fine.legalBasis.contains("art. 258"))
            }
        }
    }
}
