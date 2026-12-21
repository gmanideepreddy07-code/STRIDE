package app.stride

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import app.stride.design.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stride.data.*

private class PreviewController(override val theme: StrideTheme, override val welcomed: Boolean = true): DemoController {
    override val messages=listOf(LocalMessage("sample-maya","Maya","A weekend idea: a stroll, a cafe stop, or just a catch-up. Everyone can join at their own pace.",1,false,false,false,null,null),LocalMessage("sample-alex","Alex","A quiet cafe sounds good.",2,true,true,false,"sample-maya","Maya: A weekend idea"))
    override val members=listOf(LocalMember("Alex","Pixel Watch"),LocalMember("Maya","Fitbit Air"),LocalMember("Noah","Fitbit Edge"))
    override val posts=listOf(LocalPost("maya-park","Maya","Found a new favourite corner of the park. Bringing the team next time.",4,false,false),LocalPost("local-fixture","Alex","An ordinary moment, saved locally.",1,true,true))
    override val joined=emptySet<String>()
    override val liked=false
    override val reducedMotion=true
    override val xp=0L
    override fun welcome()=Unit
    override fun join(id: String)=Unit
    override fun selectTheme(value: StrideTheme)=Unit
    override fun like()=Unit
    override fun reset()=Unit
    override fun changeReducedMotion(value: Boolean)=Unit
}
@Composable private fun AppPreview(destination: Destination = Destination.Home,theme: StrideTheme = StrideTheme.Dark, welcomed: Boolean = true) {
    val controller=remember(theme,welcomed) { PreviewController(theme,welcomed) }
    StrideDesign(theme) { CompositionLocalProvider(LocalReducedMotion provides true) { StrideApp(controller,destination) } }
}
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun HomePhone() { AppPreview() }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun AnalyticsPhone() { AppPreview(Destination.Analytics) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun SquadsPhone() { AppPreview(Destination.Squads) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun CompetePhone() { AppPreview(Destination.Compete) }
@PreviewTest @Preview(widthDp=400,heightDp=1100) @Composable fun ProfilePhone() { AppPreview(Destination.Profile) }
@PreviewTest @Preview(widthDp=840,heightDp=1100) @Composable fun HomeTablet() { AppPreview() }
@PreviewTest @Preview(widthDp=360,heightDp=1200,fontScale=1.5f) @Composable fun WelcomeLarge() { AppPreview(welcomed=false) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun HomeLight() { AppPreview(theme=StrideTheme.Light) }
@PreviewTest @Preview(widthDp=400,heightDp=1100) @Composable fun OfflineFeedPhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { OfflineFeed(PreviewController(StrideTheme.Dark)) } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1600,fontScale=1.3f) @Composable fun SquadConversationPhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { SquadChat(PreviewController(StrideTheme.Dark)) {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1700,fontScale=1.3f) @Composable fun QuestDetailsPhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { ChallengeDetails(PreviewController(StrideTheme.Dark),"unwind") {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1400,fontScale=1.3f) @Composable fun CollectionPhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { CollectionsScreen(PreviewController(StrideTheme.Dark)) {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1500,fontScale=1.3f) @Composable fun UpdateOverviewPhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { ReleaseOverview(true) {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1450,fontScale=1.3f) @Composable fun ChallengeBuilderPhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { ChallengeBuilder(PreviewController(StrideTheme.Dark),"new") {} } }
    }
}
@PreviewTest @Preview(widthDp=360,heightDp=1000,fontScale=1.3f) @Composable fun ChallengeReviewPhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
            Text("SYNTHETIC DRAFT PREVIEW")
            ChallengeDraftReview(app.stride.domain.ChallengeDraft("fixture","Weekend together","A little friendly competition",app.stride.domain.Pillar.Activity,app.stride.domain.DraftFormat.Teams,listOf("Alex","Maya","Noah","Sam"),setOf("Alex","Maya"),"2026-12-12","2026-12-18",5,"Orbit"))
        } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1400,fontScale=1.3f) @Composable fun OnlineAccountPhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { OnlineAccountScreen(androidx.compose.runtime.remember { OnlineAccount() }) {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=540,fontScale=1.3f) @Composable fun DuelScorePhone() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Text("DEMO · FRIEND CHALLENGE")
            DuelScorecard(4,3,false)
        } }
    }
}

