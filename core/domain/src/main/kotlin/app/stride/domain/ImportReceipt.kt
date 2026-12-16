package app.stride.domain

/** Compare qualifying dates to the previous ledger without counting another award on retries. */
data class ImportReceipt(val added:Int,val existing:Int,val saved:Boolean) {
    val xp get()=added*PersonalXp.DAILY
    val headline get()=when {
        added+existing==0 -> "No qualifying days"
        !saved -> "$xp XP in this preview"
        added==0 -> "Already up to date"
        else -> "+$xp XP saved"
    }
    val detail get()=when {
        added+existing==0 -> "No positive steps or sleep found. Check permissions, your source app or a longer period."
        !saved -> "These dates are temporary. Save XP to see them on Home."
        else -> "$added new · $existing already counted. See your week on Home."
    }
    companion object {
        fun from(history:HealthHistory,previous:PersonalXp?):ImportReceipt {
            val eligible=PersonalXp().include(history).dates
            val repeated=eligible.intersect(previous?.dates.orEmpty()).size
            return ImportReceipt(eligible.size-repeated,repeated,previous!=null)
        }
    }
}
