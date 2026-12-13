package app.stride.domain
import org.junit.Assert.*
import org.junit.Test

class ChallengeDraftTest {
 private fun valid()=ChallengeDraft("id","Weekend duel","At our own pace",Pillar.Activity,DraftFormat.Friends,listOf("Alex","Maya"),emptySet(),"2026-12-12","2026-12-18",5,"Orbit")
 @Test fun acceptsDuelAndSameDay() { assertTrue(valid().errors().isEmpty());assertTrue(valid().copy(end="2026-12-12").errors().isEmpty()) }
 @Test fun rejectsInvalidDatesAndDuration() { listOf("2026-02-30","2026-12-11","2027-06-01").forEach { assertTrue(valid().copy(end=it).errors().isNotEmpty()) } }
 @Test fun rejectsDuplicateAndWrongCount() { assertTrue(valid().copy(participants=listOf("Alex","alex")).errors().isNotEmpty());assertTrue(valid().copy(format=DraftFormat.Solo).errors().isNotEmpty()) }
 @Test fun teamsRequireBothSidesAndRealMembers() {
  assertTrue(valid().copy(format=DraftFormat.Teams).errors().isNotEmpty())
  assertTrue(valid().copy(format=DraftFormat.Teams,teamOne=setOf("Alex")).errors().isEmpty())
  assertTrue(valid().copy(format=DraftFormat.Teams,teamOne=setOf("Other")).errors().isNotEmpty())
 }
 @Test fun capAndNameBoundsCannotBeBypassed() { listOf(0,11,Int.MAX_VALUE).forEach { assertTrue(valid().copy(dailyCap=it).errors().isNotEmpty()) };assertTrue(valid().copy(title="x").errors().isNotEmpty()) }
 @Test fun allSixFormatsHaveValidDrafts() {
  DraftFormat.entries.forEach { format ->
   val draft=valid().copy(format=format,participants=if(format==DraftFormat.Solo) listOf("Alex") else listOf("Alex","Maya"),teamOne=if(format==DraftFormat.Teams) setOf("Alex") else emptySet())
   assertEquals(format.name,emptyList<String>(),draft.errors())
  }
 }
 @Test fun collaborativeAndEventCountsAreBounded() {
  assertTrue(valid().copy(format=DraftFormat.Collaborative,participants=listOf("Alex")).errors().isNotEmpty())
  listOf(DraftFormat.Collaborative,DraftFormat.Seasonal,DraftFormat.Custom).forEach { format ->
   assertTrue(valid().copy(format=format,participants=(1..21).map { "Name $it" }).errors().isNotEmpty())
   assertTrue(valid().copy(format=format,participants=emptyList()).errors().isNotEmpty())
  }
 }
 @Test fun opposingTeamsCannotLeakIntoOtherFormats() {
  DraftFormat.entries.filter { it!=DraftFormat.Teams }.forEach { assertTrue(valid().copy(format=it,teamOne=setOf("Alex")).errors().isNotEmpty()) }
 }
}
