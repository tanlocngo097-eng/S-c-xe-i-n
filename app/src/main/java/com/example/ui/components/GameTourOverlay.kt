package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.alarm.TourVoicePlayer
import com.example.data.AppLanguage
import com.example.ui.i18n.appStrings
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class TourTargetId {
    NAV_ESTIMATE,
    ESTIMATE_SCOOTER_CARD,
    ESTIMATE_BATTERY_RANGE,
    ESTIMATE_HERO_ACTION,
    NAV_TIMER,
    TIMER_CONTROLS_AREA,
    NAV_SETTINGS,
    SETTINGS_APPEARANCE,
    SETTINGS_TEXT_FONT,
    SETTINGS_VEHICLE_PROFILE,
    SETTINGS_BGM_ROW,
    SETTINGS_SOUND_SECTION,
    SETTINGS_LOGOUT_ROW
}

enum class TourStepKind {
    INTRO,
    TARGET,
    OUTRO
}

@Immutable
data class GameTourStepSpec(
    val stepIndex: Int,
    val targetId: TourTargetId?,
    val requiredRoute: String,
    val scrollIndex: Int? = null,
    val isNavStep: Boolean = false,
    val kind: TourStepKind = TourStepKind.TARGET
)

@Stable
class TourGuideController {
    val targetBounds = mutableStateMapOf<TourTargetId, Rect>()
    var activeStepIndex by mutableIntStateOf(0)
    var stepInteracted by mutableStateOf(false)

    fun registerTarget(id: TourTargetId, rect: Rect) {
        if (rect.width <= 0f || rect.height <= 0f) return
        val existing = targetBounds[id]
        if (existing == null ||
            abs(existing.left - rect.left) > 1.5f ||
            abs(existing.top - rect.top) > 1.5f ||
            abs(existing.right - rect.right) > 1.5f ||
            abs(existing.bottom - rect.bottom) > 1.5f
        ) {
            targetBounds[id] = rect
        }
    }

    fun markInteracted() {
        stepInteracted = true
    }

    fun resetToStart() {
        activeStepIndex = 0
        stepInteracted = false
    }

    fun goToStep(index: Int) {
        activeStepIndex = index
        stepInteracted = false
    }
}

val LocalTourGuideController = staticCompositionLocalOf<TourGuideController?> { null }

@Composable
fun Modifier.tourTarget(id: TourTargetId): Modifier {
    val controller = LocalTourGuideController.current
    return if (controller == null) {
        this
    } else {
        this.onGloballyPositioned { coords ->
            if (coords.isAttached) {
                controller.registerTarget(id, coords.boundsInRoot())
            }
        }
    }
}

@Composable
fun ProvideTourGuideController(
    controller: TourGuideController,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalTourGuideController provides controller) {
        content()
    }
}

