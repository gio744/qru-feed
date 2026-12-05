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
}
