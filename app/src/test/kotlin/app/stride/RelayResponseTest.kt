package app.stride

import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class RelayResponseTest {
    private val response = JSONObject("""
        {"id":"r","creator":"a","starts":"2026-12-03","days":5,"rest":0,
         "meters":5000,"runs_only":false,"cancelled":false,
         "schedule":{"starts":"2026-12-01","days":7,"rest":2},
         "team":[{"member":"me","joined":true,"joined_day":"2026-12-03","finished":false,"legs":[]},
                 {"member":"b","joined":false,"joined_day":null,"finished":false,"legs":[]}]}
    """)

    @Test fun personalDatesAndSharedScheduleAreDistinct() {
        val relay = parseRelay(response)
        assertEquals(LocalDate.parse("2026-12-01"), relay.starts)
        assertEquals(LocalDate.parse("2026-12-07"), relay.ends)
        assertEquals(2, relay.plan.rest)
        assertEquals(LocalDate.parse("2026-12-03"), relay.runner("me")!!.joinedDay)
        assertNull(relay.runner("b")!!.joinedDay)
    }

    @Test fun excessRecordedLegsDoNotProduceNegativeSubmissionLimits() {
        val row=response.getJSONArray("team").getJSONObject(0)
        val legs=row.getJSONArray("legs")
        repeat(6) { legs.put(LocalDate.of(2026,12,it+1).toString()) }
        val last=LocalDate.of(2026,12,7)
        assertTrue(app.stride.domain.Relays.ready(parseRelay(response),"me",mapOf(last to 6000L),last).isEmpty())
    }

    @Test fun oldResponsesStillUseTopLevelDates() {
        response.remove("schedule")
        response.getJSONArray("team").getJSONObject(0).remove("joined_day")
        val relay = parseRelay(response)
        assertEquals(LocalDate.parse("2026-12-03"), relay.starts)
        assertEquals(5, relay.plan.runs)
        assertNull(relay.runner("me")!!.joinedDay)
    }
}
