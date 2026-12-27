package ro.psihono.app

import android.content.Context
import android.net.Uri
import android.util.AtomicFile
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.util.UUID

enum class ProblemClass(val label: String, val toolLabels: List<String>) {
    ANXIETY("Anxietate și evitare", listOf("Emoții", "Cogniții", "Reglare emoțională", "Rezolvarea de probleme", WorksheetKind.BOARD_ANALYSIS.label)),
    OCD("TOC și compulsii", listOf(WorksheetKind.OCD_CYCLE.label, "Emoții")),
    ADDICTIONS("Adicții", listOf(WorksheetKind.ADDICTION_SUPPORT.label, "Valori personale", "Rezolvarea de probleme")),
    DEPRESSION("Depresie și izolare", listOf("Activare comportamentală", "Emoții", "Somn", "Cogniții")),
    FAMILY("Copilărie și familie", listOf(WorksheetKind.FAMILY_RULES.label, WorksheetKind.GENOGRAM.label, "Emoții", "Valori personale")),
    COUPLE("Atașament și cuplu", listOf("Relații și cuplu", "Emoții", "Cogniții")),
    IDENTITY("Identitate și stimă de sine", listOf("Valori personale", "Cogniții", "Emoții")),
    BURNOUT("Burnout și perfecționism", listOf(WorksheetKind.PERFECTIONISM.label, "Valori personale", "Somn", "Rezolvarea de probleme", "Reglare emoțională")),
    GRIEF("Doliu și pierdere", listOf("Doliu", "Emoții", "Valori personale")),
    TRAUMA("Traumă și siguranță", listOf(WorksheetKind.TRAUMA_RESOURCES.label, "Emoții", "Reglare emoțională")),
    MEANING("Resurse și sens", listOf("Valori personale", "Activare comportamentală")),
    REGULATION("Reglare emoțională și conflicte", listOf("Reglare emoțională", "Emoții", "Rezolvarea de probleme", WorksheetKind.BOARD_ANALYSIS.label)),
    BODY("Imagine corporală și alimentație", listOf(WorksheetKind.BODY_CARE.label, "Emoții", "Valori personale")),
    INCLUSION("Relaționare și incluziune", listOf(WorksheetKind.PARTICIPATION.label, "Valori personale", "Rezolvarea de probleme")),
    COGNITIVE("Distorsiuni cognitive", listOf("Cogniții", "Rezolvarea de probleme", "Emoții", WorksheetKind.BOARD_ANALYSIS.label));

    companion object {
        fun fromLabel(label: String) = entries.firstOrNull { it.label == label }
    }
}

enum class FilmTool(val label: String) {
    EMOTIONS("Emoții"), COGNITIONS("Cogniții"), VALUES("Valori personale"), TRAUMA(WorksheetKind.TRAUMA_RESOURCES.label),
    REGULATION("Reglare emoțională"), SLEEP("Somn"), METAPHORS("Carduri metaforice"), BOARD("Tablă terapeutică"),
    GENOGRAM("Genograme"), RELATIONSHIPS("Relații și cuplu"), GRIEF("Doliu"), WORKSHEETS("Fișe terapeutice"),
    EVOLUTION("Evoluție"), ACTIVATION("Activare comportamentală"), PROBLEM_SOLVING("Rezolvarea de probleme"),
    OCD_CYCLE(WorksheetKind.OCD_CYCLE.label), ADDICTION_SUPPORT(WorksheetKind.ADDICTION_SUPPORT.label),
    BODY_CARE(WorksheetKind.BODY_CARE.label), FAMILY_RULES(WorksheetKind.FAMILY_RULES.label),
    PERFECTIONISM(WorksheetKind.PERFECTIONISM.label), PARTICIPATION(WorksheetKind.PARTICIPATION.label),
    NEEDS_PULSE(WorksheetKind.NEEDS_PULSE.label)
}

internal enum class FilmMatch(val label: String) {
    DIRECT("Potrivire directă"), SECONDARY("Asociere secundară"), THEMATIC("Asociere după temă")
}

data class FilmResource(
    val id: Int, val title: String, val problem: ProblemClass, val secondary: String, val duration: String,
    val intensity: String, val usage: String, val prompt: String, val cautions: String, val language: String,
    val preview: String, val source: String, val tools: Map<FilmTool, Boolean>
) {
    internal fun match(tool: FilmTool) = when {
        tools[tool] == true -> FilmMatch.DIRECT
        tool in tools -> FilmMatch.SECONDARY
        tool.label in problem.toolLabels -> FilmMatch.THEMATIC
        tool == FilmTool.NEEDS_PULSE && problem in setOf(ProblemClass.COUPLE, ProblemClass.MEANING) -> FilmMatch.THEMATIC
        else -> null
    }
}

data class HomeworkTemplate(val id: String, val problem: ProblemClass, val title: String, val instruction: String)

