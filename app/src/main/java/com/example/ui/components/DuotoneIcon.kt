package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.PixgramTab
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.HeartRed
import com.example.ui.theme.PixgramPalette
import com.example.ui.theme.PixgramTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StandingGreen
import com.example.ui.theme.StrikeAmber

/**
 * Global icon visual style across Pixgram navigation, Library, and Settings.
 * Defaults to [DUOTONE] for two-tone layered iconography with soft tinted backdrops.
 */
enum class PixgramIconStyle(val key: String) {
    DUOTONE("duotone"),
    CLASSIC("classic");

    companion object {
        fun fromEnabled(enabled: Boolean): PixgramIconStyle = if (enabled) DUOTONE else CLASSIC
    }
}

val LocalPixgramIconStyle = compositionLocalOf { PixgramIconStyle.DUOTONE }

/**
 * Semantic duotone accent families harmonized with the Pixgram brand palette.
 */
enum class DuotoneAccentKind {
    BLUE,
    RED,
    HEART,
    CORAL,
    MAGENTA,
    VIOLET,
    INDIGO,
    GREEN,
    AMBER
}

fun resolveDuotoneAccentKind(iconName: String): DuotoneAccentKind {
    val simpleName = iconName.substringAfterLast('.').trim()
    return when {
        simpleName.contains("Videocam", ignoreCase = true) ||
            simpleName.contains("Live", ignoreCase = true) ||
            simpleName.contains("Notifications", ignoreCase = true) ||
            simpleName.contains("ExitToApp", ignoreCase = true) -> DuotoneAccentKind.RED

        simpleName.contains("Favorite", ignoreCase = true) -> DuotoneAccentKind.HEART

        simpleName.contains("Playlist", ignoreCase = true) ||
            simpleName.contains("AccountBox", ignoreCase = true) ||
            simpleName.contains("Person", ignoreCase = true) ||
            simpleName.contains("GroupAdd", ignoreCase = true) -> DuotoneAccentKind.INDIGO

        simpleName.contains("VerticalAlignBottom", ignoreCase = true) ||
            simpleName.contains("Download", ignoreCase = true) ||
            simpleName.contains("SystemUpdate", ignoreCase = true) ||
            simpleName.contains("VerifiedUser", ignoreCase = true) ||
            simpleName.contains("Login", ignoreCase = true) -> DuotoneAccentKind.GREEN

        simpleName.contains("Bookmark", ignoreCase = true) ||
            simpleName.contains("BarChart", ignoreCase = true) ||
            simpleName.contains("VisibilityOff", ignoreCase = true) ||
            simpleName.contains("PhotoLibrary", ignoreCase = true) ||
            simpleName.contains("VideoLibrary", ignoreCase = true) -> DuotoneAccentKind.VIOLET

        simpleName.contains("AutoAwesome", ignoreCase = true) ||
            simpleName.contains("CameraAlt", ignoreCase = true) ||
            simpleName.contains("SmartDisplay", ignoreCase = true) -> DuotoneAccentKind.MAGENTA

        simpleName.contains("Music", ignoreCase = true) ||
            simpleName.contains("UploadFile", ignoreCase = true) ||
            simpleName.contains("Edit", ignoreCase = true) -> DuotoneAccentKind.CORAL

        simpleName.contains("Calendar", ignoreCase = true) ||
            simpleName.contains("Lock", ignoreCase = true) -> DuotoneAccentKind.AMBER

        else -> DuotoneAccentKind.BLUE
    }
}

fun duotoneColorForKind(kind: DuotoneAccentKind, isDark: Boolean): Color {
    val base = when (kind) {
        DuotoneAccentKind.BLUE -> ActionBlue
        DuotoneAccentKind.RED -> BadgeRed
        DuotoneAccentKind.HEART -> HeartRed
        DuotoneAccentKind.CORAL -> BrandCoral
        DuotoneAccentKind.MAGENTA -> BrandMagenta
        DuotoneAccentKind.VIOLET -> BrandViolet
        DuotoneAccentKind.INDIGO -> BrandIndigo
        DuotoneAccentKind.GREEN -> StandingGreen
        DuotoneAccentKind.AMBER -> StrikeAmber
    }
    return if (isDark) lerp(base, PureWhite, 0.24f) else base
}

