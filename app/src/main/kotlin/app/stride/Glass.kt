package app.stride

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import app.stride.design.LocalStrideColors

// No backdrop capture, offscreen blur or continuous animation. Keep the rim outside the ink.
internal fun Modifier.glassFace(shape:RoundedCornerShape,fill:Brush,dark:Boolean=true):Modifier {
    val edge=if(dark) Color.White else Color(0xFF315578)
    val rim=Brush.linearGradient(listOf(edge.copy(if(dark) .28f else .17f),edge.copy(.045f),edge.copy(.15f)))
    return clip(shape).background(fill).border(1.dp,rim,shape)
}

@Composable internal fun Modifier.panel(radius:Int,outer:Boolean=false):Modifier {
    val dark=LocalStrideColors.current.dark
    val fill=remember(dark,outer) {
        Brush.linearGradient(when {
            outer && dark -> listOf(Color(0xF324232C),Color(0xF5121219),Color(0xF51A1822))
            outer -> listOf(Color(0xF8FFFFFF),Color(0xF0EEEDF4))
            dark -> listOf(Color(0xFF302F39),Color(0xFF23222D))
            else -> listOf(Color.White,Color(0xFFF9F8FC))
        })
    }
    return glassFace(RoundedCornerShape(radius.dp),fill,dark)
}

// A single selection lens moves behind equal-width targets. Labels never rely on the lens for contrast.
@Composable internal fun Modifier.selectionLens(index:Int,count:Int):Modifier {
    val reduced=LocalReducedMotion.current
    val position=animateFloatAsState(index.coerceAtLeast(0).toFloat(),if(reduced) snap() else tween(230,easing=FastOutSlowInEasing),label="Selection")
    return drawWithCache {
        val width=size.width/count.coerceAtLeast(1)
        val radius=CornerRadius(size.height/2)
        val fill=Brush.verticalGradient(listOf(Color(0xFF494452),Color(0xFF32313A)))
        val rim=Brush.verticalGradient(listOf(Color(0x99F6FFEA),Color(0x28EDF7C9)))
        onDrawBehind {
            if(index>=0) {
                val left=width*(if(layoutDirection==LayoutDirection.Rtl) count-1-position.value else position.value)
                drawRoundRect(rim,Offset(left,0f),Size(width,size.height),radius)
                val stroke=1.dp.toPx()
                if(width>2*stroke && size.height>2*stroke)
                    drawRoundRect(fill,Offset(left+stroke,stroke),Size(width-2*stroke,size.height-2*stroke),radius)
            }
        }
    }
}
