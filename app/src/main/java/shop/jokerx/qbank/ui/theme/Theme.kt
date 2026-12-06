package shop.jokerx.qbank.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val QbankCobalt = Color(0xFF1D4ED8)
val QbankCobaltSoft = Color(0xFFEFF6FF)
val CockpitNavy = Color(0xFF0F172A)
val StreamGutterLight = Color(0xFFEDF0F4)
val SubtleFillLight = Color(0xFFF6F7F9)
val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF526071)
val HairlineLight = Color(0x140F172A)

val StreamGutterDark = Color(0xFF000000)
val OledSurfaceDark = Color(0xFF0D1117)
val OledSubtleDark = Color(0xFF161B22)
val HairlineDark = Color(0x1FFFFFFF)

val UnlimitedAmber = Color(0xFFD97706)
val UnlimitedAmberBg = Color(0x1FD97706)
val EmeraldPass = Color(0xFF059669)
val CrimsonAlert = Color(0xFFDC2626)

private val LightColors = lightColorScheme(
    primary = QbankCobalt,
    onPrimary = Color.White,
    primaryContainer = QbankCobaltSoft,
    onPrimaryContainer = Color(0xFF1E3A8A),
    background = StreamGutterLight,
    onBackground = InkPrimary,
    surface = Color.White,
    onSurface = InkPrimary,
    surfaceVariant = SubtleFillLight,
    onSurfaceVariant = InkSecondary,
    outline = HairlineLight,
    error = CrimsonAlert
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    background = StreamGutterDark,
    onBackground = Color(0xFFF3F4F6),
    surface = OledSurfaceDark,
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = OledSubtleDark,
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = HairlineDark,
    error = Color(0xFFF87171)
)

val QbankTypography = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp, letterSpacing = (-0.25).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.15).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.5.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum")
)


private val PureOledColors = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = Color(0xFFDBEAFE),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF3F4F6),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF0A0D12),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0x26FFFFFF),
    error = CrimsonAlert
)

@Composable
fun QbankTheme(darkTheme: Boolean = isSystemInDarkTheme(), pureOled: Boolean = false, fontScale: Float = 1.0f, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = when { darkTheme && pureOled -> PureOledColors; darkTheme -> DarkColors; else -> LightColors },
        typography = Typography(
            titleLarge = QbankTypography.titleLarge.copy(fontSize = (20f * fontScale).sp),
            titleMedium = QbankTypography.titleMedium.copy(fontSize = (16f * fontScale).sp),
            bodyLarge = QbankTypography.bodyLarge.copy(fontSize = (15f * fontScale).sp, lineHeight = (22f * fontScale).sp),
            bodyMedium = QbankTypography.bodyMedium.copy(fontSize = (14f * fontScale).sp, lineHeight = (20f * fontScale).sp),
            labelLarge = QbankTypography.labelLarge.copy(fontSize = (13f * fontScale).sp),
            labelMedium = QbankTypography.labelMedium.copy(fontSize = (12f * fontScale).sp)
        ),
        content = content
    )
}
