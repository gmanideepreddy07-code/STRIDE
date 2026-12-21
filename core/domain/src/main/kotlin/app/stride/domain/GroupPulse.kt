package app.stride.domain

/** Finds results that changed since the last check. */
object GroupPulse {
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