@PreviewTest @Preview(widthDp=390,heightDp=1300) @Composable fun ChallengesDark() { ChallengesFixture(StrideTheme.Dark) }
@PreviewTest @Preview(widthDp=390,heightDp=1300) @Composable fun ChallengesLight() { ChallengesFixture(StrideTheme.Light) }
@PreviewTest @Preview(widthDp=340,heightDp=2400,fontScale=1.8f) @Composable fun ChallengesLargeText() { ChallengesFixture(StrideTheme.Dark) }
@Composable private fun ChallengesFixture(theme:StrideTheme) {
    StrideDesign(theme) { CompositionLocalProvider(LocalReducedMotion provides true) {
        Surface { Column(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            val day=java.time.LocalDate.of(2026,12,21)
            fun item(id:String,by:String,kind:app.stride.domain.ChallengeKind,target:Int,date:java.time.LocalDate,vararg done:String)=app.stride.domain.EveryoneChallenge(id,by,kind,target,date,done.toList())
            ChallengesContent("me",mapOf("me" to "You","m" to "Maya","a" to "Alex","n" to "Noah"),listOf(item("1","m",app.stride.domain.ChallengeKind.Distance,5000,day,"m"),
                item("2","a",app.stride.domain.ChallengeKind.Steps,8000,day),item("3","me",app.stride.domain.ChallengeKind.Steps,5000,day.minusDays(2),"me")),
                listOf("m" to 450,"me" to 350,"a" to 350,"n" to 0),{ if(it.kind==app.stride.domain.ChallengeKind.Steps) 8120L else 3240L },day,false)
        } }
    } }
}

@PreviewTest @Preview(widthDp=360,heightDp=720,fontScale=1.3f) @Composable fun PersonalXpPhone() {
    StrideDesign(StrideTheme.Dark) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface { Column(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Text("SYNTHETIC · PERSONAL JOURNEY")
                val month=java.time.YearMonth.of(2026,12)
                PersonalJourney(app.stride.domain.PersonalXp((1..16).map { month.atDay(it) }.toSet()),month,true)
            } }
        }
    }
}

@PreviewTest @Preview(widthDp=340,heightDp=860,fontScale=1.5f)
@Composable fun CompactHomeLargeText() { AppPreview() }

@PreviewTest @Preview(widthDp=340,heightDp=900,fontScale=1.5f)
@Composable fun CompactFriendsLargeText() { AppPreview(Destination.Squads) }

@PreviewTest @Preview(widthDp=360,heightDp=780,fontScale=1.3f)
@Composable fun ReceiptStates() {
    StrideDesign(StrideTheme.Dark) {
        Surface { Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
            Text("SAMPLE IMPORTS")
            listOf(app.stride.domain.ImportReceipt(3,0,false),app.stride.domain.ImportReceipt(1,4,true),
                app.stride.domain.ImportReceipt(0,5,true),app.stride.domain.ImportReceipt(0,0,false)).forEach { ImportSummary(it) }
        } }
    }
}

@PreviewTest @Preview(widthDp=340,heightDp=1300,fontScale=1.4f) @Composable fun CompactComparison() { AppPreview(Destination.Compete) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteDark() { AppPreview(Destination.Compete,StrideTheme.Dark) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteLight() { AppPreview(Destination.Compete,StrideTheme.Light) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun ProfileLight() { AppPreview(Destination.Profile,StrideTheme.Light) }

@PreviewTest @Preview(widthDp=360,heightDp=1850,fontScale=2f)
@Composable fun CompareDoubleText() { AppPreview(Destination.Compete,StrideTheme.Light) }

@PreviewTest @Preview(widthDp=400,heightDp=1050)
@Composable fun ChallengeSignIn() {
    StrideDesign(StrideTheme.Light) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
            OnlineAccountScreen(remember { OnlineAccount() },duels=true) {}
        } }
    }
}

