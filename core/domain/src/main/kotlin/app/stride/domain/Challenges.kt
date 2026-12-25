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
    /** XP counts once per stat and day, so a second target for the same one earns nothing more. */
    fun paid(items:List<EveryoneChallenge>,item:EveryoneChallenge,me:String)=items.any { it.kind==item.kind && it.day==item.day && me in it.finished }
    /** Why the server refused, from the reason it gives. Null when the reason is unknown. */
    fun refusal(reason:String)=when(reason) {
        "Try again later" -> "Too many requests. Wait before trying again."
        "Join first" -> "Join this relay before submitting runs."
        "Already sent" -> "You already sent that kind of challenge for that day, with a different target."
        "Add a friend first" -> "Add a friend first."
        "Invalid day" -> "That day isn’t open. Check your phone’s date and time."
        "Closed" -> "This challenge isn’t open right now, so it can’t be claimed."
        "Unavailable" -> "This challenge is no longer available. Its sender may not be your friend any more."
        "Too many new relays today" -> "You’ve started five relays today. Try again tomorrow."
        "It is too late to join this relay" -> "It’s too late to join this relay. There aren’t enough days left for every run."
        "Leave your current relay first" -> "Leave or cancel your current relay before you join another."
        "This relay is no longer running" -> "This relay is no longer running. Pull down to refresh."
        "Choose up to nine friends" -> "One of these people isn’t your friend any more. Pull down to refresh, then choose again."
        else -> null
    }
    /** Friends' challenges this person hasn't finished yet. */
    fun waiting(items:List<EveryoneChallenge>,me:String,today:LocalDate)=items.filter { it.creator!=me && it.day>=today && me !in it.finished }
}
