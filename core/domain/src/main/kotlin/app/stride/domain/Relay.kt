package app.stride.domain

import java.time.LocalDate

data class RelayLeg(val member:String,val day:LocalDate)
data class Postcard(val week:LocalDate,val runners:List<String>)
/** This week's baton for you and your friends. [goal] is null without friends; [mine] also covers yesterday, which can be last week. */
data class Relay(val goal:Int?,val legs:List<RelayLeg>,val mine:Set<LocalDate>,val postcards:List<Postcard>)

/** Everyone runs against their own usual day, so a beginner moves the baton as far as an athlete. A missed day never moves it back. */
object Relays {
    // shortcut: one route for every week. Add more here, picked by week, once people have finished this one.
    val stops=listOf("Hyderabad","Kurnool","Ballari","Hampi","Hubballi","Goa")
    val route=stops.first()+" to "+stops.last()
    fun fraction(legs:Int,goal:Int)=(legs.toFloat()/goal).coerceIn(0f,1f)
    /** The last stop already reached. */
    fun stop(legs:Int,goal:Int)=stops[legs.coerceIn(0,goal)*(stops.size-1)/goal]
    fun monday(day:LocalDate):LocalDate=day.minusDays(day.dayOfWeek.value-1L)

    /** The low end of the usual range, so an ordinary day is enough. Null while there are too few days to know. */
    fun target(points:Map<LocalDate,Long>,day:LocalDate):Long?=DailyBrief.usual(points.toList(),day)?.first
    /** Any reading counts until the usual range is known. No reading is never a failure, only a wait. */
    private fun reached(points:Map<LocalDate,Long>,day:LocalDate):Boolean {
        val value=points[day] ?: return false
        return value>0 && value>=(target(points,day) ?: 0)
    }
    /** The day this person can still add a leg for: today, or yesterday when a watch synced late. */
    fun ready(relay:Relay,steps:Map<LocalDate,Long>,sleep:Map<LocalDate,Long>,today:LocalDate):LocalDate?=
        listOf(today,today.minusDays(1)).firstOrNull { it !in relay.mine && (reached(steps,it) || reached(sleep,it)) }
}
