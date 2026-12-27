package ro.psihono.app

import android.content.ContentResolver
import android.net.Uri
import java.io.ByteArrayOutputStream

class CabinetBackup(private val resolver: ContentResolver) {
    fun write(destination: Uri, register: Register, recoveryKey: String) {
        val plain = RegisterCodec.encode(register)
        val record = try {
            BackupEnvelope.encode(plain, recoveryKey)
        } finally {
            plain.fill(0)
        }
        checkNotNull(resolver.openOutputStream(destination, "wt")).use { it.write(record) }
        check(readRecord(destination).contentEquals(record))
    }

    fun read(source: Uri, recoveryKey: String): Register {
        val plain = BackupEnvelope.decode(readRecord(source), recoveryKey)
        return try {
            RegisterCodec.decode(plain)
        } finally {
            plain.fill(0)
        }
    }

    private fun readRecord(document: Uri): ByteArray = checkNotNull(resolver.openInputStream(document)).use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var count = input.read(buffer)
        while (count != -1) {
            require(output.size() + count <= BackupEnvelope.MAX_FILE_BYTES)
            output.write(buffer, 0, count)
            count = input.read(buffer)
        }
        output.toByteArray()
    }
}
