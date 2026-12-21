package app.stride.domain

data class SharedAverage(val metric:String,val days:Int,val date:String,val value:Int,val samples:Int,val self:Boolean=true)

object FriendBoard {
    fun displayNames(names:List<String>):List<String> {
        val counts=names.groupingBy { it.substringBefore(" · @").lowercase(java.util.Locale.ROOT) }.eachCount()
        return names.map { name ->
            val short=name.substringBefore(" · @")
            if(counts[short.lowercase(java.util.Locale.ROOT)]==1 || " · @" !in name) short else "@"+name.substringAfterLast(" · @")
        }
    }
    fun inviteId(input:String):String? {
        // A pasted invite message has the link between other words.
        val raw=input.trim().split(Regex("\\s+")).let { words -> words.firstOrNull { "/STRIDE-updates/#invite=" in it } ?: input.trim() }
        val clean=when {
            raw.startsWith("stride://app/invite/") -> raw.substringAfter("stride://app/invite/")
            raw.startsWith("https://gmanideepreddy07-code.github.io/STRIDE-updates/#invite=") -> raw.substringAfter("#invite=")
            else -> raw.removePrefix("@")
        }.lowercase(java.util.Locale.ROOT)
        return clean.takeIf { it.matches(Regex("[a-z0-9_]{3,24}")) }
    }
    fun xpSummary(ledger:PersonalXp,days:Int,end:java.time.LocalDate):SharedAverage? {
        require(days in listOf(1,7,30))
        val n=ledger.dates.count { it in end.minusDays(days-1L)..end }
        return if(n==0) null else SharedAverage("xp",days,end.toString(),n*PersonalXp.DAILY.toInt(),n)
    }
    /** One sentence for the track. [names] and [scores] hold you first. Scores are XP, so 50 is one saved day. */
    fun lead(names:List<String>,scores:List<Int?>):String {
        fun days(xp:Int)=(xp/PersonalXp.DAILY.toInt()).let { if(it==1) "one day" else "$it days" }
        val mine=scores.firstOrNull()
        val top=scores.filterNotNull().maxOrNull() ?: return "Save a day to leave the start line"
        val ahead=names.indices.filter { scores[it]==top }
        if(mine==top) return when {
            scores.count { it!=null }==1 -> "You saved "+days(top)+" of the last 7"
            ahead.size>1 -> "You share the lead"
            else -> "You’re in the lead"
        }
        val who=if(ahead.size>2) "${ahead.size} friends" else ahead.joinToString(" and ") { names[it] }
        val verb=if(ahead.size==1) "leads" else "lead"
        return if(mine==null) "$who $verb with "+days(top) else "$who $verb you by "+days(top-mine)
    }

    // Competition ranking skips absent readings and shares places on ties.
    fun xpPlaces(values:List<Int?>):List<Int?> {
        val ranks=values.filterNotNull().sortedDescending()
        return values.map { value -> value?.let { ranks.indexOf(it)+1 } }
    }
    fun matching(peers:List<String>, data:Map<String,List<SharedAverage>>, metric:String, days:Int, end:String):Map<String,SharedAverage?> =
        peers.distinct().associateWith { id ->
            data[id]?.firstOrNull { !it.self && it.metric==metric && it.days==days && it.date==end }
        }

    /**
     * Each friend's newest result up to a week old. Someone who hasn't opened STRIDE since yesterday, or lives in another time zone,
     * has a period ending on another day and would vanish from [matching]. Callers show the date when it differs.
     */
    fun recent(peers:List<String>,data:Map<String,List<SharedAverage>>,metric:String,days:Int,end:java.time.LocalDate):Map<String,SharedAverage?> =
        peers.distinct().associateWith { id ->
            data[id]?.filter { !it.self && it.metric==metric && it.days==days && java.time.LocalDate.parse(it.date) in end.minusDays(7)..end.plusDays(2) }?.maxByOrNull { it.date }
        }

    fun recipients(selected:Collection<String>, friends:List<String>) =
        selected.distinct().filter { it in friends }
}
