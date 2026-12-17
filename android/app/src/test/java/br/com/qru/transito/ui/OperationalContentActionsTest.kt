package br.com.qru.transito.ui

import br.com.qru.transito.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class OperationalContentActionsTest {
    private val source = OperationalEvidence(
        "https://www.gov.br/transportes/", "Fundamento de teste"
    )
    // Synthetic statements: exercising the formatting and approval gates, not legal content.
    private val applicable = SourcedStatement("Condição de teste.", listOf(source))
    private val exception = SourcedStatement("Exceção de teste.", listOf(source), listOf("659-92"))
    private val observation = SourcedStatement("Modelo de observação de teste.", listOf(source))
    private val reference = OperationalReference(
        code = "672-61",
        whenApplicable = listOf(applicable),
        exceptions = listOf(exception),
        observations = listOf(observation),
        review = OperationalReview(OperationalReviewStatus.APPROVED, "Revisor de teste", "2025-01-01")
    )
    private val result = SearchResult("test", "Ficha de teste", "230", "672-61", "BR", "test")

    @Test fun approvedApplicabilityIncludesCodeAndTraceableSource() {
        val actions = requireNotNull(operationalContentActions(reference, result, OperationalContentKind.WHEN_APPLICABLE, applicable))
        assertEquals(actions.copyText, actions.shareText)
        assertTrue(actions.copyText.contains("QUANDO AUTUAR"))
        assertTrue(actions.copyText.contains("Art. 230 • Código 672-61"))
        assertTrue(actions.copyText.contains(applicable.text))
        assertTrue(actions.copyText.contains(source.locator))
        assertTrue(actions.copyText.contains(source.url))
        assertTrue(actions.copyText.contains("Confira a vigência"))
    }

    @Test fun exceptionIncludesAlternativeCodeButDoesNotPresumeAnotherInfraction() {
        val actions = requireNotNull(operationalContentActions(reference, result, OperationalContentKind.EXCEPTION, exception))
        assertTrue(actions.copyText.contains("QUANDO NÃO AUTUAR"))
        assertTrue(actions.copyText.contains("Enquadramentos alternativos para conferência: 659-92"))
        assertTrue(actions.copyText.contains("somente se os requisitos estiverem presentes"))
    }

    @Test fun observationCopiesExactTextWithoutSharingAndWarnsToAdapt() {
        val actions = requireNotNull(operationalContentActions(reference, result, OperationalContentKind.OBSERVATION, observation))
        assertEquals(observation.text, actions.copyText)
        assertNull(actions.shareText)
        assertEquals("Copiar observação", actions.copyLabel)
        assertTrue(actions.copyConfirmation.contains("adapte aos fatos constatados"))
    }

    @Test fun pendingOrAbsentReferenceNeverProducesActions() {
        val pending = reference.copy(review = OperationalReview())
        for (ref in listOf(null, pending)) {
            assertNull(operationalContentActions(ref, result, OperationalContentKind.WHEN_APPLICABLE, applicable))
            assertNull(operationalContentActions(ref, result, OperationalContentKind.EXCEPTION, exception))
            assertNull(operationalContentActions(ref, result, OperationalContentKind.OBSERVATION, observation))
        }
    }

    @Test fun mismatchedCodeOrUnrelatedStatementNeverProducesActions() {
        assertNull(operationalContentActions(reference, result.copy(code = "659-92"), OperationalContentKind.WHEN_APPLICABLE, applicable))
        assertNull(operationalContentActions(reference, result, OperationalContentKind.EXCEPTION, applicable))
    }

    @Test fun incompleteEvidenceBlocksExport() {
        val unsupported = applicable.copy(evidence = emptyList())
        val invalid = reference.copy(whenApplicable = listOf(unsupported))
        assertNull(operationalContentActions(invalid, result, OperationalContentKind.WHEN_APPLICABLE, unsupported))
    }

    @Test fun noArticleDoesNotProduceBlankArticleLabel() {
        val actions = requireNotNull(operationalContentActions(reference, result.copy(article = null), OperationalContentKind.WHEN_APPLICABLE, applicable))
        assertFalse(actions.copyText.contains("Art. "))
        assertTrue(actions.copyText.contains("Código 672-61"))
    }
}
