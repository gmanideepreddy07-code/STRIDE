package app.stride.design

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class StrideTheme(val label: String, val background: Color, val surface: Color, val accent: Color) {
    Midnight("Midnight AMOLED", Color(0xFF090909), Color(0xFF1C1B1A), Color(0xFFFF784C)),
    Graphite("Graphite", Color(0xFF17191D), Color(0xFF25292F), Color(0xFFC5FA78)),
    Mono("Nothing Mono", Color(0xFF090909), Color(0xFF202020), Color(0xFFF5F6F7)),
    Ocean("Ocean", Color(0xFF06151F), Color(0xFF102A3A), Color(0xFF75C9FF)),
    Aurora("Aurora", Color(0xFF140F20), Color(0xFF282038), Color(0xFFB9A0FF)),
    Light("Light", Color(0xFFF4F5F0), Color(0xFFFFFFFF), Color(0xFF355900))
}
val ActivityColor = Color(0xFFC5FA78)
val SleepColor = Color(0xFFB9A0FF)
val RecoveryColor = Color(0xFF75C9FF)
private val HeadingFont = FontFamily(Font(R.font.space_grotesk))
private val BodyFont = FontFamily(Font(R.font.inter))
private val NumberFont = FontFamily(Font(R.font.jetbrains_mono))
@Composable fun StrideDesign(theme: StrideTheme, content: @Composable () -> Unit) {
    val colors = if (theme == StrideTheme.Light) lightColorScheme(
        primary=theme.accent, onPrimary=Color.White, background=theme.background, surface=theme.surface,
        onBackground=Color(0xFF15191D), onSurface=Color(0xFF15191D), onSurfaceVariant=Color(0xFF4E5660)
    ) else darkColorScheme(
        primary=theme.accent, onPrimary=Color(0xFF08090A), background=theme.background, surface=theme.surface,
        onBackground=Color(0xFFF5F6F7), onSurface=Color(0xFFF5F6F7), onSurfaceVariant=Color(0xFFADB5C0)
    )
    MaterialTheme(colorScheme=colors.copy(
        secondaryContainer=colors.primary.copy(alpha=.18f),onSecondaryContainer=colors.primary
    ), typography=Typography(
        displaySmall=TextStyle(fontFamily=HeadingFont,fontSize=38.sp,lineHeight=41.sp,fontWeight=FontWeight.Bold,letterSpacing=(-1.25).sp),
        titleMedium=TextStyle(fontFamily=HeadingFont,fontSize=18.sp,lineHeight=23.sp,fontWeight=FontWeight.SemiBold),
        labelLarge=TextStyle(fontFamily=BodyFont,fontSize=14.sp,lineHeight=20.sp,fontWeight=FontWeight.Bold),
        displayLarge=TextStyle(fontFamily=HeadingFont,fontSize=56.sp, lineHeight=60.sp, fontWeight=FontWeight.Bold, letterSpacing=(-2).sp),
        headlineLarge=TextStyle(fontFamily=HeadingFont,fontSize=34.sp, lineHeight=38.sp, fontWeight=FontWeight.Bold, letterSpacing=(-1).sp),
        titleLarge=TextStyle(fontFamily=HeadingFont,fontSize=22.sp, lineHeight=28.sp, fontWeight=FontWeight.SemiBold),
        bodyMedium=TextStyle(fontFamily=BodyFont, fontSize=14.sp, lineHeight=22.sp),
        bodyLarge=TextStyle(fontFamily=BodyFont,fontSize=16.sp, lineHeight=24.sp),
        labelSmall=TextStyle(fontSize=11.sp, lineHeight=16.sp, fontFamily=NumberFont, letterSpacing=1.sp)
    ), content=content)
}
