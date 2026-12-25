package app.stride

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import app.stride.design.*
import org.json.JSONArray
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=android.app.Application::class)
class FriendReactionsTest {
    @get:Rule val ui=createComposeRule()
    @Test fun onlyKnownUnmutedPresets() {
        val rows=signals(JSONArray("""[{"peer":"a","muted":false,"preset":"turn"},{"peer":"b","muted":true,"preset":"fire"},{"peer":"c","muted":false,"preset":"text"}]"""))
        assertEquals(Reaction.Turn,rows["a"]?.latest)
        assertNull(rows["b"]?.latest)
        assertNull(rows["c"]?.latest)
    }
    @Test fun presetButtonsAndMute() {
        val events=mutableListOf<String>()
        ui.setContent { StrideDesign(StrideTheme.Dark) {
            ReactionPanel("Maya",FriendSignal(false,Reaction.Fire),false,{ events.add(it.code) },{ events.add("mute="+it) })
        } }
        ui.onNodeWithContentDescription("Send Clap to Maya").performClick()
        ui.onNodeWithText("Your turn").performClick()
        ui.onNodeWithText("Mute reactions from Maya").performClick()
        assertEquals(listOf("clap","turn","mute=true"),events)
    }
}
