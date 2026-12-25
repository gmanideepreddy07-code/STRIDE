package app.stride

import android.os.Bundle
import androidx.activity.viewModels
import androidx.navigation.compose.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.navDeepLink
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.selection.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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
import androidx.lifecycle.viewmodel.compose.viewModel
import app.stride.design.*
import app.stride.domain.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {
    companion object { @Volatile internal var visible=false; private set }
    private val account:OnlineAccount by viewModels()
    private var page by mutableStateOf<String?>(null)
    override fun onStart() { super.onStart();visible=true }
    override fun onStop() { visible=false;super.onStop() }
    private fun receiveInvite(intent:android.content.Intent) {
        intent.getStringExtra("open")?.takeIf { it in ChallengeAlerts.routes }?.let { page=it }
        val uri=intent.data ?: return
        if(uri.scheme=="stride" && uri.host=="app" && uri.pathSegments.size==2 && uri.pathSegments.first()=="invite")
            account.invitation=FriendBoard.inviteId(uri.toString())
    }
    override fun onResume() { super.onResume();DailyReminder.opened(this,java.time.LocalDate.now());ChallengeAlerts.schedule(this);AppAlerts.schedule(this) }
    override fun onNewIntent(intent:android.content.Intent) {
        super.onNewIntent(intent)
        receiveInvite(intent)
        if(intent.data?.scheme=="app.stride.demo") intent.data?.let(account::googleReturn)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        account.attach(applicationContext)
        if(savedInstanceState==null) receiveInvite(intent)
        if(savedInstanceState==null && intent.data?.scheme=="app.stride.demo") intent.data?.let(account::googleReturn)
        enableEdgeToEdge()
        setContent { val model: DemoViewModel = viewModel(); val online: OnlineAccount = viewModel(); LaunchedEffect(online) { online.attach(applicationContext) }; StrideDesign(model.theme) { CompositionLocalProvider(LocalReducedMotion provides (model.reducedMotion || systemMotionDisabled())) { StrideApp(model,initialDestination=Destination.Home,online=online,page=page) { page=null } } } }
    }
}
@Composable fun StrideApp(model: DemoController, initialDestination: Destination = Destination.Home, online: OnlineAccount? = null, page:String?=null, opened:()->Unit={}) {
    val navController=rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route=entry?.destination?.route
    var finding by remember { mutableStateOf(false) }
    var scrollTop by remember { mutableIntStateOf(0) }
    val destination=when {
        route==null -> initialDestination
        route=="compete" -> Destination.Compete
        route=="today" -> Destination.Today
        route=="relay" -> Destination.Relay
        route=="analytics" || route?.startsWith("health/")==true || route=="settings/health" -> Destination.Analytics
        route in listOf("squads","requests","challenges") || route?.startsWith("squad/")==true || route?.startsWith("challengeDuels")==true -> Destination.Compete
        else -> Destination.Home
    }
    var confirmReset by remember { mutableStateOf(false) }
    val reduced=LocalReducedMotion.current
    val pageContext=androidx.compose.ui.platform.LocalContext.current.applicationContext
    val draftGuard=remember { ChallengeNavigationGuard() }
    fun open(path:String) { navController.navigate(path) { launchSingleTop=true } }
    fun navigateNow(target: Destination) {
        if(route==target.route) { scrollTop++;return }
        // A tab always opens its landing page, never a previous detail page.
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id)
            launchSingleTop=true
        }
        scrollTop++
    }
    var homeSpan by rememberSaveable { mutableStateOf<Int?>(null) }
    var compareWith by rememberSaveable { mutableStateOf<String?>(null) }
    var healthStat by rememberSaveable { mutableStateOf("sleep") }
    fun navigate(target: Destination) {
        homeSpan=null
        compareWith=null
        if(route?.startsWith("challenge/")==true) {
            val leave: () -> Unit = { navController.popBackStack(); navigateNow(target) }
            draftGuard.request?.invoke(leave) ?: leave()
        } else navigateNow(target)
    }
    Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) { RoomBackdrop() }
        HealthSyncOnOpen()
        androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_STOP) { HealthGlance.clear();GoogleHealth.clear();PhoneStats.clear() }
        androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_START) { online?.returned() }
        val bright=!LocalStrideColors.current.dark
        val activity=androidx.activity.compose.LocalActivity.current
        if(activity!=null) SideEffect {
            androidx.core.view.WindowCompat.getInsetsController(activity.window,activity.window.decorView).run {
                isAppearanceLightStatusBars=bright
                isAppearanceLightNavigationBars=bright
            }
        }
        UpdatePrompt()
        var firstStop by rememberSaveable { mutableStateOf<String?>(null) }
        if(!model.welcomed) Welcome { target ->
            firstStop=target.route
            if(model.updateOverviewPending) model.acknowledgeUpdate()
            model.welcome()
        }
        else if(model.updateOverviewPending) {
            BackHandler(onBack=model::acknowledgeUpdate)
            Box(Modifier.fillMaxSize().safeDrawingPadding()) { PageContent(demo=false) { ReleaseOverview(true,model::acknowledgeUpdate) } }
        } else BoxWithConstraints {
            LaunchedEffect(route,firstStop) {
                if(route!=null && firstStop!=null) {
                    val next=Destination.entries.firstOrNull { it.route==firstStop }
                    firstStop=null
                    if(next!=null && route==initialDestination.route && next!=initialDestination) navigateNow(next)
                }
            }
            KeepStatsShared(online)
            // A tapped notification opens its page once navigation is ready.
            LaunchedEffect(page,route!=null) { if(page!=null && route!=null) { Destination.entries.firstOrNull { it.route==page }?.let(::navigateNow) ?: open(page);opened() } }
            LaunchedEffect(online?.busy,online?.profile) {
                if(online!=null && !online.busy && online.profile!=null)
                    ChallengeAlerts.seen(pageContext,online.notices(java.time.LocalDate.now()))
            }
            val tablet=maxWidth>=600.dp
            // A side menu only where height is scarcer than width.
            val rail=tablet && maxWidth>maxHeight
            Row(Modifier.fillMaxSize()) {
                if(rail) {
                    Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start+WindowInsetsSides.Vertical)).width(64.dp*androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f,1.6f)).fillMaxHeight().padding(4.dp).windowGlass().verticalScroll(rememberScrollState()).padding(vertical=8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        tabs.forEach { tab -> NavigationButton(tab,destination==tab,{navigate(tab)},Modifier.fillMaxWidth(),vertical=true) }
                    }

                }
                Scaffold(modifier=Modifier.weight(1f),containerColor=Color.Transparent,bottomBar={
                    if(!rail) Column(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal=16.dp,vertical=8.dp)
                            .pane(r=34).padding(5.dp).selectableGroup().selectionLens(tabs.indexOf(destination),tabs.size)) {
                            tabs.forEach { tab -> NavigationButton(tab,destination==tab,{navigate(tab)},Modifier.weight(1f)) }
                        }
                    }
                }) { full ->
                    val side=androidx.compose.ui.platform.LocalLayoutDirection.current
                    // Pages draw behind the status bar themselves, so Today can colour it.
                    val padding=PaddingValues(full.calculateStartPadding(side),0.dp,full.calculateEndPadding(side),full.calculateBottomPadding())
                    NavHost(navController=navController,startDestination=initialDestination.route,modifier=Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
                        enterTransition={ fadeIn(tween(if(reduced) 0 else 240))+slideInVertically(tween(if(reduced) 0 else 300)) { if(reduced) 0 else it/30 } },
                        exitTransition={ fadeOut(tween(if(reduced) 0 else 100)) },
                        popEnterTransition={fadeIn(tween(if(reduced) 0 else 180))},
                        popExitTransition={fadeOut(tween(if(reduced) 0 else 100))}
                    ) {
                        Destination.entries.forEach { tab ->
                            composable(tab.route,deepLinks=listOf(navDeepLink { uriPattern="stride://app/${tab.route}" })) {
                                PageContent(demo=false,topSignal=scrollTop,track=tab==Destination.Home || tab==Destination.Today,
                                    refresh=if(tab==Destination.Profile) null else {{ coroutineScope { launch { online?.pull()?.join() };HealthGlance.pull(pageContext) } }}) {
                                    when(tab) {
                                        Destination.Home,Destination.Today -> Today(online,day=tab==Destination.Today,find={ finding=true },profile={ open("profile") },
                                            compare={ friend -> navigate(Destination.Compete);compareWith=friend },
                                            all={ span,id -> navigate(Destination.Compete);compareWith=id;homeSpan=span },findFriends={open("squads")},
                                            health={ stat -> healthStat=stat;navigate(Destination.Analytics) },data={ open("health/data") },invite=::open)
                                        Destination.Analytics -> HealthHome(healthStat,{ healthStat=it },compare={ navigate(Destination.Compete) }) { open("health/data") }
                                        Destination.Squads -> {
                                            TextButton(onClick={ navController.popBackStack() }) { Text("Back") }
                                            OnlineAccountScreen(online ?: remember { OnlineAccount() },showBack=false,rootTap=scrollTop) { navController.popBackStack() }
                                        }
                                        Destination.Compete -> {
                                            var section by rememberSaveable(scrollTop) { mutableIntStateOf(0) }
                                            val account=online?.session?.userId
                                            val header:@Composable ()->Unit={ FriendsHeader(online?.requests.orEmpty().count { it.receiver==account },if(account==null) 0 else Challenges.waiting(online.challenges.orEmpty(),account,java.time.LocalDate.now()).size,section,{ section=it },{ open("profile") }) { open("squads") } }
                                            if(online==null) {
                                                header()
                                                if(section==0) ComparisonPreview() else Text("Account preview")
                                            } else when(section) {
                                                0 -> key(homeSpan) { FriendComparison(online,homeSpan=homeSpan,health={open("health/data")},requests={open("requests")},open=compareWith,choose={compareWith=it},header=header,
                                                    duel={ friend -> open("challengeDuels?friend="+android.net.Uri.encode(friend)) }) { open("squads") } }
                                                else -> { header();EveryoneChallenges(online,health={ open("health/data") },friends={ open("squads") }) { open("challengeDuels") } }
                                            }
                                        }
                                        Destination.Relay -> if(online!=null) RelayPage(online) { open("health/data") } else Text("Account preview")
                                        Destination.Profile -> {
                                            TextButton(onClick={if(!navController.popBackStack()) navigate(Destination.Compete)}) { Text("Back") }
                                            Profile(model,::open) { confirmReset=true }
                                        }
                                    }
                                }
                            }
                        }
                        composable("appearance") { PageContent(demo=false) {
                            TextButton(onClick={navController.popBackStack()}) { Text("Back to profile") }
                            Appearance(model)
                        } }
                        composable("health/saved") { PageContent(demo=false) { HealthConnectionsScreen(initialPage=1) { navController.popBackStack() } } }
                        composable("health/data") { PageContent(demo=false) { HealthConnectionsScreen { navController.popBackStack() } } }
                        composable("requests") { PageContent(demo=false) {
                            if(online!=null) OnlineAccountScreen(online,showBack=false,requestsOnly=true) { navController.popBackStack() }
                        } }
                        composable("challenges") { PageContent(demo=false,refresh={ coroutineScope { launch { online?.pull()?.join() };HealthGlance.pull(pageContext) } }) {
                            BackRow("Compare") { navController.popBackStack() }
                            SignalBanner("Challenges","50 XP each")
                            if(online!=null) EveryoneChallenges(online,health={ open("health/data") },friends={ open("squads") }) { open("challengeDuels") }
                        } }
                        composable("challengeDuels?friend={friend}",arguments=listOf(androidx.navigation.navArgument("friend") { nullable=true })) { entry -> PageContent(demo=false) {
                            if(online!=null) OnlineAccountScreen(online,duels=true,duelFriend=entry.arguments?.getString("friend")) { navController.popBackStack() }
                        } }
                        composable("samples") { PageContent {
                            TextButton(onClick={navController.popBackStack()}) { Text("Back") }
                            Text("Demos & drafts",style=MaterialTheme.typography.headlineMedium)
                            ActionTile(1,"Create a challenge draft","Saved on this phone only") { navController.navigate("challenge/new") }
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
                        composable("profile/sharing") { PageContent(demo=false) { SharingCheck(online) { navController.popBackStack() } } }
                        composable("profile/updates") { PageContent(demo=false) { ReleaseOverview(false) { navController.popBackStack() } } }
                        composable("profile/collection") { PageContent { CollectionsScreen(model) { navController.popBackStack() } } }
                        composable("challenge/{draftId}") { entry -> PageContent { OfflineStorageStatus(model);CompositionLocalProvider(LocalChallengeNavigationGuard provides draftGuard) { ChallengeBuilder(model,entry.arguments?.getString("draftId") ?: "new") { navController.popBackStack() } } } }
                        composable("quest/{questId}") { entry -> PageContent { OfflineStorageStatus(model);ChallengeDetails(model,entry.arguments?.getString("questId")) { navController.popBackStack() } } }
                        composable("squad/chat") { PageContent { OfflineStorageStatus(model);SquadChat(model) { navController.popBackStack() } } }
                        composable("settings/health") { PageContent(demo=false) { HealthConnectionsScreen(initialPage=2) { navController.popBackStack() } } }
                    }
                }
            }
        }
        if(online!=null && model.welcomed && !model.updateOverviewPending) {
            val invite=online.invitation
            if(invite!=null && !online.busy) {
                val ready=online.session!=null
                val self=online.profile?.username==invite
                AlertDialog(onDismissRequest={online.invitation=null},
                    title={Text(if(self) "This is your friend ID" else "Compare with @$invite?")},
                    text={Text(if(!ready) "Sign in to review this invitation." else "A request shares no health results. Your friend needs to accept first.")},
                    confirmButton={TextButton(onClick={
                        if(ready) { online.invitation=null; if(!self) online.sendRequest(invite) }
                        else { online.invitation=null; online.invitationAfterLogin=invite }
                        navigate(Destination.Compete)
                    }) { Text(if(self) "Done" else if(ready) "Send request" else "Continue to sign in") }},
                    dismissButton={TextButton(onClick={online.invitation=null}) { Text("Cancel") }})
            }
        }
        if(finding) TaskPicker({finding=false}) { path ->
            val tab=Destination.entries.firstOrNull { it.route==path }
            if(tab!=null) navigate(tab) else navController.navigate(path) { launchSingleTop=true }
        }
        if(confirmReset) AlertDialog(onDismissRequest={confirmReset=false},title={Text("Reset the demo?")},text={Text("This removes local demo selections and theme choice. No real accounts are affected.")},confirmButton={TextButton(onClick={
            navController.navigate(Destination.Home.route) { popUpTo(navController.graph.id) { inclusive=true }; launchSingleTop=true }
            model.reset();confirmReset=false
        }) { Text("Reset demo") }},dismissButton={TextButton(onClick={confirmReset=false}) { Text("Keep progress") }})
    }
}
internal val LocalPageScroll = staticCompositionLocalOf<androidx.compose.foundation.ScrollState?> { null }

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun PageContent(demo: Boolean = true, topSignal:Int=0, track:Boolean=false, refresh:(suspend ()->Unit)?=null, content: @Composable ColumnScope.() -> Unit) {
    val pageScroll=rememberScrollState()
    LaunchedEffect(topSignal) { if(topSignal>0) pageScroll.scrollTo(0) }
    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally) {
        Spacer(Modifier.fillMaxWidth().statusBarsPadding())
        val page=@Composable { m:Modifier -> Column((if(track) Modifier else Modifier.widthIn(max=744.dp)).then(m).fillMaxWidth().verticalScroll(pageScroll).padding(horizontal=if(track) 0.dp else 18.dp),verticalArrangement=Arrangement.spacedBy(if(track) 0.dp else 16.dp),horizontalAlignment=if(track) Alignment.CenterHorizontally else Alignment.Start) {
            if(!track) Spacer(Modifier.height(1.dp))
            if(demo) Eyebrow("Offline demo")
            CompositionLocalProvider(LocalPageScroll provides pageScroll) { content() }
            Spacer(Modifier.height(24.dp))
        } }
        if(refresh==null) page(Modifier.weight(1f)) else {
            val scope=rememberCoroutineScope()
            var refreshing by remember { mutableStateOf(false) }
            PullToRefreshBox(refreshing,onRefresh={ if(!refreshing) scope.launch {
                refreshing=true
                // The spinner can stick if this turns on and off within one frame.
                try { coroutineScope { launch { delay(400) };refresh() } } finally { refreshing=false }
            } },modifier=Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.TopCenter) { page(Modifier.fillMaxHeight()) }
        }
    }
}

