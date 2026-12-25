package app.stride.domain

import java.time.*
import org.junit.Assert.*
import org.junit.Test

class WorkoutStreakTest {
    private val mon=LocalDate.of(2026,12,28)
    private fun d(i:Int)=mon.plusDays(i.toLong())
    private fun days(vararg offsets:Int)=offsets.map(::d).toSet()

    @Test fun twoRestsBridgeEachCalendarWeekAcrossNewYear() {
        val streak=WorkoutStreak(d(10),days(0,1,2,3,4,9,10),days(5,6,7,8))
        assertEquals(7,streak.count)
        assertEquals(2,streak.restsThisWeek)
        assertEquals(0,streak.gaps)
    }
    @Test fun thirdConfirmedRestStartsOverAndLateWorkoutRepairsIt() {
        val rest=days(1,2,4)
        val before=WorkoutStreak(d(6),days(0,3,5,6),rest)
        assertEquals(2,before.count)
        assertEquals(3,before.restsThisWeek)
        val synced=WorkoutStreak(d(6),days(0,2,3,5,6),rest)
        assertEquals(5,synced.count)
        assertEquals(2,synced.restsThisWeek)
        assertEquals(WorkoutDay.Active,synced.status(d(2)))
    }
    @Test fun unknownDaysDoNotBreakOrIncreaseTheCount() {
        val streak=WorkoutStreak(d(6),days(0,3,5),days(2))
        assertEquals(3,streak.count)
        assertEquals(2,streak.gaps)
        assertEquals(WorkoutDay.NoData,streak.status(d(1)))
        assertEquals(WorkoutDay.Rest,streak.status(d(2)))
        assertEquals(WorkoutDay.NoData,streak.status(d(6)))
    }
    @Test fun ignoreFutureAndNeverTreatTodayAsRest() {
        val streak=WorkoutStreak(d(2),days(0,4),days(1,2,3))
        assertEquals(1,streak.count)
        assertEquals(1,streak.restsThisWeek)
        assertEquals(WorkoutDay.NoData,streak.status(d(2)))
        assertEquals(WorkoutDay.Future,streak.status(d(4)))
        assertEquals(0,WorkoutStreak(d(2),emptySet(),emptySet()).count)
    }
    @Test fun multipleSourcesAndRepeatedWorkoutsCountOnce() {
        val workouts=days(0,1)+days(1,2)+days(2)
        assertEquals(3,WorkoutStreak(d(2),workouts,emptySet()).count)
    }
    @Test fun workoutBelongsToLocalStartDayEvenAfterTravel() {
        val instant=Instant.parse("2026-12-31T19:00:00Z")
        val zone=ZoneId.of("America/Los_Angeles")
        assertEquals(d(4),workoutDate(instant,ZoneOffset.ofHoursMinutes(5,30),zone))
        assertEquals(d(3),workoutDate(instant,null,zone))
        assertEquals(LocalDate.of(2026,3,8),workoutDate(Instant.parse("2026-03-08T10:01:00Z"),null,zone))
    }
    @Test fun longStreakSurvivesRollingWindowAndEmptySync() {
        val first=WorkoutLog().include((0..30).map(::d).toSet(),d(30))
        val next=WorkoutLog.decode(first.encode()).include((10..40).map(::d).toSet(),d(40))
        assertEquals(41,WorkoutStreak(d(40),next.active,next.rests).count)
        assertEquals(next,next.include(emptySet(),d(40)))
        assertEquals(WorkoutLog(),WorkoutLog.decode(WorkoutLog().encode()))
    }
    @Test fun resetBlocksOldSyncButKeepsTomorrow() {
        val cleared=WorkoutLog(resetThrough=d(30))
        val restored=WorkoutLog.decode(cleared.encode())
        assertEquals(cleared,restored.include(days(29,30,31),d(30)))
        assertEquals(cleared,restored.toggleRest(d(29),d(31)))
        assertEquals(days(31),restored.include(days(29,30,31),d(31)).active)
    }
    @Test fun lateWorkoutPermanentlyReplacesRestAndUndoRestLeavesNoData() {
        val log=WorkoutLog().toggleRest(d(1),d(3))
        assertEquals(log,WorkoutLog.decode(log.encode()))
        assertEquals(WorkoutLog(),log.toggleRest(d(1),d(3)))
        assertEquals(log,log.toggleRest(d(3),d(3)))
        val synced=log.include(days(1,2),d(3))
        assertTrue(synced.rests.isEmpty())
        assertEquals(synced,synced.toggleRest(d(1),d(3)))
    }
}
