package app.stride.design

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

enum class StrideTheme(val label: String, val background: Color, val surface: Color, val accent: Color) {
    Midnight("Afterglow", Color(0xFF100B10), Color(0xFF261822), Color(0xFFFF946B)),
    Graphite("Volt", Color(0xFF0C100B), Color(0xFF1B241A), Color(0xFFC3FB5A)),
    Mono("Nothing Mono", Color(0xFF050505), Color(0xFF1C1C1E), Color(0xFFF5F6F7)),
    Ocean("Lagoon", Color(0xFF031721), Color(0xFF092D39), Color(0xFF42E6CD)),
    Aurora("Ultraviolet", Color(0xFF120D27), Color(0xFF261B46), Color(0xFFC4ABFF)),
    Light("Citrus", Color(0xFFFAF7E9), Color(0xFFFFFEF8), Color(0xFF006646)),
    Apple("Apple Glass", Color(0xFFEEF2FA), Color(0xFFFFFFFF), Color(0xFF005BC5));

    val bright get()=this==Light || this==Apple
    val series:List<Color> by lazy {
        val companions=when(this) {
            Midnight -> listOf(0xFFFF789E,0xFFFFCE74,0xFFE0A7FF)
            Graphite -> listOf(0xFF62E8BA,0xFFFFD861,0xFF8DCDFF)
            Mono -> listOf(0xFFCECED2,0xFFAFAFB6,0xFF939398)
            Ocean -> listOf(0xFF78CDFF,0xFFB6F17A,0xFFC3AFFF)
            Aurora -> listOf(0xFFFF8BD5,0xFF67DFFF,0xFFFFBC86)
            Light -> listOf(0xFFAE3D0B,0xFF80520A,0xFF5152AE)
            Apple -> listOf(0xFF7138BC,0xFF007366,0xFFB32759)
        }
        listOf(accent)+companions.map { Color(it) }
    }
}
val LocalStrideTheme=androidx.compose.runtime.staticCompositionLocalOf { StrideTheme.Midnight }
private val HeadingFont = FontFamily(Font(R.font.space_grotesk))
private val BodyFont = FontFamily(Font(R.font.inter))
private val NumberFont = FontFamily(Font(R.font.jetbrains_mono))
@Composable fun StrideDesign(theme: StrideTheme, content: @Composable () -> Unit) {
    val colors = if (theme.bright) lightColorScheme(
        primary=theme.accent, onPrimary=Color.White, background=theme.background, surface=theme.surface,
        onBackground=Color(0xFF15191D), onSurface=Color(0xFF15191D), onSurfaceVariant=Color(0xFF4E5660)
    ) else darkColorScheme(
        primary=theme.accent, onPrimary=Color(0xFF08090A), background=theme.background, surface=theme.surface,
        onBackground=Color(0xFFF5F6F7), onSurface=Color(0xFFF5F6F7), onSurfaceVariant=Color(0xFFADB5C0)
    )
    val ink=colors.onSurface
    val panel=theme.surface
    val elevated=androidx.compose.ui.graphics.lerp(panel,ink,if(theme.bright) .025f else .065f)
    val apple=theme==StrideTheme.Apple
    androidx.compose.runtime.CompositionLocalProvider(LocalStrideTheme provides theme) {
    MaterialTheme(colorScheme=colors.copy(
        tertiary=theme.series[1],onTertiary=colors.onPrimary,
        tertiaryContainer=androidx.compose.ui.graphics.lerp(panel,theme.series[1],.12f),onTertiaryContainer=theme.series[1],
        inversePrimary=colors.onPrimary,inverseSurface=ink,inverseOnSurface=panel,
        error=if(theme==StrideTheme.Mono) ink else colors.error,
        surfaceTint=Color.Transparent,secondary=theme.accent,onSecondary=colors.onPrimary,
        primaryContainer=theme.accent.copy(.13f),onPrimaryContainer=theme.accent,
        surfaceContainerLowest=theme.background,surfaceContainerLow=panel,surfaceContainer=panel,
        surfaceContainerHigh=elevated,surfaceContainerHighest=elevated,surfaceVariant=elevated,
        outline=ink.copy(.48f),outlineVariant=ink.copy(.16f),
        secondaryContainer=colors.primary.copy(alpha=.12f),onSecondaryContainer=colors.primary
    ), shapes=Shapes(small=RoundedCornerShape(if(apple) 14.dp else 12.dp),medium=RoundedCornerShape(if(apple) 21.dp else 18.dp),large=RoundedCornerShape(if(apple) 28.dp else 23.dp),extraLarge=RoundedCornerShape(30.dp)), typography=Typography(
        titleSmall=TextStyle(fontFamily=BodyFont,fontSize=15.sp,lineHeight=20.sp,fontWeight=FontWeight.SemiBold),
        labelMedium=TextStyle(fontFamily=BodyFont,fontSize=13.sp,lineHeight=18.sp,fontWeight=FontWeight.Medium),
        headlineSmall=TextStyle(fontFamily=BodyFont,fontSize=23.sp,lineHeight=28.sp,fontWeight=FontWeight.Bold,letterSpacing=(-.5).sp),
        headlineMedium=TextStyle(fontFamily=BodyFont,fontSize=28.sp,lineHeight=33.sp,fontWeight=FontWeight.Bold,letterSpacing=(-.8).sp),
        bodySmall=TextStyle(fontFamily=BodyFont,fontSize=13.sp,lineHeight=18.sp),
        displaySmall=TextStyle(fontFamily=BodyFont,fontSize=if(apple) 36.sp else 34.sp,lineHeight=41.sp,fontWeight=FontWeight.Bold,letterSpacing=(-1.25).sp),
        titleMedium=TextStyle(fontFamily=BodyFont,fontSize=17.sp,lineHeight=23.sp,fontWeight=FontWeight.SemiBold),
        labelLarge=TextStyle(fontFamily=BodyFont,fontSize=14.sp,lineHeight=20.sp,fontWeight=FontWeight.Bold),
        displayLarge=TextStyle(fontFamily=if(apple) BodyFont else HeadingFont,fontSize=56.sp, lineHeight=60.sp, fontWeight=FontWeight.Bold, letterSpacing=(-2).sp),
        headlineLarge=TextStyle(fontFamily=BodyFont,fontSize=32.sp, lineHeight=38.sp, fontWeight=FontWeight.Bold, letterSpacing=(-1).sp),
        titleLarge=TextStyle(fontFamily=BodyFont,fontSize=21.sp, lineHeight=28.sp, fontWeight=FontWeight.SemiBold),
        bodyMedium=TextStyle(fontFamily=BodyFont, fontSize=14.sp, lineHeight=22.sp),
        bodyLarge=TextStyle(fontFamily=BodyFont,fontSize=16.sp, lineHeight=24.sp),
        labelSmall=TextStyle(fontSize=12.sp, lineHeight=16.sp, fontFamily=BodyFont, fontWeight=FontWeight.SemiBold, letterSpacing=.25.sp)
    ), content=content)
    }
}
