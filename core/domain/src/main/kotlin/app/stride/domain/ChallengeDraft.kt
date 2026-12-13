package app.stride.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class DraftFormat(val label: String, val explanation: String) {
    Solo("Solo", "Plan your own participation without competing against a physiological target."),
    Friends("Friend vs friend", "Two friends, equal daily caps and no penalties for rest."),
    Collaborative("Collaborative team", "One group working together; no ranking within the team."),
    Teams("Squad vs squad", "Two groups with at least one participant on each side."),
    Seasonal("Seasonal event", "Plan a dated event. Season enrollment and seasonal rewards are not connected yet."),
    Custom("Custom", "Choose your category, dates and daily cap within the same participation safeguards.")
}
data class ChallengeDraft(
    val id: String,
    val title: String,
    val description: String,
    val pillar: Pillar,
    val format: DraftFormat,
    val participants: List<String>,
    val teamOne: Set<String>,
    val start: String,
    val end: String,
    val dailyCap: Int,
    val banner: String,
) {
    fun errors(): List<String> = buildList {
        if(id.isBlank()) add("Draft ID is missing.")
        if(title.trim().length !in 3..60) add("Use a challenge name of 3–60 characters.")
        if(description.trim().length !in 1..500) add("Add a description of 1–500 characters.")
        if(participants.any { it.isBlank() || it.length>30 || it!=it.trim() || '\n' in it || '\r' in it }) add("Each participant name must be 1–30 characters on its own line.")
        if(participants.map { it.lowercase(java.util.Locale.ROOT) }.distinct().size!=participants.size) add("Participant names must be unique.")
        when(format) {
            DraftFormat.Solo -> if(participants.size!=1) add("Solo drafts need exactly one participant.")
            DraftFormat.Friends -> if(participants.size!=2) add("Friend vs friend needs exactly two participants.")
            DraftFormat.Collaborative -> if(participants.size !in 2..20) add("Collaborative drafts need 2–20 participants.")
            DraftFormat.Seasonal, DraftFormat.Custom -> if(participants.size !in 1..20) add("Event and custom drafts need 1–20 participants.")
            DraftFormat.Teams -> {
                if(participants.size !in 2..20) add("Team drafts need 2–20 participants.")
                if(teamOne.isEmpty() || participants.all { it in teamOne }) add("Assign at least one participant to each team.")
            }
        }
        if(format!=DraftFormat.Teams && teamOne.isNotEmpty()) add("Only squad-versus-squad drafts use opposing team assignments.")
        if(!participants.containsAll(teamOne)) add("Team assignments must refer to listed participants.")
        val first=runCatching { LocalDate.parse(start) }.getOrNull()
        val last=runCatching { LocalDate.parse(end) }.getOrNull()
        if(first==null || last==null) add("Use valid dates in YYYY-MM-DD format.")
        else if(ChronoUnit.DAYS.between(first,last) !in 0..89) add("Choose an inclusive duration of 1–90 days.")
        if(dailyCap !in 1..10) add("The proposed daily participation cap must be 1–10 points.")
        if(banner !in listOf("Orbit","Horizon","Pulse")) add("Choose one of the available banners.")
    }
    val rule: String get() = when(pillar) {
        Pillar.Activity -> "Eligible imported activity participation; extra duration, distance or calories never multiply points."
        Pillar.Sleep -> "Eligible imported sleep participation; sleep score and duration are never ranked."
        Pillar.Recovery -> "Rest-friendly participation; recovery eligibility is still being designed. Physiological readings are never ranked."
    }
}
