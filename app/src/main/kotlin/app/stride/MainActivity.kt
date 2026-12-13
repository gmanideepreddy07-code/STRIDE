package app.stride

import android.os.Bundle
import androidx.navigation.compose.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navDeepLink
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.selected
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.stride.design.*
import app.stride.domain.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { val model: DemoViewModel = viewModel(); val online: OnlineAccount = viewModel(); LaunchedEffect(online) { online.attach(applicationContext) }; StrideDesign(model.theme) { CompositionLocalProvider(LocalReducedMotion provides (model.reducedMotion || systemMotionDisabled())) { StrideApp(model,online=online) } } }
    }
}
@Composable fun StrideApp(model: DemoController, initialDestination: Destination = Destination.Home, online: OnlineAccount? = null) {
    val navController=rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route=entry?.destination?.route
    val destination=Destination.entries.firstOrNull { it.route==route } ?: when {
        route=="samples" || route?.startsWith("settings/")==true || route?.startsWith("profile/")==true -> Destination.Profile
        route?.startsWith("squad/")==true -> Destination.Squads
        route=="challengeDuels" || route?.startsWith("quest/")==true || route?.startsWith("challenge/")==true -> Destination.Compete
        else -> initialDestination
    }
    var confirmReset by remember { mutableStateOf(false) }
    val reduced=LocalReducedMotion.current
    val draftGuard=remember { ChallengeNavigationGuard() }
    fun navigateNow(target: Destination) {
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState=true }
            launchSingleTop=true
            restoreState=true
        }
    }
    fun navigate(target: Destination) {
        if(route?.startsWith("challenge/")==true) {
            val leave: () -> Unit = { navController.popBackStack(); navigateNow(target) }
            draftGuard.request?.invoke(leave) ?: leave()
        } else navigateNow(target)
    }
    Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) {
        if(!model.welcomed) Welcome(model::welcome)
        else if(model.updateOverviewPending) {
            BackHandler(onBack=model::acknowledgeUpdate)
            Box(Modifier.fillMaxSize().safeDrawingPadding()) { PageContent(demo=false) { ReleaseOverview(true,model::acknowledgeUpdate) } }
        } else BoxWithConstraints {
            val expanded=maxWidth>=600.dp
            Row(Modifier.fillMaxSize()) {
                if(expanded) {
                    Surface(color=MaterialTheme.colorScheme.surface) {
                        Column(Modifier.width(112.dp).fillMaxHeight().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(vertical=24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(20.dp)) {
                            Text("S /",style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.primary)
                            model.navigationOrder.forEach { tab -> NavigationButton(tab,destination==tab,{navigate(tab)},Modifier.fillMaxWidth()) }
                        }
                    }
                }
                Scaffold(modifier=Modifier.weight(1f),containerColor=MaterialTheme.colorScheme.background,bottomBar={
                    if(!expanded) Surface(color=MaterialTheme.colorScheme.background) {
                        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal=6.dp,vertical=6.dp).background(MaterialTheme.colorScheme.surface,RoundedCornerShape(26.dp))) {
                            model.navigationOrder.forEach { tab -> NavigationButton(tab,destination==tab,{navigate(tab)},Modifier.weight(1f)) }
                        }
                    }
                }) { padding ->
                    NavHost(navController=navController,startDestination=initialDestination.route,modifier=Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                        enterTransition={ fadeIn(tween(if(reduced) 0 else 240))+slideInVertically(tween(if(reduced) 0 else 300)) { if(reduced) 0 else it/30 } },
                        exitTransition={ fadeOut(tween(if(reduced) 0 else 100)) },
                        popEnterTransition={fadeIn(tween(if(reduced) 0 else 180))},
                        popExitTransition={fadeOut(tween(if(reduced) 0 else 100))}
                    ) {
                        Destination.entries.forEach { tab ->
                            composable(tab.route,deepLinks=listOf(navDeepLink { uriPattern="stride://app/${tab.route}" })) {
                                PageContent(demo=false,cover=tab==Destination.Home) {
                                    
                                    when(tab) {
                                        Destination.Home -> {
                                            Dashboard { navigate(Destination.Analytics) }

                                        }
                                        Destination.Analytics -> {
                                            HealthConnectionsScreen(showBack=false) { navigate(Destination.Home) }

                                        }
                                        Destination.Squads -> {
                                            if(online!=null) OnlineAccountScreen(online,showBack=false) { navigate(Destination.Home) }
                                            else OnlineAccountScreen(remember { OnlineAccount() },showBack=false) {}

                                        }
                                        Destination.Compete -> {
                                            PhotoHeader("RACE WEEK",tall=true)
                                            Text("Play a friend in a duel or join a room for a group cup.",color=MaterialTheme.colorScheme.onSurfaceVariant)
                                            Button(onClick={navigate(Destination.Squads)},modifier=Modifier.fillMaxWidth().heightIn(min=54.dp)) { Text("Find friends & rooms   →") }
                                            if(online?.profile!=null && online.session!=null) {
                                                ActionTile(3,"Your duels","Invitations and results") { navController.navigate("challengeDuels") }
                                            }
                                            Fold("Challenge studio") {
                                                ActionTile(1,"New draft","Saved on this phone") { navController.navigate("challenge/new") }
                                                ChallengeLibrary(model,{ id -> navController.navigate("challenge/$id") { launchSingleTop=true } }) { id -> navController.navigate("quest/$id") { launchSingleTop=true } }
                                            }



                                        }
                                        Destination.Profile -> Profile(model,{ navController.navigate("samples") },{ navController.navigate("profile/account") { launchSingleTop=true } },{ navController.navigate("profile/updates") { launchSingleTop=true } },{ navController.navigate("profile/collection") { launchSingleTop=true } },{confirmReset=true},{ navController.navigate("settings/health") { launchSingleTop=true } }) { navController.navigate("settings/navigation") { launchSingleTop=true } }
                                    }
                                }
                            }
                        }
                        composable("challengeDuels") { PageContent(demo=false) {
                            if(online!=null) OnlineAccountScreen(online,duels=true) { navController.popBackStack() }
                        } }
                        composable("samples") { PageContent {
                            TextButton(onClick={navController.popBackStack()}) { Text("← Profile") }
                            Text("Sample screens",style=MaterialTheme.typography.headlineMedium)
                                            DemoDisclosure("social feed") { OfflineStorageStatus(model);Home(model) { navigate(Destination.Compete) } }
                                            DemoDisclosure("sample charts") { AnalyticsScreen(days=model.days) }
                                            DemoDisclosure("squad chat") { OfflineStorageStatus(model);Squads(model) { navController.navigate("squad/chat") { launchSingleTop=true } } }
                                            DemoDisclosure("quest library") { OfflineStorageStatus(model)
                                                ChallengeLibrary(model,{ id -> navController.navigate("challenge/$id") { launchSingleTop=true } }) { id -> navController.navigate("quest/$id") { launchSingleTop=true } }
                                            }
                            DemoDisclosure("collection") {
                                ProfileEmblem(model.profileFrame)
                                Button(onClick={navController.navigate("profile/collection")}) { Text("Achievements & inventory") }
                            }
                        } }
                        composable("profile/account") { PageContent(demo=false) { if(online!=null) OnlineAccountScreen(online) { navController.popBackStack() } else Text("Account preview") } }
                        composable("profile/updates") { PageContent(demo=false) { ReleaseOverview(false) { navController.popBackStack() } } }
                        composable("profile/collection") { PageContent { CollectionsScreen(model) { navController.popBackStack() } } }
                        composable("challenge/{draftId}") { entry -> PageContent { OfflineStorageStatus(model);CompositionLocalProvider(LocalChallengeNavigationGuard provides draftGuard) { ChallengeBuilder(model,entry.arguments?.getString("draftId") ?: "new") { navController.popBackStack() } } } }
                        composable("quest/{questId}") { entry -> PageContent { OfflineStorageStatus(model);ChallengeDetails(model,entry.arguments?.getString("questId")) { navController.popBackStack() } } }
                        composable("squad/chat") { PageContent { OfflineStorageStatus(model);SquadChat(model) { navController.popBackStack() } } }
                        composable("settings/health") { PageContent(demo=false) { HealthConnectionsScreen { navController.popBackStack() } } }
                        composable("settings/navigation") { PageContent(demo=false) { NavigationSettings(model) { navController.popBackStack() } } }
                    }
                }
            }
        }
        if(confirmReset) AlertDialog(onDismissRequest={confirmReset=false},title={Text("Reset the demo?")},text={Text("This removes local demo selections, navigation order and theme choices. No real accounts are affected.")},confirmButton={TextButton(onClick={
            navController.navigate(Destination.Home.route) { popUpTo(navController.graph.id) { inclusive=true }; launchSingleTop=true }
            model.reset();confirmReset=false
        }) { Text("Reset demo") }},dismissButton={TextButton(onClick={confirmReset=false}) { Text("Keep progress") }})
    }
}
@Composable private fun PageContent(demo: Boolean = true, cover:Boolean=false, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.TopCenter) {
        Column(Modifier.widthIn(max=720.dp).fillMaxWidth().fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal=if(cover) 0.dp else 20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
            if(!cover) {
                Spacer(Modifier.height(2.dp))
                if(demo) Eyebrow("OFFLINE DEMO") else Wordmark()
            }
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}
@Composable private fun NavigationButton(tab: Destination, active: Boolean, click: () -> Unit, modifier: Modifier) {
    val reduced=LocalReducedMotion.current
    TextButton(onClick=click,modifier=modifier.heightIn(min=64.dp).semantics { selected=active },contentPadding=PaddingValues(horizontal=2.dp,vertical=6.dp)) {
        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
            NavGlyph(tab.ordinal,active)
            Text(when(tab) { Destination.Analytics -> "Health";Destination.Squads -> "Friends";else -> tab.name },fontSize=11.sp,style=MaterialTheme.typography.labelSmall,color=if(active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,letterSpacing=androidx.compose.ui.unit.TextUnit.Unspecified)
            val indicator by animateDpAsState(if(active) 20.dp else 0.dp,tween(if(reduced) 0 else 240),label="tab indicator")
            Box(Modifier.size(indicator,3.dp).background(MaterialTheme.colorScheme.primary,RoundedCornerShape(2.dp)))
        }
    }
}
@Composable private fun Welcome(onWelcome: () -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding(),contentAlignment=Alignment.TopCenter) {
        Column(Modifier.widthIn(max=600.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(28.dp),verticalArrangement=Arrangement.spacedBy(28.dp)) {
            Wordmark()
            PhotoHeader("MOVE\nTOGETHER.",track=false,tall=true)
            Text("Your health history stays on this phone. Sign in only when you want to connect with friends.")
            Button(onClick=onWelcome,modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)) { Text("Explore STRIDE") }
        }
    }
}
@Composable private fun NavigationSettings(model: DemoController, back: () -> Unit) {
    TextButton(onClick=back) { Text("← Back to profile") }
    Heading("YOUR SHORTCUTS", "Arrange your space.", "Choose the order of your tabs. On a tablet, the same order appears in the side rail.")
    model.navigationOrder.forEachIndexed { index,tab ->
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)) { NavGlyph(tab.ordinal,true);Text(when(tab) { Destination.Analytics -> "Health";Destination.Squads -> "Friends";else -> tab.name },style=MaterialTheme.typography.titleLarge) }
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick={model.moveDestination(tab,-1)},enabled=index>0,modifier=Modifier.semantics { contentDescription="Move ${tab.name} earlier" }) { Text("Earlier ↑") }
                OutlinedButton(onClick={model.moveDestination(tab,1)},enabled=index<model.navigationOrder.lastIndex,modifier=Modifier.semantics { contentDescription="Move ${tab.name} later" }) { Text("Later ↓") }
            }
            HorizontalDivider()
        }
    }
}
@Composable private fun Eyebrow(value: String) { Text(value, style=MaterialTheme.typography.labelSmall, color=MaterialTheme.colorScheme.primary) }
@Composable private fun Heading(kicker: String, title: String, subtitle: String) {
    Column(verticalArrangement=Arrangement.spacedBy(10.dp)) { Eyebrow(kicker); Text(title, style=MaterialTheme.typography.headlineLarge); Text(subtitle, color=MaterialTheme.colorScheme.onSurfaceVariant) }
}
@Composable private fun Home(model: DemoController, compete: () -> Unit) {
    Heading("YOUR PEOPLE. YOUR PACE.", "Good things happen\ntogether.", "Welcome back, Alex. There is always room for a reset.")
    Surface(color=MaterialTheme.colorScheme.surface, shape=RoundedCornerShape(topStart=32.dp, bottomEnd=32.dp)) {
        Column(Modifier.padding(24.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
            Eyebrow("THE WEEKEND COLLECTIVE  /  03 MEMBERS")
            Text("Small moments.\nShared adventures.", style=MaterialTheme.typography.headlineLarge)
            Orbit(Modifier.fillMaxWidth().height(110.dp))
            Text("Three ways to join in. Activity, sleep and recovery all belong here.")
            Button(onClick=compete) { Text("Explore team quests  ↗") }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) {
        Column { Eyebrow("DEMO JOURNEY"); Text("${model.xp} XP", style=MaterialTheme.typography.headlineLarge) }
        Column(horizontalAlignment=Alignment.End) { Eyebrow("LEVEL ${Progression.level(model.xp)}"); Text(Progression.rank(Progression.level(model.xp)), style=MaterialTheme.typography.titleLarge) }
    }
    JourneyTrack(model.xp,Progression.level(model.xp))
    HorizontalDivider()
    OfflineFeed(model)
}
@Composable private fun Squads(model: DemoController, chat: () -> Unit) {
    Heading("YOUR INNER CIRCLE", "The Weekend\nCollective", "An invite-only place to celebrate ordinary moments.")
    Button(onClick=chat,enabled=model.storageReady) { Text("Open squad conversation") }
    Orbit(Modifier.fillMaxWidth().height(150.dp))
    Eyebrow("FICTIONAL DEMO MEMBERS  /  03")
    model.members.forEach { (name,device) ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) { Text(name, style=MaterialTheme.typography.titleLarge); Text(device, color=MaterialTheme.colorScheme.onSurfaceVariant) }
        HorizontalDivider()
    }
    Text("Device labels are illustrative; compatibility has not been verified.", color=MaterialTheme.colorScheme.onSurfaceVariant)
    Text("${model.joined.size} of 3 demo quests joined", style=MaterialTheme.typography.titleLarge)
    Text("Try the local squad conversation. Messages stay on this phone; live invitations and delivery arrive in the social milestone.")
}
@Composable private fun Profile(model: DemoController, samples:()->Unit, account: () -> Unit, updates: () -> Unit, collection: () -> Unit, reset: () -> Unit, healthSettings: () -> Unit, navigationSettings: () -> Unit) {
    PhotoHeader("PROFILE",track=false)
    Surface(shape=RoundedCornerShape(24.dp)) { Column(Modifier.fillMaxWidth().padding(4.dp)) {
        ActionTile(4,"Account","",account)
        ActionTile(1,"Health access","",healthSettings)
        ActionTile(0,"Tab order","",navigationSettings)
        ActionTile(3,"What’s new","",updates)
    } }
    Fold("Appearance · "+model.theme.label) {




    StrideTheme.entries.chunked(2).forEach { pair ->
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            pair.forEach { theme ->
                Surface(onClick={model.selectTheme(theme)},modifier=Modifier.weight(1f),shape=RoundedCornerShape(18.dp),color=theme.surface,
                    border=androidx.compose.foundation.BorderStroke(if(model.theme==theme) 2.dp else 1.dp,if(model.theme==theme) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)) {
                    Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(18.dp).background(theme.accent,RoundedCornerShape(9.dp)))
                        Text((if(model.theme==theme) "✓ " else "")+theme.label,color=if(theme==StrideTheme.Light) Color.Black else Color.White)
                    }
                }
            }
        }
    }
    HorizontalDivider()
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f)) { Text("Reduced motion",style=MaterialTheme.typography.titleMedium);Text("Keep transitions still. System animation settings are also respected.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }
        Switch(checked=model.reducedMotion,onCheckedChange=model::changeReducedMotion,modifier=Modifier.semantics { contentDescription="Reduced motion" })
    }
    }
    Fold("Sample screens") {
        Text("Explore fictional data without changing your progress.")
        Button(onClick=samples) { Text("Browse demos") }
    OutlinedButton(onClick=reset,enabled=model.storageReady && !model.storageBusy) { Text("Reset offline demo") }
    }
}
@Composable private fun Orbit(modifier: Modifier) {
    val primary=MaterialTheme.colorScheme.primary
    val reveal=revealProgress("orbit")
    Canvas(modifier) {
        val r=size.minDimension*.4f
        val center=Offset(size.width*.5f,size.height*.5f)
        rotate((1-reveal)*-35f,center) {
        drawCircle(primary.copy(alpha=.18f), r, center, style=Stroke(1.5.dp.toPx()))
        drawCircle(primary.copy(alpha=.3f), r*.68f, center, style=Stroke(1.dp.toPx()))
        drawLine(primary, Offset(center.x-r*1.4f,center.y+r*.35f),Offset(center.x+r*1.4f,center.y-r*.35f),2.dp.toPx())
        drawCircle(primary,7.dp.toPx(),Offset(center.x+r*.8f,center.y-r*.6f))
        drawCircle(SleepColor,5.dp.toPx(),Offset(center.x-r*.85f,center.y-r*.5f))
        drawCircle(RecoveryColor,6.dp.toPx(),Offset(center.x,center.y+r))
        }
    }
}