@PreviewTest @Preview(widthDp=400,heightDp=1050)
@Composable fun CompareSignIn() {
    StrideDesign(StrideTheme.Light) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
            FriendComparison(remember { OnlineAccount() },{},{}) {}
        } }
    }
}

@PreviewTest @Preview(widthDp=390,heightDp=1550)
@Composable fun MixedGroup() {
    StrideDesign(StrideTheme.Light) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("Fictional test group",style=MaterialTheme.typography.headlineLarge)
                val rows=metrics.map { (code,_) ->
                    val counts=when(code) {
                        "xp" -> listOf(150,200,200,null,50)
                        "steps" -> listOf(6521,4301,0,null,2200)
                        "sleep" -> listOf(442,383,460,null,392)
                        else -> List(5){null}
                    }
                    counts.mapIndexed { i,count -> count?.let { app.stride.domain.SharedAverage(code,7,"2026-12-13",it,if(i==1) 5 else 7,i==0) } }
                }
                AllStats(listOf("You","Sam · @sam1","Sam · @sam2","Taylor","Myra"),rows,
                    focus=2,favourite=2,follow={},pinned=setOf("steps"),
                    usual={ if(it=="steps") 5600L..8200L else null },missing=rows.map { listOf("Tap to read","Not shared","Not shared","Not shared","Not shared") }) {}
            } }
        }
    }
}

@PreviewTest @Preview(widthDp=390,heightDp=740)
@Composable fun WeeklyRecap() {
    val date=java.time.LocalDate.of(2026,12,13)
    StrideDesign(StrideTheme.Light) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface { Column(Modifier.fillMaxSize().padding(20.dp)) {
                WeeklyGoal(app.stride.domain.PersonalXp((0..41).filter { it%3==1 || it%5==2 }.map { date.minusDays(it.toLong()) }.toSet()),date)
            } }
        }
    }
}

private fun sampleHistory():app.stride.domain.HealthHistory {
    val steps=listOf(7420,8810,6930,9240,10150,5980,7710,8340,9020,null,7160,8890,10480,6410,7950,8230,9370,7080,8640,9910,6720,7830,8470,7210,8940,6480,10230,7655,8003,4212)
    val sleep=listOf(431,448,402,465,477,438,419,452,470,null,426,441,489,458,433,415,447,462,439,484,421,436,455,465,440,490,505,435,360,452)
    val end=java.time.LocalDate.of(2026,12,13)
    return app.stride.domain.HealthHistory(steps.indices.map { i -> app.stride.domain.HealthDay(end.minusDays(29L-i),
        mapOf(app.stride.domain.HealthMetric.Steps to steps[i]?.toLong(),app.stride.domain.HealthMetric.SleepMinutes to sleep[i]?.toLong())) },
        app.stride.domain.HealthMetric.entries.toSet(),java.time.Instant.parse("2026-12-13T09:41:00Z"),java.time.ZoneId.of("UTC"))
}
@PreviewTest @Preview(widthDp=390,heightDp=2900) @Composable fun TodayLight() { TodayFixture(StrideTheme.Light) }
@PreviewTest @Preview(widthDp=390,heightDp=2900) @Composable fun TodayDark() { TodayFixture(StrideTheme.Dark) }
@PreviewTest @Preview(widthDp=340,heightDp=5400,fontScale=2f) @Composable fun TodayLargeText() { TodayFixture(StrideTheme.Light) }
@PreviewTest @Preview(widthDp=390,heightDp=1000) @Composable fun HealthLight() { HealthFixture(StrideTheme.Light,"sleep") }
@PreviewTest @Preview(widthDp=390,heightDp=1000) @Composable fun HealthDark() { HealthFixture(StrideTheme.Dark,"steps") }
@PreviewTest @Preview(widthDp=340,heightDp=1500,fontScale=2f) @Composable fun HealthLargeText() { HealthFixture(StrideTheme.Light,"steps") }

