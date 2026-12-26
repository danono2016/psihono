package ro.psihono.app

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.text.Normalizer
import java.util.Locale

data class CabinetNote(
    val id: String,
    val sessionId: String? = null,
    val title: String = "",
    val body: String = "",
    val tags: String = "",
    val modifiedAt: Long
) {
    val heading get() = title.trim().ifBlank { "Notiță fără titlu" }
    val hasContent get() = title.isNotBlank() || body.isNotBlank() || tags.isNotBlank()

    fun valid() = id.isNotBlank() && modifiedAt > 0 && title.length <= MAX_TITLE &&
        body.length <= MAX_BODY && tags.length <= MAX_TAGS

    fun matches(query: String): Boolean {
        val term = searchText(query.trim())
        return term.isEmpty() || sequenceOf(title, body, tags).any { searchText(it).contains(term) }
    }

    companion object {
        const val MAX_TITLE = 160
        const val MAX_BODY = 24_000
        const val MAX_TAGS = 240
        private val accents = Regex("\\p{M}+")
        private fun searchText(text: String) = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(accents, "")
    }
}

enum class BoyaKind(val label: String, val format: String) {
    TRANSCRIPT("Transcriere BOYA", "TXT"), MIND_MAP("Hartă mentală BOYA", "Markdown (.md)"),
    TEXT("Text importat", "TXT")
}

data class BoyaAttachment(val id: String, val sessionId: String?, val kind: BoyaKind, val source: String, val importedAt: Long,
                          val noteId: String? = null) {
    fun valid() = id.isNotBlank() && ((sessionId == null) != (noteId == null)) &&
        (sessionId ?: noteId).orEmpty().isNotBlank() && importedAt > 0 &&
        source.isNotBlank() && source.encodeToByteArray().size <= BoyaTranscript.MAX_BYTES

    fun sameContent(other: BoyaAttachment) =
        sessionId == other.sessionId && noteId == other.noteId && kind == other.kind && source == other.source
}

data class TranscriptTurn(val speaker: String, val time: String, val text: String)

internal object BoyaTranscript {
    const val MAX_BYTES = 512 * 1024
    private val marker = Regex("""(?m)^([^\r\n:]{1,60}?)[\t ]+(\d{1,3}:[0-5]\d:[0-5]\d)[\t ]*\r?$""")

    fun read(input: InputStream): String {
        val bytes = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var size = input.read(buffer)
        while (size != -1) {
            require(bytes.size() + size <= MAX_BYTES)
            bytes.write(buffer, 0, size)
            size = input.read(buffer)
        }
        return bytes.toByteArray().decodeToString(throwOnInvalidSequence = true).also { source ->
            require(source.removePrefix("\uFEFF").isNotBlank() && '\u0000' !in source)
        }
    }

    fun turns(source: String): List<TranscriptTurn> {
        val text = source.removePrefix("\uFEFF")
        val matches = marker.findAll(text).toList()
        return matches.mapIndexed { index, match ->
            val next = matches.getOrNull(index + 1)?.range?.first ?: text.length
            TranscriptTurn(match.groupValues[1].trim(), match.groupValues[2], text.substring(match.range.last + 1, next).trim())
        }
    }

    fun attach(register: Register, attachment: BoyaAttachment): Register {
        require(attachment.valid())
        val noteId = attachment.noteId
        require(if (noteId == null) register.sessions.any { it.id == attachment.sessionId } else register.notes.any { it.id == noteId })
        val exists = register.attachments.any(attachment::sameContent)
        return if (exists) register else register.copy(attachments = register.attachments + attachment)
    }
}
