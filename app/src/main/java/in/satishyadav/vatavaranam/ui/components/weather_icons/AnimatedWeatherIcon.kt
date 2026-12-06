package `in`.satishyadav.vatavaranam.ui.components.weather_icons

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class IconPalette(
    val isDarkSurface: Boolean,
    val sunCoreStart: Color,
    val sunCoreEnd: Color,
    val sunRay: Color,
    val moonStart: Color,
    val moonEnd: Color,
    val starColor: Color,
    val cloudTop: Color,
    val cloudBottom: Color,
    val cloudOutline: Color,
    val backCloudTop: Color,
    val backCloudBottom: Color,
    val stormCloudTop: Color,
    val stormCloudBottom: Color,
    val mistColor: Color,
    val rainColor: Color,
    val snowColor: Color,
    val lightningOuter: Color,
    val lightningCore: Color
)

@Composable
private fun rememberIconPalette(): IconPalette {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) {
        IconPalette(
            isDarkSurface = true,
            sunCoreStart = Color(0xFFFFE082),
            sunCoreEnd = Color(0xFFFF9800),
            sunRay = Color(0xFFFFCA28),
            moonStart = Color(0xFFFFF8DC),
            moonEnd = Color(0xFFD8B86A),
            starColor = Color(0xFFFFF3C4),
            cloudTop = Color(0xFFF3F6FA),
            cloudBottom = Color(0xFFB8C6D6),
            cloudOutline = Color(0x40FFFFFF),
            backCloudTop = Color(0xFF9FB0C4),
            backCloudBottom = Color(0xFF6B7F94),
            stormCloudTop = Color(0xFF7A8FA3),
            stormCloudBottom = Color(0xFF455A64),
            mistColor = Color(0xFFD5E1EC),
            rainColor = Color(0xFF64B5F6),
            snowColor = Color(0xFFE1F5FE),
            lightningOuter = Color(0xFFFFD54F),
            lightningCore = Color(0xFFFFFDE7)
        )
    } else {
        IconPalette(
            isDarkSurface = false,
            sunCoreStart = Color(0xFFFFD54F),
            sunCoreEnd = Color(0xFFF57C00),
            sunRay = Color(0xFFFB8C00),
            moonStart = Color(0xFFF7D774),
            moonEnd = Color(0xFFB8862D),
            starColor = Color(0xFFD4A037),
            cloudTop = Color(0xFFFFFFFF),
            cloudBottom = Color(0xFFC5D0DC),
            cloudOutline = Color(0x3337474F),
            backCloudTop = Color(0xFFB7C4D3),
            backCloudBottom = Color(0xFF8899AA),
            stormCloudTop = Color(0xFF6B8094),
            stormCloudBottom = Color(0xFF3E505E),
            mistColor = Color(0xFF546E7A),
            rainColor = Color(0xFF1976D2),
            snowColor = Color(0xFF0288D1),
            lightningOuter = Color(0xFFFFB300),
            lightningCore = Color(0xFFFFF8E1)
        )
    }
}

private data class AnimationPhases(
    val sunRotation: Float,
    val pulse: Float,
    val cloudDrift: Float,
    val fastCycle: Float,
    val slowCycle: Float
)

@Composable
private fun rememberAnimationPhases(animate: Boolean): AnimationPhases {
    if (!animate) {
        return AnimationPhases(
            sunRotation = 18f,
            pulse = 0.55f,
            cloudDrift = 0f,
            fastCycle = 0.35f,
            slowCycle = 0.25f
        )
    }

    val transition = rememberInfiniteTransition(label = "vatavaranam_weather_icon")

    val sunRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sun_rotation"
    )

    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val cloudDrift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_drift"
    )

    val fastCycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fast_cycle"
    )

    val slowCycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slow_cycle"
    )

    return AnimationPhases(
        sunRotation = sunRotation,
        pulse = pulse,
        cloudDrift = cloudDrift,
        fastCycle = fastCycle,
        slowCycle = slowCycle
    )
}

/**
 * Self-contained native Compose Canvas animated weather icon engine.
 * Respects [animate] = false by rendering a crisp static frame for compact lists
 * or reduced-motion accessibility.
 */
