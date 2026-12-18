package br.com.qru.transito.domain.model

import org.junit.Assert.*
import org.junit.Test

class VerifiedTrafficFinesCompletionTest {
    @Test fun lastFixedBatchHasExactAmountsAndRecurrence() {
        checkFixed(293470L, 586940L, listOf("527-41", "527-42", "516-91", "757-91", "757-92"))
        checkFixed(146735L, null, listOf("528-20", "529-00", "530-40", "531-20", "532-00", "674-20", "719-61", "719-62", "782-00"))
        checkFixed(19523L, null, listOf("533-90", "535-50", "606-85", "669-62", "672-63", "673-40", "681-50", "682-31", "682-32", "684-01", "684-02", "689-00", "694-71", "694-72", "694-73", "696-30", "699-80", "702-10", "714-50", "721-80"))
        checkFixed(13016L, null, listOf("534-70", "537-10", "641-60", "687-41", "687-42", "688-20", "692-01", "692-02", "692-03", "692-04", "695-50", "720-01", "720-02", "567-31", "640-80"))
        checkFixed(8838L, null, listOf("536-30", "691-20", "700-51", "700-52"))
        checkFixed(29347L, null, listOf("685-80", "686-61", "686-62", "693-91", "693-92", "697-10", "698-00", "701-31", "701-32", "715-31", "715-32", "737-40", "776-50", "754-41", "754-42", "754-43", "754-44", "519-30"))
        checkFixed(58694L, null, listOf("716-11", "716-12"))
        checkFixed(88041L, null, listOf("717-01", "717-02"))
        checkFixed(117388L, null, listOf("718-81", "718-82"))
        checkFixed(586940L, 1173880L, listOf("761-71", "761-72", "761-73"))
        checkFixed(1760820L, 3521640L, listOf("760-90"))
        checkFixed(146735L, 293470L, listOf("780-30", "781-10", "779-00"))
    }

    @Test fun variableFinesNeverDisplayAnInventedFixedAmount() {
        val cases = mapOf(
            "751-01" to "R\$ 81,35", "751-02" to "R\$ 488,10",
            "752-81" to "multa diária", "752-82" to "prazo final",
            "756-00" to "R\$ 195,23",
            "683-11" to "200 kg", "683-12" to "200 kg",
            "683-13" to "separadamente", "690-40" to "500 kg"
        )
        cases.forEach { (code, expected) ->
            val entry = VerifiedTrafficFines.catalog.lookup(code)
            assertTrue("Expected special calculation for $code", entry is TrafficFineEntry.Special)
            val special = entry as TrafficFineEntry.Special
            assertTrue("$code missing rule detail", special.calculationRule.contains(expected))
            assertTrue(special.legalBasis.isNotBlank())
        }
    }

    @Test fun historicalAndUnverifiedCodesRemainPending() {
        listOf("757-90", "764-10", "765-00", "551-71").forEach {
            assertSame(TrafficFineEntry.Pending, VerifiedTrafficFines.catalog.lookup(it))
        }
    }

    private fun checkFixed(amount: Long, recurrence: Long?, codes: List<String>) {
        codes.forEach { code ->
            val entry = VerifiedTrafficFines.catalog.lookup(code)
            assertTrue("Expected fixed amount for $code", entry is TrafficFineEntry.Fixed)
            val fine = (entry as TrafficFineEntry.Fixed).fine
            assertEquals("Incorrect amount for $code", amount, fine.amountCents)
            assertEquals("Incorrect recurrence for $code", recurrence, fine.recurrenceAmountCents)
            assertTrue(fine.legalBasis.isNotBlank())
            if (recurrence != null) assertFalse(fine.recurrenceCondition.isNullOrBlank())
        }
    }
}
