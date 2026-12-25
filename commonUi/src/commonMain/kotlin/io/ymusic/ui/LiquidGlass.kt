package io.ymusic.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure-Compose Liquid Glass visual language (cross-platform: Android, Desktop JVM, iOS).
 * Provides optical glass surfaces with specular gradient rims, frosted translucent fills,
 * soft ambient aurora backdrops, and smooth spring micro-interactions without modifying
 * any app logic or introducing external dependencies.
 */
@Immutable
internal data class LiquidGlassTokens(
    val isDark: Boolean,
    val surfaceFill: Color,
    val surfaceFillStrong: Color,
    val chromeFill: Color,
    val chromeFillElevated: Color,
    val rimBright: Color,
    val rimMid: Color,
    val rimSoft: Color,
    val innerGlow: Color,
    val shadowColor: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
)

@Composable
internal fun rememberLiquidGlassTokens(palette: DesignPalette = DesignColors): LiquidGlassTokens {
    val accent = palette.Accent
    return remember(palette.isDark, palette.Surface, accent) {
        if (palette.isDark) {
            val isAmoled = palette.Surface == Color.Black
            LiquidGlassTokens(
                isDark = true,
                surfaceFill = if (isAmoled) Color(0xCC121216) else Color(0xB82A2A32),
                surfaceFillStrong = if (isAmoled) Color(0xE0141418) else Color(0xD826262E),
                chromeFill = if (isAmoled) Color(0xC80B0B0F) else Color(0xC4202027),
                chromeFillElevated = if (isAmoled) Color(0xDC121218) else Color(0xDC26262F),
                rimBright = Color.White.copy(alpha = 0.24f),
                rimMid = Color.White.copy(alpha = 0.08f),
                rimSoft = lerp(Color.White, accent, 0.35f).copy(alpha = 0.16f),
                innerGlow = Color.White.copy(alpha = 0.09f),
                shadowColor = Color.Black.copy(alpha = 0.45f),
                orbPrimary = accent.copy(alpha = if (isAmoled) 0.16f else 0.20f),
                orbSecondary = Color(0xFF4F6BFF).copy(alpha = if (isAmoled) 0.11f else 0.14f),
                orbTertiary = Color(0xFF14B8A6).copy(alpha = if (isAmoled) 0.08f else 0.10f),
            )
        } else {
            LiquidGlassTokens(
                isDark = false,
                surfaceFill = Color.White.copy(alpha = 0.68f),
                surfaceFillStrong = Color.White.copy(alpha = 0.84f),
                chromeFill = Color(0xFFF6F7FB).copy(alpha = 0.78f),
                chromeFillElevated = Color.White.copy(alpha = 0.88f),
                rimBright = Color.White.copy(alpha = 0.92f),
                rimMid = Color.White.copy(alpha = 0.38f),
                rimSoft = lerp(Color(0xFFDDE3EE), accent, 0.18f).copy(alpha = 0.52f),
                innerGlow = Color.White.copy(alpha = 0.65f),
                shadowColor = Color(0xFF1E293B).copy(alpha = 0.13f),
                orbPrimary = accent.copy(alpha = 0.16f),
                orbSecondary = Color(0xFF60A5FA).copy(alpha = 0.14f),
                orbTertiary = Color(0xFFA78BFA).copy(alpha = 0.12f),
            )
        }
    }
}

/**
 * Ambient liquid aurora backdrop placed softly behind the root shell.
 * Smoothly drifts three ultra-soft radial orbs so translucent glass panels have real depth.
 */
@Composable
internal fun LiquidBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = DesignColors
    val tokens = rememberLiquidGlassTokens(palette)
    val transition = rememberInfiniteTransition(label = "liquidBackdrop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "liquidPhase",
    )
    val breathe by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "liquidBreathe",
    )

    Box(
        modifier
            .fillMaxSize()
            .background(palette.Surface)
            .drawBehind {
                val w = size.width
                val h = size.height
                val minDim = minOf(w, h).coerceAtLeast(1f)

                val orb1Center = Offset(
                    x = w * (0.20f + 0.10f * cos(phase)),
                    y = h * (0.18f + 0.08f * sin(phase)),
                )
                val orb1Radius = minDim * 0.72f * breathe
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.orbPrimary, Color.Transparent),
                        center = orb1Center,
                        radius = orb1Radius,
                    ),
                    radius = orb1Radius,
                    center = orb1Center,
                )

                val orb2Center = Offset(
                    x = w * (0.82f + 0.09f * cos(phase * 0.8f + 2.1f)),
                    y = h * (0.72f + 0.10f * sin(phase * 0.8f + 2.1f)),
                )
                val orb2Radius = minDim * 0.78f * (2f - breathe)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.orbSecondary, Color.Transparent),
                        center = orb2Center,
                        radius = orb2Radius,
                    ),
                    radius = orb2Radius,
                    center = orb2Center,
                )

                val orb3Center = Offset(
                    x = w * (0.55f + 0.14f * sin(phase * 0.6f + 4.2f)),
                    y = h * (0.42f + 0.12f * cos(phase * 0.6f + 4.2f)),
                )
                val orb3Radius = minDim * 0.60f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.orbTertiary, Color.Transparent),
                        center = orb3Center,
                        radius = orb3Radius,
                    ),
                    radius = orb3Radius,
                    center = orb3Center,
                )
            },
        content = content,
    )
}

