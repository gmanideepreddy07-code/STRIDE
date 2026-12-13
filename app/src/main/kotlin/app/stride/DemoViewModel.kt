package app.stride

import android.app.Application
import app.stride.data.*
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.stride.domain.DemoSeed
import app.stride.design.StrideTheme

// Synthetic Room records plus appearance preferences; never stores real health data.
class DemoViewModel(application: Application) : AndroidViewModel(application), DemoController {
    // Separate from demo preferences so resetting the demo does not replay update notices.
    private val releasePreferences=application.getSharedPreferences("stride_release_notes_v1",0)
    override var updateOverviewPending by mutableStateOf(app.stride.domain.ReleaseNotes.needsOverview(releasePreferences.getInt("acknowledged",0),BuildConfig.VERSION_CODE)); private set
    override fun acknowledgeUpdate() {
        val code=app.stride.domain.ReleaseNotes.acknowledge(releasePreferences.getInt("acknowledged",0),BuildConfig.VERSION_CODE)
        releasePreferences.edit { putInt("acknowledged",code) }
        updateOverviewPending=false
    }
    private val repository=DemoRepository(application)
    override var challengeDrafts by mutableStateOf(emptyList<app.stride.domain.ChallengeDraft>()); private set
    override fun saveChallengeDraft(draft: app.stride.domain.ChallengeDraft) { if(storageReady && draft.errors().isEmpty()) update { repository.saveChallengeDraft(draft) } }
    override fun deleteChallengeDraft(id: String) { if(storageReady) update { repository.deleteChallengeDraft(id) } }
    override var messages by mutableStateOf(emptyList<LocalMessage>()); private set
    override var messageCount by mutableStateOf(0); private set
    override fun saveMessage(id: String,body: String,replyTo: String?) { if(storageReady) update { repository.saveMessage(id,body,replyTo) } }
    override fun reactMessage(id: String) { if(storageReady) update { repository.reactMessage(id) } }
    override fun deleteMessage(id: String) { if(storageReady) update { repository.deleteMessage(id) } }
    override fun olderMessages() { if(storageReady) update { repository.olderMessages() } }
    override var days by mutableStateOf(emptyList<LocalDay>()); private set
    override var posts by mutableStateOf(emptyList<LocalPost>()); private set
    override var members by mutableStateOf(emptyList<LocalMember>()); private set
    override var storageReady by mutableStateOf(false); private set
    override var storageBusy by mutableStateOf(false); private set
    override var storageError by mutableStateOf<String?>(null); private set
    private fun accept(snapshot: DemoSnapshot) { challengeDrafts=snapshot.challengeDrafts;messages=snapshot.messages;messageCount=snapshot.messageCount;days=snapshot.days; posts=snapshot.posts; members=snapshot.members; joined=snapshot.enrollments; liked=posts.firstOrNull { it.id=="maya-park" }?.liked ?: false;storageReady=true }
    private fun update(action: suspend () -> DemoSnapshot) {
        if(storageBusy) return
        storageBusy=true;storageError=null
        viewModelScope.launch {
            try { accept(action()) } catch(e: CancellationException) { throw e } catch(e: Exception) { storageError="Could not save or load the offline demo. Please try again." }
            finally { storageBusy=false }
        }
    }
    override fun retryStorage()=update { repository.load(joined.filter { id -> DemoSeed.quests.any { it.id==id } }.toSet(),liked) }
    override fun publishPost(body: String) { if(storageReady && body.trim().length in 1..280) update { repository.post(body) } }
    override fun cheerPost(id: String) { if(storageReady) update { repository.cheer(id) } }
    override fun deletePost(id: String) { if(storageReady) update { repository.deletePost(id) } }
    private val preferences = application.getSharedPreferences("stride_demo_only_v1", 0)
    override var profileFrame by mutableStateOf(app.stride.domain.CollectionsCatalog.restoreFrame(preferences.getString("profileFrame",null))); private set
    override fun equipFrame(id: String) {
        if(!app.stride.domain.CollectionsCatalog.canEquip(id)) return
        profileFrame=id;preferences.edit { putString("profileFrame",id) }
    }
    // Legacy click-based completion IDs become enrollments only; they never award XP.
    override var joined by mutableStateOf(preferences.getStringSet("completed", emptySet())!!.toSet()); private set
    override var theme by mutableStateOf(StrideTheme.entries.firstOrNull { it.name == preferences.getString("theme", "") } ?: StrideTheme.Midnight); private set
    override var welcomed by mutableStateOf(preferences.getBoolean("welcomed", false)); private set
    override var liked by mutableStateOf(preferences.getBoolean("liked", false)); private set
    override var reducedMotion by mutableStateOf(preferences.getBoolean("reducedMotion", false)); private set
    override fun changeReducedMotion(value: Boolean) { reducedMotion=value; preferences.edit { putBoolean("reducedMotion", value) } }
    override var navigationOrder by mutableStateOf(readNavigationOrder()); private set
    private fun readNavigationOrder(): List<Destination> {
        val saved=preferences.getString("navigationOrder", "")!!.split(",")
            .mapNotNull { route -> Destination.entries.firstOrNull { it.route==route } }.distinct()
        return saved + Destination.entries.filter { it !in saved }
    }
    override fun moveDestination(destination: Destination, offset: Int) {
        if (offset != -1 && offset != 1) return
        val source=navigationOrder.indexOf(destination); val target=source+offset
        if (source<0 || target !in navigationOrder.indices) return
        navigationOrder=navigationOrder.toMutableList().apply { removeAt(source); add(target,destination) }
        preferences.edit { putString("navigationOrder",navigationOrder.joinToString(",") { it.route }) }
    }
    // No provider adapter is connected yet. Never simulate imported rewards.
    override val xp: Long get() = 0L
    override fun welcome() { welcomed=true; preferences.edit { putBoolean("welcomed", true) } }
    override fun join(id: String) {
        if (!storageReady || DemoSeed.quests.none { it.id == id }) return
        update { repository.enroll(id) }
    }
    override fun leaveQuest(id: String) {
        if (!storageReady || DemoSeed.quests.none { it.id == id }) return
        update { repository.leaveQuest(id) }
    }
    override fun selectTheme(value: StrideTheme) { theme=value; preferences.edit { putString("theme", value.name) } }
    override fun like() { cheerPost("maya-park") }
    override fun reset() { update { val fresh=repository.reset(); preferences.edit { clear() }; profileFrame="orbit"; reducedMotion=false; theme=StrideTheme.Midnight; welcomed=false; navigationOrder=Destination.entries.toList(); fresh } }
    init { retryStorage() }
}
