package ro.psihono.app

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class Client(val id: String, val name: String)

data class SessionEntry(
    val id: String,
    val clientId: String,
    val startedAt: Long,
    val checkIn: CheckIn? = null
)

data class Register(val clients: List<Client> = emptyList(), val sessions: List<SessionEntry> = emptyList()) {
    fun history(clientId: String) = sessions.filter { it.clientId == clientId }.sortedByDescending { it.startedAt }
}

interface RegisterStorage {
    fun read(): Register
    fun write(register: Register)
}

class ClientRegister(context: Context) : RegisterStorage {
    private val file = AtomicFile(File(context.noBackupFilesDir, "client-register.v1"))

    override fun read(): Register {
        val encrypted = try {
            file.readFully()
        } catch (_: FileNotFoundException) {
            check(!file.baseFile.exists())
            return Register()
        }
        require(encrypted.size >= header.size + IV_SIZE + TAG_BITS / 8)
        require(encrypted.copyOfRange(0, header.size).contentEquals(header))
        val ivEnd = header.size + IV_SIZE
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, checkNotNull(existingKey()), GCMParameterSpec(TAG_BITS, encrypted.copyOfRange(header.size, ivEnd)))
        cipher.updateAAD(header)
        val plain = cipher.doFinal(encrypted, ivEnd, encrypted.size - ivEnd)
        return try {
            decode(JSONObject(plain.decodeToString()))
        } finally {
            plain.fill(0)
        }
    }

    override fun write(register: Register) {
        val key = existingKey() ?: run {
            check(!file.baseFile.exists())
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER).apply {
                init(
                    KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                        .setKeySize(256)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setUserAuthenticationRequired(true)
                        .setUserAuthenticationParameters(AUTH_SECONDS, KeyProperties.AUTH_DEVICE_CREDENTIAL)
                        .build()
                )
            }.generateKey()
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        check(cipher.iv.size == IV_SIZE)
        cipher.updateAAD(header)
        val plain = encode(register).toString().encodeToByteArray()
        val encrypted = try {
            cipher.doFinal(plain)
        } finally {
            plain.fill(0)
        }
        val record = header + cipher.iv + encrypted
        val output = file.startWrite()
        try {
            output.write(record)
            file.finishWrite(output)
        } catch (failure: Exception) {
            file.failWrite(output)
            throw failure
        }
        check(file.readFully().contentEquals(record))
    }

    private fun existingKey(): SecretKey? = KeyStore.getInstance(PROVIDER).apply { load(null) }
        .getKey(ALIAS, null) as? SecretKey

    private fun encode(register: Register) = JSONObject().apply {
        put("clients", JSONArray().apply {
            register.clients.forEach { client -> put(JSONObject().put("id", client.id).put("name", client.name)) }
        })
        put("sessions", JSONArray().apply {
            register.sessions.forEach { entry ->
                put(JSONObject().apply {
                    put("id", entry.id)
                    put("clientId", entry.clientId)
                    put("startedAt", entry.startedAt)
                    entry.checkIn?.let { checkIn ->
                        put("checkIn", JSONObject().apply {
                            put("emotions", JSONArray(checkIn.emotions.map { it.name }))
                            put("intensity", checkIn.intensity)
                        })
                    }
                })
            }
        })
    }

    private fun decode(json: JSONObject): Register {
        val clients = json.getJSONArray("clients")
        val sessions = json.getJSONArray("sessions")
        val people = List(clients.length()) { index ->
            val row = clients.getJSONObject(index)
            Client(row.getString("id"), row.getString("name"))
        }
        val knownIds = people.map { it.id }.toSet()
        val appointments = List(sessions.length()) { index ->
            val row = sessions.getJSONObject(index)
            val checkIn = row.optJSONObject("checkIn")?.let { saved ->
                val emotions = saved.getJSONArray("emotions")
                val intensity = if (saved.isNull("intensity")) null else saved.getInt("intensity")
                require(intensity == null || intensity in 0..10)
                CheckIn(List(emotions.length()) { Emotion.valueOf(emotions.getString(it)) }.toSet(), intensity)
            }
            SessionEntry(row.getString("id"), row.getString("clientId"), row.getLong("startedAt"), checkIn).also {
                require(it.clientId in knownIds)
            }
        }
        return Register(people, appointments)
    }

    companion object {
        private const val PROVIDER = "AndroidKeyStore"
        private const val ALIAS = "ro.psihono.app.client-register.v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val TAG_BITS = 128
        private const val IV_SIZE = 12
        private const val AUTH_SECONDS = 300
        private val header = byteArrayOf(0x50, 0x54, 0x53, 1)
    }
}
