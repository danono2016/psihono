package ro.psihono.app

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class BackupTest {
    @Test
    fun sameKeyRestoresBackupWhileSeparateExportsUseIndependentNonces() {
        val key = BackupEnvelope.newRecoveryKey()
        val plain = "Ședință fictivă · emoții".encodeToByteArray()
        val first = BackupEnvelope.encode(plain, key)
        val second = BackupEnvelope.encode(plain, key)

        assertEquals(BackupEnvelope.KEY_LENGTH, key.length)
        assertFalse(first.contentEquals(second))
        assertArrayEquals(plain, BackupEnvelope.decode(first, key))
        assertArrayEquals(plain, BackupEnvelope.decode(second, key))
    }

    @Test
    fun rejectsWrongKeyAndDamagedOrUnknownBackup() {
        val key = BackupEnvelope.newRecoveryKey()
        val record = BackupEnvelope.encode(byteArrayOf(1, 2, 3), key)
        assertThrows(AEADBadTagException::class.java) {
            BackupEnvelope.decode(record, BackupEnvelope.newRecoveryKey())
        }
        val changed = record.copyOf().apply { this[lastIndex] = (last().toInt() xor 1).toByte() }
        assertThrows(AEADBadTagException::class.java) { BackupEnvelope.decode(changed, key) }
        assertThrows(IllegalArgumentException::class.java) { BackupEnvelope.decode(record.copyOf(5), key) }
        val unknownVersion = record.copyOf().apply { this[3] = 18 }
        assertThrows(IllegalArgumentException::class.java) { BackupEnvelope.decode(unknownVersion, key) }
    }

    @Test
    fun previousBackupHeadersCanStillBeRestored() {
        val rawKey = ByteArray(32) { it.toByte() }
        val key = Base64.getUrlEncoder().withoutPadding().encodeToString(rawKey)
        val payload = """{"clients":[],"sessions":[]}""".encodeToByteArray()
        (1..16).forEach { version ->
            val header = byteArrayOf(0x50, 0x53, 0x42, version.toByte())
            val nonce = ByteArray(12) { (it + 32 * version).toByte() }
            val legacy = Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.ENCRYPT_MODE, SecretKeySpec(rawKey, "AES"), GCMParameterSpec(128, nonce))
                updateAAD(header)
            }.doFinal(payload)
            assertArrayEquals(payload, BackupEnvelope.decode(header + nonce + legacy, key))
        }
    }

    @Test
    fun restorationPreservesExistingRowsAndCanBeRepeated() {
        val current = Register(listOf(Client("first", "Client local")))
        val visit = SessionEntry("visit", "other", 100, CheckIn(setOf(Emotion.CALM), 0))
        val backup = Register(listOf(Client("other", "Client din copie")), listOf(visit))

        val restored = current.withRestoredData(backup)

        assertEquals(current.clients + backup.clients, restored.clients)
        assertEquals(listOf(visit), restored.history("other"))
        assertEquals(restored, restored.withRestoredData(backup))
    }

    @Test
    fun restorationRejectsConflictingClientAndSessionRecords() {
        val client = Client("id", "Client fictiv")
        val visit = SessionEntry("visit", client.id, 100)
        val current = Register(listOf(client), listOf(visit))

        assertThrows(BackupConflict::class.java) {
            current.withRestoredData(Register(listOf(client.copy(name = "Alt nume"))))
        }
        assertThrows(BackupConflict::class.java) {
            current.withRestoredData(Register(listOf(client), listOf(visit.copy(startedAt = 101))))
        }
        assertEquals(listOf(visit), current.history(client.id))
    }

    @Test
    fun restorationPreservesProfileSectionsWhenAnOlderCopyLacksThem() {
        val legacy = Client("client", "Client fictiv")
        val interview = InitialInterview(LocalDate.of(2026, 12, 12), mapOf(InterviewTopic.REASON to "Text clinic fictiv"))
        val updated = legacy.copy(identification = ClientIdentification(address = "Adresă fictivă"), initialInterview = interview)
        val oldRegister = Register(clients = listOf(legacy))
        val updatedRegister = Register(clients = listOf(updated))

        assertEquals(updatedRegister, updatedRegister.withRestoredData(oldRegister))
        assertEquals(updatedRegister, oldRegister.withRestoredData(updatedRegister))
        assertThrows(BackupConflict::class.java) {
            updatedRegister.withRestoredData(Register(clients = listOf(updated.copy(
                initialInterview = interview.withAnswer(InterviewTopic.REASON, "Alt text")
            ))))
        }
        val contract = ClientFormDraft.forClient(updated, "Cabinet fictiv")
        assertEquals("Adresă fictivă", contract.values[1])
        assertFalse(contract.values.contains("Text clinic fictiv"))
    }
}
