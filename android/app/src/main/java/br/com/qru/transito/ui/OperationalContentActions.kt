package br.com.qru.transito.ui

import br.com.qru.transito.domain.model.OperationalReference
import br.com.qru.transito.domain.model.OperationalReferencePublication
import br.com.qru.transito.domain.model.SearchResult
import br.com.qru.transito.domain.model.SourcedStatement

internal enum class OperationalContentKind(val heading: String) {
    WHEN_APPLICABLE("QUANDO AUTUAR"),
    EXCEPTION("QUANDO NÃO AUTUAR"),
    OBSERVATION("EXEMPLO DE OBSERVAÇÃO NO AIT")
}

internal data class OperationalContentActions(
    val copyText: String,
    val shareText: String?,
    val copyLabel: String,
    val copyConfirmation: String
)

/**
 * The caller must already have checked the active catalog and package digest.
 * Never export pending editorial guidance, a different code, or an unrelated item.
 */
internal fun operationalContentActions(
    reference: OperationalReference?,
    result: SearchResult,
    kind: OperationalContentKind,
    item: SourcedStatement
): OperationalContentActions? {
    if (!OperationalReferencePublication.approvedForCode(reference, result.code)) return null
    val approved = reference ?: return null
    val statements = when (kind) {
        OperationalContentKind.WHEN_APPLICABLE -> approved.whenApplicable
        OperationalContentKind.EXCEPTION -> approved.exceptions
        OperationalContentKind.OBSERVATION -> approved.observations
    }
    if (item !in statements) return null

    if (kind == OperationalContentKind.OBSERVATION) {
        // The AIT receives only the example text, never a promotional header or source list.
        return OperationalContentActions(
            copyText = item.text,
            shareText = null,
            copyLabel = "Copiar observação",
            copyConfirmation = "Observação copiada. Confira e adapte aos fatos constatados."
        )
    }

    val text = buildString {
        append("QRU TRÂNSITO\n").append(kind.heading).append('\n')
        result.article?.takeIf { it.isNotBlank() }?.let { append("Art. ").append(it).append(" • ") }
        append("Código ").append(approved.code).append('\n')
        append(item.text)
        if (kind == OperationalContentKind.EXCEPTION) {
            val codes = item.alternativeCodes.orEmpty()
            if (codes.isNotEmpty()) {
                append("\nEnquadramentos alternativos para conferência: ")
                append(codes.joinToString(", "))
                append("\nAplique somente se os requisitos estiverem presentes nos fatos constatados.")
            }
        }
        item.evidence.distinct().forEach { source ->
            append("\nFonte oficial: ").append(source.locator).append(" — ").append(source.url)
        }
        append("\nConfira a vigência e a norma aplicável à data do fato.")
    }
    return OperationalContentActions(text, text, "Copiar", "Copiado!")
}
