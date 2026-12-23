package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

object GgColors {
    val Ink = Color(0xFF12163B)
    val Blue = Color(0xFF2438E8)
    val BlueDark = Color(0xFF1A28B5)
    val TagYellow = Color(0xFFFFD23F)
    val Paper = Color(0xFFF4F6FC)
    val Card = Color(0xFFFFFFFF)
    val Line = Color(0xFFDDE2F0)
    val InputBorder = Color(0xFFB9C1DE)
    val Muted = Color(0xFF565D82)
    val Green = Color(0xFF0B7D48)
    val GreenText = Color(0xFF075C35)
    val GreenBg = Color(0xFFDFF3E8)
    val Red = Color(0xFFC9302A)
    val RedText = Color(0xFF8A1B16)
    val RedBg = Color(0xFFFDE6E4)
    val AmberBg = Color(0xFFFFF3C4)
    val AmberText = Color(0xFF5C4700)
    val AmberBorder = Color(0xFFE0B100)
    val AmberStatBg = Color(0xFFFFF8DC)
    val LowStockText = Color(0xFF9A5B00)
    val SoftBlueBg = Color(0xFFF0F2FF)
    val SoftBlueBorder = Color(0xFFC7CEFF)
    val FeaturedBadgeBg = Color(0xFFEDF2FF)
    val FeaturedBadgeText = Color(0xFF344BD1)
    val SaleBadgeBg = Color(0xFFFFF0F0)
    val SaleBadgeText = Color(0xFFC62828)
    val PromoStart = Color(0xFF111827)
    val PromoEnd = Color(0xFF273449)
    val AdminBg = Color(0xFFEEF0F8)
    val AdminNavText = Color(0xFFCFD4FF)
    val WhatsAppGreen = Color(0xFF1EA952)

    val TileColors = listOf(
        Color(0xFFE3E8FF),
        Color(0xFFFFF0B8),
        Color(0xFFFFE1DB),
        Color(0xFFD9F2E4),
        Color(0xFFE8DEFA),
        Color(0xFFD8EEF9)
    )

    fun tileColor(categoryId: Int?): Color =
        TileColors[kotlin.math.abs(categoryId ?: 0) % TileColors.size]
}

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

private val GadgetGullyColorScheme = lightColorScheme(
    primary = GgColors.Blue,
    onPrimary = Color.White,
    primaryContainer = GgColors.SoftBlueBg,
    onPrimaryContainer = GgColors.Ink,
    secondary = GgColors.TagYellow,
    onSecondary = GgColors.Ink,
    secondaryContainer = GgColors.AmberBg,
    onSecondaryContainer = GgColors.AmberText,
    tertiary = GgColors.Green,
    onTertiary = Color.White,
    background = GgColors.Paper,
    onBackground = GgColors.Ink,
    surface = GgColors.Card,
    onSurface = GgColors.Ink,
    surfaceVariant = GgColors.Paper,
    onSurfaceVariant = GgColors.Muted,
    outline = GgColors.Line,
    outlineVariant = GgColors.InputBorder,
    error = GgColors.Red,
    onError = Color.White,
    errorContainer = GgColors.RedBg,
    onErrorContainer = GgColors.RedText
)

private val GadgetGullyTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.8).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

private val GadgetGullyShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GadgetGullyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GadgetGullyColorScheme,
        typography = GadgetGullyTypography,
        shapes = GadgetGullyShapes,
        content = content
    )
}
