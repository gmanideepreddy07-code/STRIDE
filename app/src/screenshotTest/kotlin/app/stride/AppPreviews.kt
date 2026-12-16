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
    override val navigationOrder=Destination.entries.toList()
    override fun welcome()=Unit
    override fun join(id: String)=Unit
    override fun selectTheme(value: StrideTheme)=Unit
    override fun like()=Unit
    override fun reset()=Unit
    override fun changeReducedMotion(value: Boolean)=Unit
    override fun moveDestination(destination: Destination, offset: Int)=Unit
}
@Composable private fun AppPreview(destination: Destination = Destination.Home,theme: StrideTheme = StrideTheme.Midnight, welcomed: Boolean = true) {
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
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun HomeGraphite() { AppPreview(theme=StrideTheme.Graphite) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun HomeMono() { AppPreview(theme=StrideTheme.Mono) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun HomeOcean() { AppPreview(theme=StrideTheme.Ocean) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun HomeAurora() { AppPreview(theme=StrideTheme.Aurora) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun HomeLight() { AppPreview(theme=StrideTheme.Light) }
@PreviewTest @Preview(widthDp=400,heightDp=1100) @Composable fun OfflineFeedPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { OfflineFeed(PreviewController(StrideTheme.Midnight)) } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1600,fontScale=1.3f) @Composable fun SquadConversationPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { SquadChat(PreviewController(StrideTheme.Midnight)) {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1700,fontScale=1.3f) @Composable fun QuestDetailsPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { ChallengeDetails(PreviewController(StrideTheme.Midnight),"unwind") {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1400,fontScale=1.3f) @Composable fun CollectionPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { CollectionsScreen(PreviewController(StrideTheme.Midnight)) {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1500,fontScale=1.3f) @Composable fun UpdateOverviewPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { ReleaseOverview(true) {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1450,fontScale=1.3f) @Composable fun ChallengeBuilderPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { ChallengeBuilder(PreviewController(StrideTheme.Midnight),"new") {} } }
    }
}
@PreviewTest @Preview(widthDp=360,heightDp=1000,fontScale=1.3f) @Composable fun ChallengeReviewPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
            Text("SYNTHETIC DRAFT PREVIEW")
            ChallengeDraftReview(app.stride.domain.ChallengeDraft("fixture","Weekend together","A little friendly competition",app.stride.domain.Pillar.Activity,app.stride.domain.DraftFormat.Teams,listOf("Alex","Maya","Noah","Sam"),setOf("Alex","Maya"),"2026-12-12","2026-12-18",5,"Orbit"))
        } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=1400,fontScale=1.3f) @Composable fun OnlineAccountPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) { OnlineAccountScreen(androidx.compose.runtime.remember { OnlineAccount() }) {} } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=540,fontScale=1.3f) @Composable fun DuelScorePhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Text("DEMO · FRIEND CHALLENGE")
            DuelScorecard(4,3,false)
        } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=600,fontScale=1.3f) @Composable fun CupStandingsPhone() {
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Text("DEMO · ROOM CUP")
            CupStandings(listOf(CupPlayer("maya",false,5),CupPlayer("alex",true,4),CupPlayer("noah",false,4)))
        } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=720,fontScale=1.3f) @Composable fun PersonalXpPhone() {
    StrideDesign(StrideTheme.Midnight) {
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
    StrideDesign(StrideTheme.Midnight) {
        Surface { Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
            Text("SAMPLE IMPORTS")
            listOf(app.stride.domain.ImportReceipt(3,0,false),app.stride.domain.ImportReceipt(1,4,true),
                app.stride.domain.ImportReceipt(0,5,true),app.stride.domain.ImportReceipt(0,0,false)).forEach { ImportSummary(it) }
        } }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=900,fontScale=1.3f)
@Composable fun SavedHomeLight() {
    StrideDesign(StrideTheme.Light) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                Dashboard(app.stride.domain.PersonalXp(setOf(8,9,11,13).map { java.time.LocalDate.of(2026,12,it) }.toSet())) {}
            } }
        }
    }
}

