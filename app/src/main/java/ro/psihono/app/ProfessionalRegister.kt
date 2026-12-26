package ro.psihono.app

import java.time.LocalDate
import java.time.LocalTime

enum class ProfessionalPdfFormat(val filePrefix: String) {
    EXTRACT("Psiho-Studio"),
    PRINT_PROOF("Psiho-Studio-Proba-Tipar")
}

enum class ProfessionalRegisterKind(val title: String, val holderLabel: String, val columns: List<Field>) {
    ACTS("Acte profesionale", "Numele psihologului", listOf(
        Field("Beneficiar și CNP, după caz", 155, true),
        Field("Specialitate", 106, true),
        Field("Act și concluzie pe scurt", 207, true),
        Field("Serie și număr timbru", 108),
        Field("Semnătura beneficiarului", 98)
    )),
    CONTRACTS("Contracte", "Denumirea formei de exercitare", listOf(
        Field("Beneficiar persoană fizică sau juridică", 158, true),
        Field("Număr și dată la beneficiar", 145),
        Field("Obiect, data semnării și număr de examinări, după caz", 221, true),
        Field("Observații", 150)
    )),
    CORRESPONDENCE("Corespondență", "Denumirea formei de exercitare", listOf(
        Field("Expeditor, număr și dată", 158, true),
        Field("Destinatar și data actului", 145, true),
        Field("Conținut pe scurt", 221, true),
        Field("Observații", 150)
    ));

    data class Field(val label: String, val width: Int, val required: Boolean = false)
}

data class ProfessionalBookKey(val kind: ProfessionalRegisterKind, val year: Int, val volume: Int) {
    fun valid() = year in 1900..9999 && volume in 1..9999
}

data class ProfessionalEntry(
    val id: String,
    val key: ProfessionalBookKey,
    val holder: String,
    val openedOn: LocalDate,
    val number: Int,
    val date: LocalDate,
    val time: LocalTime?,
    val values: List<String>,
    val corrections: List<ProfessionalCorrection> = emptyList(),
    val sessionId: String? = null
) {
    val original get() = ProfessionalDetails(date, time, values)
    val current get() = corrections.lastOrNull()?.details ?: original

    fun valid() = id.isNotBlank() && key.valid() && holder.isNotBlank() && holder.length <= 160 &&
        openedOn.year == key.year && number in 1..999999 && validDetails(original) &&
        (sessionId == null || (sessionId.isNotBlank() && key.kind == ProfessionalRegisterKind.ACTS)) &&
        corrections.distinctBy { it.id }.size == corrections.size &&
        corrections.withIndex().all { (index, correction) ->
            val previous = corrections.getOrNull(index - 1)?.details ?: original
            correction.id.isNotBlank() && correction.recordedAt > 0 &&
                correction.reason.isNotBlank() && correction.reason.length <= ProfessionalCorrection.MAX_REASON &&
                correction.details != previous && validDetails(correction.details)
        }

    fun validDetails(details: ProfessionalDetails) =
        details.date.year == key.year && details.date >= openedOn &&
        (details.time != null) == (key.kind == ProfessionalRegisterKind.ACTS) &&
        details.values.size == key.kind.columns.size &&
        details.values.zip(key.kind.columns).withIndex().all { (index, pair) ->
            val (value, field) = pair
            value.length <= MAX_FIELD && (!field.required || value.isNotBlank()) &&
                (key.kind != ProfessionalRegisterKind.ACTS || index != SIGNATURE_INDEX || value.isEmpty())
        }

    companion object {
        const val MAX_FIELD = 400
        const val SIGNATURE_INDEX = 4
    }
}

data class ProfessionalDetails(val date: LocalDate, val time: LocalTime?, val values: List<String>)

data class ProfessionalCorrection(val id: String, val recordedAt: Long, val reason: String, val details: ProfessionalDetails) {
    companion object {
        const val MAX_REASON = 280
    }
}

internal fun mergeProfessionalEntries(local: List<ProfessionalEntry>, restored: List<ProfessionalEntry>): List<ProfessionalEntry> {
    val merged = local.associateBy { it.id }.toMutableMap()
    restored.forEach { incoming ->
        val existing = merged[incoming.id]
        if (existing == null) {
            merged[incoming.id] = incoming
        } else {
            if (existing.copy(corrections = emptyList()) != incoming.copy(corrections = emptyList())) throw BackupConflict()
            val shared = minOf(existing.corrections.size, incoming.corrections.size)
            if (existing.corrections.take(shared) != incoming.corrections.take(shared)) throw BackupConflict()
            if (incoming.corrections.size > existing.corrections.size) merged[incoming.id] = incoming
        }
    }
    return merged.values.toList().also { if (!it.validProfessionalEntries()) throw BackupConflict() }
}

internal fun List<ProfessionalEntry>.validProfessionalEntries(): Boolean =
    all(ProfessionalEntry::valid) && distinctBy { it.id }.size == size &&
        groupBy { it.key }.values.all { book ->
            val first = book.first()
            book.distinctBy { it.number }.size == book.size &&
                book.all { it.holder == first.holder && it.openedOn == first.openedOn }
        }

internal class ProfessionalRegisterConflict : Exception()
internal class ProfessionalCorrectionConflict : Exception()
internal class ProfessionalPdfFailure(cause: Throwable) : Exception(cause)
