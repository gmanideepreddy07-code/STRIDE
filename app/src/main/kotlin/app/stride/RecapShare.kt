package app.stride

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import app.stride.domain.WeekRecap
import java.io.File
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

internal enum class RecapField(val title:String) {
    Saved("Days saved"), Sleep("Sleep per night"), Steps("Steps per day"), Matches("Face-offs")
}

// Only these aggregates can reach the image. No account, opponent or previous-week data.
internal fun recapValues(week:WeekRecap,results:List<Int>)=buildMap {
    put(RecapField.Saved,"${week.saved} of 7")
    week.sleep?.let { put(RecapField.Sleep,chartValue("sleep",it)) }
    week.steps?.let { put(RecapField.Steps,chartValue("steps",it)) }
    if(results.size==3 && results.sum()>0) put(RecapField.Matches,wins(results))
}

private fun recapImage(ctx:Context,dates:String,values:Map<RecapField,String>):Bitmap {
    val image=createBitmap(1080,400+values.size*154)
    val canvas=Canvas(image)
    val p=Paint(Paint.ANTI_ALIAS_FLAG)
    canvas.drawColor(0xff171429.toInt())
    p.style=Paint.Style.STROKE
    p.strokeWidth=22f
    for(i in 0..4) {
        p.color=if(i==2) 0xffc2a6ff.toInt() else 0xff433964.toInt()
        canvas.drawCircle(1080f,-40f,210f+i*42f,p)
    }
    p.style=Paint.Style.FILL
    fun text(label:String,x:Float,y:Float,size:Float,tint:Int,width:Float=920f) {
        p.color=tint
        p.typeface=Typeface.DEFAULT_BOLD
        p.textSize=size
        if(p.measureText(label)>width) p.textSize*=width/p.measureText(label)
        canvas.drawText(label,x,y,p)
    }
    ctx.getDrawable(R.drawable.stride_symbol)?.apply { setBounds(66,54,142,130);draw(canvas) }
    text("STRIDE",158f,111f,46f,Color.WHITE)
    text("My week",72f,236f,94f,0xffd6fa72.toInt())
    text(dates,76f,303f,43f,0xffd2cbe7.toInt())
    values.entries.forEachIndexed { i,(field,value) ->
        val y=360f+154f*i
        p.color=0xff302b47.toInt()
        canvas.drawRoundRect(64f,y,1016f,y+136f,28f,28f,p)
        text(field.title,99f,y+82f,40f,0xffd2cbe7.toInt(),345f)
        p.textAlign=Paint.Align.RIGHT
        text(value,976f,y+87f,54f,Color.WHITE,505f)
        p.textAlign=Paint.Align.LEFT
    }
    return image
}

internal fun clearRecapExports(ctx:Context) {
    File(ctx.cacheDir,"recaps").listFiles()?.forEach { file ->
        val uri=FileProvider.getUriForFile(ctx,ctx.packageName+".updates",file)
        ctx.revokeUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION)
        file.delete()
    }
}

internal fun recapIntent(ctx:Context,image:Bitmap):Intent {
    val dir=File(ctx.cacheDir,"recaps").apply { mkdirs() }
    dir.listFiles()?.filter { it.lastModified()<System.currentTimeMillis()-86_400_000L }?.forEach { it.delete() }
    val file=File.createTempFile("stride-week-",".png",dir)
    try {
        file.outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG,100,it)) }
        val uri=FileProvider.getUriForFile(ctx,ctx.packageName+".updates",file)
        return recapChooser(uri)
    } catch(e:Exception) { file.delete();throw e }
}

internal fun recapChooser(uri:Uri):Intent=
    Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        type="image/png"
        putExtra(Intent.EXTRA_STREAM,uri)
        clipData=ClipData("Weekly recap",arrayOf("image/png"),ClipData.Item(uri))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    },"Share weekly recap")

@Composable internal fun RecapShare(week:WeekRecap,results:List<Int>,close:()->Unit) {
    val ctx=LocalContext.current
    val scope=rememberCoroutineScope()
    val options=recapValues(week,results)
    var selected by remember(week,results) { mutableStateOf(setOf(RecapField.Saved)) }
    val values=options.filterKeys { it in selected }
    val start=week.start
    val end=start.plusDays(6)
    val dates=start.format(DateTimeFormatter.ofPattern(if(start.year==end.year) "d MMM" else "d MMM yyyy"))+" – "+end.format(DateTimeFormatter.ofPattern("d MMM yyyy"))
    val image=remember(dates,values) { if(values.isEmpty()) null else recapImage(ctx,dates,values) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    Surface(shape=MaterialTheme.shapes.extraLarge) {
        Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text("Share weekly recap",style=MaterialTheme.typography.titleLarge)
            Column(Modifier.weight(1f,fill=false).verticalScroll(rememberScrollState())) {
                if(image!=null) {
                    val summary=values.entries.joinToString { (field,value) -> field.title+" "+value }
                    Image(image.asImageBitmap(),"Preview, $dates, $summary",Modifier.fillMaxWidth().aspectRatio(image.width.toFloat()/image.height))
                } else Text("Select at least one value to preview your image.")
                Spacer(Modifier.height(12.dp))
                Text("Only the preview image is shared. No friend names.",style=MaterialTheme.typography.bodyMedium)
                options.keys.forEach { field ->
                    val checked=field in selected
                    Row(Modifier.fillMaxWidth().heightIn(min=48.dp).toggleable(checked,enabled=!busy,role=Role.Checkbox) {
                        selected=if(it) selected+field else selected-field
                    },verticalAlignment=Alignment.CenterVertically) {
                        Text(field.title,Modifier.weight(1f))
                        Checkbox(checked,null,enabled=!busy)
                    }
                }
                if(failed) Text("Couldn’t share this image. Try again.",color=MaterialTheme.colorScheme.error)
            }
            FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                TextButton(onClick=close) { Text("Cancel") }
                Button(enabled=image!=null && !busy,onClick={
                    if(image!=null) {
                        busy=true
                        failed=false
                        scope.launch {
                            try {
                                val chooser=withContext(Dispatchers.IO) { recapIntent(ctx,image) }
                                ctx.startActivity(chooser)
                                close()
                            } catch(e:CancellationException) { throw e }
                            catch(_:Exception) { failed=true }
                            finally { busy=false }
                        }
                    }
                }) { Text(if(busy) "Preparing…" else "Share image") }
            }
        }
    }
}

@Composable internal fun RecapShareButton(week:WeekRecap,results:List<Int>) {
    var open by remember(week.start) { mutableStateOf(false) }
    OutlinedButton(onClick={open=true}) { Text("Share") }
    if(open) {
        val close={ open=false }
        Dialog(onDismissRequest=close,properties=DialogProperties(securePolicy=SecureFlagPolicy.SecureOn)) {
            RecapShare(week,results,close)
        }
    }
}
