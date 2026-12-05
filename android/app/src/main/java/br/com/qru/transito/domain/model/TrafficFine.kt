package br.com.qru.transito.domain.model

/** Monetary amounts in integer cents, avoiding floating-point rounding.
 * Base amounts: CTB art. 258. Multipliers require individual legal verification.
 */
enum class FineSeverity(val baseCents: Long) {
    LEVE(8838), MEDIA(13016), GRAVE(19523), GRAVISSIMA(29347)
}

data class FixedTrafficFine(
    val severity: FineSeverity,
    val multiplier: Int = 1,
    val legalBasis: String,
    val recurrenceMultiplier: Int? = null,
    val recurrenceCondition: String? = null
) {
    init {
        require(multiplier > 0)
        require(legalBasis.isNotBlank())
        require(recurrenceMultiplier == null || recurrenceMultiplier > 0)
        require((recurrenceMultiplier == null) == recurrenceCondition.isNullOrBlank())
    }

    val amountCents: Long get() = severity.baseCents * multiplier
    // Recurrence multiplier is relative to the ordinary fine, not the base severity.
    val recurrenceAmountCents: Long?
        get() = recurrenceMultiplier?.let { Math.multiplyExact(amountCents, it.toLong()) }
}
