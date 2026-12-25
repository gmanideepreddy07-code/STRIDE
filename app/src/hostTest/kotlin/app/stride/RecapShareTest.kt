package app.stride

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import app.stride.design.*
import app.stride.domain.WeekRecap
import java.time.LocalDate
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=Application::class)
class RecapShareTest {
    @get:Rule val ui=createComposeRule()
    private val week=WeekRecap(LocalDate.of(2026,12,28),4,445,432,8271,7200)
    private val scores=listOf(2,1,3)

    @Test fun unavailableValuesAndPriorAveragesAreExcluded() {
        val fields=recapValues(week.copy(steps=null,sleep=null),emptyList())
        assertEquals(mapOf(RecapField.Saved to "4 of 7"),fields)
        assertEquals("2 won, 3 lost, 1 drawn",recapValues(week,scores)[RecapField.Matches])
    }

    @Test fun previewRequiresSelectionAndReopeningResetsHealthChoices() {
        ui.setContent { StrideDesign(StrideTheme.Light) { Column { RecapCard(week,scores) } } }
        fun tap(text:String)=ui.onNodeWithText(text).performClick()
        tap("Share")
        ui.onNodeWithText("Sleep per night").assertIsOff()
        ui.onNodeWithText("Steps per day").assertIsOff()
        ui.onNodeWithText("Face-offs").assertIsOff()
        tap("Days saved")
        ui.onNodeWithText("Share image").assertIsNotEnabled()
        tap("Sleep per night")
        ui.onNodeWithContentDescription("7h 25m",substring=true).assertExists()
        ui.onNodeWithContentDescription("Days saved",substring=true).assertDoesNotExist()
        ui.onNodeWithText("Share image").assertIsEnabled()
        tap("Cancel")
        tap("Share")
        ui.onNodeWithText("Sleep per night").assertIsOff()
        ui.onNodeWithContentDescription("7h 25m",substring=true).assertDoesNotExist()
    }

    @Test fun chooserGrantsReadAccessOnlyToPreviewUri() {
        val ctx=RuntimeEnvironment.getApplication()
        val uri=Uri.parse("content://"+ctx.packageName+".updates/recaps/example.png")
        val chooser=recapChooser(uri)
        assertEquals(Intent.ACTION_CHOOSER,chooser.action)
        val intent=requireNotNull(chooser.getParcelableExtra(Intent.EXTRA_INTENT,Intent::class.java))
        assertEquals(Intent.ACTION_SEND,intent.action)
        assertEquals("image/png",intent.type)
        assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION,intent.flags)
        assertNull(intent.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals(uri,intent.getParcelableExtra(Intent.EXTRA_STREAM,Uri::class.java))
        assertEquals(uri,intent.clipData!!.getItemAt(0).uri)
    }

    @Test fun providerExportsUniquePngMatchingPreview() {
        // FileProvider checks for a literal slash in canonical paths. Linux CI exercises this Android path.
        Assume.assumeTrue(java.io.File.separatorChar=='/')
        val ctx=RuntimeEnvironment.getApplication()
        val sample=Bitmap.createBitmap(12,8,Bitmap.Config.ARGB_8888)
        sample.eraseColor(android.graphics.Color.BLUE)
        fun share():Uri {
            val chooser=recapIntent(ctx,sample)
            return requireNotNull(chooser.getParcelableExtra(Intent.EXTRA_INTENT,Intent::class.java)).clipData!!.getItemAt(0).uri!!
        }
        val uri=share()
        assertEquals("content",uri.scheme)
        assertEquals("recaps",uri.pathSegments.first())
        assertNotEquals(uri,share())
        val decoded=ctx.contentResolver.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it) }
        assertEquals(12,decoded.width)
        assertEquals(8,decoded.height)
        assertEquals(android.graphics.Color.BLUE,decoded.getPixel(0,0))
    }
}
