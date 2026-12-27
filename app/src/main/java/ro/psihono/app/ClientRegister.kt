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
import java.time.LocalDate
import java.time.LocalTime
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class Client(
    val id: String,
    val name: String,
    val identification: ClientIdentification? = null,
    val initialInterview: InitialInterview? = null
) {
    fun valid() = id.isNotBlank() && name.isNotBlank() && name.length <= 120 &&
        identification?.valid() != false && initialInterview?.valid() != false
}

data class SessionEntry(
    val id: String,
    val clientId: String,
    val startedAt: Long,
    val checkIn: CheckIn? = null,
    val worksheets: List<WorksheetAnswer> = emptyList(),
    val followUp: StepFollowUp? = null,
    val sleepLogs: List<SleepLog> = emptyList()
)

data class Register(
    val clients: List<Client> = emptyList(),
    val sessions: List<SessionEntry> = emptyList(),
    val notes: List<CabinetNote> = emptyList(),
    val attachments: List<BoyaAttachment> = emptyList(),
    val homework: List<HomeworkAssignment> = emptyList(),
    val professionalEntries: List<ProfessionalEntry> = emptyList(),
    val formProvider: String = ""
) {
    fun history(clientId: String) = sessions.filter { it.clientId == clientId }.sortedByDescending { it.startedAt }

    fun withRestoredData(restored: Register) = Register(
        mergeRows(clients, restored.clients, Client::id) { local, backup ->
            if (local.name != backup.name) throw BackupConflict()
            local.copy(
                identification = mergeProfileSection(local.identification, backup.identification),
                initialInterview = mergeProfileSection(local.initialInterview, backup.initialInterview)
            )
        },
        mergeRows(sessions, restored.sessions, SessionEntry::id),
        mergeRows(notes, restored.notes, CabinetNote::id),
        mergeRows(attachments, restored.attachments, BoyaAttachment::id),
        mergeRows(homework, restored.homework, HomeworkAssignment::id),
        mergeProfessionalEntries(professionalEntries, restored.professionalEntries),
        when {
            formProvider.isBlank() -> restored.formProvider
            restored.formProvider.isBlank() || restored.formProvider == formProvider -> formProvider
            else -> throw BackupConflict()
        }
    ).also { if (!it.hasValidProfessionalLinks() || !it.hasValidAttachmentLinks()) throw BackupConflict() }

    fun hasValidProfessionalLinks(): Boolean {
        val sessionIds = sessions.mapTo(mutableSetOf(), SessionEntry::id)
        return professionalEntries.all { it.sessionId == null || it.sessionId in sessionIds }
    }

    fun hasValidAttachmentLinks(): Boolean {
        val noteIds = notes.mapTo(mutableSetOf(), CabinetNote::id)
        val sessionIds = sessions.mapTo(mutableSetOf(), SessionEntry::id)
        return attachments.all { it.valid() && (it.noteId in noteIds || it.sessionId in sessionIds) }
    }

    private fun <T> mergeProfileSection(local: T?, restored: T?): T? = when {
        local == null -> restored
        restored == null || restored == local -> local
        else -> throw BackupConflict()
    }

    private fun <T> mergeRows(
        local: List<T>, restored: List<T>, id: (T) -> String,
        merge: (T, T) -> T = { current, imported -> if (current == imported) current else throw BackupConflict() }
    ): List<T> {
        val merged = local.associateBy(id).toMutableMap()
        restored.forEach { row ->
            val key = id(row)
            merged[key] = merged[key]?.let { merge(it, row) } ?: row
        }
        return merged.values.toList()
    }
}

internal class BackupConflict : Exception()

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
            RegisterCodec.decode(plain)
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
        val plain = RegisterCodec.encode(register)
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

internal object RegisterCodec {
    fun encode(register: Register): ByteArray = toJson(register).toString().encodeToByteArray()

    fun decode(plain: ByteArray): Register = fromJson(JSONObject(plain.decodeToString(throwOnInvalidSequence = true)))

