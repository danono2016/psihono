package ro.psihono.app

import java.time.LocalDate

internal const val OFFICIAL_CONTRACT_MODEL =
    "https://legis.medleg.ro/legislatie/2006-hotarare-cpr-1#:~:text=CONTRACT%20DE%20PREST%C4%82RI%20SERVICII%20PSIHOLOGICE"

enum class ClientFormKind(val title: String, val filename: String, val fields: List<Field>, val declaration: String? = null) {
    CONTRACT("Contract de servicii psihologice", "Contract", listOf(
        Field("Număr de contract"),
        Field("Date suplimentare de identificare ale clientului, după caz", false),
        Field("Serviciul și condițiile de desfășurare"),
        Field("Durata și frecvența întâlnirilor"),
        Field("Tariful, plata și reprogramarea"),
        Field("Drepturi și obligații, confidențialitate și încetarea contractului"),
        Field("Alte clauze convenite", false)
    )),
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
