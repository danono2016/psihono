package ro.psihono.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BoyaNotesTest {
    @Test
    fun preservesExactSourceAndSeparatesSpeakersWithTimestamps() {
        val source = "\uFEFFVorbitor 1 0:00:00\r\nÎncepem ședința.\r\n\r\nVorbitor 2 0:00:07\r\nAș vrea și o pauză.\r\n"
        val decoded = BoyaTranscript.read(source.byteInputStream())
        assertEquals(source, decoded)
        assertEquals(listOf(
            TranscriptTurn("Vorbitor 1", "0:00:00", "Începem ședința."),
            TranscriptTurn("Vorbitor 2", "0:00:07", "Aș vrea și o pauză.")
        ), BoyaTranscript.turns(decoded))
    }

    @Test
    fun acceptsMarkdownAsTextAndRejectsUnreadableOrOversizedInput() {
        val map = "# Temele întâlnirii\n- Emoții\n  - Liniște"
        assertEquals(map, BoyaTranscript.read(map.byteInputStream()))
        assertTrue(BoyaTranscript.turns(map).isEmpty())
        assertThrows(IllegalArgumentException::class.java) { BoyaTranscript.read("\uFEFF\n ".byteInputStream()) }
        assertThrows(Exception::class.java) { BoyaTranscript.read(byteArrayOf(0xc3.toByte(), 0x28).inputStream()) }
        assertThrows(IllegalArgumentException::class.java) {
            BoyaTranscript.read(ByteArray(BoyaTranscript.MAX_BYTES + 1) { 0x61 }.inputStream())
        }
    }

    @Test
    fun repeatAttachmentIsScopedBySessionAndKind() {
        val a = SessionEntry("a", "client", 100)
        val b = SessionEntry("b", "client", 101)
        val register = Register(listOf(Client("client", "Fictiv")), listOf(a, b))
        val file = BoyaAttachment("id-1", a.id, BoyaKind.TRANSCRIPT, "Întâlnire.", 100)
        val imported = BoyaTranscript.attach(register, file)
        assertEquals(imported, BoyaTranscript.attach(imported, file.copy(id = "id-2", importedAt = 101)))
        assertEquals(2, BoyaTranscript.attach(imported, file.copy(id = "id-3", sessionId = b.id)).attachments.size)
        assertEquals(2, BoyaTranscript.attach(imported, file.copy(id = "id-4", kind = BoyaKind.MIND_MAP)).attachments.size)
        assertThrows(IllegalArgumentException::class.java) {
            BoyaTranscript.attach(imported, file.copy(sessionId = "missing"))
        }
    }

    @Test
    fun noteSearchMatchesRomanianTextAndTagsWithoutDiacritics() {
        val note = CabinetNote("test", title = "Ședință", body = "Discuție în cabinet", tags = "idei, direcții", modifiedAt = 1)
        assertTrue(note.matches("  sedinta "))
        assertTrue(note.matches("discutie"))
        assertTrue(note.matches("DIRECTII"))
        assertFalse(note.matches("altceva"))
    }

    @Test
    fun noteAttachmentIsIndependentOfSessionsAndRestoresWithItsNote() {
        val note = CabinetNote("note", title = "Idee", modifiedAt = 100)
        val other = CabinetNote("other", title = "Altă idee", modifiedAt = 101)
        val register = Register(notes = listOf(note, other))
        val file = BoyaAttachment("source", null, BoyaKind.TEXT, "Text fictiv", 102, note.id)
        assertTrue(file.valid())
        assertFalse(file.copy(sessionId = "visit").valid())
        val imported = BoyaTranscript.attach(register, file)
        assertEquals(imported, BoyaTranscript.attach(imported, file.copy(id = "duplicate")))
        assertEquals(2, BoyaTranscript.attach(imported, file.copy(id = "different", noteId = other.id)).attachments.size)
        assertEquals(imported, Register().withRestoredData(imported))
        assertThrows(BackupConflict::class.java) {
            Register().withRestoredData(imported.copy(notes = emptyList()))
        }
    }
}
