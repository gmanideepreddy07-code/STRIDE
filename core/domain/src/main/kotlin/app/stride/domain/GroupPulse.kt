package app.stride.domain

/** Uses the same completed-day window for everyone. No additional XP is awarded. */
object GroupPulse {
    data class Week(val days:Int,val contributors:Int) {
        val milestones get() = days / 7
        val remaining get() = (7-days%7)%7
    }
    fun week(rows:List<SharedAverage?>, through:String):Week {
        val earned=rows.filterNotNull().filter {
            it.date==through && it.metric=="xp" && it.days==7 && it.value in 50..350 && it.value%50==0
        }
        return Week(earned.sumOf { it.value/50 },earned.size)
    }
    data class Readout(val seen:Set<String>,val changed:Map<String,Set<String>>)
    fun compare(board:Map<String,List<SharedAverage>>,span:Int,end:String,prior:Set<String>?,stamp:(String)->String):Readout {
        val changed=mutableMapOf<String,MutableSet<String>>()
        val seen=mutableSetOf<String>()
        board.forEach { (id,list) ->
            list.filter { !it.self && it.days==span && it.date==end }.forEach { row ->
                val mark=stamp(listOf(id,row.metric,row.days,row.date,row.value,row.samples).joinToString("|"))
                seen+=mark
                if(prior!=null && mark !in prior) changed.getOrPut(row.metric){mutableSetOf()}.add(id)
            }
        }
        return Readout(seen,changed)
    }
}
