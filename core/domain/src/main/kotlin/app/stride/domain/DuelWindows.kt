package app.stride.domain

import java.time.Instant

object DuelWindows {
    fun available(start:Instant, now:Instant):List<Pair<Instant,Instant>> {
        if(now<=start || now>=start.plusSeconds(604800)) return emptyList()
        return (0L..6L).mapNotNull { index ->
            val from=start.plusSeconds(index*86400)
            if(from>=now) null else from to minOf(now,from.plusSeconds(86400))
        }
    }
}