fun resolveDuotoneAccentColor(
    icon: ImageVector,
    palette: PixgramPalette,
    fallback: Color = palette.actionBlue
): Color {
    val isDark = palette.canvas.luminance() < 0.5f
    val kind = resolveDuotoneAccentKind(icon.name)
    val resolved = duotoneColorForKind(kind, isDark)
    return if (kind == DuotoneAccentKind.BLUE && fallback != palette.actionBlue) fallback else resolved
}

fun duotoneNavAccentColor(tab: PixgramTab, isDark: Boolean): Color {
    val kind = when (tab) {
        PixgramTab.HOME -> DuotoneAccentKind.BLUE
        PixgramTab.SHORTS -> DuotoneAccentKind.RED
        PixgramTab.SUBSCRIPTIONS -> DuotoneAccentKind.INDIGO
        PixgramTab.NOTIFICATIONS -> DuotoneAccentKind.MAGENTA
        PixgramTab.LIBRARY -> DuotoneAccentKind.VIOLET
    }
    return duotoneColorForKind(kind, isDark)
}

/**
 * Renders a two-tone rounded-square icon badge when [LocalPixgramIconStyle] is [PixgramIconStyle.DUOTONE],
 * or falls back cleanly to a plain Material [Icon] when [PixgramIconStyle.CLASSIC] is selected.
 */
