package app.stride.domain

object AutoShare {
    fun targets(sample:SharedAverage, friends:List<String>, board:Map<String,List<SharedAverage>>):List<String> {
        if(!sample.self || sample.days !in setOf(1,7,30) || sample.samples !in 1..sample.days) return emptyList()
        return friends.distinct().filter { id -> sample !in board[id].orEmpty() }
    }
}
