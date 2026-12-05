package br.com.qru.transito.domain.model

import org.junit.Assert.*
import org.junit.Test

class TrafficFineCatalogTest {
    @Test fun exactCodeLookupDoesNotLeakAcrossSubcodes() {
        val entry = TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 165"))
        val catalog = TrafficFineCatalog(mapOf("516-91" to entry))
        assertEquals(entry, catalog.lookup("516-91"))
        assertSame(TrafficFineEntry.Pending, catalog.lookup("516-92"))
        assertSame(TrafficFineEntry.Pending, catalog.lookup(null))
    }

    @Test fun specialCalculationPreservesLegalRule() {
        val entry = TrafficFineEntry.Special("CTB art. 257 § 8º", "Aplicar a regra legal específica, conforme as condições verificadas.")
        val catalog = TrafficFineCatalog(mapOf("999-99" to entry))
        assertEquals(entry, catalog.lookup("999-99"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun malformedCodeRejected() {
        TrafficFineCatalog(mapOf("165" to TrafficFineEntry.Pending))
    }
}
