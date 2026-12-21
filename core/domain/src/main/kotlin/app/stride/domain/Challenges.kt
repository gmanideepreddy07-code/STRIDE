package app.stride.domain

import java.time.LocalDate

/** Targets are everyday amounts and all earn the same XP, so a harder one never pays more. The server accepts only these. */
enum class ChallengeKind(val code:String,val label:String,val targets:List<Int>) {
    Steps("steps","Steps",listOf(5000,8000,10000)),
    Distance("distance","Kilometres",listOf(2000,3000,5000)),
    Sleep("sleep","Sleep",listOf(420,450,480));

    fun amount(value:Long)=when(this) {
        Steps -> "%,d steps".format(value)
        Distance -> (value/1000.0).let { if(value%1000==0L) "%.0f km".format(it) else "%.1f km".format(kotlin.math.floor(it*10)/10) }
        Sleep -> CompareStats.sleepLabel(value.toInt()).removeSuffix(" 0m")
    }
    /** Last night is already over, so a sleep challenge is for tonight and counts on the day you wake up. */
    fun day(today:LocalDate):LocalDate=if(this==Sleep) today.plusDays(1) else today
}

/** [finished] holds only people this account may see: you and your friends. */
data class EveryoneChallenge(val id:String,val creator:String,val kind:ChallengeKind,val target:Int,val day:LocalDate,val finished:List<String>)

enum class ChallengeState { Upcoming,Open,Ready,Done,Ended }

object Challenges {
    const val XP=50
    /** A different suggestion each day, so nobody has to think one up. */
    fun suggested(today:LocalDate)=ChallengeKind.entries[Math.floorMod(today.toEpochDay(),3L).toInt()]

    /** A watch can sync late, so yesterday's challenge can still be claimed today. A missing reading is never a failure. */
    fun state(item:EveryoneChallenge,me:String,value:Long?,today:LocalDate)=when {
        me in item.finished -> ChallengeState.Done
        item.day>today -> ChallengeState.Upcoming
        item.day>=today.minusDays(1) && value!=null && value>=item.target -> ChallengeState.Ready
        item.day<today -> ChallengeState.Ended
        else -> ChallengeState.Open
    }
    /** Friends' challenges this person hasn't finished yet. */
    fun waiting(items:List<EveryoneChallenge>,me:String,today:LocalDate)=items.filter { it.creator!=me && it.day>=today && me !in it.finished }
}
