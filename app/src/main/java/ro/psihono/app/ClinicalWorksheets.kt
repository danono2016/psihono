package ro.psihono.app

enum class WorksheetKind(val label: String, val prompts: List<String>, val stepIndex: Int? = null, val guidance: String? = null) {
    COGNITIONS("Cogniții", listOf("Ce s-a întâmplat?", "Ce gând ți-a trecut prin minte?",
        "Ce ai simțit?", "Cum ai reacționat?", "Cum ai mai putea privi situația?")),
    ACTIVATION("Activare comportamentală", listOf("Ce activitate ai vrea să reiei?",
        "Ce pas mic ai putea încerca?", "Când ai vrea să îl încerci?", "Ce te-ar putea ajuta?"), stepIndex = 1),
    PROBLEM_SOLVING("Rezolvarea de probleme", listOf("Ce problemă vrei să abordezi?",
        "Ce opțiuni ai?", "Ce avantaje și dificultăți vezi la opțiunile tale?",
        "Cu ce pas vrei să începi?", "Când revizuiți ce s-a întâmplat?"), stepIndex = 3),
    VALUES("Valori personale", listOf("Ce contează pentru tine în situația asta?",
        "Cum ai vrea să se vadă asta în ceea ce faci?", "Ce pas mic alegi?", "Când vrei să îl încerci?"), stepIndex = 2),
    GRIEF("Doliu", listOf("Ce ai vrea să spui despre ce îți lipsește?", "Ce ți-ar prinde bine astăzi?",
        "Cine sau ce ți-ar putea fi de ajutor?", "Ce pas de sprijin alegi, dacă vrei?"), stepIndex = 3,
        guidance = "Invită la reflecție doar dacă persoana vrea. Ea alege cât spune și poate opri fișa în orice moment."),
    RELATIONSHIPS("Relații și cuplu", listOf("Despre ce situație ai vrea să vorbim?", "Ce ai simțit în situația aceasta?",
        "Ce nevoie sau limită contează pentru tine?", "Cum ai vrea să o spui, dacă alegi să discuți?"),
        guidance = "Fișa este individuală. Clarifică cine poate vedea răspunsurile și alege cadrul potrivit înainte de a continua."),
    OCD_CYCLE("Cercul compulsiei", listOf("Ce se întâmpla înainte să apară impulsul?",
        "Ce te-ai simțit împins să faci, în gând sau în acțiune?",
        "Ce s-a schimbat pe moment și ce te-a costat mai târziu?", "Ce ai vrea să clarifici cu psihologul?"),
        guidance = "Porniți de la un exemplu deja petrecut, ales de client. Folosiți fișa pentru a înțelege rolul ritualului, inclusiv al celui mental. Evitați reluarea repetată a exemplului și răspunsurile de reasigurare."),
    ADDICTION_SUPPORT("Impuls și sprijin", listOf("Ce se întâmpla înainte să apară impulsul?",
        "Ce încercai să obții sau să schimbi în acel moment?",
        "Cine sau ce ți-ar putea oferi sprijin?", "Ce ai vrea să discuți înainte de următorul pas?"),
        guidance = "Alegeți un exemplu trecut și explorați-l cu permisiunea clientului. Folosiți fișa pentru a identifica nevoi și sprijin în cadrul evaluării profesionale."),
    TRAUMA_RESOURCES("Resurse în prezent", listOf("Ce observi acum în jurul tău care îți este neutru sau familiar?",
        "Cum ai semnala că vrei o pauză?", "Ce ți-ar face mai ușor să rămâi aici, dacă vrei să continui?",
        "Cine sau ce ți-ar putea fi de ajutor după întâlnire?"),
        guidance = "Verificați împreună dacă situația de acum este potrivită pentru exercițiu. Clientul alege ce observă și poate opri fișa. Folosiți întrebările pentru orientare în prezent, fără relatarea evenimentului traumatic."),
    BODY_CARE("Imagine corporală și grijă", listOf("În ce situație de zi cu zi ți-a fost greu să te simți în largul tău?",
        "Ce ți-ai spus atunci despre tine?", "Cum ți-a influențat asta ce ai putut face în acel moment?",
        "Ce gest de grijă sau ce fel de sprijin ți s-ar potrivi acum?"),
        guidance = "Alegeți o situație suportabilă și lucrați cu experiența persoanei. Fișa păstrează discuția la nivel de context, impact și sprijin. Evaluarea problemelor de alimentație se face separat."),
    FAMILY_RULES("Reguli învățate în familie", listOf("Ce regulă nescrisă ai învățat în familie?",
        "În ce împrejurări ți-a fost utilă?", "Când îți îngreunează alegerile de acum?",
        "Ce formulare ți s-ar potrivi mai bine astăzi?"),
        guidance = "Fișa se adresează adulților. Persoana poate lucra cu o regulă generală și poate omite numele și detaliile despre familie."),
    PERFECTIONISM("Standarde și limite", listOf("Ce aștepți de la tine în sarcina aceasta?",
        "Ce îi trebuie sarcinii ca să fie făcută suficient de bine?", "Ce cost are să continui peste acea limită?",
        "Ce limită ai vrea să discuți sau să încerci?", "Cum ai recunoaște că limita ți-a fost utilă?"), stepIndex = 3),
    PARTICIPATION("Participare și bariere", listOf("În ce situație ai vrea să participi mai ușor?",
        "Ce anume din mediu sau din felul în care sunt organizate lucrurile îți stă în cale?",
        "Ce schimbare sau sprijin ți-ar face participarea mai ușoară?",
        "Ce ai vrea să ceri ori să discuți, dacă alegi să faci asta?"), stepIndex = 3),
    BOARD("Tablă terapeutică", listOf("Ce situație punem pe tablă?",
        "Ce ți-a trecut prin minte atunci?", "Ce ai simțit, inclusiv în corp, dacă ai observat?",
        "Ce ai făcut sau ce ai simțit impulsul să faci?",
        "Ce ți-a fost sau ți-ar putea fi de ajutor?", "Ce pas vreți să încercați și să revedeți?"), stepIndex = 5),
    BOARD_ANALYSIS("Tablă terapeutică", listOf("Ce s-a întâmplat în situația analizată?",
        "Ce ți-a trecut prin minte?",
        "Ce ai simțit ca reacție directă la ce s-a întâmplat?",
        "A apărut o altă emoție ca reacție la prima?",
        "Ce ai observat în corp, de exemplu tensiune, căldură sau tremur?",
        "Ce ai spus sau ce ai făcut?",
        "Ce te-a ajutat în situația asta?")),
    GENOGRAM("Genograme", emptyList()),
    NEEDS_PULSE("Pulsul celor șase nevoi", listOf(
        "De când nu ne-am văzut, au existat persoane pe care ai putut să te bazezi în rezolvarea unor probleme?",
        "Au existat și lucruri noi, interesante în viața ta de când nu ne-am văzut?",
        "În tot acest timp, ai simțit că ești important pentru cineva? Că părerea ta contează?",
        "Ai avut momente în care te-ai simțit aproape de cineva?",
        "Există lucruri pe care simți că le faci mai ușor decât înainte?",
        "Ai făcut ceva, chiar și un lucru mic, ca să-i fie mai bine cuiva?"
    ))
}

data class WorksheetAnswer(val kind: WorksheetKind, val values: List<String> = List(kind.prompts.size) { "" },
                           val problem: ProblemClass? = null, val genogram: Genogram? = null) {
    val hasContent get() = values.any { it.isNotBlank() } || genogram?.people?.isNotEmpty() == true
    val plannedStep get() = kind.stepIndex?.let { values[it].trim().takeIf(String::isNotEmpty) }

    fun withValue(index: Int, value: String): WorksheetAnswer {
        require(index in values.indices && value.length <= MAX_TEXT)
        return copy(values = values.mapIndexed { position, existing -> if (position == index) value else existing })
    }

    fun valid() = values.size == kind.prompts.size && values.all { it.length <= MAX_TEXT } && hasContent &&
        if (kind == WorksheetKind.GENOGRAM) genogram?.valid() == true else genogram == null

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
