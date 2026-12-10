package br.com.qru.transito.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TrafficFineTest {
    @Test fun baseAmounts() {
        assertEquals(8838L, FineSeverity.LEVE.baseCents)
        assertEquals(13016L, FineSeverity.MEDIA.baseCents)
        assertEquals(19523L, FineSeverity.GRAVE.baseCents)
        assertEquals(29347L, FineSeverity.GRAVISSIMA.baseCents)
    }

    @Test fun alcoholFineAndRecurrence() {
        val fine = FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 165", 2, "Reincidência em até 12 meses")
        assertEquals(293470L, fine.amountCents)
        assertEquals(586940L, fine.recurrenceAmountCents)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidMultiplierRejected() {
        FixedTrafficFine(FineSeverity.GRAVE, 0, "CTB")
    }

    @Test fun commonMultipliers() {
        val expected = mapOf(1 to 29347L, 2 to 58694L, 3 to 88041L, 5 to 146735L, 10 to 293470L, 20 to 586940L, 60 to 1760820L)
        expected.forEach { (factor, cents) ->
            assertEquals(cents, FixedTrafficFine(FineSeverity.GRAVISSIMA, factor, "CTB").amountCents)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun recurrenceWithoutConditionRejected() {
        FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB", 2)
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankLegalBasisRejected() {
        FixedTrafficFine(FineSeverity.GRAVE, 1, " ")
    }
}
