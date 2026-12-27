package ro.psihono.app

import java.time.LocalDate

internal const val OFFICIAL_CONTRACT_MODEL =
    "https://legis.medleg.ro/legislatie/2006-hotarare-cpr-1#:~:text=CONTRACT%20DE%20PREST%C4%82RI%20SERVICII%20PSIHOLOGICE"

enum class ClientFormKind(val title: String, val filename: String, val fields: List<Field>, val declaration: String? = null) {
    CONTRACT("Contract de prestări servicii psihologice", "Contract", listOf(
        Field("Număr de contract"),
        Field("Domiciliul beneficiarului"),
        Field("CNP", false),
        Field("Act de identitate, seria și numărul", false),
        Field("Obiectul contractului"),
        Field("Tarif în lei pentru o ședință de 50 de minute", hint = "Introdu doar suma în lei.")
    ), "Beneficiarul confirmă că a primit explicații despre serviciu, beneficii, riscuri, alternative și limitele confidențialității, a putut pune întrebări și își dă acordul pentru serviciul descris."),
    SERVICES("Consimțământ informat pentru servicii", "Consimtamant-servicii", listOf(
        Field("Scopul, natura și modul de desfășurare al serviciului"),
        Field("Responsabilitățile părților, durata, frecvența și costurile"),
        Field("Beneficii posibile, riscuri și alternative"),
        Field("Confidențialitatea, limitele ei și prelucrarea datelor"),
        Field("Valabilitatea acordului și cum poate fi retras")
    ), "Am avut ocazia să pun întrebări. Mi s-a explicat că pot cere o a doua opinie, pot refuza sau pot opri serviciul, în condițiile comunicate. Aleg dacă îmi dau acordul pentru serviciul descris."),
    RECORDING("Permisiune pentru înregistrare audio", "Permisiune-inregistrare", listOf(
        Field("Ședința sau intervalul acoperit"),
        Field("Scopul exact al înregistrării"),
        Field("Cine are acces la audio și unde se păstrează"),
        Field("Cum se face transcrierea și cine are acces la ea",
            hint = "Precizează dacă se folosește un furnizor extern, inclusiv BOYA dacă e cazul."),
        Field("Perioadele de păstrare și cum pot cere oprirea înregistrării sau retrage permisiunea")
    ), "Discutăm și consemnăm separat dacă se permite înregistrarea și dacă se permite transcrierea. Alegerile se bifează înainte de operațiunea respectivă."),
    PRIVACY("Notă de informare privind datele", "Informare-date", listOf(
        Field("Versiunea informării și datele de contact ale operatorului"),
        Field("Datele prelucrate, scopurile și temeiurile aplicabile"),
        Field("Destinatarii și eventualele transferuri"),
        Field("Termenele de păstrare sau criteriile folosite"),
        Field("Drepturile persoanei, inclusiv cum le poate exercita și unde poate depune o plângere"),
        Field("Datele obligatorii, consecințele nefurnizării și alte informații aplicabile")
    ), "Semnătura de primire consemnează comunicarea informării.");

    val fixedClauses: List<Pair<String, String>>
        get() = if (this == CONTRACT) listOf(
            "Plată" to "Plata se face după fiecare ședință efectuată, exclusiv cu cardul, prin POS.",
            "Programări și încetarea colaborării" to (
                "Contractul se încheie pe durată nedeterminată. Ședințele se stabilesc de comun acord, " +
                    "iar beneficiarul poate încheia colaborarea oricând, inclusiv după prima ședință. " +
                    "Anularea unei ședințe se anunță cu cel puțin 3 ore înainte de ora programată."
                ),
            "Împrejurări excepționale" to (
                "Dacă o împrejurare excepțională, inclusiv un caz de forță majoră, împiedică desfășurarea unei ședințe, " +
                    "părțile se anunță când este posibil."
                ),
            "Confidențialitate" to (
                "Psihologul respectă secretul profesional în limitele legii. Beneficiarul primește informarea " +
                    "privind datele personale. Orice înregistrare audio necesită permisiune separată, obținută în prealabil."
                )
        ) else emptyList()

    data class Field(val label: String, val required: Boolean = true, val hint: String? = null)
}

data class ClientFormDraft(
    val clientId: String,
    val clientName: String,
    val kind: ClientFormKind = ClientFormKind.CONTRACT,
    val provider: String = "",
    val date: String = LocalDate.now().toString(),
    val answers: Map<ClientFormKind, List<String>> = emptyMap()
) {
    val values get() = answers[kind] ?: List(kind.fields.size) { "" }

    fun withValue(index: Int, value: String): ClientFormDraft {
        require(index in kind.fields.indices && value.length <= MAX_TEXT)
        val updated = values.toMutableList().apply { set(index, value) }
        return copy(answers = answers + (kind to updated))
    }

    fun readyToExport() = clientId.isNotBlank() && clientName.isNotBlank() && provider.isNotBlank() &&
        provider.length <= MAX_TEXT && runCatching { LocalDate.parse(date) }.isSuccess &&
        values.size == kind.fields.size && values.zip(kind.fields).all { (value, field) ->
            value.length <= MAX_TEXT && (!field.required || value.isNotBlank())
        }

    companion object {
        const val MAX_TEXT = 1600
    }
}