@Composable private fun BackRow(to:String,click:()->Unit) { TextButton(onClick=click) { Text("Back to "+to.lowercase()) } }

@Composable private fun FriendsHeader(requests:Int,waiting:Int,section:Int,pick:(Int)->Unit,profile:()->Unit,add:()->Unit) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Text("Compare",Modifier.weight(1f).semantics { heading() },style=if(LargeText()) MaterialTheme.typography.headlineSmall else matrixHeading(MaterialTheme.typography.displaySmall))
        IconAction(13,"Your friends and requests"+if(requests>0) ", $requests waiting" else "",badge=requests,click=add)
        IconAction(4,"Your profile and updates",click=profile)
    }
    SubTabs(listOf("Stats",if(waiting>0) "Challenges ($waiting)" else "Challenges"),section,pick)
}

private val tabs=listOf(Destination.Home,Destination.Today,Destination.Compete,Destination.Relay,Destination.Analytics)
private val Destination.glyph:Int get()=when(this) { Destination.Relay->14; Destination.Compete->2; Destination.Analytics->1; Destination.Today->8; else->0 }
private val Destination.caption:String get()=when(this) { Destination.Relay->"Relay"; Destination.Compete->"Compare"; Destination.Analytics->"Health"; Destination.Today->"Today"; else->"Home" }

