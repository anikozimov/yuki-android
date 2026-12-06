package uz.yuki.companion.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object WinterPalette {
    val SnowWhite = Color(0xFFFAFDFF)
    val IceSurface = Color(0xFFF0F7FD)
    val FrostCard = Color(0xFFFFFFFF)
    val SilverBorder = Color(0xFFD6E6F5)
    val IceBluePrimary = Color(0xFF1E88E5)
    val IceBlueLight = Color(0xFF64B5F6)
    val IceBlueContainer = Color(0xFFDCEEFF)
    val DeepWinterNavy = Color(0xFF0D2B45)
    val SlateMuted = Color(0xFF546E7A)
    val BlushPink = Color(0xFFF48FB1)
    val MintFrost = Color(0xFF4DD0E1)
    val ErrorRose = Color(0xFFD32F2F)
}

private val WinterColorScheme = lightColorScheme(
    primary = WinterPalette.IceBluePrimary,
    onPrimary = Color.White,
    primaryContainer = WinterPalette.IceBlueContainer,
    onPrimaryContainer = WinterPalette.DeepWinterNavy,
    secondary = WinterPalette.IceBlueLight,
    onSecondary = WinterPalette.DeepWinterNavy,
    secondaryContainer = WinterPalette.IceSurface,
    onSecondaryContainer = WinterPalette.DeepWinterNavy,
    background = WinterPalette.SnowWhite,
    onBackground = WinterPalette.DeepWinterNavy,
    surface = WinterPalette.FrostCard,
    onSurface = WinterPalette.DeepWinterNavy,
    surfaceVariant = WinterPalette.IceSurface,
    onSurfaceVariant = WinterPalette.SlateMuted,
    outline = WinterPalette.SilverBorder,
    error = WinterPalette.ErrorRose
)

private val WinterTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = WinterPalette.DeepWinterNavy
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        color = WinterPalette.DeepWinterNavy
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = WinterPalette.DeepWinterNavy
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = WinterPalette.DeepWinterNavy
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = WinterPalette.SlateMuted
    )
)

private val WinterShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun YukiWinterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WinterColorScheme,
        typography = WinterTypography,
        shapes = WinterShapes,
        content = content
    )
}