private fun sampleMore()=java.time.LocalDate.of(2026,12,13).let { day ->
    mapOf("vo2" to 43L,"oxygen" to 97L,"pulse" to 58L,"hrv" to 46L,"calories" to 2410L,"sitting" to 612L,"skin" to 341L,"fat" to 221L).mapValues { (_,v) -> mapOf(day to v,day.minusDays(1) to v) }+
        ("weight" to List(10) { day.minusDays(it*2L) to 71200L+it*150 }.toMap())+("swim" to emptyMap())
}
@PreviewTest
@Preview(name="More stats",widthDp=1340,heightDp=1900)
@Composable fun HealthMoreLandscape() { HealthFixture(StrideTheme.Dark,"weight",sampleMore()) }
@Composable private fun HealthFixture(theme:StrideTheme,code:String,more:Map<String,Map<java.time.LocalDate,Long>> = emptyMap()) {
    StrideDesign(theme) { CompositionLocalProvider(LocalReducedMotion provides true) {
        Surface { Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) { HealthHomeContent(sampleHistory(),Glance.Ready,code,{},{},more) {} } }
    } }
}
@PreviewTest @Preview(widthDp=601,heightDp=2600) @Composable fun TodayTabletPortrait() { TodayFixture(StrideTheme.Dark) }
@PreviewTest @Preview(widthDp=1006,heightDp=1900) @Composable fun TodayTabletLandscape() { TodayFixture(StrideTheme.Dark) }
@PreviewTest @Preview(widthDp=340,heightDp=2600,fontScale=2f) @Composable fun StatsLargeText() {
    StrideDesign(StrideTheme.Light) { CompositionLocalProvider(LocalReducedMotion provides true) { Surface { Box(Modifier.padding(20.dp)) { SampleStats(false) } } } }
}
@Composable private fun SampleStats(everyone:Boolean) {
    fun row(code:String,value:Int,days:Int=7)=app.stride.domain.SharedAverage(code,7,"2026-12-12",value,days)
    val lines=listOf(StatLine("sleep",row("sleep",445),listOf(row("sleep",431),row("sleep",470)),425L..460L),StatLine("steps",row("steps",7400),listOf(row("steps",8728),null),6000L..9000L),
        StatLine("pulse",row("pulse",66),listOf(row("pulse",62),null),63L..69L),StatLine("hrv",row("hrv",48),listOf(null,null),40L..56L),StatLine("oxygen",row("oxygen",98),listOf(row("oxygen",97),null),null),
        StatLine("vo2",row("vo2",42),listOf(row("vo2",45),null),null),StatLine("exercise",row("exercise",42,4),listOf(row("exercise",38,5),null),null),
        StatLine("distance",row("distance",5120),listOf(null,null),null),StatLine("calories",row("calories",2200),listOf(null,null),null),
        StatLine("deep",row("deep",75),listOf(row("deep",68),null),null),StatLine("rem",null,listOf(row("rem",84),null),null,false),StatLine("skin",row("skin",340),listOf(null,null),null))
    StatsBoard(lines,1,{},listOf("You","Maya","Alex"),if(everyone) 1 else 0,{}) { SharingRow(true,"On. Last sent 13 Dec, 09:41.") {} }
}
@Composable private fun TodayFixture(theme:StrideTheme) {
    StrideDesign(theme) { CompositionLocalProvider(LocalReducedMotion provides true) {
        Surface { Column(Modifier.fillMaxSize()) {
            val scores=listOf(250,300,250,150,null,50)
            TodayContent(java.time.LocalDate.of(2026,12,13),app.stride.domain.PersonalXp(setOf(1,3,8,9,11,12).map { java.time.LocalDate.of(2026,12,it) }.toSet()),
                Lanes(listOf("You","Maya","Alex","Noah","Samantha","Taylor"),List(5) { "$it" },scores.mapIndexed { i,v -> v?.let { app.stride.domain.SharedAverage("xp",7,"2026-12-12",it,it/50,i==0) } },
                    List(6) { "Not shared" },1,listOf(News(1,0,"6h 58m"),News(2,8,"8,728 steps"))),sampleHistory(),Glance.Ready,faceoff={
                    val day=java.time.LocalDate.of(2026,12,12)
                    fun result(vararg rounds:Triple<String,Int,Int>)=app.stride.domain.FaceoffResult(day,rounds.map { app.stride.domain.Round(it.first,it.second,it.third) })
                    FaceoffContent(day,listOf(Match("Maya",result(Triple("steps",100,88),Triple("sleep",94,97)),"",Tally(listOf(6,1,4),listOf(21,2,19))),
                        Match("Alex",result(Triple("sleep",94,98)),"",Tally(listOf(3,0,5),listOf(3,0,5))),
                        Match("Noah",null,"Played. Your turn",Tally(listOf(0,0,0),listOf(0,0,0)))),false)
                },stats={ SampleStats(true) },waiting=listOf(Invite("Maya challenged you","Seven days of activity. Reply by Sun 20 Dec, 18:37","challengeDuels"),Invite("Alex wants to be friends","Accept or decline","requests")),
                    recap=app.stride.domain.WeekRecap(java.time.LocalDate.of(2026,12,7),5,452,440,7100,7650),faceoffs={ listOf(3,1,2) })
        } }
    } }
}