    private fun toJson(register: Register) = JSONObject().apply {
        if (register.formProvider.isNotBlank()) put("formProvider", register.formProvider)
        put("clients", JSONArray().apply {
            register.clients.forEach { client ->
                put(JSONObject().apply {
                    put("id", client.id)
                    put("name", client.name)
                    client.identification?.let {
                        put("identification", JSONObject().put("address", it.address).put("personalNumber", it.personalNumber)
                            .put("identityDocument", it.identityDocument).put("contact", it.contact))
                    }
                    client.initialInterview?.let { interview ->
                        put("initialInterview", JSONObject().put("date", interview.date.toString())
                            .put("answers", JSONObject().apply {
                                interview.answers.forEach { (topic, answer) -> put(topic.name, answer) }
                            }))
                    }
                })
            }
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
                            if (checkIn.emotionRatings.isNotEmpty()) put("emotionRatings", JSONObject().apply {
                                checkIn.emotionRatings.forEach { (emotion, rating) -> put(emotion.name, rating) }
                            })
                            put("customRating", checkIn.customRating)
                            put("customEmotion", checkIn.customEmotion)
                            put("context", checkIn.context)
                            checkIn.observedOn?.let { put("observedOn", it.toString()) }
                        })
                    }
                    if (entry.worksheets.isNotEmpty()) put("worksheets", JSONArray().apply {
                        entry.worksheets.forEach { answer ->
                            put(JSONObject().put("kind", answer.kind.name).put("version", WorksheetAnswer.VERSION)
                                .put("values", JSONArray(answer.values)).put("problem", answer.problem?.name)
                                .put("genogram", answer.genogram?.let(::genogramJson)))
                        }
                    })
                    entry.followUp?.let { followUp ->
                        put("followUp", JSONObject().put("sessionId", followUp.step.sessionId)
                            .put("kind", followUp.step.kind.name).put("rating", followUp.rating)
                            .put("reflection", followUp.reflection))
                    }
                    if (entry.sleepLogs.isNotEmpty()) put("sleepLogs", JSONArray().apply {
                        entry.sleepLogs.forEach { log ->
                            put(JSONObject().put("morning", log.morning.toString())
                                .put("bedtime", log.bedtime?.toString()).put("finalWake", log.finalWake?.toString())
                                .put("estimatedMinutes", log.estimatedMinutes).put("quality", log.quality))
                        }
                    })
                })
            }
        })
        put("notes", JSONArray().apply {
            register.notes.forEach { note ->
                put(JSONObject().apply {
                    put("id", note.id)
                    put("sessionId", note.sessionId)
                    put("title", note.title)
                    put("body", note.body)
                    put("tags", note.tags)
                    put("modifiedAt", note.modifiedAt)
                })
            }
        })
        put("boyaAttachments", JSONArray().apply {
            register.attachments.forEach { attachment ->
                put(JSONObject().apply {
                    put("id", attachment.id)
                    put("sessionId", attachment.sessionId)
                    put("noteId", attachment.noteId)
                    put("kind", attachment.kind.name)
                    put("source", attachment.source)
                    put("importedAt", attachment.importedAt)
                })
            }
        })
        put("homework", JSONArray().apply {
            register.homework.forEach { task ->
                put(JSONObject().put("id", task.id).put("clientId", task.clientId).put("templateId", task.templateId)
                    .put("problem", task.problem.name).put("title", task.title).put("instruction", task.instruction)
                    .put("assignedAt", task.assignedAt).put("reviewedAt", task.reviewedAt).put("reflection", task.reflection))
            }
        })
        put("professionalEntries", JSONArray().apply {
            register.professionalEntries.forEach { entry ->
                put(JSONObject().put("id", entry.id).put("kind", entry.key.kind.name)
                    .put("year", entry.key.year).put("volume", entry.key.volume)
                    .put("holder", entry.holder).put("openedOn", entry.openedOn.toString())
                    .put("number", entry.number).put("date", entry.date.toString())
                    .put("time", entry.time?.toString()).put("values", JSONArray(entry.values))
                    .put("sessionId", entry.sessionId)
                    .put("corrections", JSONArray().apply {
                        entry.corrections.forEach { correction ->
                            val details = correction.details
                            put(JSONObject().put("id", correction.id).put("recordedAt", correction.recordedAt)
                                .put("reason", correction.reason).put("date", details.date.toString())
                                .put("time", details.time?.toString()).put("values", JSONArray(details.values)))
                        }
                    }))
            }
        })
    }

    private fun fromJson(json: JSONObject): Register {
        val clients = json.getJSONArray("clients")
        val sessions = json.getJSONArray("sessions")
        val people = List(clients.length()) { index ->
            val row = clients.getJSONObject(index)
            val identification = row.optJSONObject("identification")?.let {
                ClientIdentification(it.getString("address"), it.getString("personalNumber"),
                    it.getString("identityDocument"), it.getString("contact"))
            }
            val interview = row.optJSONObject("initialInterview")?.let {
                val answers = it.getJSONObject("answers")
                InitialInterview(LocalDate.parse(it.getString("date")), answers.keys().asSequence().associate { key ->
                    InterviewTopic.valueOf(key) to answers.getString(key)
                })
            }
            Client(row.getString("id"), row.getString("name"), identification, interview).also { require(it.valid()) }
        }
        val knownIds = people.map { it.id }.toSet()
        require(knownIds.size == people.size)
        val appointments = List(sessions.length()) { index ->
            val row = sessions.getJSONObject(index)
            val checkIn = row.optJSONObject("checkIn")?.let { saved ->
                val emotions = saved.getJSONArray("emotions")
                val intensity = if (saved.isNull("intensity")) null else saved.getInt("intensity")
                require(intensity == null || intensity in 0..10)
                val custom = saved.optString("customEmotion")
                val context = saved.optString("context")
                require(custom.length <= CheckIn.MAX_EMOTION && context.length <= CheckIn.MAX_CONTEXT)
                val selected = List(emotions.length()) { Emotion.valueOf(emotions.getString(it)) }.toSet()
                val observedOn = if (saved.isNull("observedOn")) null else LocalDate.parse(saved.getString("observedOn"))
                val ratings = saved.optJSONObject("emotionRatings")?.let { ratings ->
                    ratings.keys().asSequence().associate { name -> Emotion.valueOf(name) to ratings.getInt(name) }
                }.orEmpty()
                val customRating = if (saved.isNull("customRating")) null else saved.getInt("customRating")
                require(ratings.all { (emotion, rating) -> emotion in selected && rating in 0..10 })
                require(customRating == null || (custom.isNotBlank() && customRating in 0..10))
                CheckIn(selected, intensity, custom, context, observedOn, ratings, customRating)
            }
            val savedWorksheets = row.optJSONArray("worksheets") ?: JSONArray()
            val worksheets = List(savedWorksheets.length()) { position ->
                val saved = savedWorksheets.getJSONObject(position)
                require(saved.getInt("version") == WorksheetAnswer.VERSION)
                val values = saved.getJSONArray("values")
                WorksheetAnswer(WorksheetKind.valueOf(saved.getString("kind")), List(values.length()) { values.getString(it) },
                    if (saved.isNull("problem")) null else ProblemClass.valueOf(saved.getString("problem")),
                    saved.optJSONObject("genogram")?.let(::readGenogram))
                    .also { require(it.valid()) }
            }
            require(worksheets.map { it.kind }.distinct().size == worksheets.size)
            val followUp = row.optJSONObject("followUp")?.let { saved ->
                StepFollowUp(StepReference(saved.getString("sessionId"), WorksheetKind.valueOf(saved.getString("kind"))),
                    if (saved.isNull("rating")) null else saved.getInt("rating"), saved.getString("reflection"))
                    .also { require(it.valid()) }
            }
            val savedSleepLogs = row.optJSONArray("sleepLogs") ?: JSONArray()
            val sleepLogs = List(savedSleepLogs.length()) { position ->
                val saved = savedSleepLogs.getJSONObject(position)
                SleepLog(LocalDate.parse(saved.getString("morning")),
                    if (saved.isNull("bedtime")) null else LocalTime.parse(saved.getString("bedtime")),
                    if (saved.isNull("finalWake")) null else LocalTime.parse(saved.getString("finalWake")),
                    if (saved.isNull("estimatedMinutes")) null else saved.getInt("estimatedMinutes"),
                    if (saved.isNull("quality")) null else saved.getInt("quality")).also { require(it.valid()) }
            }
            require(sleepLogs.map(SleepLog::morning).distinct().size == sleepLogs.size)
            SessionEntry(row.getString("id"), row.getString("clientId"), row.getLong("startedAt"), checkIn, worksheets,
                followUp, sleepLogs).also {
                require(it.id.isNotBlank() && it.clientId in knownIds && it.startedAt > 0)
            }
        }
        require(appointments.map { it.id }.distinct().size == appointments.size)
        val sessionIds = appointments.map { it.id }.toSet()
        val notes = json.optJSONArray("notes") ?: JSONArray()
        val attachments = json.optJSONArray("boyaAttachments") ?: JSONArray()
        val homework = json.optJSONArray("homework") ?: JSONArray()
        val savedNotes = List(notes.length()) { index ->
            val row = notes.getJSONObject(index)
            CabinetNote(
                row.getString("id"),
                if (row.isNull("sessionId")) null else row.getString("sessionId"),
                row.getString("title"), row.getString("body"), row.getString("tags"), row.getLong("modifiedAt")
            ).also {
                require(it.valid() && (it.sessionId == null || it.sessionId in sessionIds))
            }
        }
        val savedAttachments = List(attachments.length()) { index ->
            val row = attachments.getJSONObject(index)
            BoyaAttachment(row.getString("id"), if (row.isNull("sessionId")) null else row.getString("sessionId"),
                BoyaKind.valueOf(row.getString("kind")), row.getString("source"), row.getLong("importedAt"),
                if (row.isNull("noteId")) null else row.getString("noteId"))
        }
        require(savedNotes.map { it.id }.distinct().size == savedNotes.size)
        require(savedAttachments.map { it.id }.distinct().size == savedAttachments.size)
        val savedHomework = List(homework.length()) { index ->
            val row = homework.getJSONObject(index)
            HomeworkAssignment(row.getString("id"), row.getString("clientId"), row.getString("templateId"),
                ProblemClass.valueOf(row.getString("problem")), row.getString("title"), row.getString("instruction"),
                row.getLong("assignedAt"), if (row.isNull("reviewedAt")) null else row.getLong("reviewedAt"), row.getString("reflection"))
                .also { require(it.valid() && it.clientId in knownIds) }
        }
        require(savedHomework.map { it.id }.distinct().size == savedHomework.size)
        val entries = json.optJSONArray("professionalEntries") ?: JSONArray()
        val professionalEntries = List(entries.length()) { index ->
            val row = entries.getJSONObject(index)
            val details = professionalDetails(row)
            val corrections = row.optJSONArray("corrections") ?: JSONArray()
            ProfessionalEntry(
                row.getString("id"),
                ProfessionalBookKey(ProfessionalRegisterKind.valueOf(row.getString("kind")), row.getInt("year"), row.getInt("volume")),
                row.getString("holder"), LocalDate.parse(row.getString("openedOn")), row.getInt("number"),
                details.date, details.time, details.values,
                List(corrections.length()) { correctionIndex ->
                    val correction = corrections.getJSONObject(correctionIndex)
                    ProfessionalCorrection(correction.getString("id"), correction.getLong("recordedAt"),
                        correction.getString("reason"), professionalDetails(correction))
                },
                sessionId = if (row.isNull("sessionId")) null else row.getString("sessionId")
            )
        }
        require(professionalEntries.validProfessionalEntries())
        val formProvider = json.optString("formProvider")
        require(formProvider.length <= ClientFormDraft.MAX_TEXT)
        return Register(people, appointments, savedNotes, savedAttachments, savedHomework, professionalEntries, formProvider).also { register ->
            require(register.hasValidProfessionalLinks())
            require(register.hasValidAttachmentLinks())
            appointments.forEach { session ->
                session.followUp?.let { require(register.mayFollowUp(session.clientId, it.step, session.id)) }
            }
        }
    }

    private fun professionalDetails(row: JSONObject): ProfessionalDetails {
        val values = row.getJSONArray("values")
        return ProfessionalDetails(LocalDate.parse(row.getString("date")),
            if (row.isNull("time")) null else LocalTime.parse(row.getString("time")),
            List(values.length()) { values.getString(it) })
    }

    private fun genogramJson(map: Genogram) = JSONObject().apply {
        put("people", JSONArray().apply {
            map.people.forEach { person ->
                put(JSONObject().put("id", person.id).put("label", person.label).put("generation", person.generation))
            }
        })
        put("links", JSONArray().apply {
            map.links.forEach { link ->
                put(JSONObject().put("from", link.from).put("to", link.to).put("kind", link.kind.name))
            }
        })
    }

    private fun readGenogram(json: JSONObject): Genogram {
        val people = json.getJSONArray("people")
        val links = json.getJSONArray("links")
        require(people.length() <= Genogram.MAX_PEOPLE && links.length() <= Genogram.MAX_LINKS)
        return Genogram(
            List(people.length()) { index ->
                val person = people.getJSONObject(index)
                FamilyPerson(person.getString("id"), person.getString("label"), person.getInt("generation"))
            },
            List(links.length()) { index ->
                val link = links.getJSONObject(index)
                FamilyLink(link.getString("from"), link.getString("to"), FamilyLinkKind.valueOf(link.getString("kind")))
            }
        )
    }
}
