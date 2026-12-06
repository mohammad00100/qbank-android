package shop.jokerx.qbank.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Authentic Facebook Android Color System adapted for Qbank
val QbankCobalt = Color(0xFF1877F2)        // Facebook Primary Blue
val QbankCobaltLight = Color(0xFF2D88FF)   // Facebook Dark Mode Blue
val QbankCobaltSoft = Color(0xFFE7F3FF)    // Facebook Active Pill Soft Blue
val CockpitNavy = Color(0xFF0F172A)

val StreamGutterLight = Color(0xFFF0F2F5)  // Facebook Light Canvas Gutter
val SubtleFillLight = Color(0xFFE4E6EB)    // Facebook Circular Icon & Secondary Button Fill
val InkPrimary = Color(0xFF050505)         // Facebook Light Primary Text
val InkSecondary = Color(0xFF65676B)       // Facebook Light Secondary Text
val HairlineLight = Color(0xFFCED0D4)      // Facebook Crisp Divider

// Authentic Facebook Android Dark Mode (#18191A / #242526 / #3A3B3C)
val DarkCanvasGutter = Color(0xFF18191A)
val DarkSurfaceSlate = Color(0xFF242526)
val DarkElevatedSlate = Color(0xFF3A3B3C)
val DarkHairline = Color(0xFF3E4042)
val DarkInkPrimary = Color(0xFFE4E6EB)
val DarkInkSecondary = Color(0xFFB0B3B8)

val UnlimitedAmber = Color(0xFFD97706)
val UnlimitedAmberBg = Color(0x1FD97706)
val EmeraldPass = Color(0xFF31A24C)        // Facebook Positive Green
val CrimsonAlert = Color(0xFFE41E3F)       // Facebook Alert Red

private val LightColors = lightColorScheme(
    primary = QbankCobalt,
    onPrimary = Color.White,
    primaryContainer = QbankCobaltSoft,
    onPrimaryContainer = QbankCobalt,
    secondary = QbankCobalt,
    secondaryContainer = QbankCobaltSoft,
    onSecondaryContainer = QbankCobalt,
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
    primary = QbankCobaltLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF263951),
    onPrimaryContainer = Color(0xFF4599FF),
    secondary = QbankCobaltLight,
    secondaryContainer = Color(0xFF263951),
    onSecondaryContainer = Color(0xFF4599FF),
    background = DarkCanvasGutter,
    onBackground = DarkInkPrimary,
    surface = DarkSurfaceSlate,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkElevatedSlate,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkHairline,
    error = Color(0xFFF02849)
)

private val PureOledColors = darkColorScheme(
    primary = QbankCobaltLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1B2B42),
    onPrimaryContainer = Color(0xFF4599FF),
    secondary = QbankCobaltLight,
    secondaryContainer = Color(0xFF1B2B42),
    onSecondaryContainer = Color(0xFF4599FF),
    background = Color(0xFF000000),
    onBackground = DarkInkPrimary,
    surface = Color(0xFF000000),
    onSurface = DarkInkPrimary,
    surfaceVariant = Color(0xFF1C1D1F),
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF2C2D2F),
    error = Color(0xFFF02849)
)

val QbankTypography = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.25).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.1).sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum")
)

@Composable
fun QbankTheme(darkTheme: Boolean = isSystemInDarkTheme(), pureOled: Boolean = false, fontScale: Float = 1.0f, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = when {
            darkTheme && pureOled -> PureOledColors
            darkTheme -> DarkColors
            else -> LightColors
        },
        typography = Typography(
            headlineSmall = QbankTypography.headlineSmall.copy(fontSize = (24f * fontScale).sp),
            titleLarge = QbankTypography.titleLarge.copy(fontSize = (20f * fontScale).sp),
            titleMedium = QbankTypography.titleMedium.copy(fontSize = (16f * fontScale).sp),
            bodyLarge = QbankTypography.bodyLarge.copy(fontSize = (15f * fontScale).sp, lineHeight = (21f * fontScale).sp),
            bodyMedium = QbankTypography.bodyMedium.copy(fontSize = (14f * fontScale).sp, lineHeight = (19f * fontScale).sp),
            labelLarge = QbankTypography.labelLarge.copy(fontSize = (13.5f * fontScale).sp),
            labelMedium = QbankTypography.labelMedium.copy(fontSize = (12f * fontScale).sp)
        ),
        content = content
    )
}
