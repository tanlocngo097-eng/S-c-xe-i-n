package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.i18n.appStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private object SplashLuxuryPalette {
    val DeepObsidian = Color(0xFF070E12)
    val SlateBackdrop = Color(0xFF0E181D)
    val LogoTealCenter = Color(0xFF1A2A30)
    val AmbientTealGlow = Color(0xFF0E3D45)
    val NeonCyan = Color(0xFF18F0DC)
    val ElectricAqua = Color(0xFF66FFF4)
    val PureFlare = Color(0xFFE6FFFF)
    val LuxuryTitle = Color(0xFFF1FBF9)
    val LuxurySubtitle = Color(0xFF96BFC4)
}

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier
) {
    val s = appStrings

    val logoReveal = remember { Animatable(0f) }
    val cableSurge = remember { Animatable(0f) }
    val headlightIgnite = remember { Animatable(0f) }
    val headlightSettle = remember { Animatable(0f) }
    val luxuryZoom = remember { Animatable(0.90f) }
    val titleReveal = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        launch {
            luxuryZoom.animateTo(
                targetValue = 1.045f,
                animationSpec = tween(
                    durationMillis = 2750,
                    easing = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)
                )
            )
        }
        launch {
            delay(200L)
            cableSurge.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1120,
                    easing = CubicBezierEasing(0.35f, 0.0f, 0.18f, 1f)
                )
            )
        }
        launch {
            delay(1180L)
            headlightIgnite.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
            )
            headlightSettle.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, easing = LinearEasing)
            )
        }
        launch {
            delay(850L)
            titleReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SplashLuxuryPalette.DeepObsidian,
                        SplashLuxuryPalette.SlateBackdrop,
                        SplashLuxuryPalette.DeepObsidian
                    )
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        val minDimension = if (maxWidth < maxHeight) maxWidth else maxHeight
        val logoSize = (minDimension * 0.72f).coerceIn(220.dp, 360.dp)

        // Full-bleed atmospheric VinFast-inspired studio spotlight backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.44f)
            val studioRadius = size.minDimension * 0.78f
            val ambientBoost = 0.35f + 0.45f * logoReveal.value + 0.20f * headlightIgnite.value

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SplashLuxuryPalette.LogoTealCenter.copy(alpha = 0.92f),
                        SplashLuxuryPalette.AmbientTealGlow.copy(alpha = 0.28f * ambientBoost),
                        Color.Transparent
                    ),
                    center = center,
                    radius = studioRadius
                ),
                center = center,
                radius = studioRadius
            )

            // Subtle luxury horizon floor reflection beneath the scooter
            val floorCenter = Offset(size.width * 0.5f, size.height * 0.64f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SplashLuxuryPalette.NeonCyan.copy(
                            alpha = 0.10f * (0.3f + 0.7f * headlightIgnite.value)
                        ),
                        Color.Transparent
                    ),
                    center = floorCenter,
                    radius = size.minDimension * 0.45f
                ),
                center = floorCenter,
                radius = size.minDimension * 0.45f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(logoSize)
                    .scale(luxuryZoom.value)
                    .alpha(logoReveal.value),
                contentAlignment = Alignment.Center
            ) {
                // Logo blended seamlessly into the dark backdrop with radial edge feathering
                Image(
                    painter = painterResource(id = R.drawable.img_splash_logo),
                    contentDescription = s.splashLogoDesc,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.radialGradient(
                                    0.0f to Color.Black,
                                    0.64f to Color.Black,
                                    0.86f to Color.Black.copy(alpha = 0.48f),
                                    1.0f to Color.Transparent
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                )

                // Precision neon cable surge + circular headlight ignition overlay
                val cablePath = remember { Path() }
                val cableMeasure = remember { PathMeasure() }
                val activeSegment = remember { Path() }
                val trailSegment = remember { Path() }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Build charging cord Bezier path calibrated to img_splash_logo
                    cablePath.reset()
                    cablePath.moveTo(0.230f * w, 0.404f * h)
                    cablePath.cubicTo(
                        0.230f * w, 0.520f * h,
                        0.228f * w, 0.625f * h,
                        0.258f * w, 0.710f * h
                    )
                    cablePath.cubicTo(
                        0.292f * w, 0.790f * h,
                        0.405f * w, 0.818f * h,
                        0.505f * w, 0.805f * h
                    )
                    cablePath.cubicTo(
                        0.556f * w, 0.798f * h,
                        0.562f * w, 0.752f * h,
                        0.546f * w, 0.678f * h
                    )
                    cablePath.cubicTo(
                        0.534f * w, 0.618f * h,
                        0.515f * w, 0.562f * h,
                        0.496f * w, 0.518f * h
                    )

                    cableMeasure.setPath(cablePath, forceClosed = false)
                    val totalLen = cableMeasure.length
                    val p = cableSurge.value.coerceIn(0f, 1f)

                    // Wall charger status LED activation
                    if (p > 0.01f) {
                        val chargerLedCenter = Offset(0.242f * w, 0.332f * h)
                        val ledPulseAlpha = (0.35f + 0.55f * (1f - p * 0.4f)).coerceIn(0f, 1f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashLuxuryPalette.PureFlare.copy(alpha = ledPulseAlpha),
                                    SplashLuxuryPalette.NeonCyan.copy(alpha = ledPulseAlpha * 0.45f),
                                    Color.Transparent
                                ),
                                center = chargerLedCenter,
                                radius = w * 0.055f
                            ),
                            center = chargerLedCenter,
                            radius = w * 0.055f,
                            blendMode = BlendMode.Screen
                        )
                    }

                    // Energized neon light traveling along the charging cord
                    if (p > 0f && totalLen > 0f) {
                        val headDist = totalLen * p
                        val beamLength = totalLen * 0.36f
                        val beamStart = (headDist - beamLength).coerceAtLeast(0f)

                        // Soft persistent energized cord after pulse passes
                        trailSegment.reset()
                        cableMeasure.getSegment(0f, headDist, trailSegment, startWithMoveTo = true)
                        val cablePersistenceAlpha = (1f - headlightSettle.value * 0.45f).coerceIn(0.35f, 1f)
                        drawPath(
                            path = trailSegment,
                            color = SplashLuxuryPalette.NeonCyan.copy(alpha = 0.24f * cablePersistenceAlpha),
                            style = Stroke(
                                width = w * 0.014f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            ),
                            blendMode = BlendMode.Screen
                        )

                        // High-intensity neon pulse beam
                        if (p < 0.995f) {
                            activeSegment.reset()
                            cableMeasure.getSegment(
                                startDistance = beamStart,
                                stopDistance = headDist,
                                destination = activeSegment,
                                startWithMoveTo = true
                            )
                            val beamFade = if (p > 0.88f) ((1f - p) / 0.12f).coerceIn(0f, 1f) else 1f

                            // Outer neon aura
                            drawPath(
                                path = activeSegment,
                                color = SplashLuxuryPalette.NeonCyan.copy(alpha = 0.48f * beamFade),
                                style = Stroke(
                                    width = w * 0.028f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                ),
                                blendMode = BlendMode.Screen
                            )
                            // Mid electric cyan core
                            drawPath(
                                path = activeSegment,
                                color = SplashLuxuryPalette.ElectricAqua.copy(alpha = 0.88f * beamFade),
                                style = Stroke(
                                    width = w * 0.013f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                ),
                                blendMode = BlendMode.Screen
                            )
                            // Inner white-hot filament
                            drawPath(
                                path = activeSegment,
                                color = SplashLuxuryPalette.PureFlare.copy(alpha = 0.95f * beamFade),
                                style = Stroke(
                                    width = w * 0.0055f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                ),
                                blendMode = BlendMode.Screen
                            )

                            // Leading comet flare
                            val headPos = cableMeasure.getPosition(headDist)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        SplashLuxuryPalette.PureFlare.copy(alpha = 0.95f * beamFade),
                                        SplashLuxuryPalette.NeonCyan.copy(alpha = 0.55f * beamFade),
                                        Color.Transparent
                                    ),
                                    center = headPos,
                                    radius = w * 0.048f
                                ),
                                center = headPos,
                                radius = w * 0.048f,
                                blendMode = BlendMode.Screen
                            )
                        }
                    }

                    // Headlight ring ignition burst + luxury steady halo
                    val ignite = headlightIgnite.value
                    val settle = headlightSettle.value
                    if (ignite > 0f) {
                        val headlightCenter = Offset(0.445f * w, 0.340f * h)
                        val baseRingRadius = 0.036f * w

                        // Peak bloom during ignition, settling gracefully into steady luminous halo
                        val bloomStrength = (ignite * (1f - settle * 0.42f)).coerceIn(0f, 1f)

                        // Soft radial headlight aura
                        val bloomRadius = w * (0.11f + 0.08f * ignite)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashLuxuryPalette.PureFlare.copy(alpha = 0.65f * bloomStrength),
                                    SplashLuxuryPalette.NeonCyan.copy(alpha = 0.42f * bloomStrength),
                                    Color.Transparent
                                ),
                                center = headlightCenter,
                                radius = bloomRadius
                            ),
                            center = headlightCenter,
                            radius = bloomRadius,
                            blendMode = BlendMode.Screen
                        )

                        // Expanding subtle luxury shockwave ring
                        if (settle < 0.98f) {
                            val waveProgress = (ignite * 0.55f + settle * 0.45f).coerceIn(0f, 1f)
                            val waveAlpha = ((1f - waveProgress) * 0.52f).coerceIn(0f, 1f)
                            drawCircle(
                                color = SplashLuxuryPalette.ElectricAqua.copy(alpha = waveAlpha),
                                radius = baseRingRadius * (1.0f + 2.4f * waveProgress),
                                center = headlightCenter,
                                style = Stroke(width = w * 0.005f),
                                blendMode = BlendMode.Screen
                            )
                        }

                        // Glowing circular halo headlight rim
                        drawCircle(
                            color = SplashLuxuryPalette.PureFlare.copy(alpha = 0.85f * bloomStrength),
                            radius = baseRingRadius,
                            center = headlightCenter,
                            style = Stroke(width = w * 0.011f),
                            blendMode = BlendMode.Screen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // VinFast-inspired luxury brand title + neon accent line reveal
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(titleReveal.value)
                    .graphicsLayer {
                        translationY = (1f - titleReveal.value) * 18f
                    }
            ) {
                Text(
                    text = s.appName.uppercase(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        letterSpacing = 3.2.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = SplashLuxuryPalette.LuxuryTitle,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .width((120.dp * titleReveal.value.coerceAtLeast(0.05f)))
                        .height(2.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    SplashLuxuryPalette.NeonCyan,
                                    SplashLuxuryPalette.PureFlare,
                                    SplashLuxuryPalette.NeonCyan,
                                    Color.Transparent
                                )
                            )
                        )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = s.splashTagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SplashLuxuryPalette.LuxurySubtitle,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
