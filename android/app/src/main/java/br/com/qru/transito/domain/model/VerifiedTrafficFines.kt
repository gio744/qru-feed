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
        "659-92" to registrationFine,
        "517-70" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 166; art. 258")),
        "518-51" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVE, 1, "CTB art. 167; art. 258")),
        "518-52" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVE, 1, "CTB art. 167; art. 258")),
        "520-70" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.LEVE, 1, "CTB art. 169; art. 258")),
        "521-51" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 170; art. 258")),
        "521-52" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 170; art. 258")),
        "522-31" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.MEDIA, 1, "CTB art. 171; art. 258")),
        "522-32" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.MEDIA, 1, "CTB art. 171; art. 258")),
        "523-11" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.MEDIA, 1, "CTB art. 172; art. 258")),
        "523-12" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.MEDIA, 1, "CTB art. 172; art. 258")),
        "516-92" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 165; art. 258", 2, "Reincidência em até 12 meses (art. 165, parágrafo único)")),
        "524-00" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 173; art. 258", 2, "Reincidência em até 12 meses (art. 173, parágrafo único)")),
        "525-81" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 174; art. 258", 2, "Reincidência em até 12 meses (art. 174, § 2º)")),
        "525-82" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 174; art. 258", 2, "Reincidência em até 12 meses (art. 174, § 2º)")),
        "525-83" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 174; art. 258", 2, "Reincidência em até 12 meses (art. 174, § 2º)")),
        "526-61" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 174; art. 258", 2, "Reincidência em até 12 meses (art. 174, § 2º)")),
        "526-62" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 174; art. 258", 2, "Reincidência em até 12 meses (art. 174, § 2º)")),
        "526-63" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 174; art. 258", 2, "Reincidência em até 12 meses (art. 174, § 2º)"))
    ))
}
