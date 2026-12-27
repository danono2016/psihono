package ro.psihono.app

data class FamilyPerson(val id: String, val label: String, val generation: Int) {
    fun valid() = id.isNotBlank() && label.isNotBlank() && label.length <= 60 && generation in 1..3
}

enum class FamilyLinkKind(val label: String) {
    PARENT_CHILD("Părinte → copil"), PARTNERS("Parteneri")
}

data class FamilyLink(val from: String, val to: String, val kind: FamilyLinkKind) {
    fun normalized() = if (kind == FamilyLinkKind.PARTNERS && from > to) copy(from = to, to = from) else this
}

data class Genogram(val people: List<FamilyPerson> = emptyList(), val links: List<FamilyLink> = emptyList()) {
    fun valid(): Boolean {
        val byId = people.associateBy(FamilyPerson::id)
        if (people.size > MAX_PEOPLE || byId.size != people.size || !people.all(FamilyPerson::valid)) return false
        if (links.size > MAX_LINKS || links.distinctBy(FamilyLink::normalized).size != links.size) return false
        return links.all { link ->
            val first = byId[link.from]
            val second = byId[link.to]
            first != null && second != null && first.id != second.id && when (link.kind) {
                FamilyLinkKind.PARENT_CHILD -> first.generation + 1 == second.generation
                FamilyLinkKind.PARTNERS -> first.generation == second.generation
            }
        }
    }

    fun withoutPerson(id: String) = copy(
        people = people.filterNot { it.id == id },
        links = links.filterNot { it.from == id || it.to == id }
    )

    companion object {
        const val MAX_PEOPLE = 24
        const val MAX_LINKS = 72
    }
}
