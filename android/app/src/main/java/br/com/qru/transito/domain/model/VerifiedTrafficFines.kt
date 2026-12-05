package br.com.qru.transito.domain.model

/** Initial batch: code identity checked against bundled MBFT index;
 * monetary basis: CTB art. 230 V and art. 258 I.
 * This does not imply operational fiche approval.
 */
object VerifiedTrafficFines {
    private val registrationFine = TrafficFineEntry.Fixed(
        FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 230, V; art. 258, I")
    )
    val catalog = TrafficFineCatalog(mapOf(
        "659-91" to registrationFine,
        "659-92" to registrationFine
    ))
}
