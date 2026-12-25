package app.stride

import android.graphics.Bitmap
import android.view.View
import android.widget.*
import androidx.core.view.drawToBitmap
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.*
import java.io.File
import java.time.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],application=android.app.Application::class,qualifiers="en-rUS-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class StrideWidgetTest {
    private val ctx get()=RuntimeEnvironment.getApplication()
    private val day=LocalDate.of(2026,12,24)
    private val sample=WidgetSnapshot(day,8421,"8/15",2,day.atTime(14,35).atZone(ZoneId.systemDefault()).toInstant())
    @Test fun rankRespectsPrivacyAndTies() {
        val board=listOf("a" to 120L,"b" to 80L,"me" to 80L)
        assertEquals(2,widgetRank("me",true,board))
        assertNull(widgetRank("me",false,board))
        assertNull(widgetRank("absent",true,board))
    }
    @Test fun cacheIsClearedWhenSessionEndsOrLastWidgetIsRemoved() {
        sample.save(ctx)
        assertEquals(sample,WidgetSnapshot.read(ctx))
        StrideWidget.publish(ctx,null)
        assertNull(WidgetSnapshot.read(ctx))
        sample.save(ctx)
        StrideWidget().onDisabled(ctx)
        assertNull(WidgetSnapshot.read(ctx))
    }
    @Test fun renderRemoteViewsAndHideYesterday() {
        fun render(data:WidgetSnapshot?,date:LocalDate)=StrideWidget.views(ctx,data,date).apply(ctx,FrameLayout(ctx))
        val view=render(sample,day)
        fun View.value(id:Int)=findViewById<TextView>(id).text.toString()
        assertEquals("8,421",view.value(R.id.widget_steps))
        assertEquals("8/15",view.value(R.id.widget_relay))
        assertEquals("#2",view.value(R.id.widget_rank))
        assertTrue(view.value(R.id.widget_updated).contains("14:35"))
        assertEquals("—",render(sample,day.plusDays(1)).value(R.id.widget_steps))
        assertEquals("0",render(sample.copy(steps=0),day).value(R.id.widget_steps))
        assertEquals("—",render(null,day).value(R.id.widget_rank))
        val exact=View.MeasureSpec.EXACTLY
        view.measure(View.MeasureSpec.makeMeasureSpec(680,exact),View.MeasureSpec.makeMeasureSpec(300,exact))
        view.layout(0,0,680,300)
        val file=File("build/reports/StrideWidget.png")
        file.parentFile.mkdirs()
        file.outputStream().use { assertTrue(view.drawToBitmap().compress(Bitmap.CompressFormat.PNG,100,it)) }
    }
}
