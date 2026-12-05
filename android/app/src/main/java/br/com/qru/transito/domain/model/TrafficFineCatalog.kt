package br.com.qru.transito.domain.model

sealed class TrafficFineEntry {
    data class Fixed(val fine: FixedTrafficFine) : TrafficFineEntry()
    data class Special(val legalBasis: String, val calculationRule: String) : TrafficFineEntry() {
        init {
            require(legalBasis.isNotBlank())
            require(calculationRule.isNotBlank())
        }
    }
    object Pending : TrafficFineEntry()
}

/** Only explicitly reviewed entries should be supplied to this catalog.
 * Missing codes never inherit a fine from another infraction.
 */
class TrafficFineCatalog(entries: Map<String, TrafficFineEntry>) {
    private val byCode = entries.toMap()
    init {
        require(byCode.keys.all { Regex("[0-9]{3}-[0-9]{2}").matches(it) })
    }
    fun lookup(code: String?): TrafficFineEntry =
        byCode[code?.trim()] ?: TrafficFineEntry.Pending
}