/** Diagonal specular rim brush mimicking curved optical glass refraction. */
internal fun liquidRimBrush(tokens: LiquidGlassTokens, highlightTint: Color? = null): Brush = Brush.linearGradient(
    colors = listOf(
        highlightTint?.copy(alpha = if (tokens.isDark) 0.55f else 0.75f) ?: tokens.rimBright,
        tokens.rimMid,
        tokens.rimSoft,
    ),
    start = Offset.Zero,
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
)

/** Translucent liquid glass fill brush with gentle top-to-bottom sheen. */
internal fun liquidFillBrush(tokens: LiquidGlassTokens, strong: Boolean = false, tint: Color? = null): Brush {
    val base = if (strong) tokens.surfaceFillStrong else tokens.surfaceFill
    val top = if (tint != null) lerp(base, tint, if (tokens.isDark) 0.16f else 0.12f) else {
        lerp(base, Color.White, if (tokens.isDark) 0.06f else 0.18f)
    }
    val bottom = if (tint != null) lerp(base, tint, if (tokens.isDark) 0.08f else 0.06f) else base
    return Brush.verticalGradient(listOf(top, bottom))
}

/**
 * Applies a polished Liquid Glass container look: soft ambient shadow, clipped rounded surface,
 * translucent sheen gradient, and a crisp specular border rim.
 */
internal fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(18.dp),
    strong: Boolean = false,
    elevation: Dp = 0.dp,
    borderWidth: Dp = 1.dp,
    tint: Color? = null,
    highlightTint: Color? = null,
): Modifier = composed {
    val tokens = rememberLiquidGlassTokens()
    val shadowMod = if (elevation > 0.dp) {
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = tokens.shadowColor,
            spotColor = tokens.shadowColor,
        )
    } else {
        Modifier
    }
    this
        .then(shadowMod)
        .clip(shape)
        .background(brush = liquidFillBrush(tokens, strong = strong, tint = tint), shape = shape)
        .border(width = borderWidth, brush = liquidRimBrush(tokens, highlightTint), shape = shape)
}

/** Liquid Glass rounded card used by Settings sections, floating panels, and grouped lists. */
internal fun Modifier.liquidGlassCard(
    cornerRadius: Dp = DesignSpacing.SettingsCardCorner,
    elevation: Dp = 2.dp,
): Modifier = liquidGlassSurface(
    shape = RoundedCornerShape(cornerRadius),
    strong = false,
    elevation = elevation,
    borderWidth = 0.9.dp,
)

/** Liquid Glass capsule pill used by search inputs, active nav tabs, and action chips. */
internal fun Modifier.liquidGlassPill(
    strong: Boolean = false,
    elevation: Dp = 0.dp,
    tint: Color? = null,
    highlightTint: Color? = null,
): Modifier = liquidGlassSurface(
    shape = RoundedCornerShape(999.dp),
    strong = strong,
    elevation = elevation,
    borderWidth = 1.dp,
    tint = tint,
    highlightTint = highlightTint,
)

/** Top-edge optical specular highlight hairline for horizontal glass bars. */
internal fun Modifier.liquidTopSpecular(
    alphaScale: Float = 1f,
): Modifier = composed {
    val tokens = rememberLiquidGlassTokens()
    drawWithContent {
        drawContent()
        val lineH = 1.dp.toPx()
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    tokens.rimBright.copy(alpha = tokens.rimBright.alpha * alphaScale),
                    tokens.innerGlow.copy(alpha = tokens.innerGlow.alpha * alphaScale),
                    tokens.rimBright.copy(alpha = tokens.rimBright.alpha * 0.75f * alphaScale),
                    Color.Transparent,
                ),
            ),
            topLeft = Offset.Zero,
            size = Size(size.width, lineH),
        )
    }
}

/** Bottom-edge optical specular highlight hairline for top app bars and headers. */
internal fun Modifier.liquidBottomSpecular(
    alphaScale: Float = 1f,
): Modifier = composed {
    val tokens = rememberLiquidGlassTokens()
    drawWithContent {
        drawContent()
        val lineH = 0.9.dp.toPx()
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    tokens.rimBright.copy(alpha = tokens.rimBright.alpha * 0.85f * alphaScale),
                    tokens.rimSoft.copy(alpha = tokens.rimSoft.alpha * alphaScale),
                    tokens.rimBright.copy(alpha = tokens.rimBright.alpha * 0.65f * alphaScale),
                    Color.Transparent,
                ),
            ),
            topLeft = Offset(0f, size.height - lineH),
            size = Size(size.width, lineH),
        )
    }
}

/** Tactile spring press scale micro-interaction for primary glass controls (play button, floating pills). */
internal fun Modifier.liquidPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.93f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "liquidPressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Draws a subtle glowing halo behind a circular glass button (e.g. primary Play/Pause). */
internal fun Modifier.liquidGlow(
    color: Color,
    radiusExtra: Dp = 10.dp,
    alpha: Float = 0.32f,
): Modifier = drawBehind {
    val r = size.minDimension / 2f + radiusExtra.toPx()
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = r,
        ),
        radius = r,
        center = center,
    )
}
