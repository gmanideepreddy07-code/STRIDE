package app.stride

import app.stride.domain.*
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=android.app.Application::class)
class LegacyServerTest {
    private val today=LocalDate.parse("2026-12-03")
    private val oldRelay="""{"id":"r","creator":"a","starts":"2026-12-01","days":7,"rest":2,
        "meters":3000,"runs_only":false,"cancelled":false,
        "team":[{"member":"me","joined":true,"finished":false,"legs":["2026-12-01"]}]}"""
    private var rows:String?="[]"
    private var reactionsLive=false
    private var challengesLive=true
    private var finished=false
    private var submitted:JSONObject?=null
    private var deletions=0
    private val account=OnlineAccount { path,_,args,_ ->
        when(path.substringBefore('?').substringAfterLast('/')) {
            "token" -> """{"user":{"id":"me"},"access_token":"test","refresh_token":"test"}"""
            "profiles" -> """[{"id":"me","username":"me","display_name":"Me","discoverable":false}]"""
            "friendships" -> """[{"user_a_id":"me","user_b_id":"a"}]"""
            "team_relay" -> {
                if(args?.optString("op")=="start") submitted=args.getJSONObject("plan")
                rows ?: throw OnlineFailure(404)
            }
            "everyone_challenge" -> {
                if(!challengesLive) throw OnlineFailure(404)
                val done=if(finished) """["me"]""" else "[]"
                val xp=if(finished) Challenges.XP else 0
                """{"items":[{"id":"c","creator":"a","metric":"steps","target":5000,
                    "day":"2026-12-03","finished":$done}],"board":[{"member":"me","xp":$xp}]}"""
            }
            "friend_reactions" -> if(reactionsLive) """[{"peer":"a","muted":false,"preset":"fire"}]""" else throw OnlineFailure(404)
            "delete_my_account" -> { deletions++; throw OnlineFailure(404) }
            else -> "[]"
        }
    }

    private fun login() {
        account.signIn("test@example.invalid","test")
        assertFalse(account.busy)
        assertNull(account.message)
        assertEquals("me",account.session?.userId)
    }

    @Test fun missingDeletionKeepsAccountAndLocalStateAndRetries() {
        login()
        val ctx=RuntimeEnvironment.getApplication()
        val snapshot=WidgetSnapshot(today,123,null,null,java.time.Instant.EPOCH)
        snapshot.save(ctx)
        repeat(2) { account.deleteAccount(ctx,"me") }
        assertEquals(2,deletions)
        assertTrue(account.message.orEmpty().contains("deletion isn’t available yet"))
        assertEquals("me",account.session?.userId)
        assertEquals(listOf("a"),account.friends)
        assertEquals(snapshot,WidgetSnapshot.read(ctx))
    }

    @Test fun emptyAndLegacyListsNeverAdvertiseOrSubmitAlternateRoutes() {
        login()
        assertFalse(account.routesAvailable)
        account.startRelay(RelayPlan(route=RelayRoute.Pune),emptySet(),today)
        assertNull(submitted)
        rows="[$oldRelay]"
        account.startRelay(RelayPlan(),emptySet(),today)
        assertFalse(requireNotNull(submitted).has("route"))
        assertFalse(account.routesAvailable)
        val relay=account.relays!!.single()
        assertEquals(RelayRoute.Goa,relay.plan.route)
        assertFalse(relay.hasJoinDates)
        assertNull(relay.runner("me")!!.joinedDay)
        assertEquals(listOf(today),Relays.ready(relay,"me",mapOf(relay.starts to 4000L,today to 4000L),today))
    }

    @Test fun absentRelayDoesNotBlockChallengesAndReturnsOnRefresh() {
        rows=null
        login()
        assertNull(account.relays)
        assertEquals("c",account.challenges!!.single().id)
        account.answerRelay("join","r",today)
        assertEquals("Team relays aren’t available yet.",account.message)
        rows="[$oldRelay]"
        account.refresh()
        assertEquals("r",account.relays!!.single().id)
    }

    @Test fun completedLegacyRelayDoesNotPromiseDuplicateXpOrFailOnMissingBoard() {
        rows="[$oldRelay]"
        login()
        challengesLive=false
        val row=JSONObject(oldRelay)
        row.getJSONArray("team").getJSONObject(0).put("finished",true)
        rows="[$row]"
        account.countRuns("r",listOf(today),today)
        assertEquals("You finished the relay.",account.message)
        assertNull(account.challenges)
    }

    @Test fun refreshDetectsRoutesAndReactionsIndependently() {
        login()
        assertTrue(account.reactions.isEmpty())
        reactionsLive=true
        account.refresh()
        assertEquals(Reaction.Fire,account.reactions["a"]?.latest)
        assertFalse(account.routesAvailable)
        val row=JSONObject(oldRelay).put("route","goa")
        row.getJSONArray("team").getJSONObject(0).put("joined_day",today.toString())
        rows="[$row]"
        account.refresh()
        assertTrue(account.routesAvailable)
        assertEquals(today,account.relays!!.single().runner("me")!!.joinedDay)
        account.startRelay(RelayPlan(route=RelayRoute.Ooty),emptySet(),today)
        assertEquals("ooty",submitted?.getString("route"))
        reactionsLive=false
        account.react("a",Reaction.Clap)
        assertTrue(account.reactions.isEmpty())
        assertTrue(account.message.orEmpty().contains("Reactions aren’t available"))
        rows="[$oldRelay]"
        account.refresh()
        assertFalse(account.routesAvailable)
    }

    @Test fun claimsRequireServerConfirmationAndMissingBoardClearsStaleXp() {
        login()
        account.claimChallenge("c")
        assertTrue(account.message.orEmpty().contains("Couldn’t confirm"))
        finished=true
        account.claimChallenge("c")
        assertTrue(account.message.orEmpty().contains("earned"))
        account.claimChallenge("c")
        assertTrue(account.message.orEmpty().contains("No additional XP"))
        challengesLive=false
        account.claimChallenge("c")
        assertEquals("Challenges aren’t available yet.",account.message)
        account.refresh()
        assertNull(account.challenges)
        assertTrue(account.xpBoard.isEmpty())
        assertNotNull(account.relays)
        challengesLive=true
        account.refresh()
        assertEquals("c",account.challenges!!.single().id)
    }
}