@Composable
fun GameTourOverlay(
    controller: TourGuideController,
    steps: List<GameTourStepSpec>,
    isTemporarilyHidden: Boolean,
    isAudioSuppressed: Boolean = false,
    onStepNavigate: (String) -> Unit,
    onFinishTour: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val currentIndex = controller.activeStepIndex.coerceIn(0, steps.lastIndex)
    val currentSpec = steps[currentIndex]

    val totalTargetSteps = remember(steps) {
        steps.count { it.kind == TourStepKind.TARGET }.coerceAtLeast(1)
    }
    val targetStepNumber = remember(steps, currentIndex) {
        steps.take(currentIndex + 1).count { it.kind == TourStepKind.TARGET }.coerceAtLeast(1)
    }
    val stepText = s.gameTourSteps.getOrNull(targetStepNumber - 1) ?: s.gameTourSteps.last()

    var isVoiceMuted by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            TourVoicePlayer.stop()
        }
    }

    // Audio playback depends ONLY on currentIndex, audio suppression (splash/alarm), mute toggle, and language.
    // Opening CatalogScreen ("Đổi xe") or interacting with controls sets isTemporarilyHidden=true visually
    // WITHOUT interrupting or restarting the current step's voiceover!
    val canPlayVoice = !isAudioSuppressed && !isVoiceMuted && s.language == AppLanguage.VI
    LaunchedEffect(currentIndex, canPlayVoice) {
        if (canPlayVoice) {
            TourVoicePlayer.playIndex(
                context = context,
                tourIndex = currentIndex
            )
        } else {
            TourVoicePlayer.stop()
        }
    }

    var overlayRootInRoot by remember { mutableStateOf(Offset.Zero) }
    val outsideTapPulse = remember { Animatable(0f) }

    val rawTarget = currentSpec.targetId?.let { controller.targetBounds[it] }
    val targetInLocal = remember(rawTarget, overlayRootInRoot) {
        rawTarget?.translate(-overlayRootInRoot.x, -overlayRootInRoot.y)
    }

    val paddingPx = with(density) {
        if (currentSpec.isNavStep) 6.dp.toPx() else 8.dp.toPx()
    }
    val cornerRadiusPx = with(density) {
        if (currentSpec.isNavStep) 20.dp.toPx() else 22.dp.toPx()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "tour_spotlight_pulse")
    val pulseFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_fraction"
    )
    val handBobDp by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hand_bob"
    )

    AnimatedVisibility(
        visible = !isTemporarilyHidden,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(180)),
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    overlayRootInRoot = coords.positionInRoot()
                }
            }
            .testTag("game_tour_overlay")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val containerWidthPx = with(density) { maxWidth.toPx() }
            val containerHeightPx = with(density) { maxHeight.toPx() }

            val fallbackRect = remember(containerWidthPx, containerHeightPx) {
                Rect(
                    left = containerWidthPx * 0.1f,
                    top = containerHeightPx * 0.35f,
                    right = containerWidthPx * 0.9f,
                    bottom = containerHeightPx * 0.55f
                )
            }

            val desiredRect = remember(targetInLocal, paddingPx, containerWidthPx, containerHeightPx) {
                val r = targetInLocal ?: fallbackRect
                Rect(
                    left = (r.left - paddingPx).coerceIn(0f, containerWidthPx),
                    top = (r.top - paddingPx).coerceIn(0f, containerHeightPx),
                    right = (r.right + paddingPx).coerceIn(0f, containerWidthPx),
                    bottom = (r.bottom + paddingPx).coerceIn(0f, containerHeightPx)
                )
            }

            val animLeft by animateFloatAsState(
                targetValue = desiredRect.left,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "spot_left"
            )
            val animTop by animateFloatAsState(
                targetValue = desiredRect.top,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "spot_top"
            )
            val animRight by animateFloatAsState(
                targetValue = desiredRect.right,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "spot_right"
            )
            val animBottom by animateFloatAsState(
                targetValue = desiredRect.bottom,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "spot_bottom"
            )

            val cutoutRect = Rect(
                left = animLeft.coerceIn(0f, containerWidthPx),
                top = animTop.coerceIn(0f, containerHeightPx),
                right = animRight.coerceIn(animLeft, containerWidthPx),
                bottom = animBottom.coerceIn(animTop, containerHeightPx)
            )
            val absorbOutsideTouch: () -> Unit = {
                scope.launch {
                    outsideTapPulse.snapTo(1f)
                    outsideTapPulse.animateTo(0f, tween(340))
                }
            }

            if (currentSpec.kind == TourStepKind.INTRO || currentSpec.kind == TourStepKind.OUTRO) {
                // Full-screen dim backdrop + centered Welcome / Completion card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xC8061014))
                )
                TouchBlockerBox(
                    onTapBlocked = absorbOutsideTouch,
                    modifier = Modifier.fillMaxSize()
                )

                val isIntro = currentSpec.kind == TourStepKind.INTRO
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 12.dp,
                        shadowElevation = 18.dp,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .testTag(if (isIntro) "tour_intro_card" else "tour_outro_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = if (isIntro) s.tourIntroBadge else s.tourOutroBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (s.language == AppLanguage.VI) {
                                        IconButton(
                                            onClick = { isVoiceMuted = !isVoiceMuted },
                                            modifier = Modifier
                                                .size(40.dp)
                                                .testTag("tour_voice_toggle_button")
                                        ) {
                                            Icon(
                                                imageVector = if (!isVoiceMuted) {
                                                    Icons.AutoMirrored.Filled.VolumeUp
                                                } else {
                                                    Icons.AutoMirrored.Filled.VolumeOff
                                                },
                                                contentDescription = if (!isVoiceMuted) {
                                                    s.tourVoiceToggleDesc
                                                } else {
                                                    s.tourVoiceMutedDesc
                                                },
                                                tint = if (!isVoiceMuted) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    if (isIntro) {
                                        TextButton(
                                            onClick = onFinishTour,
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.testTag("tour_skip_button")
                                        ) {
                                            Text(
                                                text = s.tourSkip,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isIntro) {
                                            Icons.Filled.Explore
                                        } else {
                                            Icons.Filled.CheckCircle
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (isIntro) s.tourIntroTitle else s.tourOutroTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = if (isIntro) s.tourIntroDesc else s.tourOutroDesc,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isIntro && currentIndex > 0) {
                                    OutlinedButton(
                                        onClick = {
                                            val prev = (currentIndex - 1).coerceAtLeast(0)
                                            val prevSpec = steps[prev]
                                            onStepNavigate(prevSpec.requiredRoute)
                                            controller.goToStep(prev)
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("tour_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(s.tourBack)
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (isIntro) {
                                            val next = (currentIndex + 1).coerceAtMost(steps.lastIndex)
                                            val nextSpec = steps[next]
                                            onStepNavigate(nextSpec.requiredRoute)
                                            controller.goToStep(next)
                                        } else {
                                            onFinishTour()
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag(if (isIntro) "tour_start_button" else "tour_finish_button")
                                ) {
                                    Text(
                                        text = if (isIntro) s.tourIntroStartButton else s.tourFinish,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isIntro) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val hasValidTarget = targetInLocal != null && cutoutRect.width > 12f && cutoutRect.height > 12f
                val primaryColor = MaterialTheme.colorScheme.primary

                // 1. Visual Dim Scrim + Cutout + Glowing Spotlight Border (never intercepts touch)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                ) {
                    drawRect(color = Color(0xBD061014))

                    if (hasValidTarget) {
                        val holeSize = Size(cutoutRect.width, cutoutRect.height)
                        val topLeft = Offset(cutoutRect.left, cutoutRect.top)
                        val radius = CornerRadius(cornerRadiusPx, cornerRadiusPx)

                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = topLeft,
                            size = holeSize,
                            cornerRadius = radius,
                            blendMode = BlendMode.Clear
                        )

                        val extraPulse = outsideTapPulse.value * 5.dp.toPx()
                        val haloWidth = (8.dp + (4.dp * pulseFraction)).toPx() + extraPulse
                        drawRoundRect(
                            color = primaryColor.copy(alpha = 0.24f + 0.16f * pulseFraction),
                            topLeft = topLeft - Offset(extraPulse * 0.5f, extraPulse * 0.5f),
                            size = Size(holeSize.width + extraPulse, holeSize.height + extraPulse),
                            cornerRadius = radius,
                            style = Stroke(width = haloWidth)
                        )

                        drawRoundRect(
                            color = primaryColor.copy(alpha = 0.92f),
                            topLeft = topLeft,
                            size = holeSize,
                            cornerRadius = radius,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    }
                }

                // 2. Four surrounding touch-blocking regions so touches INSIDE cutout pass straight through!
                if (hasValidTarget) {
                    // Top blocker
                    TouchBlockerBox(
                        onTapBlocked = absorbOutsideTouch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(with(density) { cutoutRect.top.toDp() })
                    )
                    // Bottom blocker
                    TouchBlockerBox(
                        onTapBlocked = absorbOutsideTouch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(0, cutoutRect.bottom.roundToInt()) }
                            .height(with(density) { (containerHeightPx - cutoutRect.bottom).coerceAtLeast(0f).toDp() })
                    )
                    // Left blocker beside cutout
                    if (cutoutRect.left > 1f) {
                        TouchBlockerBox(
                            onTapBlocked = absorbOutsideTouch,
                            modifier = Modifier
                                .offset { IntOffset(0, cutoutRect.top.roundToInt()) }
                                .size(
                                    width = with(density) { cutoutRect.left.toDp() },
                                    height = with(density) { cutoutRect.height.toDp() }
                                )
                        )
                    }
                    // Right blocker beside cutout
                    if (containerWidthPx - cutoutRect.right > 1f) {
                        TouchBlockerBox(
                            onTapBlocked = absorbOutsideTouch,
                            modifier = Modifier
                                .offset { IntOffset(cutoutRect.right.roundToInt(), cutoutRect.top.roundToInt()) }
                                .size(
                                    width = with(density) { (containerWidthPx - cutoutRect.right).coerceAtLeast(0f).toDp() },
                                    height = with(density) { cutoutRect.height.toDp() }
                                )
                        )
                    }
                } else {
                    TouchBlockerBox(
                        onTapBlocked = absorbOutsideTouch,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 3. Animated pointing touch indicator right by the target cutout
                val spaceAbove = cutoutRect.top
                val spaceBelow = containerHeightPx - cutoutRect.bottom
                val placeCardAtTop = spaceAbove > spaceBelow

                if (hasValidTarget) {
                    val badgeSizePx = with(density) { 40.dp.toPx() }
                    val edgePadPx = with(density) { 16.dp.toPx() }
                    val vPadPx = with(density) { 12.dp.toPx() }
                    val gapPx = with(density) { 6.dp.toPx() }
                    val bobPx = with(density) { handBobDp.dp.toPx() }
                    val indicatorX = (cutoutRect.center.x - badgeSizePx / 2f)
                        .coerceIn(edgePadPx, containerWidthPx - badgeSizePx - edgePadPx)
                    val indicatorY = if (placeCardAtTop) {
                        // Positioned above the target: bob downward toward cutoutRect.top and rotate 180°
                        (cutoutRect.top - badgeSizePx - gapPx - with(density) { 7.dp.toPx() } + bobPx)
                            .coerceAtLeast(vPadPx)
                    } else {
                        // Positioned below the target: bob upward toward cutoutRect.bottom (default upward hand)
                        (cutoutRect.bottom + gapPx + with(density) { 7.dp.toPx() } - bobPx)
                            .coerceAtMost(containerHeightPx - badgeSizePx - vPadPx)
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .offset { IntOffset(indicatorX.roundToInt(), indicatorY.roundToInt()) }
                            .size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        rotationZ = if (placeCardAtTop) 180f else 0f
                                    }
                            )
                        }
                    }
                }

                // 4. Floating Game Quest Card positioned away from the spotlighted target
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = if (placeCardAtTop) Alignment.TopCenter else Alignment.BottomCenter
                ) {
                    val maxAvailableCardDp = with(density) {
                        val rawAvail = if (placeCardAtTop) {
                            (spaceAbove - 74.dp.toPx()).coerceAtLeast(190.dp.toPx())
                        } else {
                            (spaceBelow - 74.dp.toPx()).coerceAtLeast(190.dp.toPx())
                        }
                        rawAvail.toDp().coerceAtMost(320.dp)
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 10.dp,
                        shadowElevation = 14.dp,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .widthIn(max = 500.dp)
                            .fillMaxWidth()
                            .heightIn(max = maxAvailableCardDp)
                            .testTag("game_tour_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Top Quest Header: Step badge + Voice toggle + Skip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Explore,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = s.tourStepCounter(targetStepNumber, totalTargetSteps),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = stepText.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (s.language == AppLanguage.VI) {
                                        IconButton(
                                            onClick = { isVoiceMuted = !isVoiceMuted },
                                            modifier = Modifier
                                                .size(40.dp)
                                                .testTag("tour_voice_toggle_button")
                                        ) {
                                            Icon(
                                                imageVector = if (!isVoiceMuted) {
                                                    Icons.AutoMirrored.Filled.VolumeUp
                                                } else {
                                                    Icons.AutoMirrored.Filled.VolumeOff
                                                },
                                                contentDescription = if (!isVoiceMuted) {
                                                    s.tourVoiceToggleDesc
                                                } else {
                                                    s.tourVoiceMutedDesc
                                                },
                                                tint = if (!isVoiceMuted) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    TextButton(
                                        onClick = onFinishTour,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.testTag("tour_skip_button")
                                    ) {
                                        Text(
                                            text = s.tourSkip,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                progress = { targetStepNumber.toFloat() / totalTargetSteps.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )

                            Text(
                                text = stepText.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = stepText.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (controller.stepInteracted) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = s.tourActionDoneBadge,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // Action Controls: Back + Next
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (currentIndex > 0) {
                                    OutlinedButton(
                                        onClick = {
                                            val prev = (currentIndex - 1).coerceAtLeast(0)
                                            val prevSpec = steps[prev]
                                            onStepNavigate(prevSpec.requiredRoute)
                                            controller.goToStep(prev)
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .height(44.dp)
                                            .testTag("tour_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(s.tourBack)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(0.3f))
                                }

                                val isLast = currentIndex >= steps.lastIndex
                                Button(
                                    onClick = {
                                        if (isLast) {
                                            onFinishTour()
                                        } else {
                                            val next = (currentIndex + 1).coerceAtMost(steps.lastIndex)
                                            val nextSpec = steps[next]
                                            onStepNavigate(nextSpec.requiredRoute)
                                            controller.goToStep(next)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag(if (isLast) "tour_finish_button" else "tour_next_button")
                                ) {
                                    Text(
                                        text = if (isLast) {
                                            s.tourFinish
                                        } else {
                                            stepText.nextLabel ?: s.tourNext
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!isLast) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TouchBlockerBox(
    onTapBlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color.Transparent)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        var tapped = false
                        event.changes.forEach { change ->
                            if (change.pressed && !change.previousPressed) {
                                tapped = true
                            }
                            change.consume()
                        }
                        if (tapped) {
                            onTapBlocked()
                        }
                    }
                }
            }
    )
}
