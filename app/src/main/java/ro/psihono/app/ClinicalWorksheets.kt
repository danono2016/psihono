package ro.psihono.app

enum class WorksheetKind(val label: String, val prompts: List<String>, val stepIndex: Int? = null) {
    COGNITIONS("Cogniții", listOf("Ce s-a întâmplat?", "Ce gând ți-a trecut prin minte?",
        "Ce ai simțit?", "Cum ai reacționat?", "Cum ai mai putea privi situația?")),
    ACTIVATION("Activare comportamentală", listOf("Ce activitate ai vrea să reiei?",
        "Ce pas mic ai putea încerca?", "Când ai vrea să îl încerci?", "Ce te-ar putea ajuta?"), stepIndex = 1),
    PROBLEM_SOLVING("Rezolvarea de probleme", listOf("Ce problemă vrei să abordezi?",
        "Ce opțiuni ai?", "Ce avantaje și dificultăți vezi la opțiunile tale?",
        "Cu ce pas vrei să începi?", "Când revizuiți ce s-a întâmplat?"), stepIndex = 3),
    VALUES("Valori personale", listOf("Ce contează pentru tine în situația asta?",
        "Cum ai vrea să se vadă asta în ceea ce faci?", "Ce pas mic alegi?", "Când vrei să îl încerci?"), stepIndex = 2)
}

data class WorksheetAnswer(val kind: WorksheetKind, val values: List<String> = List(kind.prompts.size) { "" }) {
    val hasContent get() = values.any { it.isNotBlank() }
    val plannedStep get() = kind.stepIndex?.let { values[it].trim().takeIf(String::isNotEmpty) }

    fun withValue(index: Int, value: String): WorksheetAnswer {
        require(index in values.indices && value.length <= MAX_TEXT)
        return copy(values = values.mapIndexed { position, existing -> if (position == index) value else existing })
    }

    fun valid() = values.size == kind.prompts.size && values.all { it.length <= MAX_TEXT } && hasContent

    companion object {
        const val VERSION = 1
        const val MAX_TEXT = 1600
    }
}

data class StepReference(val sessionId: String, val kind: WorksheetKind)

data class StepFollowUp(val step: StepReference, val rating: Int? = null, val reflection: String = "") {
    val hasContent get() = rating != null || reflection.isNotBlank()

    fun valid() = step.sessionId.isNotBlank() && step.kind.stepIndex != null &&
        (rating == null || rating in 0..10) && reflection.length <= WorksheetAnswer.MAX_TEXT && hasContent
}

data class PlannedStep(val reference: StepReference, val text: String, val startedAt: Long)

internal fun Register.plannedSteps(clientId: String): List<PlannedStep> = history(clientId).flatMap { session ->
    session.worksheets.mapNotNull { answer ->
        answer.plannedStep?.let { PlannedStep(StepReference(session.id, answer.kind), it, session.startedAt) }
    }
}

internal fun Register.followUps(clientId: String, step: StepReference): List<Pair<SessionEntry, StepFollowUp>> =
    history(clientId).mapNotNull { session -> session.followUp?.takeIf { it.step == step }?.let { session to it } }

internal fun Register.mayFollowUp(clientId: String, step: StepReference, currentSessionId: String): Boolean =
    step.sessionId != currentSessionId && sessions.any { session ->
        session.id == step.sessionId && session.clientId == clientId &&
            session.worksheets.any { it.kind == step.kind && it.plannedStep != null }
    }
