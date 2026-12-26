package ro.psihono.app

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal object BackupEnvelope {
    private val version = byteArrayOf(0x50, 0x53, 0x42, 13)
    private val supportedVersions = (1..13).map { number -> version.copyOf().apply { this[lastIndex] = number.toByte() } }
    private const val KEY_BYTES = 32
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    const val MAX_FILE_BYTES = 8 * 1024 * 1024
    const val KEY_LENGTH = 43
    private val random = SecureRandom()

    fun newRecoveryKey(): String {
        val raw = ByteArray(KEY_BYTES).also(random::nextBytes)
        return try {
            Base64.getUrlEncoder().withoutPadding().encodeToString(raw)
        } finally {
            raw.fill(0)
        }
    }

    fun encode(plain: ByteArray, recoveryKey: String): ByteArray {
        require(plain.size <= MAX_FILE_BYTES - version.size - IV_BYTES - TAG_BITS / 8)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        return version + iv + cipher(Cipher.ENCRYPT_MODE, recoveryKey, version, iv).doFinal(plain)
    }

    fun decode(record: ByteArray, recoveryKey: String): ByteArray {
        val from = version.size + IV_BYTES
        require(record.size in (from + TAG_BITS / 8)..MAX_FILE_BYTES)
        val fileVersion = record.copyOfRange(0, version.size)
        require(supportedVersions.any { fileVersion.contentEquals(it) })
        val iv = record.copyOfRange(version.size, from)
        return cipher(Cipher.DECRYPT_MODE, recoveryKey, fileVersion, iv).doFinal(record, from, record.size - from)
    }

    private fun cipher(mode: Int, recoveryKey: String, fileVersion: ByteArray, iv: ByteArray): Cipher {
        require(recoveryKey.length == KEY_LENGTH)
        val raw = Base64.getUrlDecoder().decode(recoveryKey)
        return try {
            require(raw.size == KEY_BYTES)
            Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(mode, SecretKeySpec(raw, "AES"), GCMParameterSpec(TAG_BITS, iv))
                updateAAD(fileVersion)
            }
        } finally {
            raw.fill(0)
        }
    }
}
