package ro.psihono.app

import java.time.LocalDate

internal class ClientProfileConflict : Exception()

data class ClientIdentification(
    val address: String = "",
    val personalNumber: String = "",
    val identityDocument: String = "",
    val contact: String = ""
) {
    fun valid() = address.length <= ADDRESS_LIMIT && identityDocument.length <= DOCUMENT_LIMIT &&
        contact.length <= CONTACT_LIMIT && (personalNumber.isEmpty() || personalNumber.matches(cnpPattern))

    companion object {
        const val ADDRESS_LIMIT = 400
        const val DOCUMENT_LIMIT = 60
        const val CONTACT_LIMIT = 160
        private val cnpPattern = Regex("[0-9]{13}")
    }
}

enum class InterviewTopic(val question: String) {
    REASON("Ce te-a adus aici acum?"),
    ONSET("De când se întâmplă și în ce situații îți este mai greu?"),
    IMPACT("Cum îți afectează viața de zi cu zi?"),
    CONTEXT("Ce ar fi important să știu despre tine și despre situația ta?"),
    HELP("Ce ai încercat până acum? Ce sau cine te ajută?"),
    GOALS("Ce ai vrea să fie diferit după ce lucrăm împreună?")
}

data class InitialInterview(val date: LocalDate, val answers: Map<InterviewTopic, String> = emptyMap()) {
    fun withAnswer(topic: InterviewTopic, text: String): InitialInterview =
        copy(answers = if (text.isBlank()) answers - topic else answers + (topic to text))

    fun valid() = answers.values.all { it.isNotBlank() && it.length <= ANSWER_LIMIT }

    companion object {
        const val ANSWER_LIMIT = 2400
    }
}
