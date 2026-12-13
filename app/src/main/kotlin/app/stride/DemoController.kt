package app.stride

import app.stride.design.StrideTheme
import app.stride.data.LocalPost
import app.stride.data.LocalMember

/** UI contract shared by the persistent demo ViewModel and isolated preview fixtures. */
interface DemoController {
    val updateOverviewPending: Boolean get() = false
    fun acknowledgeUpdate() {}
    val challengeDrafts: List<app.stride.domain.ChallengeDraft> get() = emptyList()
    fun saveChallengeDraft(draft: app.stride.domain.ChallengeDraft) {}
    fun deleteChallengeDraft(id: String) {}
    val messages: List<app.stride.data.LocalMessage> get() = emptyList()
    val messageCount: Int get() = messages.size
    fun saveMessage(id: String,body: String,replyTo: String?) {}
    fun reactMessage(id: String) {}
    fun deleteMessage(id: String) {}
    fun olderMessages() {}
    val days: List<app.stride.data.LocalDay> get() = app.stride.data.previewDays
    val posts: List<LocalPost> get() = emptyList()
    val members: List<LocalMember> get() = emptyList()
    val storageReady: Boolean get() = true
    val storageBusy: Boolean get() = false
    val storageError: String? get() = null
    fun publishPost(body: String) {}
    fun cheerPost(id: String) {}
    fun deletePost(id: String) {}
    fun retryStorage() {}
    val profileFrame: String get() = "orbit"
    fun equipFrame(id: String) {}
    val joined: Set<String>
    val theme: StrideTheme
    val welcomed: Boolean
    val liked: Boolean
    val reducedMotion: Boolean
    val xp: Long
    val navigationOrder: List<Destination>
    fun welcome()
    fun join(id: String)
    fun leaveQuest(id: String) {}
    fun selectTheme(value: StrideTheme)
    fun like()
    fun reset()
    fun changeReducedMotion(value: Boolean)
    fun moveDestination(destination: Destination, offset: Int)
}

enum class Destination(val route: String) {
    Home("home"), Analytics("analytics"), Squads("squads"), Compete("compete"), Profile("profile")
}