@Composable
fun DuotoneIconBox(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    classicTint: Color? = null,
    containerSize: Dp = 40.dp,
    iconSize: Dp = 22.dp
) {
    val palette = PixgramTheme.palette
    val iconStyle = LocalPixgramIconStyle.current
    if (iconStyle == PixgramIconStyle.CLASSIC) {
        Box(
            modifier = modifier.size(containerSize),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = classicTint ?: palette.ink,
                modifier = Modifier.size(iconSize + 4.dp)
            )
        }
        return
    }

    val isDark = palette.canvas.luminance() < 0.5f
    val effectiveAccent = accentColor ?: resolveDuotoneAccentColor(icon, palette)
    val shape = RoundedCornerShape(12.dp)
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            effectiveAccent.copy(alpha = if (isDark) 0.28f else 0.16f),
            effectiveAccent.copy(alpha = if (isDark) 0.12f else 0.07f)
        )
    )
    val borderStroke = BorderStroke(
        width = 0.85.dp,
        color = effectiveAccent.copy(alpha = if (isDark) 0.42f else 0.24f)
    )

    Box(
        modifier = modifier
            .size(containerSize)
            .clip(shape)
            .background(brush = fillBrush, shape = shape)
            .border(border = borderStroke, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        // Subtle secondary duotone corner glow layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = effectiveAccent.copy(alpha = if (isDark) 0.20f else 0.14f),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.82f, size.height * 0.18f)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = effectiveAccent,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun DuotoneHomeNavIcon(
    selected: Boolean,
    primaryTint: Color,
    accentColor: Color,
    modifier: Modifier = Modifier.size(23.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.078f

        val housePath = Path().apply {
            moveTo(w * 0.50f, h * 0.13f)
            lineTo(w * 0.14f, h * 0.44f)
            lineTo(w * 0.14f, h * 0.83f)
            cubicTo(w * 0.14f, h * 0.87f, w * 0.17f, h * 0.90f, w * 0.21f, h * 0.90f)
            lineTo(w * 0.79f, h * 0.90f)
            cubicTo(w * 0.83f, h * 0.90f, w * 0.86f, h * 0.87f, w * 0.86f, h * 0.83f)
            lineTo(w * 0.86f, h * 0.44f)
            close()
        }

        // Layer 1: translucent duotone body fill
        drawPath(
            path = housePath,
            color = if (selected) accentColor.copy(alpha = 0.28f) else primaryTint.copy(alpha = 0.13f),
            style = Fill
        )
        // Layer 2: crisp structural contour
        drawPath(
            path = housePath,
            color = if (selected) accentColor else primaryTint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Accent doorway highlight
        val doorWidth = w * 0.24f
        val doorHeight = h * 0.29f
        val doorLeft = (w - doorWidth) / 2f
        val doorTop = h * 0.90f - doorHeight
        drawRoundRect(
            color = if (selected) accentColor else primaryTint.copy(alpha = 0.55f),
            topLeft = Offset(doorLeft, doorTop),
            size = Size(doorWidth, doorHeight),
            cornerRadius = CornerRadius(doorWidth * 0.45f, doorWidth * 0.45f),
            style = Fill
        )
    }
}

@Composable
fun DuotoneShortsNavIcon(
    selected: Boolean,
    primaryTint: Color,
    accentColor: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.078f
        val boltPath = Path().apply {
            moveTo(w * 0.62f, h * 0.12f)
            lineTo(w * 0.25f, h * 0.34f)
            cubicTo(w * 0.16f, h * 0.40f, w * 0.18f, h * 0.53f, w * 0.28f, h * 0.57f)
            lineTo(w * 0.38f, h * 0.61f)
            lineTo(w * 0.23f, h * 0.70f)
            cubicTo(w * 0.15f, h * 0.76f, w * 0.18f, h * 0.89f, w * 0.30f, h * 0.89f)
            lineTo(w * 0.75f, h * 0.66f)
            cubicTo(w * 0.84f, h * 0.60f, w * 0.82f, h * 0.47f, w * 0.72f, h * 0.43f)
            lineTo(w * 0.62f, h * 0.39f)
            lineTo(w * 0.76f, h * 0.30f)
            cubicTo(w * 0.84f, h * 0.24f, w * 0.76f, h * 0.10f, w * 0.62f, h * 0.12f)
            close()
        }

        // Layer 1: soft duotone silhouette fill
        drawPath(
            path = boltPath,
            color = if (selected) accentColor.copy(alpha = 0.28f) else primaryTint.copy(alpha = 0.13f),
            style = Fill
        )
        // Layer 2: crisp outline
        drawPath(
            path = boltPath,
            color = if (selected) accentColor else primaryTint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Solid play triangle
        val playPath = Path().apply {
            moveTo(w * 0.44f, h * 0.39f)
            lineTo(w * 0.62f, h * 0.50f)
            lineTo(w * 0.44f, h * 0.61f)
            close()
        }
        drawPath(
            path = playPath,
            color = if (selected) accentColor else primaryTint.copy(alpha = 0.75f),
            style = Fill
        )
    }
}

@Composable
fun DuotoneSubscriptionsNavIcon(
    selected: Boolean,
    showRedDot: Boolean,
    primaryTint: Color,
    accentColor: Color,
    badgeColor: Color,
    canvasColor: Color,
    modifier: Modifier = Modifier.size(23.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.075f
        val lineTint = if (selected) accentColor.copy(alpha = 0.65f) else primaryTint.copy(alpha = 0.48f)

        drawLine(
            color = lineTint,
            start = Offset(w * 0.28f, h * 0.15f),
            end = Offset(w * 0.72f, h * 0.15f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = lineTint,
            start = Offset(w * 0.20f, h * 0.26f),
            end = Offset(w * 0.80f, h * 0.26f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        val boxTop = h * 0.36f
        val boxHeight = h * 0.52f
        val boxLeft = w * 0.12f
        val boxWidth = w * 0.76f

        // Layer 1: translucent screen fill
        drawRoundRect(
            color = if (selected) accentColor.copy(alpha = 0.28f) else primaryTint.copy(alpha = 0.13f),
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxWidth, boxHeight),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = Fill
        )
        // Layer 2: crisp screen outline
        drawRoundRect(
            color = if (selected) accentColor else primaryTint,
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxWidth, boxHeight),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = Stroke(width = stroke)
        )

        val playPath = Path().apply {
            moveTo(w * 0.44f, boxTop + boxHeight * 0.26f)
            lineTo(w * 0.63f, boxTop + boxHeight * 0.50f)
            lineTo(w * 0.44f, boxTop + boxHeight * 0.74f)
            close()
        }
        drawPath(
            path = playPath,
            color = if (selected) accentColor else primaryTint.copy(alpha = 0.78f),
            style = Fill
        )

        if (showRedDot) {
            val dotCenter = Offset(w * 0.85f, h * 0.24f)
            drawCircle(color = canvasColor, radius = w * 0.18f, center = dotCenter)
            drawCircle(color = badgeColor, radius = w * 0.13f, center = dotCenter)
        }
    }
}

@Composable
fun DuotoneNotificationsNavIcon(
    selected: Boolean,
    showRedDot: Boolean,
    primaryTint: Color,
    accentColor: Color,
    badgeColor: Color,
    canvasColor: Color,
    modifier: Modifier = Modifier.size(23.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.075f

        val bellPath = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.30f, h * 0.14f, w * 0.22f, h * 0.30f, w * 0.22f, h * 0.48f)
            lineTo(w * 0.22f, h * 0.64f)
            lineTo(w * 0.13f, h * 0.75f)
            lineTo(w * 0.87f, h * 0.75f)
            lineTo(w * 0.78f, h * 0.64f)
            lineTo(w * 0.78f, h * 0.48f)
            cubicTo(w * 0.78f, h * 0.30f, w * 0.70f, h * 0.14f, w * 0.50f, h * 0.14f)
            close()
        }

        // Layer 1: translucent bell dome fill
        drawPath(
            path = bellPath,
            color = if (selected) accentColor.copy(alpha = 0.28f) else primaryTint.copy(alpha = 0.13f),
            style = Fill
        )
        // Layer 2: crisp bell outline
        drawPath(
            path = bellPath,
            color = if (selected) accentColor else primaryTint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Top nub
        drawCircle(
            color = if (selected) accentColor else primaryTint,
            radius = w * 0.055f,
            center = Offset(w * 0.50f, h * 0.11f)
        )
        // Clapper accent
        drawArc(
            color = if (selected) accentColor else primaryTint.copy(alpha = 0.70f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.38f, h * 0.74f),
            size = Size(w * 0.24f, h * 0.16f)
        )

        if (showRedDot) {
            val dotCenter = Offset(w * 0.78f, h * 0.22f)
            drawCircle(color = canvasColor, radius = w * 0.18f, center = dotCenter)
            drawCircle(color = badgeColor, radius = w * 0.13f, center = dotCenter)
        }
    }
}

@Composable
fun DuotoneLibraryNavIcon(
    selected: Boolean,
    primaryTint: Color,
    accentColor: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.075f

        val backPath = Path().apply {
            moveTo(w * 0.14f, h * 0.28f)
            lineTo(w * 0.14f, h * 0.84f)
            lineTo(w * 0.72f, h * 0.84f)
        }
        drawPath(
            path = backPath,
            color = if (selected) accentColor.copy(alpha = 0.55f) else primaryTint.copy(alpha = 0.45f),
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val left = w * 0.26f
        val top = h * 0.14f
        val cardSize = w * 0.60f

        // Layer 1: translucent front card fill
        drawRoundRect(
            color = if (selected) accentColor.copy(alpha = 0.28f) else primaryTint.copy(alpha = 0.13f),
            topLeft = Offset(left, top),
            size = Size(cardSize, cardSize),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = Fill
        )
        // Layer 2: crisp front card border
        drawRoundRect(
            color = if (selected) accentColor else primaryTint,
            topLeft = Offset(left, top),
            size = Size(cardSize, cardSize),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
            style = Stroke(width = stroke)
        )

        val playPath = Path().apply {
            moveTo(left + cardSize * 0.36f, top + cardSize * 0.26f)
            lineTo(left + cardSize * 0.71f, top + cardSize * 0.50f)
            lineTo(left + cardSize * 0.36f, top + cardSize * 0.74f)
            close()
        }
        drawPath(
            path = playPath,
            color = if (selected) accentColor else primaryTint.copy(alpha = 0.78f),
            style = Fill
        )
    }
}
