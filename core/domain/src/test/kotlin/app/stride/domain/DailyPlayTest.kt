package app.stride.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class DailyPlayTest {
    private val day=LocalDate.of(2026,12,15)
    private fun rows(metric:String,value:Int,usual:Int,self:Boolean,samples:Int=30)=listOf(
        SharedAverage(metric,1,day.toString(),value,1,self),SharedAverage(metric,30,day.toString(),usual,samples,self))

    @Test fun eachPersonIsScoredAgainstThemselves() {
        // 4,000 of a usual 4,000 beats 9,000 of a usual 12,000.
        val result=Faceoff.result(rows("steps",4000,4000,true)+rows("steps",9000,12000,false),day)!!
        assertEquals(listOf(Round("steps",100,88)),result.rounds)
        assertEquals(Outcome.Won,result.outcome)
    }
    @Test fun extraStepsAddNothingAndAQuietDayKeepsHalf() {
        assertEquals(100,Faceoff.points(rows("steps",40000,8000,true),"steps",day))
        assertEquals(50,Faceoff.points(rows("steps",0,8000,true),"steps",day))
    }
    @Test fun sleepingFarOverOrUnderBothCost() {
        assertEquals(88,Faceoff.points(rows("sleep",360,480,true),"sleep",day))
        assertEquals(88,Faceoff.points(rows("sleep",600,480,true),"sleep",day))
        assertEquals(50,Faceoff.points(rows("sleep",1440,480,true),"sleep",day))
    }
    @Test fun missingHalvesAreNotScored() {
        val mine=rows("steps",8000,8000,true)+rows("sleep",480,480,true)
        assertNull(Faceoff.result(mine,day))
        assertEquals(1,Faceoff.result(mine+rows("sleep",470,480,false),day)!!.rounds.size)
        assertNull(Faceoff.points(rows("steps",8000,8000,true,samples=6),"steps",day))
        assertNull(Faceoff.result(mine+rows("sleep",470,480,false),day.minusDays(1)))
    }
    @Test fun aCallSettlesOnlyAfterItsDayAndKeepsItsRange() {
        val points=(1L..30L).map { day.minusDays(it) to 5000L+it*10 }+(day to 9000L as Long?)
        assertNull(DayCall.landed(points,day,day))
        assertEquals(2,DayCall.landed(points,day,day.plusDays(1)))
        assertEquals(DayCall.range(points,day),DayCall.range(points.filter { it.first>=day.minusDays(24) },day))
        assertNull(DayCall.landed(points.filter { it.first!=day },day,day.plusDays(1)))
    }
    @Test fun runsSurviveTheCurrentWeekAndKeepTheBest() {
        val today=LocalDate.of(2026,12,16)
        fun week(back:Long,days:Int)=(0L until days).map { LocalDate.of(2026,12,14).minusWeeks(back).plusDays(it) }
        assertEquals(2 to 2,WeeklyRhythm.runs((week(1,3)+week(2,3)).toSet(),3,today))
        assertEquals(1 to 3,WeeklyRhythm.runs((week(0,3)+week(2,3)+week(3,4)+week(4,7)).toSet(),3,today))
        assertEquals(0 to 0,WeeklyRhythm.runs(emptySet(),3,today))
        assertEquals(30,Milestones.next(14));assertEquals(listOf(1,7,14),Milestones.earned(14))
    }
}