@Composable
fun AnimatedWeatherIcon(
    weatherCode: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val mapped = WmoWeatherMapper.map(weatherCode = weatherCode, isDay = isDay)
    val palette = rememberIconPalette()
    val phases = rememberAnimationPhases(animate = animate)

    Canvas(
        modifier = modifier
            .size(48.dp)
            .semantics { contentDescription = mapped.label }
    ) {
        when (mapped.visualType) {
            WeatherVisualType.CLEAR_DAY -> drawClearDay(palette, phases)
            WeatherVisualType.CLEAR_NIGHT -> drawClearNight(palette, phases)
            WeatherVisualType.PARTLY_CLOUDY_DAY -> drawPartlyCloudyDay(palette, phases)
            WeatherVisualType.PARTLY_CLOUDY_NIGHT -> drawPartlyCloudyNight(palette, phases)
            WeatherVisualType.OVERCAST -> drawOvercast(palette, phases)
            WeatherVisualType.FOG -> drawFog(palette, phases)
            WeatherVisualType.DRIZZLE -> drawRainScene(
                palette = palette,
                phases = phases,
                dropCount = 3,
                speedMultiplier = 0.65f,
                strokeFactor = 0.032f,
                dropAlpha = 0.72f
            )
            WeatherVisualType.RAIN_LIGHT_MODERATE -> drawRainScene(
                palette = palette,
                phases = phases,
                dropCount = 4,
                speedMultiplier = 1.0f,
                strokeFactor = 0.042f,
                dropAlpha = 0.88f
            )
            WeatherVisualType.RAIN_HEAVY -> drawRainScene(
                palette = palette,
                phases = phases,
                dropCount = 6,
                speedMultiplier = 1.45f,
                strokeFactor = 0.052f,
                dropAlpha = 0.96f
            )
            WeatherVisualType.SNOW -> drawSnow(palette, phases)
            WeatherVisualType.THUNDERSTORM -> drawThunderstorm(palette, phases, animate)
        }
    }
}

private fun DrawScope.drawClearDay(palette: IconPalette, phases: AnimationPhases) {
    val s = size.minDimension
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val coreRadius = s * 0.23f
    val haloRadius = s * (0.37f + 0.05f * phases.pulse)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                palette.sunCoreStart.copy(alpha = 0.42f - 0.14f * phases.pulse),
                Color.Transparent
            ),
            center = center,
            radius = haloRadius
        ),
        radius = haloRadius,
        center = center
    )

    rotate(degrees = phases.sunRotation, pivot = center) {
        val rayInner = s * 0.30f
        val rayOuter = s * 0.43f
        val strokeWidth = s * 0.055f
        for (i in 0 until 8) {
            val angleRad = (i * 45.0) * (PI / 180.0)
            val cosA = cos(angleRad).toFloat()
            val sinA = sin(angleRad).toFloat()
            drawLine(
                color = palette.sunRay,
                start = Offset(center.x + rayInner * cosA, center.y + rayInner * sinA),
                end = Offset(center.x + rayOuter * cosA, center.y + rayOuter * sinA),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.sunCoreStart, palette.sunCoreEnd),
            center = Offset(center.x - coreRadius * 0.25f, center.y - coreRadius * 0.25f),
            radius = coreRadius * 1.4f
        ),
        radius = coreRadius,
        center = center
    )
}

private fun DrawScope.drawClearNight(palette: IconPalette, phases: AnimationPhases) {
    val s = size.minDimension
    val moonCenter = Offset(size.width * 0.47f, size.height * 0.52f)
    val moonRadius = s * 0.27f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                palette.moonStart.copy(alpha = 0.25f + 0.10f * phases.pulse),
                Color.Transparent
            ),
            center = moonCenter,
            radius = moonRadius * 1.8f
        ),
        radius = moonRadius * 1.8f,
        center = moonCenter
    )

    drawCrescentMoon(center = moonCenter, radius = moonRadius, palette = palette)

    val starSpecs = listOf(
        Triple(Offset(size.width * 0.22f, size.height * 0.26f), s * 0.065f, 0.00f),
        Triple(Offset(size.width * 0.77f, size.height * 0.24f), s * 0.080f, 0.25f),
        Triple(Offset(size.width * 0.80f, size.height * 0.62f), s * 0.055f, 0.50f),
        Triple(Offset(size.width * 0.26f, size.height * 0.78f), s * 0.050f, 0.75f)
    )

    starSpecs.forEach { (pos, starSize, offset) ->
        val wave = 0.5f + 0.5f * sin((phases.slowCycle + offset) * 2f * PI.toFloat())
        val alpha = 0.35f + 0.65f * wave
        val scaledSize = starSize * (0.78f + 0.35f * wave)
        drawFourPointStar(
            center = pos,
            radius = scaledSize,
            color = palette.starColor.copy(alpha = alpha)
        )
    }
}

