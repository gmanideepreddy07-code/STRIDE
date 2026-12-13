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