@Composable private fun SampleCheck() {
    val end=java.time.LocalDate.of(2026,12,12)
    val mine=app.stride.domain.SharedAverage("steps",7,"2026-12-12",1,7)
    StrideDesign(StrideTheme.Dark) { Surface { Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        SharingCheckContent(listOf(SharingStep("Account","Signed in.",true),SharingStep("Steps and sleep","STRIDE can read them.",true),
            SharingStep("Google Health","Not connected. STRIDE uses what you allow in Health Connect.",null,"Optional"),SharingStep("Other stats","Exercise, Resting pulse.",true),SharingStep("Automatic sharing","Choose whether to share all stats. Your existing Compare settings still apply.",null,"Optional",{}),
            friendStep("Maya",listOf(mine,mine.copy(self=false)),false,end),friendStep("Alex",listOf(mine),false,end)),false,{},{})
    } } }
}
@PreviewTest @Preview(widthDp=390,heightDp=1000) @Composable fun SharingCheckPhone() { SampleCheck() }
@PreviewTest @Preview(widthDp=360,heightDp=1600,fontScale=1.8f) @Composable fun SharingCheckLargeText() { SampleCheck() }

@PreviewTest @Preview(widthDp=390,heightDp=1500) @Composable fun FriendsAverage() {
    StrideDesign(StrideTheme.Light) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("Fictional test group",style=MaterialTheme.typography.headlineLarge)
                val rows=metrics.map { (code,_) ->
                    val counts=when(code) { "xp" -> listOf(250,300,250,150);"steps" -> listOf(8234,7575,8728,null);"sleep" -> listOf(null,418,482,400);"exercise" -> listOf(42,38,null,null);else -> List(4){null} }
                    counts.mapIndexed { i,v -> v?.let { app.stride.domain.SharedAverage(code,7,"2026-12-12",it,if(code=="exercise" && i==1) 4 else 7,i==0) } }
                }
                AllStats(listOf("You","Maya","Alex","Noah"),rows,follow={},pinned=setOf("xp"),missing=rows.map { listOf("Tap to read","Not shared","Not shared","Not shared") }) {}
            } }
        }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=800)
@Composable fun FirstComparison() { ConsumerBoard(false) }

@PreviewTest @Preview(widthDp=390,heightDp=1100)
@Composable fun PinnedStandings() { ConsumerBoard(true) }

@Composable private fun ConsumerBoard(pinnedXp:Boolean) {
    StrideDesign(StrideTheme.Light) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text("Compare",style=MaterialTheme.typography.headlineLarge)
                    Text("Fictional group · Last 7 days")
                    val rows=metrics.map { (code,_) ->
                        listOf(150,200,100).mapIndexed { i,count ->
                            if(code=="xp" && pinnedXp) app.stride.domain.SharedAverage(code,7,"2026-12-13",count,count/50,i==0) else null
                        }
                    }
                    AllStats(listOf("You","Maya","Alex"),rows,follow={},
                        pinned=if(pinnedXp) setOf("xp") else emptySet()) {}
                }
            }
        }
    }
}