private fun DrawScope.drawPartlyCloudyDay(palette: IconPalette, phases: AnimationPhases) {
    val s = size.minDimension
    val sunCenter = Offset(size.width * 0.66f, size.height * 0.33f)
    val sunRadius = s * 0.16f
    val haloRadius = s * (0.28f + 0.03f * phases.pulse)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.sunCoreStart.copy(alpha = 0.35f), Color.Transparent),
            center = sunCenter,
            radius = haloRadius
        ),
        radius = haloRadius,
        center = sunCenter
    )

    rotate(degrees = phases.sunRotation, pivot = sunCenter) {
        val rayInner = s * 0.21f
        val rayOuter = s * 0.29f
        for (i in 0 until 8) {
            val angleRad = (i * 45.0) * (PI / 180.0)
            val cosA = cos(angleRad).toFloat()
            val sinA = sin(angleRad).toFloat()
            drawLine(
                color = palette.sunRay,
                start = Offset(sunCenter.x + rayInner * cosA, sunCenter.y + rayInner * sinA),
                end = Offset(sunCenter.x + rayOuter * cosA, sunCenter.y + rayOuter * sinA),
                strokeWidth = s * 0.042f,
                cap = StrokeCap.Round
            )
        }
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.sunCoreStart, palette.sunCoreEnd),
            center = sunCenter,
            radius = sunRadius * 1.2f
        ),
        radius = sunRadius,
        center = sunCenter
    )

    val driftX = sin(phases.cloudDrift) * s * 0.04f
    translate(left = driftX) {
        drawCloudShape(
            anchor = Offset(size.width * 0.45f, size.height * 0.62f),
            width = s * 0.68f,
            topColor = palette.cloudTop,
            bottomColor = palette.cloudBottom,
            outlineColor = palette.cloudOutline
        )
    }
}

private fun DrawScope.drawPartlyCloudyNight(palette: IconPalette, phases: AnimationPhases) {
    val s = size.minDimension
    val moonCenter = Offset(size.width * 0.68f, size.height * 0.32f)
    val moonRadius = s * 0.17f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.moonStart.copy(alpha = 0.25f), Color.Transparent),
            center = moonCenter,
            radius = moonRadius * 1.8f
        ),
        radius = moonRadius * 1.8f,
        center = moonCenter
    )

    drawCrescentMoon(center = moonCenter, radius = moonRadius, palette = palette)

    val starWave = 0.5f + 0.5f * sin(phases.slowCycle * 2f * PI.toFloat())
    drawFourPointStar(
        center = Offset(size.width * 0.26f, size.height * 0.24f),
        radius = s * 0.055f,
        color = palette.starColor.copy(alpha = 0.45f + 0.55f * starWave)
    )

    val driftX = sin(phases.cloudDrift) * s * 0.04f
    translate(left = driftX) {
        drawCloudShape(
            anchor = Offset(size.width * 0.45f, size.height * 0.63f),
            width = s * 0.68f,
            topColor = palette.cloudTop,
            bottomColor = palette.cloudBottom,
            outlineColor = palette.cloudOutline
        )
    }
}

private fun DrawScope.drawOvercast(palette: IconPalette, phases: AnimationPhases) {
    val s = size.minDimension
    val backDrift = sin(phases.cloudDrift) * s * 0.045f
    val frontDrift = -sin(phases.cloudDrift) * s * 0.035f

    translate(left = backDrift) {
        drawCloudShape(
            anchor = Offset(size.width * 0.58f, size.height * 0.44f),
            width = s * 0.58f,
            topColor = palette.backCloudTop,
            bottomColor = palette.backCloudBottom,
            outlineColor = palette.cloudOutline
        )
    }

    translate(left = frontDrift) {
        drawCloudShape(
            anchor = Offset(size.width * 0.44f, size.height * 0.60f),
            width = s * 0.68f,
            topColor = palette.cloudTop,
            bottomColor = palette.cloudBottom,
            outlineColor = palette.cloudOutline
        )
    }
}