@PreviewTest @Preview(widthDp=340,heightDp=1300,fontScale=1.4f) @Composable fun CompactComparison() { AppPreview(Destination.Compete) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteApple() { AppPreview(Destination.Compete,StrideTheme.Apple) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteMono() { AppPreview(Destination.Compete,StrideTheme.Mono) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteMidnight() { AppPreview(Destination.Compete,StrideTheme.Midnight) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteGraphite() { AppPreview(Destination.Compete,StrideTheme.Graphite) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteOcean() { AppPreview(Destination.Compete,StrideTheme.Ocean) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteAurora() { AppPreview(Destination.Compete,StrideTheme.Aurora) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun PaletteLight() { AppPreview(Destination.Compete,StrideTheme.Light) }
@PreviewTest @Preview(widthDp=400,heightDp=900) @Composable fun AppleProfile() { AppPreview(Destination.Profile,StrideTheme.Apple) }

@PreviewTest @Preview(widthDp=360,heightDp=1850,fontScale=2f)
@Composable fun CompareDoubleText() { AppPreview(Destination.Compete,StrideTheme.Apple) }

@PreviewTest @Preview(widthDp=400,heightDp=1050)
@Composable fun ChallengeSignIn() {
    StrideDesign(StrideTheme.Apple) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
            OnlineAccountScreen(remember { OnlineAccount() },duels=true) {}
        } }
    }
}

@PreviewTest @Preview(widthDp=400,heightDp=1050)
@Composable fun CompareSignIn() {
    StrideDesign(StrideTheme.Apple) {
        Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
            FriendComparison(remember { OnlineAccount() },{},{}) {}
        } }
    }
}

@PreviewTest @Preview(widthDp=390,heightDp=1550)
@Composable fun MixedGroup() {
    StrideDesign(StrideTheme.Apple) {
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
                AllStats(listOf("You","Sam · @sam1","Sam · @sam2","Taylor","Myra"),rows,7,
                    focus=2,favourite=2,follow={},pinned=setOf("steps"),
                    brief=mapOf("steps" to app.stride.domain.DayContrast(java.time.LocalDate.of(2026,12,13),8010,6273,6)),missing=rows.map { listOf("Tap to read","Not shared","Not shared","Not shared","Not shared") },
                    previous=100,changes=mapOf("sleep" to listOf("Sam · @sam1","Sam · @sam2"))) {}
            } }
        }
    }
}

@PreviewTest @Preview(widthDp=390,heightDp=740)
@Composable fun WeeklyRecap() {
    val date=java.time.LocalDate.of(2026,12,13)
    StrideDesign(StrideTheme.Apple) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface { Column(Modifier.fillMaxSize().padding(20.dp)) {
                WeeklyGoal(app.stride.domain.PersonalXp((0..41).filter { it%3==1 || it%5==2 }.map { date.minusDays(it.toLong()) }.toSet()),date)
            } }
        }
    }
}

@PreviewTest @Preview(widthDp=390,heightDp=1250) @Composable fun HomeWithFriends() { FriendsHome(StrideTheme.Light) }
@PreviewTest @Preview(widthDp=390,heightDp=1250) @Composable fun HomeWithFriendsDark() { FriendsHome(StrideTheme.Midnight) }
@PreviewTest @Preview(widthDp=340,heightDp=1900,fontScale=2f) @Composable fun HomeWithFriendsLargeText() { FriendsHome(StrideTheme.Light) }

@Composable private fun FriendsHome(theme:StrideTheme) {
    fun row(code:String,vararg values:Int?)=values.mapIndexed { i,v -> v?.let { app.stride.domain.SharedAverage(code,7,"2026-12-12",it,if(code=="xp") it/50 else 7,i==0) } }
    StrideDesign(theme) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Text("Fictional group")
                Dashboard(app.stride.domain.PersonalXp(setOf(1,3,8,9,11,12).map { java.time.LocalDate.of(2026,12,it) }.toSet()),friends={
                    HomePeople(listOf("You","Maya","Alex","Noah","Samantha","Taylor"),1,row("xp",200,300,200,150,null,50),
                        listOf(8 to row("steps",8234,7575,8728,7245,null,null),0 to row("sleep",455,null,482,400,null,null)),
                        listOf(emptyList(),listOf("Sleep"),listOf("Steps","XP"),emptyList(),emptyList(),emptyList()),
                        List(6) { "Not shared" },{}) {}
                }) {}
            } }
        }
    }
}

@PreviewTest @Preview(widthDp=390,heightDp=1500) @Composable fun FriendsAverage() {
    StrideDesign(StrideTheme.Light) {
        CompositionLocalProvider(LocalReducedMotion provides true) {
            Surface { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("Fictional test group",style=MaterialTheme.typography.headlineLarge)
                val rows=metrics.map { (code,_) ->
                    val counts=when(code) { "xp" -> listOf(250,300,250,150);"steps" -> listOf(8234,7575,8728,null);"sleep" -> listOf(null,418,482,400);"exercise" -> listOf(42,38,null,null);else -> List(4){null} }
                    counts.mapIndexed { i,v -> v?.let { app.stride.domain.SharedAverage(code,7,"2026-12-12",it,if(code=="exercise" && i==1) 4 else 7,i==0) } }
                }
                AllStats(listOf("You","Maya","Alex","Noah"),rows,7,follow={},pinned=setOf("xp"),missing=rows.map { listOf("Tap to read","Not shared","Not shared","Not shared") },previous=200) {}
            } }
        }
    }
}

@PreviewTest @Preview(widthDp=360,heightDp=800)
@Composable fun FirstComparison() { ConsumerBoard(false) }

@PreviewTest @Preview(widthDp=390,heightDp=1100)
@Composable fun PinnedStandings() { ConsumerBoard(true) }

@Composable private fun ConsumerBoard(pinnedXp:Boolean) {
    StrideDesign(StrideTheme.Apple) {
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
                    AllStats(listOf("You","Maya","Alex"),rows,7,follow={},
                        pinned=if(pinnedXp) setOf("xp") else emptySet()) {}
                }
            }
        }
    }
}
