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
        "526-63" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 10, "CTB art. 174; art. 258", 2, "Reincidência em até 12 meses (art. 174, § 2º)")),
        "501-00" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 162, I; art. 258, I")),
        "506-10" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 163 c/c art. 162, I; art. 258, I")),
        "511-80" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 164 c/c art. 162, I; art. 258, I")),
        "502-91" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 162, II; art. 258, I")),
        "502-92" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 162, II; art. 258, I")),
        "507-01" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 163 c/c art. 162, II; art. 258, I")),
        "507-02" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 163 c/c art. 162, II; art. 258, I")),
        "512-61" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 164 c/c art. 162, II; art. 258, I")),
        "512-62" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 3, "CTB art. 164 c/c art. 162, II; art. 258, I")),
        "503-71" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 2, "CTB art. 162, III; art. 258, I")),
        "503-72" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 2, "CTB art. 162, III; art. 258, I")),
        "508-81" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 2, "CTB art. 163 c/c art. 162, III; art. 258, I")),
        "508-82" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 2, "CTB art. 163 c/c art. 162, III; art. 258, I")),
        "513-41" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 2, "CTB art. 164 c/c art. 162, III; art. 258, I")),
        "513-42" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 2, "CTB art. 164 c/c art. 162, III; art. 258, I")),
        "504-50" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 162, V; art. 258, I")),
        "509-60" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 163 c/c art. 162, V; art. 258, I")),
        "514-20" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 164 c/c art. 162, V; art. 258, I")),
        "505-31" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 162, VI; art. 258, I")),
        "505-32" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 162, VI; art. 258, I")),
        "505-33" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 162, VI; art. 258, I")),
        "505-34" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 162, VI; art. 258, I")),
        "510-01" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 163 c/c art. 162, VI; art. 258, I")),
        "510-02" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 163 c/c art. 162, VI; art. 258, I")),
        "510-03" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 163 c/c art. 162, VI; art. 258, I")),
        "510-04" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 163 c/c art. 162, VI; art. 258, I")),
        "515-01" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 164 c/c art. 162, VI; art. 258, I")),
        "515-02" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 164 c/c art. 162, VI; art. 258, I")),
        "515-03" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 164 c/c art. 162, VI; art. 258, I")),
        "515-04" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 164 c/c art. 162, VI; art. 258, I")),
        "774-91" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 162, VII; art. 258, I")),
        "774-92" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 162, VII; art. 258, I")),
        "777-31" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 163 c/c art. 162, VII; art. 258, I")),
        "777-32" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 163 c/c art. 162, VII; art. 258, I")),
        "778-11" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 164 c/c art. 162, VII; art. 258, I")),
        "778-12" to TrafficFineEntry.Fixed(FixedTrafficFine(FineSeverity.GRAVISSIMA, 1, "CTB art. 164 c/c art. 162, VII; art. 258, I"))
    ))
}