private fun DrawScope.drawFog(palette: IconPalette, phases: AnimationPhases) {
    val s = size.minDimension
    drawCloudShape(
        anchor = Offset(size.width * 0.50f, size.height * 0.39f),
        width = s * 0.62f,
        topColor = palette.cloudTop.copy(alpha = 0.9f),
        bottomColor = palette.cloudBottom.copy(alpha = 0.85f),
        outlineColor = palette.cloudOutline
    )

    val mistYs = listOf(0.58f, 0.68f, 0.78f, 0.88f)
    val mistWidths = listOf(0.66f, 0.54f, 0.62f, 0.46f)
    val stroke = s * 0.055f

    mistYs.forEachIndexed { index, yRatio ->
        val direction = if (index % 2 == 0) 1f else -1f
        val offsetX = direction * sin(phases.cloudDrift + index * 0.8f) * s * 0.06f
        val alpha = 0.48f + 0.35f * (0.5f + 0.5f * sin(phases.cloudDrift + index * 1.1f))
        val halfW = s * mistWidths[index] * 0.5f
        val cx = size.width * 0.5f + offsetX
        val y = size.height * yRatio

        drawLine(
            color = palette.mistColor.copy(alpha = alpha),
            start = Offset(cx - halfW, y),
            end = Offset(cx + halfW, y),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRainScene(
    palette: IconPalette,
    phases: AnimationPhases,
    dropCount: Int,
    speedMultiplier: Float,
    strokeFactor: Float,
    dropAlpha: Float
) {
    val s = size.minDimension
    val drift = sin(phases.cloudDrift) * s * 0.025f

    translate(left = drift) {
        drawCloudShape(
            anchor = Offset(size.width * 0.50f, size.height * 0.43f),
            width = s * 0.72f,
            topColor = palette.stormCloudTop,
            bottomColor = palette.stormCloudBottom,
            outlineColor = palette.cloudOutline
        )
    }

    drawRainStreaks(
        palette = palette,
        cycle = phases.fastCycle,
        dropCount = dropCount,
        speedMultiplier = speedMultiplier,
        strokeWidth = s * strokeFactor,
        alpha = dropAlpha
    )
}

private fun DrawScope.drawRainStreaks(
    palette: IconPalette,
    cycle: Float,
    dropCount: Int,
    speedMultiplier: Float,
    strokeWidth: Float,
    alpha: Float
) {
    val s = size.minDimension
    val startY = size.height * 0.56f
    val travelY = size.height * 0.34f
    val streakLen = s * 0.14f
    val slantX = -s * 0.045f

    for (i in 0 until dropCount) {
        val xRatio = 0.28f + (0.44f * i / (dropCount - 1).coerceAtLeast(1))
        val progress = ((cycle * speedMultiplier) + (i.toFloat() / dropCount)) % 1.0f
        val headY = startY + progress * travelY
        val headX = size.width * xRatio - progress * s * 0.04f
        val fadeAlpha = alpha * (1f - (progress * 0.45f))

        drawLine(
            color = palette.rainColor.copy(alpha = fadeAlpha),
            start = Offset(headX, headY),
            end = Offset(headX + slantX, headY + streakLen),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnow(palette: IconPalette, phases: AnimationPhases) {
    val s = size.minDimension
    drawCloudShape(
        anchor = Offset(size.width * 0.50f, size.height * 0.42f),
        width = s * 0.70f,
        topColor = palette.backCloudTop,
        bottomColor = palette.backCloudBottom,
        outlineColor = palette.cloudOutline
    )

    val flakeXs = listOf(0.27f, 0.39f, 0.51f, 0.63f, 0.74f)
    val startY = size.height * 0.56f
    val travelY = size.height * 0.35f
    val flakeRadius = s * 0.048f

    flakeXs.forEachIndexed { index, xRatio ->
        val progress = (phases.slowCycle + index * 0.21f) % 1.0f
        val sway = sin((progress * 2f * PI + index).toDouble()).toFloat() * s * 0.035f
        val cx = size.width * xRatio + sway
        val cy = startY + progress * travelY
        val alpha = 0.95f * (1f - progress * 0.35f)

        drawSnowflake(
            center = Offset(cx, cy),
            radius = flakeRadius,
            rotationDeg = progress * 180f,
            color = palette.snowColor.copy(alpha = alpha),
            strokeWidth = s * 0.022f
        )
    }
}

private fun DrawScope.drawThunderstorm(
    palette: IconPalette,
    phases: AnimationPhases,
    animate: Boolean
) {
    val s = size.minDimension
    val drift = sin(phases.cloudDrift) * s * 0.02f

    translate(left = drift) {
        drawCloudShape(
            anchor = Offset(size.width * 0.50f, size.height * 0.40f),
            width = s * 0.74f,
            topColor = palette.stormCloudTop,
            bottomColor = palette.stormCloudBottom,
            outlineColor = palette.cloudOutline
        )
    }

    drawRainStreaks(
        palette = palette,
        cycle = phases.fastCycle,
        dropCount = 4,
        speedMultiplier = 1.25f,
        strokeWidth = s * 0.038f,
        alpha = 0.78f
    )

    val flashAlpha = if (!animate) {
        1.0f
    } else {
        val t = phases.slowCycle
        when {
            t in 0.14f..0.22f -> 1.0f
            t in 0.26f..0.33f -> 0.85f
            else -> 0.18f
        }
    }

    val boltPath = Path().apply {
        moveTo(size.width * 0.53f, size.height * 0.46f)
        lineTo(size.width * 0.42f, size.height * 0.66f)
        lineTo(size.width * 0.51f, size.height * 0.66f)
        lineTo(size.width * 0.45f, size.height * 0.89f)
        lineTo(size.width * 0.61f, size.height * 0.60f)
        lineTo(size.width * 0.52f, size.height * 0.60f)
        close()
    }

    drawPath(
        path = boltPath,
        color = palette.lightningOuter.copy(alpha = flashAlpha)
    )
    drawPath(
        path = boltPath,
        color = palette.lightningCore.copy(alpha = flashAlpha * 0.7f),
        style = Stroke(width = s * 0.022f, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawCrescentMoon(center: Offset, radius: Float, palette: IconPalette) {
    val outer = Path().apply {
        addOval(Rect(center = center, radius = radius))
    }
    val cutout = Path().apply {
        addOval(
            Rect(
                center = Offset(center.x + radius * 0.42f, center.y - radius * 0.30f),
                radius = radius * 0.84f
            )
        )
    }
    val crescent = Path().apply {
        op(outer, cutout, PathOperation.Difference)
    }

    drawPath(
        path = crescent,
        brush = Brush.linearGradient(
            colors = listOf(palette.moonStart, palette.moonEnd),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        )
    )
}

private fun DrawScope.drawFourPointStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.26f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawSnowflake(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color,
    strokeWidth: Float
) {
    rotate(degrees = rotationDeg, pivot = center) {
        for (i in 0 until 3) {
            val angleRad = (i * 60.0) * (PI / 180.0)
            val dx = (cos(angleRad) * radius).toFloat()
            val dy = (sin(angleRad) * radius).toFloat()
            drawLine(
                color = color,
                start = Offset(center.x - dx, center.y - dy),
                end = Offset(center.x + dx, center.y + dy),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawCloudShape(
    anchor: Offset,
    width: Float,
    topColor: Color,
    bottomColor: Color,
    outlineColor: Color
) {
    val h = width * 0.52f
    val left = anchor.x - width * 0.5f
    val top = anchor.y - h * 0.5f
    val baseBottom = top + h
    val leftRadius = h * 0.34f
    val rightRadius = h * 0.30f

    val leftLobe = Path().apply {
        addOval(
            Rect(
                center = Offset(left + width * 0.23f, baseBottom - leftRadius),
                radius = leftRadius
            )
        )
    }
    val centerLobe = Path().apply {
        addOval(
            Rect(
                center = Offset(left + width * 0.48f, top + h * 0.36f),
                radius = h * 0.40f
            )
        )
    }
    val rightLobe = Path().apply {
        addOval(
            Rect(
                center = Offset(left + width * 0.75f, baseBottom - rightRadius),
                radius = rightRadius
            )
        )
    }
    val baseBar = Path().apply {
        addRect(
            Rect(
                left = left + width * 0.23f,
                top = baseBottom - leftRadius * 1.45f,
                right = left + width * 0.75f,
                bottom = baseBottom
            )
        )
    }

    val cloudPath = Path().apply {
        op(leftLobe, centerLobe, PathOperation.Union)
        op(this, rightLobe, PathOperation.Union)
        op(this, baseBar, PathOperation.Union)
    }

    drawPath(
        path = cloudPath,
        brush = Brush.linearGradient(
            colors = listOf(topColor, bottomColor),
            start = Offset(anchor.x, top),
            end = Offset(anchor.x, top + h)
        )
    )
    drawPath(
        path = cloudPath,
        color = outlineColor,
        style = Stroke(width = width * 0.018f, join = StrokeJoin.Round)
    )
}