@Composable private fun NavigationButton(tab: Destination, active: Boolean, click: () -> Unit, modifier: Modifier, vertical:Boolean=false) {
    val c=MaterialTheme.colorScheme
    val tint=if(active) Color(0xFFE0FF8C) else Color(0xFFD2DCEA)
    if(!vertical) {
        // Five names share the width of a phone, so the bar grows with text size only as far as they fit.
        val density=androidx.compose.ui.platform.LocalDensity.current
        CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(density.density,density.fontScale.coerceAtMost(1.1f))) {
            Column(modifier.clip(RoundedCornerShape(28.dp)).selectable(active,role=Role.Tab,onClick=click).heightIn(min=56.dp).padding(vertical=4.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(2.dp,Alignment.CenterVertically)) {
                Glyph(tab.glyph,tint)
                Text(tab.caption,maxLines=1,softWrap=false,style=MaterialTheme.typography.labelMedium,fontWeight=if(active) FontWeight.Bold else FontWeight.Medium,color=tint)
            }
        }
        return
    }
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(if(active) c.surfaceVariant else Color.Transparent).selectable(active,role=Role.Tab,onClick=click).heightIn(min=56.dp).padding(vertical=6.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
        NavGlyph(tab.glyph,active)
        Text(tab.caption,style=MaterialTheme.typography.labelMedium,fontWeight=if(active) FontWeight.Bold else FontWeight.Medium,color=if(active) c.onSurface else c.onSurfaceVariant)
    }
}
@Composable private fun Welcome(onWelcome: (Destination) -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding(),contentAlignment=Alignment.TopCenter) {
        Column(Modifier.widthIn(max=600.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Wordmark()
            Spacer(Modifier.height(24.dp))
            SignalBanner("Your week, together","Welcome to STRIDE")
            Text("See cardio load, sleep and steps side by side. Start with your own readings or sign in to compare with friends. You control what you share.",style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(onClick={onWelcome(Destination.Home)},modifier=Modifier.fillMaxWidth()) { Text("Explore my stats") }
            OutlinedButton(onClick={onWelcome(Destination.Compete)},modifier=Modifier.fillMaxWidth()) { Text("Sign in or create an account",textAlign=androidx.compose.ui.text.style.TextAlign.Center) }
            Fold("What’s new · "+ReleaseNotes.history.first().version) { ReleaseChanges(ReleaseNotes.history.first()) }

        }
    }
}
@Composable private fun Eyebrow(value: String) { Text(value, style=MaterialTheme.typography.labelSmall, color=MaterialTheme.colorScheme.primary) }
@Composable private fun Heading(kicker: String, title: String, subtitle: String) {
    Column(verticalArrangement=Arrangement.spacedBy(10.dp)) { Eyebrow(kicker); Text(title, style=MaterialTheme.typography.headlineLarge); Text(subtitle, color=MaterialTheme.colorScheme.onSurfaceVariant) }
}
@Composable private fun Home(model: DemoController, compete: () -> Unit) {
    Heading("YOUR PEOPLE. YOUR PACE.", "Good things happen\ntogether.", "Welcome back, Alex. There is always room for a reset.")
    Surface(color=MaterialTheme.colorScheme.surface, shape=RoundedCornerShape(26.dp)) {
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
@Composable private fun Profile(model: DemoController, open:(String)->Unit, reset: () -> Unit) {
    SignalBanner("Your profile","STRIDE")
    UpdateControl()
    Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
        SurfaceLabel("Account and privacy")
        ActionTile(4,"Account","Sign in, edit profile, sign out or delete account") { open("profile/account") }
        ActionTile(5,"Data and permissions","Import, saved copy, access and deletion") { open("health/data") }
        ActionTile(2,"Sharing check","See what friends get, and what’s stopping it") { open("profile/sharing") }
        SurfaceLabel("App settings")
        ActionTile(6,"Theme and motion",model.theme.label) { open("appearance") }
        ActionTile(8,"What’s new",ReleaseNotes.history.first().title) { open("profile/updates") }
    }
    AppAlertSettings()
    AlertSetting()
    ReminderSetting()
    Fold("Demo tools") {
        ActionTile(3,"Demos and drafts","Sample data and local challenges") { open("samples") }
        OutlinedButton(onClick=reset,enabled=model.storageReady && !model.storageBusy) { Text("Reset demo settings") }
    }
}
@Composable private fun Appearance(model:DemoController) {
    Text("Theme and motion",style=MaterialTheme.typography.displaySmall,modifier=Modifier.semantics { heading() })
    Column(Modifier.selectableGroup()) {
        StrideTheme.entries.forEach { theme ->
            Row(Modifier.fillMaxWidth().selectable(model.theme==theme,role=Role.RadioButton) { model.selectTheme(theme) }.heightIn(min=56.dp),verticalAlignment=Alignment.CenterVertically) {
                Text(theme.label,Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
                RadioButton(model.theme==theme,null)
            }
        }
    }
    HorizontalDivider()
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f)) { Text("Reduced motion",style=MaterialTheme.typography.titleMedium);Text("Keep transitions still. System animation settings are also respected.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }
        Switch(checked=model.reducedMotion,onCheckedChange=model::changeReducedMotion,modifier=Modifier.semantics { contentDescription="Reduced motion" })
    }
}
@Composable private fun Orbit(modifier: Modifier) {
    val primary=MaterialTheme.colorScheme.primary
    val colors=LocalStrideColors.current
    val reveal=revealProgress("orbit")
    Canvas(modifier) {
        val r=size.minDimension*.4f
        val center=Offset(size.width*.5f,size.height*.5f)
        rotate((1-reveal)*-35f,center) {
        drawCircle(primary.copy(alpha=.18f), r, center, style=Stroke(1.5.dp.toPx()))
        drawCircle(primary.copy(alpha=.3f), r*.68f, center, style=Stroke(1.dp.toPx()))
        drawLine(primary, Offset(center.x-r*1.4f,center.y+r*.35f),Offset(center.x+r*1.4f,center.y-r*.35f),2.dp.toPx())
        drawCircle(primary,7.dp.toPx(),Offset(center.x+r*.8f,center.y-r*.6f))
        drawCircle(colors.them,5.dp.toPx(),Offset(center.x-r*.85f,center.y-r*.5f))
        drawCircle(colors.mute,6.dp.toPx(),Offset(center.x,center.y+r))
        }
    }
}
