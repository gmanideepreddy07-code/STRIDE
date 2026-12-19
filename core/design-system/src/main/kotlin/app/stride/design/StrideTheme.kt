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

private val light=StrideColors(false,Color(0xFF006C60),Color(0xFF565198),Color.White,Color(0xFFA5BDB6),Color(0xFF637E78),Color(0xFFC9DDD7),
    Color(0xFFB7CFC7),Color(0xFFDCEFE8),Color(0xFF155448),listOf(0xFF174C55,0xFF277D76,0xFF55A798,0xFF9BDACA).map { Color(it) })
private val dark=StrideColors(true,Color(0xFF8EF0D6),Color(0xFFC4BBFF),Color(0xFF102524),Color(0xFF60847B),Color(0xFF96B3AA),Color(0xFF405F57),
    Color(0xFF42635B),Color(0xFF25453F),Color(0xFF164D45),listOf(0xFFDDFBAF,0xFF8EF0D6,0xFF54BAAC,0xFF478B95).map { Color(it) })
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
    val bg=if(isDark) Color(0xFF102524) else Color(0xFFF2FAF6)
    val ink=if(isDark) Color(0xFFF4FFFA) else Color(0xFF102D29)
    val soft=if(isDark) Color(0xFFC7DDD5) else Color(0xFF395952)
    val colors=(if(isDark) darkColorScheme() else lightColorScheme()).copy(
        primary=s.you,onPrimary=bg,primaryContainer=s.fill,onPrimaryContainer=ink,
        secondary=ink,onSecondary=bg,secondaryContainer=s.fill,onSecondaryContainer=ink,
        tertiary=s.them,onTertiary=s.onThem,tertiaryContainer=s.fill,onTertiaryContainer=ink,
        background=bg,onBackground=ink,surface=bg,onSurface=ink,onSurfaceVariant=soft,surfaceVariant=s.fill,
        surfaceContainerLowest=bg,surfaceContainerLow=bg,surfaceContainer=bg,surfaceContainerHigh=bg,surfaceContainerHighest=s.fill,
        inverseSurface=ink,inverseOnSurface=bg,inversePrimary=bg,surfaceTint=Color.Transparent,outline=soft,outlineVariant=s.line)
    CompositionLocalProvider(LocalStrideColors provides s) {
        MaterialTheme(colors,Shapes(small=RoundedCornerShape(15.dp),medium=RoundedCornerShape(23.dp),large=RoundedCornerShape(26.dp),extraLarge=RoundedCornerShape(30.dp)),Typography(
            displayLarge=type(52,56,600,-2.0),displayMedium=type(40,46,600,-1.4),displaySmall=type(30,35,700,-0.9),
            headlineLarge=type(30,35,700,-0.9),headlineMedium=type(26,31,600,-0.7),headlineSmall=type(22,28,600,-0.5),
            titleLarge=type(20,26,700,-0.4),titleMedium=type(16,22,600,-0.1),titleSmall=type(15,20,600),
            bodyLarge=type(16,24),bodyMedium=type(15,22),bodySmall=type(14,20),
            labelLarge=type(15,20,600),labelMedium=type(13,18,500),labelSmall=type(13,17,600)),content)
    }
}
