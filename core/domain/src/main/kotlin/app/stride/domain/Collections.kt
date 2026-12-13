package app.stride.domain

enum class BadgeRarity { Common, Uncommon, Rare, Epic, Legendary, Mythic }
data class AchievementPreview(val id: String,val title: String,val category: String,val rarity: BadgeRarity,val description: String)
object CollectionsCatalog {
    val achievements=listOf(
        AchievementPreview("explorer","Explorer","Activity",BadgeRarity.Common,"Participate in an activity quest with verified imported data."),
        AchievementPreview("wind-down","Wind Down","Sleep",BadgeRarity.Uncommon,"Participate in a sleep quest with an eligible imported session, without a sleep-score target."),
        AchievementPreview("recharge","Recharge","Recovery",BadgeRarity.Rare,"Take part in a rest-friendly recovery quest. Verification rules are still being designed."),
        AchievementPreview("together","Stronger Together","Social",BadgeRarity.Epic,"Contribute to a shared team quest. Live team verification is not available yet."),
        AchievementPreview("horizons","New Horizons","Activity",BadgeRarity.Legendary,"Explore eligible activities through verified participation. Final criteria are not available yet."),
        AchievementPreview("dream-team","Dream Team","Sleep",BadgeRarity.Mythic,"Join a team sleep event focused on participation rather than physiological rankings. Final criteria are pending.")
    )
    val frames=listOf(
        ProfileFrame("orbit","Orbit","A single orbit around your initials.",true),
        ProfileFrame("signal","Signal","Four corners, one shared space.",true),
        ProfileFrame("ripple","Ripple","Quiet rings with room to grow.",true),
        ProfileFrame("constellation","Constellation","A future seasonal collectible.",false)
    )
    fun canEquip(id: String): Boolean = frames.any { it.id==id && it.starter }
    fun restoreFrame(id: String?): String = id?.takeIf(::canEquip) ?: "orbit"
}
data class ProfileFrame(val id: String,val title: String,val description: String,val starter: Boolean)
