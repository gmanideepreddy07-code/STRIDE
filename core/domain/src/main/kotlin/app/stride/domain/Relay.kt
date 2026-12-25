package app.stride.domain

import java.time.LocalDate

enum class RelayRoute(val code:String,val stops:List<String>) {
    Goa("goa",listOf("Hyderabad","Kurnool","Ballari","Hampi","Hubballi","Goa")),
    Pune("pune",listOf("Mumbai","Panvel","Khopoli","Lonavala","Talegaon","Pune")),
    Ooty("ooty",listOf("Chennai","Vellore","Salem","Erode","Mettupalayam","Ooty"));
    val title get()=stops.first()+" to "+stops.last()
    companion object { fun from(code:String)=entries.find { it.code==code } ?: Goa }
}

/** Chosen once. A started relay can only be cancelled or replaced, never changed. */
data class RelayPlan(val days:Int=7,val rest:Int=2,val meters:Int=3000,val runsOnly:Boolean=false,val route:RelayRoute=RelayRoute.Goa) {
    val runs get()=days-rest
    val km get()="${meters/1000} km"
    /** Changing the length keeps the rest days possible. */
    fun lasting(value:Int)=value.coerceIn(DAYS).let { copy(days=it,rest=rest.coerceIn(restRange(it))) }
    companion object {
        // The server checks the same limits. Phones only keep 30 days of readings.
        val DAYS=7..30
        val KM=1..21
        /** At least one rest day in every full week, and always more running than resting. */
        fun restRange(days:Int)=days/7..days/2
    }
}
data class Runner(val id:String,val joined:Boolean,val finished:Boolean,val legs:Set<LocalDate>,val joinedDay:LocalDate?=null)
data class Relay(val id:String,val creator:String,val starts:LocalDate,val plan:RelayPlan,val cancelled:Boolean,val team:List<Runner>,val hasJoinDates:Boolean=true) {
    val ends:LocalDate get()=starts.plusDays(plan.days-1L)
    fun runner(id:String?)=team.firstOrNull { it.id==id }
}

object Relays {
    /** Everyone who joined carries it together, so two people running on one day are two legs. */
    fun legs(relay:Relay)=relay.team.filter { it.joined }.sumOf { it.legs.size }
    fun goal(relay:Relay)=relay.plan.runs*relay.team.count { it.joined }.coerceAtLeast(1)
    fun fraction(legs:Int,goal:Int)=(legs.toFloat()/goal).coerceIn(0f,1f)
    /** The last stop already reached. */
    fun stop(legs:Int,goal:Int,route:RelayRoute=RelayRoute.Goa)=route.stops[legs.coerceIn(0,goal)*route.stops.lastIndex/goal]

    /** The one I joined that is still on, or ended in the last days so a late watch sync can still count. */
    fun current(all:List<Relay>,me:String,today:LocalDate)=all.firstOrNull { it.runner(me)?.joined==true && !it.cancelled && today<=it.ends.plusDays(2) }
    fun invites(all:List<Relay>,me:String)=all.filter { it.runner(me)?.joined==false && !it.cancelled }
    fun postcards(all:List<Relay>,me:String)=all.filter { it.runner(me)?.finished==true }

    /** Days whose real distance reached the plan and that the server doesn't have yet. No reading is never a run. */
    fun ready(relay:Relay,me:String,meters:Map<LocalDate,Long>,today:LocalDate):List<LocalDate> {
        val mine=relay.runner(me)?.takeIf { it.joined && !it.finished } ?: return emptyList()
        val first = maxOf(relay.starts, mine.joinedDay ?: relay.starts)
        val last = minOf(relay.ends, today)
        return meters.filter { (day, distance) ->
            day in first..last && distance >= relay.plan.meters && day !in mine.legs
        }.keys.sorted().take((relay.plan.runs - mine.legs.size).coerceAtLeast(0))
    }
    /** Days before joining consume rest days because the goal and end date are fixed. Today isn't a rest day until it is over. Below zero, the runs no longer fit. */
    fun restLeft(relay:Relay,runner:Runner,today:LocalDate):Int {
        val past=(java.time.temporal.ChronoUnit.DAYS.between(relay.starts,minOf(today,relay.ends.plusDays(1)))).toInt().coerceAtLeast(0)
        return relay.plan.rest-(past-runner.legs.count { it<today })
    }
}
