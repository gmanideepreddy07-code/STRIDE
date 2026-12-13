package app.stride.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import app.stride.domain.ChallengeDraft
import app.stride.domain.DraftFormat
import app.stride.domain.Pillar

data class LocalPost(val id: String, val author: String, val body: String, val cheers: Int, val liked: Boolean, val owned: Boolean)
data class LocalMember(val name: String, val device: String)
data class LocalDay(val steps: Int, val sleepMinutes: Int)
val previewDays=listOf(4520,7080,5210,8100,6380,4030,6420).zip(listOf(450,480,405,470,460,510,495)) { steps,sleep -> LocalDay(steps,sleep) }
data class LocalMessage(val id: String,val author: String,val body: String,val createdAt: Long,val owned: Boolean,val liked: Boolean,val deleted: Boolean,val replyTo: String?,val replyPreview: String?)
data class DemoSnapshot(val days: List<LocalDay>,val posts: List<LocalPost>, val members: List<LocalMember>, val enrollments: Set<String>,val messages: List<LocalMessage>,val messageCount: Int,val challengeDrafts: List<ChallengeDraft>)

/** Synthetic-only store. Real health imports must use a separate protected store. */
class DemoRepository(context: Context) {
 private val db=Room.databaseBuilder(context.applicationContext,DemoDatabase::class.java,"stride_offline_demo.db").build()
 private val dao=db.demo()
 private val mutex=Mutex()
 private var messageLimit=50
 private fun seedChat() {
  dao.message(DemoMessage("chat-maya","Maya","A weekend idea: a stroll, a cafe stop, or just a catch-up. Everyone can join at their own pace.",1,false,false,false,null))
  dao.message(DemoMessage("chat-noah","Noah","Count me in for the cafe. Rest days belong here too.",2,false,false,false,"chat-maya"))
  dao.meta(DemoMeta("chat_seed_v1"))
 }
 private fun seed() {
  previewDays.forEachIndexed { i,day -> dao.day(DemoDay(i,day.steps,day.sleepMinutes)) }
  dao.profile(DemoProfile("alex","Alex","Pixel Watch"))
  dao.profile(DemoProfile("maya","Maya","Fitbit Air"))
  dao.profile(DemoProfile("noah","Noah","Fitbit Edge"))
  dao.post(DemoPost("maya-park","Maya","Found a new favourite corner of the park. Bringing the team next time.",2,4,false,false))
  dao.post(DemoPost("noah-rest","Noah","A quiet evening and a good book. That is my kind of reset.",1,2,false,false))
  dao.meta(DemoMeta("seed_v1"))
 }
 private fun snapshot()=DemoSnapshot(dao.days().map { LocalDay(it.steps,it.sleepMinutes) },dao.posts().map { LocalPost(it.id,it.author,it.body,it.cheers+(if(it.liked) 1 else 0),it.liked,it.owned) },dao.profiles().map { LocalMember(it.name,it.device) },dao.enrollments().toSet(),dao.messages(messageLimit).asReversed().map { row ->
  val reply=row.replyTo?.let { dao.message(it) }
  LocalMessage(row.id,row.author,row.body,row.createdAt,row.owned,row.liked,row.deleted,row.replyTo,reply?.let { if(it.deleted) "Message deleted" else "${it.author}: ${it.body.take(120)}" })
 },dao.messageCount(),dao.challengeDrafts().map { row ->
  ChallengeDraft(row.id,row.title,row.description,Pillar.valueOf(row.pillar),DraftFormat.valueOf(row.format),row.participants.split('\n').filter { it.isNotEmpty() },row.teamOne.split('\n').filter { it.isNotEmpty() }.toSet(),row.start,row.end,row.dailyCap,row.banner)
 })
 suspend fun load(legacyEnrollments: Set<String>, legacyLiked: Boolean): DemoSnapshot = withContext(Dispatchers.IO) { mutex.withLock {
  db.runInTransaction { if(dao.seeded()==0) { seed();legacyEnrollments.forEach { dao.enroll(DemoEnrollment(it)) };if(legacyLiked) dao.cheer("maya-park") };if(dao.chatSeeded()==0) seedChat() }
  snapshot()
 } }
 private suspend fun change(action: () -> Unit): DemoSnapshot = withContext(Dispatchers.IO) { mutex.withLock { db.runInTransaction(action);snapshot() } }
 suspend fun enroll(id: String)=change { dao.enroll(DemoEnrollment(id)) }
 suspend fun leaveQuest(id: String)=change { dao.leaveQuest(id) }
 suspend fun cheer(id: String)=change { dao.cheer(id) }
 suspend fun post(body: String): DemoSnapshot {
  val text=body.trim(); require(text.isNotEmpty() && text.length<=280)
  return change { dao.post(DemoPost(UUID.randomUUID().toString(),"Alex",text,System.currentTimeMillis(),0,false,true)) }
 }
 suspend fun deletePost(id: String)=change { dao.deletePost(id) }
 suspend fun saveMessage(id: String,body: String,replyTo: String?): DemoSnapshot {
  val text=app.stride.domain.MessageDraft.normalize(body)
  require(id.isNotBlank())
  return change {
   val existing=dao.message(id)
   if(existing==null) {
    require(replyTo==null || dao.message(replyTo)?.deleted==false) { "Reply target unavailable" }
    dao.message(DemoMessage(id,"Alex",text,System.currentTimeMillis(),true,false,false,replyTo))
   } else require(existing.owned && !existing.deleted && existing.body==text && existing.replyTo==replyTo)
  }
 }
 suspend fun reactMessage(id: String)=change { dao.reactMessage(id) }
 suspend fun deleteMessage(id: String)=change { dao.deleteMessage(id) }
 suspend fun olderMessages()=change { messageLimit+=50 }
 suspend fun saveChallengeDraft(draft: ChallengeDraft): DemoSnapshot {
  require(draft.errors().isEmpty())
  return change { dao.challengeDraft(DemoChallengeDraft(draft.id,draft.title,draft.description,draft.pillar.name,draft.format.name,draft.participants.joinToString("\n"),draft.teamOne.joinToString("\n"),draft.start,draft.end,draft.dailyCap,draft.banner)) }
 }
 suspend fun deleteChallengeDraft(id: String)=change { dao.deleteChallengeDraft(id) }
 suspend fun reset()=change { dao.clearChallengeDrafts(); dao.clearMessages();messageLimit=50; dao.clearDays();dao.clearPosts();dao.clearProfiles();dao.clearEnrollments();dao.clearMeta();seed();seedChat() }
}