data class HomeworkAssignment(
    val id: String, val clientId: String, val templateId: String, val problem: ProblemClass,
    val title: String, val instruction: String, val assignedAt: Long,
    val reviewedAt: Long? = null, val reflection: String = ""
) {
    fun valid() = id.isNotBlank() && clientId.isNotBlank() && templateId.isNotBlank() &&
        title.isNotBlank() && title.length <= 160 && instruction.isNotBlank() && instruction.length <= MAX_TEXT &&
        assignedAt > 0 && (reviewedAt == null || reviewedAt >= assignedAt) && reflection.length <= MAX_TEXT

    companion object {
        const val MAX_TEXT = 1600
        fun fromTemplate(template: HomeworkTemplate, clientId: String, instruction: String, now: Long) =
            HomeworkAssignment(UUID.randomUUID().toString(), clientId, template.id, template.problem, template.title, instruction, now)
    }
}

internal object HomeworkLibrary {
    fun parse(text: String): List<HomeworkTemplate> {
        var current: ProblemClass? = null
        val groups = mutableSetOf<ProblemClass>()
        val templates = text.lineSequence().filter { it.isNotBlank() }.map { line ->
            if (line.startsWith('[') && line.endsWith(']')) {
                val header = line.substring(1, line.lastIndex).split('|')
                require(header.size == 2)
                val group = ProblemClass.valueOf(header[0])
                require(header[1] == group.label && groups.add(group))
                current = group
                null
            } else {
                val values = line.split('|', limit = 3)
                val group = checkNotNull(current)
                val number = values.firstOrNull()?.toIntOrNull()
                require(values.size == 3 && number != null && number in 1..10)
                require(values[1].isNotBlank() && values[1].length <= 160)
                require(values[2].isNotBlank() && values[2].length <= HomeworkAssignment.MAX_TEXT)
                HomeworkTemplate("${group.name}-$number", group, values[1], values[2])
            }
        }.filterNotNull().toList()
        require(groups == ProblemClass.entries.toSet() && templates.groupingBy { it.problem }.eachCount() ==
            ProblemClass.entries.associateWith { 10 })
        require(templates.map { it.id }.distinct().size == templates.size)
        return templates
    }
}

class ResourceLibrary(private val context: Context) {
    private val catalog = AtomicFile(File(context.noBackupFilesDir, "filmoteca.v1.json"))

    fun homework(): List<HomeworkTemplate> = context.assets.open("teme-ro.txt").bufferedReader(Charsets.UTF_8)
        .use { HomeworkLibrary.parse(it.readText()) }

    fun films(): List<FilmResource> = try {
        decodeFilms(catalog.readFully())
    } catch (missing: FileNotFoundException) {
        if (catalog.baseFile.exists()) throw missing
        emptyList()
    }

    fun importFilms(uri: Uri): List<FilmResource> {
        val bytes = checkNotNull(context.contentResolver.openInputStream(uri)).use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var size = input.read(buffer)
            while (size != -1) {
                require(output.size() + size <= MAX_BYTES)
                output.write(buffer, 0, size)
                size = input.read(buffer)
            }
            output.toByteArray()
        }
        val films = decodeFilms(bytes)
        val output = catalog.startWrite()
        try {
            output.write(bytes)
            catalog.finishWrite(output)
        } catch (failure: Exception) {
            catalog.failWrite(output)
            throw failure
        }
        check(catalog.readFully().contentEquals(bytes))
        return films
    }

    private fun decodeFilms(bytes: ByteArray): List<FilmResource> {
        require(bytes.size in 1..MAX_BYTES)
        val root = JSONObject(bytes.decodeToString(throwOnInvalidSequence = true))
        require(root.getInt("schema") == 1)
        val rows = root.getJSONArray("films")
        require(rows.length() in 1..2000)
        val films = List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            val matches = row.getJSONObject("matches")
            val tools = matches.keys().asSequence().associate { key ->
                val strength = matches.getString(key)
                require(strength == "direct" || strength == "indirect")
                FilmTool.valueOf(key) to (strength == "direct")
            }
            val title = row.getString("title")
            require(title.isNotBlank() && title.length <= 300 && row.getInt("id") > 0)
            val source = row.optString("source").takeIf { Uri.parse(it).scheme == "https" }.orEmpty()
            FilmResource(row.getInt("id"), title, checkNotNull(ProblemClass.fromLabel(row.getString("theme"))),
                row.optString("secondary"), row.optString("duration"), row.optString("intensity"), row.optString("usage"),
                row.optString("prompt"), row.optString("cautions"), row.optString("language"), row.optString("preview"), source, tools)
        }
        require(films.map { it.id }.distinct().size == films.size)
        return films
    }

    private companion object {
        const val MAX_BYTES = 2 * 1024 * 1024
    }
}
