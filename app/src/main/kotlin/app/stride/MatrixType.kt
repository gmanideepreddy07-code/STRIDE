package app.stride

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em

// Display glyphs only. Normal text, units and localised digits stay in Inter.
private val matrix=FontFamily(Font(R.font.stride_matrix))

@Composable internal fun matrixHeading(base:TextStyle):TextStyle =
    if(LocalDensity.current.fontScale>1.15f) base else base.copy(
        fontFamily=matrix,fontWeight=FontWeight.Normal,letterSpacing=0.sp,fontFeatureSettings=null)

@Composable internal fun matrixReading(label:String):AnnotatedString {
    val enabled=LocalDensity.current.fontScale<=1.15f
    return remember(label,enabled) {
        buildAnnotatedString {
            append(label)
            if(enabled && label.any { it in '0'..'9' }) {
                val numbers=SpanStyle(fontFamily=matrix,fontWeight=FontWeight.Normal,letterSpacing=0.sp)
                val unit=SpanStyle(fontSize=.62.em,fontWeight=FontWeight.Medium,letterSpacing=0.sp)
                label.forEachIndexed { index,char ->
                    when {
                        char in '0'..'9' || char=='.' || char==',' -> addStyle(numbers,index,index+1)
                        char.isLetter() || char in " %°/" -> addStyle(unit,index,index+1)
                    }
                }
            }
        }
    }
}
