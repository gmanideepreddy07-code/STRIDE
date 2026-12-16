package app.stride.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class StrideTheme(val label:String) {
    Phone("Same as phone"), Light("Light"), Dark("Dark");
    companion object {
        /** Earlier versions stored one of seven theme names. Two of those were light. */
        fun restore(name:String?)=when(name) {
            null,"","Phone" -> Phone
            "Light","Apple" -> Light
            else -> Dark
        }
    }
}

/** [you] is always the owner and [them] is whoever they compare with. Everyone else is [mute]. */
data class StrideColors(val dark:Boolean,val you:Color,val them:Color,val onThem:Color,val mute:Color,val dot:Color,val band:Color,
    val line:Color,val fill:Color,val track:Color,val stages:List<Color>)

private val light=StrideColors(false,Color(0xFFD9401C),Color(0xFF3F4FC4),Color.White,Color(0xFFC4C1BB),Color(0xFF8F8C86),Color(0xFFDCD9D3),
    Color(0xFFE3E1DD),Color(0xFFF2F1EE),Color(0xFFC23A1E),listOf(0xFF232C6B,0xFF4C59BD,0xFF7782D2,0xFFA9B0E4).map { Color(it) })
private val dark=StrideColors(true,Color(0xFFF0603A),Color(0xFF8490F5),Color(0xFF111112),Color(0xFF54534F),Color(0xFF807E79),Color(0xFF3A3937),
    Color(0xFF2D2D2E),Color(0xFF1D1D1E),Color(0xFFA33019),listOf(0xFFC9CEFB,0xFF939DF0,0xFF626DC9,0xFF4B55A8).map { Color(it) })
val LocalStrideColors=staticCompositionLocalOf { light }

@OptIn(ExperimentalTextApi::class)
private val inter=FontFamily(listOf(400,500,600,700).map {
    Font(R.font.inter,FontWeight(it),variationSettings=FontVariation.Settings(FontVariation.weight(it)))
})
private fun type(size:Int,line:Int,weight:Int=400,spacing:Double=0.0)=
    TextStyle(fontFamily=inter,fontSize=size.sp,lineHeight=line.sp,fontWeight=FontWeight(weight),letterSpacing=spacing.sp)

@Composable fun StrideDesign(theme:StrideTheme,content:@Composable ()->Unit) {
    val isDark=theme==StrideTheme.Dark || (theme==StrideTheme.Phone && isSystemInDarkTheme())
    val s=if(isDark) dark else light
    val bg=if(isDark) Color(0xFF111112) else Color.White
    val ink=if(isDark) Color(0xFFF3F2F0) else Color(0xFF161616)
    val soft=if(isDark) Color(0xFFA9A7A3) else Color(0xFF5C5B58)
    val colors=(if(isDark) darkColorScheme() else lightColorScheme()).copy(
        primary=ink,onPrimary=bg,primaryContainer=s.fill,onPrimaryContainer=ink,
        secondary=ink,onSecondary=bg,secondaryContainer=s.fill,onSecondaryContainer=ink,
        tertiary=s.them,onTertiary=s.onThem,tertiaryContainer=s.fill,onTertiaryContainer=ink,
        background=bg,onBackground=ink,surface=bg,onSurface=ink,onSurfaceVariant=soft,surfaceVariant=s.fill,
        surfaceContainerLowest=bg,surfaceContainerLow=bg,surfaceContainer=bg,surfaceContainerHigh=bg,surfaceContainerHighest=s.fill,
        inverseSurface=ink,inverseOnSurface=bg,inversePrimary=bg,surfaceTint=Color.Transparent,outline=soft,outlineVariant=s.line)
    CompositionLocalProvider(LocalStrideColors provides s) {
        MaterialTheme(colors,Shapes(small=RoundedCornerShape(10.dp),medium=RoundedCornerShape(12.dp),large=RoundedCornerShape(14.dp),extraLarge=RoundedCornerShape(20.dp)),Typography(
            displayLarge=type(52,56,600,-2.0),displayMedium=type(40,46,600,-1.4),displaySmall=type(30,35,700,-0.9),
            headlineLarge=type(30,35,700,-0.9),headlineMedium=type(26,31,600,-0.7),headlineSmall=type(22,28,600,-0.5),
            titleLarge=type(20,26,700,-0.4),titleMedium=type(16,22,600,-0.1),titleSmall=type(15,20,600),
            bodyLarge=type(16,24),bodyMedium=type(15,22),bodySmall=type(14,20),
            labelLarge=type(15,20,600),labelMedium=type(13,18,500),labelSmall=type(13,17,600)),content)
    }
}
