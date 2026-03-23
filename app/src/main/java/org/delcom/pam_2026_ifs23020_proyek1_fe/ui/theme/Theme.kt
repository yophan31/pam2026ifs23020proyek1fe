package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Light Colors
private val LightColors = lightColorScheme(
    primary            = Color(0xFF1565C0),
    onPrimary          = Color(0xFFFFFFFF),
    primaryContainer   = Color(0xFFD6E4FF),
    onPrimaryContainer = Color(0xFF001B45),
    secondary          = Color(0xFF00897B),
    onSecondary        = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFB2DFDB),
    onSecondaryContainer = Color(0xFF00251F),
    tertiary           = Color(0xFFE65100),
    onTertiary         = Color(0xFFFFFFFF),
    tertiaryContainer  = Color(0xFFFFE0B2),
    onTertiaryContainer= Color(0xFF3E1200),
    error              = Color(0xFFB00020),
    onError            = Color(0xFFFFFFFF),
    errorContainer     = Color(0xFFFFDAD6),
    onErrorContainer   = Color(0xFF410002),
    background         = Color(0xFFF3F8FF),
    onBackground       = Color(0xFF0D1B2A),
    surface            = Color(0xFFFFFFFF),
    onSurface          = Color(0xFF0D1B2A),
    onSurfaceVariant   = Color(0xFF4A5568),
)

// Dark Colors
private val DarkColors = darkColorScheme(
    primary            = Color(0xFF90CAF9),
    onPrimary          = Color(0xFF003068),
    primaryContainer   = Color(0xFF004BA0),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary          = Color(0xFF80CBC4),
    onSecondary        = Color(0xFF004D44),
    secondaryContainer = Color(0xFF006B5F),
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary           = Color(0xFFFFB74D),
    onTertiary         = Color(0xFF6D2900),
    tertiaryContainer  = Color(0xFF9C3D00),
    onTertiaryContainer= Color(0xFFFFE0B2),
    error              = Color(0xFFFFB4AB),
    onError            = Color(0xFF690005),
    errorContainer     = Color(0xFF93000A),
    onErrorContainer   = Color(0xFFFFDAD6),
    background         = Color(0xFF0D1B2A),
    onBackground       = Color(0xFFE3F2FD),
    surface            = Color(0xFF1A2940),
    onSurface          = Color(0xFFE3F2FD),
    onSurfaceVariant   = Color(0xFF90A4AE),
)

val AppTypography = Typography(
    titleLarge  = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold,   fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold,   fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall  = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge   = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium  = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall   = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge  = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall  = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp),
)

@Composable
fun OlahragaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColors
        else      -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, typography = AppTypography, content = content)
}
