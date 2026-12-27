package ro.psihono.app

import java.time.LocalDate

enum class ClientFormKind(val title: String, val filename: String, val fields: List<Field>, val declaration: String? = null) {
    CONTRACT("Contract de prestări servicii psihologice", "Contract", listOf(
        Field("Număr de contract"),
        Field("Domiciliul beneficiarului", prefill = { it.identification?.address.orEmpty() }),
        Field("CNP", false, prefill = { it.identification?.personalNumber.orEmpty() }),
        Field("Act de identitate, seria și numărul", false, prefill = { it.identification?.identityDocument.orEmpty() }),
        Field("Tarif în lei pentru o ședință de 50 de minute", hint = "Introdu doar suma în lei.")
    ), "Beneficiarul confirmă că a primit explicații despre serviciu, beneficii, riscuri, alternative și limitele confidențialității, a putut pune întrebări și își dă acordul pentru serviciul descris."),
    RECORDING("Permisiune pentru înregistrare audio", "Permisiune-inregistrare", listOf(
        Field("Ședința sau intervalul acoperit"),
        Field("Scopul exact al înregistrării"),
        Field("Cine are acces la audio și unde se păstrează"),
        Field("Cum se face transcrierea și cine are acces la ea",
            hint = "Precizează dacă se folosește un furnizor extern, inclusiv BOYA dacă e cazul."),
        Field("Perioadele de păstrare și cum pot cere oprirea înregistrării sau retrage permisiunea")
    ), "Discutăm și consemnăm separat dacă se permite înregistrarea și dacă se permite transcrierea. Alegerile se bifează înainte de operațiunea respectivă.");

    val fixedClauses: List<Pair<String, String>>
        get() = if (this == CONTRACT) listOf(
            "Obiectul contractului" to "Psihoterapie.",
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
            "Confidențialitate" to "Psihologul respectă secretul profesional în limitele legii."
        ) else emptyList()

    data class Field(
        val label: String,
        val required: Boolean = true,
        val hint: String? = null,
        val prefill: (Client) -> String = { "" }
    )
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

        fun forClient(client: Client, provider: String): ClientFormDraft {
            val contract = ClientFormKind.CONTRACT
            return ClientFormDraft(client.id, client.name, provider = provider,
                answers = mapOf(contract to contract.fields.map { it.prefill(client) }))
        }
    }
}
