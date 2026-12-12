package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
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
    val DeepVoid = Color(0xFF04080B)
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

private class CachedCableGeometry {
    var cachedW: Float = -1f
    var cachedH: Float = -1f
    val path: Path = Path()
    val measure: PathMeasure = PathMeasure()
    var totalLen: Float = 0f

    fun ensureForSize(w: Float, h: Float) {
        if (cachedW == w && cachedH == h) return
        cachedW = w
        cachedH = h
        path.reset()
        path.moveTo(0.230f * w, 0.404f * h)
        path.cubicTo(
            0.230f * w, 0.520f * h,
            0.228f * w, 0.625f * h,
            0.258f * w, 0.710f * h
        )
        path.cubicTo(
            0.292f * w, 0.790f * h,
            0.405f * w, 0.818f * h,
            0.505f * w, 0.805f * h
        )
        path.cubicTo(
            0.556f * w, 0.798f * h,
            0.562f * w, 0.752f * h,
            0.546f * w, 0.678f * h
        )
        path.cubicTo(
            0.534f * w, 0.618f * h,
            0.515f * w, 0.562f * h,
            0.496f * w, 0.518f * h
        )
        measure.setPath(path, forceClosed = false)
        totalLen = measure.length
    }
}

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier
) {
    val s = appStrings

    // Stage 1 (0..320ms): Pure dark void
    // Stage 2 (320..1120ms): Headlight gently wakes and illuminates the dark space
    // Stage 3 (900..1850ms): Scooter fades in, zooms gently, and locks firmly in place
    // Stage 4 (1920..3650ms): Electric surge travels up cable into scooter -> scooter lights up + headlight flares
    val headlightWake = remember { Animatable(0f) }
    val scooterReveal = remember { Animatable(0f) }
    val scooterScale = remember { Animatable(0.955f) }
    val titleReveal = remember { Animatable(0f) }
    val cableSurge = remember { Animatable(0f) }
    val chargeFlare = remember { Animatable(0f) }

    val smoothEaseOut = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val cableFlowEase = remember { CubicBezierEasing(0.32f, 0.06f, 0.22f, 1f) }

    LaunchedEffect(Unit) {
        // Stage 2: Headlight slowly brightens in darkness
        launch {
            delay(320L)
            headlightWake.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        }

        // Stage 3: Scooter emerges behind the lit headlight and settles completely before charging begins
        launch {
            delay(920L)
            launch {
                scooterReveal.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 900, easing = smoothEaseOut)
                )
            }
            launch {
                scooterScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 920, easing = smoothEaseOut)
                )
            }
            launch {
                delay(240L)
                titleReveal.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
                )
            }
        }

        // Stage 4a: Once scooter is settled, electric pulse surges through the charging cable
        launch {
            delay(1920L)
            cableSurge.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1220, easing = cableFlowEase)
            )
        }

        // Stage 4b: As power arrives at the scooter, the chassis illuminates and headlight flares bright
        launch {
            delay(3020L)
            chargeFlare.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 640, easing = FastOutSlowInEasing)
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SplashLuxuryPalette.DeepVoid,
                        SplashLuxuryPalette.DeepObsidian,
                        SplashLuxuryPalette.DeepVoid
                    )
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        val minDimension = if (maxWidth < maxHeight) maxWidth else maxHeight
        val logoSize = (minDimension * 0.72f).coerceIn(220.dp, 360.dp)

        // Full-bleed studio spotlight backdrop driven smoothly by reveal + charge flare
        Canvas(modifier = Modifier.fillMaxSize()) {
            val wake = headlightWake.value
            val reveal = scooterReveal.value
            val flare = chargeFlare.value

            val center = Offset(size.width * 0.5f, size.height * 0.44f)
            val studioRadius = size.minDimension * 0.78f

            // Subtle dark-stage rim tint as scooter enters, expanding when energized
            if (reveal > 0.01f || flare > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplashLuxuryPalette.LogoTealCenter.copy(alpha = (0.88f * reveal + 0.10f * flare).coerceIn(0f, 1f)),
                            SplashLuxuryPalette.AmbientTealGlow.copy(alpha = (0.22f * reveal + 0.24f * flare).coerceIn(0f, 0.55f)),
                            Color.Transparent
                        ),
                        center = center,
                        radius = studioRadius
                    ),
                    center = center,
                    radius = studioRadius
                )
            }

            // Ambient floor reflection growing from headlight wake -> full charge glow
            val floorAlpha = (0.04f * wake + 0.08f * reveal + 0.14f * flare).coerceIn(0f, 0.30f)
            if (floorAlpha > 0.005f) {
                val floorCenter = Offset(size.width * 0.5f, size.height * 0.64f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplashLuxuryPalette.NeonCyan.copy(alpha = floorAlpha),
                            Color.Transparent
                        ),
                        center = floorCenter,
                        radius = size.minDimension * 0.46f
                    ),
                    center = floorCenter,
                    radius = size.minDimension * 0.46f
                )
            }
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
                    .graphicsLayer {
                        val z = scooterScale.value
                        scaleX = z
                        scaleY = z
                    },
                contentAlignment = Alignment.Center
            ) {
                // Scooter & charger artwork reveals smoothly and brightens on charge completion
                val reveal = scooterReveal.value
                val flare = chargeFlare.value
                val brightnessGain = 1f + 0.16f * flare
                val brightnessOffset = 14f * flare
                val imageColorFilter = remember(flare) {
                    if (flare <= 0.01f) null
                    else ColorFilter.colorMatrix(
                        ColorMatrix(
                            floatArrayOf(
                                brightnessGain, 0f, 0f, 0f, brightnessOffset,
                                0f, brightnessGain, 0f, 0f, brightnessOffset * 1.15f,
                                0f, 0f, brightnessGain, 0f, brightnessOffset * 1.2f,
                                0f, 0f, 0f, 1f, 0f
                            )
                        )
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.img_splash_logo),
                    contentDescription = s.splashLogoDesc,
                    contentScale = ContentScale.Fit,
                    colorFilter = imageColorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = reveal
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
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

                val cachedGeometry = remember { CachedCableGeometry() }
                val activeSegment = remember { Path() }
                val trailSegment = remember { Path() }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    cachedGeometry.ensureForSize(w, h)
                    val totalLen = cachedGeometry.totalLen
                    val cableMeasure = cachedGeometry.measure

                    val wake = headlightWake.value.coerceIn(0f, 1f)
                    val p = cableSurge.value.coerceIn(0f, 1f)
                    val flareVal = chargeFlare.value.coerceIn(0f, 1f)

                    // 1. Headlight wake in darkness (Stage 2) + high-beam charge flare (Stage 4)
                    if (wake > 0f) {
                        val headlightCenter = Offset(0.445f * w, 0.340f * h)
                        val baseRingRadius = 0.036f * w

                        // Soft atmospheric halo in darkness that expands sharply when charged
                        val haloRadius = w * (0.085f + 0.055f * wake + 0.11f * flareVal)
                        val haloCenterAlpha = (0.38f * wake + 0.52f * flareVal).coerceIn(0f, 0.92f)
                        val haloEdgeAlpha = (0.22f * wake + 0.34f * flareVal).coerceIn(0f, 0.65f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashLuxuryPalette.PureFlare.copy(alpha = haloCenterAlpha),
                                    SplashLuxuryPalette.NeonCyan.copy(alpha = haloEdgeAlpha),
                                    Color.Transparent
                                ),
                                center = headlightCenter,
                                radius = haloRadius
                            ),
                            center = headlightCenter,
                            radius = haloRadius,
                            blendMode = BlendMode.Screen
                        )

                        // Expanding pulse shockwave when the charging surge hits the scooter
                        if (flareVal in 0.01f..0.98f) {
                            val waveAlpha = ((1f - flareVal) * 0.58f).coerceIn(0f, 1f)
                            drawCircle(
                                color = SplashLuxuryPalette.ElectricAqua.copy(alpha = waveAlpha),
                                radius = baseRingRadius * (1.0f + 2.6f * flareVal),
                                center = headlightCenter,
                                style = Stroke(width = w * 0.005f),
                                blendMode = BlendMode.Screen
                            )
                        }

                        // Crisp LED headlight ring (dims softly as scooter appears, then blazes on flare)
                        val ringAlpha = (0.85f * wake * (1f - 0.25f * scooterReveal.value) + 0.40f * flareVal)
                            .coerceIn(0f, 1f)
                        drawCircle(
                            color = SplashLuxuryPalette.PureFlare.copy(alpha = ringAlpha),
                            radius = baseRingRadius,
                            center = headlightCenter,
                            style = Stroke(width = w * (0.008f + 0.004f * flareVal)),
                            blendMode = BlendMode.Screen
                        )
                    }

                    // 2. Wall charger LED activation & electric cable surge (Stage 4a)
                    if (p > 0.01f) {
                        val chargerLedCenter = Offset(0.242f * w, 0.332f * h)
                        val ledPulseAlpha = (0.45f + 0.50f * flareVal.coerceAtLeast(1f - p * 0.3f)).coerceIn(0f, 1f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashLuxuryPalette.PureFlare.copy(alpha = ledPulseAlpha),
                                    SplashLuxuryPalette.NeonCyan.copy(alpha = ledPulseAlpha * 0.50f),
                                    Color.Transparent
                                ),
                                center = chargerLedCenter,
                                radius = w * 0.058f
                            ),
                            center = chargerLedCenter,
                            radius = w * 0.058f,
                            blendMode = BlendMode.Screen
                        )
                    }

                    if (p > 0f && totalLen > 0f) {
                        val headDist = totalLen * p
                        val beamLength = totalLen * 0.36f
                        val beamStart = (headDist - beamLength).coerceAtLeast(0f)

                        trailSegment.reset()
                        cableMeasure.getSegment(0f, headDist, trailSegment, startWithMoveTo = true)
                        val cablePersistenceAlpha = (0.85f + 0.15f * flareVal).coerceIn(0.45f, 1f)
                        drawPath(
                            path = trailSegment,
                            color = SplashLuxuryPalette.NeonCyan.copy(alpha = 0.36f * cablePersistenceAlpha),
                            style = Stroke(
                                width = w * 0.016f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            ),
                            blendMode = BlendMode.Screen
                        )

                        if (p < 0.995f) {
                            activeSegment.reset()
                            cableMeasure.getSegment(
                                startDistance = beamStart,
                                stopDistance = headDist,
                                destination = activeSegment,
                                startWithMoveTo = true
                            )
                            val beamFade = if (p > 0.88f) ((1f - p) / 0.12f).coerceIn(0f, 1f) else 1f

                            drawPath(
                                path = activeSegment,
                                color = SplashLuxuryPalette.NeonCyan.copy(alpha = 0.50f * beamFade),
                                style = Stroke(
                                    width = w * 0.028f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                ),
                                blendMode = BlendMode.Screen
                            )
                            drawPath(
                                path = activeSegment,
                                color = SplashLuxuryPalette.ElectricAqua.copy(alpha = 0.90f * beamFade),
                                style = Stroke(
                                    width = w * 0.013f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                ),
                                blendMode = BlendMode.Screen
                            )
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

                    // 3. Scooter chassis illumination bloom when electric current reaches the bike
                    if (flareVal > 0.01f) {
                        val chassisCenter = Offset(0.50f * w, 0.55f * h)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashLuxuryPalette.ElectricAqua.copy(alpha = 0.24f * flareVal),
                                    SplashLuxuryPalette.NeonCyan.copy(alpha = 0.14f * flareVal),
                                    Color.Transparent
                                ),
                                center = chassisCenter,
                                radius = w * 0.34f
                            ),
                            center = chassisCenter,
                            radius = w * 0.34f,
                            blendMode = BlendMode.Screen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // GPU-only animation for title reveal so zero layout pass happens per frame
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val t = titleReveal.value
                        alpha = t
                        translationY = (1f - t) * 18f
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
                        .width(120.dp)
                        .height(2.dp)
                        .graphicsLayer {
                            scaleX = titleReveal.value.coerceAtLeast(0.02f)
                        }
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
