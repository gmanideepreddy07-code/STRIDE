package app.stride

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp

// Display glyphs only. Normal text, units, separators and localised digits stay in Inter.
private val matrix=FontFamily(Font(R.font.stride_matrix))

@Composable internal fun matrixHeading(base:TextStyle):TextStyle =
    if(LocalDensity.current.fontScale>1.15f) base else base.copy(
        fontFamily=matrix,fontWeight=FontWeight.Normal,letterSpacing=0.sp,fontFeatureSettings=null)

@Composable internal fun matrixReading(label:String):AnnotatedString {
    val enabled=LocalDensity.current.fontScale<=1.15f
    return remember(label,enabled) {
        buildAnnotatedString {
            append(label)
            if(enabled) {
                val digits=SpanStyle(fontFamily=matrix,fontWeight=FontWeight.Normal,letterSpacing=0.sp)
                var start=0
                while(start<label.length) {
                    if(label[start] !in '0'..'9') { start++;continue }
                    var end=start+1
                    while(end<label.length && label[end] in '0'..'9') end++
                    addStyle(digits,start,end)
                    start=end
                }
            }
        }
    }
}
