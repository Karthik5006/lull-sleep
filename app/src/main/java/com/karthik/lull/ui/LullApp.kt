package com.karthik.lull.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karthik.lull.audio.AmbientSoundEngine
import com.karthik.lull.ui.components.AmbientBackdrop
import com.karthik.lull.ui.components.BreathingHaloOrb
import com.karthik.lull.ui.components.ClockIcon
import com.karthik.lull.ui.components.DropletIcon
import com.karthik.lull.ui.components.MoonIcon
import com.karthik.lull.ui.components.PlayPauseIcon
import com.karthik.lull.ui.components.RainIcon
import com.karthik.lull.ui.components.SoundBarsIcon
import com.karthik.lull.ui.components.TimerIcon
import com.karthik.lull.ui.components.WavesIcon
import com.karthik.lull.ui.components.WindIcon
import com.karthik.lull.ui.theme.BreathCadence
import com.karthik.lull.ui.theme.LullColors
import com.karthik.lull.ui.theme.SleepScene
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt

private enum class ActiveScreen { REST, SOUNDS, BEDSIDE }

private val TIMER_OPTIONS = listOf(0, 15, 30, 45, 60)

@Composable
fun LullApp(
    soundEngine: AmbientSoundEngine,
    onBedsideModeChanged: (Boolean) -> Unit
) {
    val haptics = LocalHapticFeedback.current

    var scene by remember { mutableStateOf(SleepScene.MOONLIT) }
    var screen by remember { mutableStateOf(ActiveScreen.REST) }
    var cadence by remember { mutableStateOf(BreathCadence.RESTFUL) }
    var breathPaused by remember { mutableStateOf(false) }

    var rain by remember { mutableFloatStateOf(0.68f) }
    var waves by remember { mutableFloatStateOf(0.30f) }
    var wind by remember { mutableFloatStateOf(0.0f) }
    var hum by remember { mutableFloatStateOf(0.20f) }
    var isAudioPlaying by remember { mutableStateOf(false) }

    var timerMinutes by remember { mutableIntStateOf(30) }
    var previewFading by remember { mutableStateOf(false) }
    var sleepVeilAlpha by remember { mutableFloatStateOf(0f) }
    var sleptCompletely by remember { mutableStateOf(false) }

    // Keep audio engine synced
    LaunchedEffect(rain, waves, wind, hum) {
        soundEngine.setLevels(rain, waves, wind, hum)
    }
    LaunchedEffect(isAudioPlaying) {
        soundEngine.setPlaying(isAudioPlaying)
    }
    LaunchedEffect(screen) {
        onBedsideModeChanged(screen == ActiveScreen.BEDSIDE)
    }

    // Real countdown sleep timer fade (gradually dims final 20% of duration)
    LaunchedEffect(timerMinutes, isAudioPlaying, previewFading) {
        if (previewFading) return@LaunchedEffect
        if (timerMinutes <= 0 || !isAudioPlaying) {
            if (!sleptCompletely) {
                sleepVeilAlpha = 0f
                soundEngine.setFadeFactor(1f)
            }
            return@LaunchedEffect
        }
        val totalMs = timerMinutes * 60_000L
        val stepMs = 1_000L
        var elapsed = 0L
        while (elapsed < totalMs) {
            delay(stepMs)
            elapsed += stepMs
            val progress = elapsed.toFloat() / totalMs.toFloat()
            val fadeFactor = if (progress < 0.80f) 1f else (1f - (progress - 0.80f) / 0.20f).coerceIn(0f, 1f)
            soundEngine.setFadeFactor(fadeFactor)
            sleepVeilAlpha = (1f - fadeFactor) * 0.90f
        }
        isAudioPlaying = false
        soundEngine.setFadeFactor(1f)
        sleptCompletely = true
        sleepVeilAlpha = 0.94f
    }

    // 8-second gentle fade-out preview
    LaunchedEffect(previewFading) {
        if (!previewFading) return@LaunchedEffect
        screen = ActiveScreen.REST
        sleptCompletely = false
        val start = System.currentTimeMillis()
        val duration = 8_000L
        while (true) {
            val t = ((System.currentTimeMillis() - start).toFloat() / duration).coerceIn(0f, 1f)
            val eased = t * t * (3f - 2f * t)
            sleepVeilAlpha = eased * 0.94f
            soundEngine.setFadeFactor(1f - eased)
            if (t >= 1f) break
            delay(32L)
        }
        sleptCompletely = true
        previewFading = false
    }

    // Breathing rhythm engine
    var breathElapsedMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(breathPaused) {
        var lastNs = withFrameNanos { it }
        while (true) {
            val nowNs = withFrameNanos { it }
            val dtMs = ((nowNs - lastNs) / 1_000_000L).coerceIn(0L, 64L)
            lastNs = nowNs
            if (!breathPaused) {
                breathElapsedMs += dtMs
            }
        }
    }

    val cyclePos = breathElapsedMs % cadence.totalMs
    val (breathProgress, breathCue) = remember(cyclePos, cadence) {
        when {
            cyclePos < cadence.inMs -> {
                val p = easeInOutSine(cyclePos.toFloat() / cadence.inMs)
                p to if (cadence == BreathCadence.STILL) "REST QUIETLY" else "BREATHE IN SOFTLY"
            }
            cyclePos < cadence.inMs + cadence.holdMs -> {
                1f to if (cadence == BreathCadence.STILL) "REST QUIETLY" else "HOLD GENTLY"
            }
            else -> {
                val p = 1f - easeInOutSine((cyclePos - cadence.inMs - cadence.holdMs).toFloat() / cadence.outMs)
                p to if (cadence == BreathCadence.STILL) "REST QUIETLY" else "BREATHE OUT SLOWLY"
            }
        }
    }

    val summaryText = remember(rain, waves, wind, hum, timerMinutes, isAudioPlaying) {
        val active = listOf(
            "Rain" to rain,
            "Waves" to waves,
            "Wind" to wind,
            "Hum" to hum
        ).filter { it.second > 0.05f }.sortedByDescending { it.second }
        val mix = when {
            active.isEmpty() -> "Quiet room"
            active.size == 1 -> active[0].first
            else -> "${active[0].first} + ${active[1].first}"
        }
        val timerPart = if (timerMinutes == 0) "no fade" else "${timerMinutes}m fade"
        if (isAudioPlaying) "$mix · $timerPart" else "Sound · $timerPart"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric animated sky + clouds + particles
        AmbientBackdrop(
            scene = scene,
            showParticles = screen != ActiveScreen.BEDSIDE
        )

        // REST HOME SCREEN
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top greeting & crossfading breath cue
            Column(
                modifier = Modifier.padding(top = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(
                    targetState = scene.headline,
                    transitionSpec = { fadeIn(tween(700)) togetherWith fadeOut(tween(500)) },
                    label = "headline"
                ) { text ->
                    Text(
                        text = text,
                        fontFamily = FontFamily.Serif,
                        fontSize = 38.sp,
                        letterSpacing = (-0.4).sp,
                        color = LullColors.WarmCream
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedContent(
                    targetState = if (breathPaused) "PAUSED · TAP TO RESUME" else breathCue,
                    transitionSpec = { fadeIn(tween(600)) togetherWith fadeOut(tween(450)) },
                    label = "breathCue"
                ) { cue ->
                    Text(
                        text = cue,
                        fontSize = 11.5.sp,
                        letterSpacing = 2.4.sp,
                        color = LullColors.SoftCream.copy(alpha = 0.65f)
                    )
                }
            }

            // Central feathered breathing halo (tap to pause/resume)
            Box(
                modifier = Modifier
                    .size(292.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        breathPaused = !breathPaused
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                contentAlignment = Alignment.Center
            ) {
                BreathingHaloOrb(
                    scene = scene,
                    breathProgress = breathProgress,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Quiet controls & subtle scene selector dots
            Column(
                modifier = Modifier.padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Atmospheric scene dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 18.dp)
                ) {
                    SleepScene.entries.forEach { option ->
                        val selected = option == scene
                        Box(
                            modifier = Modifier
                                .size(if (selected) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(option.accent.copy(alpha = if (selected) 0.92f else 0.34f))
                                .border(
                                    width = if (selected) 1.dp else 0.dp,
                                    color = if (selected) LullColors.WarmCream.copy(alpha = 0.45f) else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    scene = option
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                        )
                    }
                }

                // Sound summary pill
                SleepPill(onClick = { screen = ActiveScreen.SOUNDS }) {
                    DropletIcon(color = scene.accent.copy(alpha = 0.9f), size = 14.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = summaryText,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.3.sp,
                        color = LullColors.WarmCream.copy(alpha = 0.86f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Dim for bed action
                SleepPill(onClick = {
                    screen = ActiveScreen.BEDSIDE
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }) {
                    Text(
                        text = "Dim for bed",
                        fontSize = 12.5.sp,
                        letterSpacing = 0.3.sp,
                        color = LullColors.SoftCream.copy(alpha = 0.78f),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(34.dp))

                // Floating minimal bottom nav icons
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { screen = ActiveScreen.REST },
                        contentAlignment = Alignment.Center
                    ) {
                        MoonIcon(
                            color = if (screen == ActiveScreen.REST) scene.accent else LullColors.DimCream,
                            size = 21.dp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { screen = ActiveScreen.SOUNDS },
                        contentAlignment = Alignment.Center
                    ) {
                        SoundBarsIcon(
                            color = if (screen == ActiveScreen.SOUNDS) scene.accent else LullColors.DimCream,
                            size = 21.dp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { screen = ActiveScreen.BEDSIDE },
                        contentAlignment = Alignment.Center
                    ) {
                        ClockIcon(
                            color = if (screen == ActiveScreen.BEDSIDE) scene.accent else LullColors.DimCream,
                            size = 21.dp
                        )
                    }
                }
            }
        }

        // SOUND SANCTUARY DIM SCRIM
        AnimatedVisibility(
            visible = screen == ActiveScreen.SOUNDS,
            enter = fadeIn(tween(360)),
            exit = fadeOut(tween(320))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88060910))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { screen = ActiveScreen.REST }
            )
        }

        // SOUND SANCTUARY BOTTOM SHEET
        AnimatedVisibility(
            visible = screen == ActiveScreen.SOUNDS,
            enter = slideInVertically(tween(460, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(360)),
            exit = slideOutVertically(tween(380, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(260)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            SoundSanctuarySheet(
                accent = scene.accent,
                isPlaying = isAudioPlaying,
                rain = rain,
                waves = waves,
                wind = wind,
                hum = hum,
                cadence = cadence,
                timerMinutes = timerMinutes,
                onTogglePlay = {
                    isAudioPlaying = !isAudioPlaying
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                onRainChange = { rain = it },
                onWavesChange = { waves = it },
                onWindChange = { wind = it },
                onHumChange = { hum = it },
                onSelectPreset = { r, wa, wi, h ->
                    rain = r; waves = wa; wind = wi; hum = h
                    if (!isAudioPlaying) isAudioPlaying = true
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                onSelectCadence = {
                    cadence = it
                    breathElapsedMs = 0L
                    breathPaused = false
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                onCycleTimer = {
                    val idx = TIMER_OPTIONS.indexOf(timerMinutes)
                    timerMinutes = TIMER_OPTIONS[(idx + 1) % TIMER_OPTIONS.size]
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                onPreviewFade = {
                    previewFading = true
                }
            )
        }

        // BEDSIDE DIM CLOCK MODE
        AnimatedVisibility(
            visible = screen == ActiveScreen.BEDSIDE,
            enter = fadeIn(tween(750)),
            exit = fadeOut(tween(550))
        ) {
            BedsideClockOverlay(onWake = { screen = ActiveScreen.REST })
        }

        // SLEEP FADE VEIL (when timer runs down or previewing 8s fade)
        if (sleepVeilAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF030304).copy(alpha = sleepVeilAlpha))
                    .then(
                        if (sleptCompletely) {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                sleptCompletely = false
                                sleepVeilAlpha = 0f
                                soundEngine.setFadeFactor(1f)
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (sleptCompletely) {
                    Text(
                        text = "Screen dimmed to sleep.\nTap gently to restore.",
                        color = LullColors.BedsideSub.copy(alpha = 0.78f),
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SoundSanctuarySheet(
    accent: Color,
    isPlaying: Boolean,
    rain: Float,
    waves: Float,
    wind: Float,
    hum: Float,
    cadence: BreathCadence,
    timerMinutes: Int,
    onTogglePlay: () -> Unit,
    onRainChange: (Float) -> Unit,
    onWavesChange: (Float) -> Unit,
    onWindChange: (Float) -> Unit,
    onHumChange: (Float) -> Unit,
    onSelectPreset: (Float, Float, Float, Float) -> Unit,
    onSelectCadence: (BreathCadence) -> Unit,
    onCycleTimer: () -> Unit,
    onPreviewFade: () -> Unit
) {
    val shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(LullColors.SheetTop, LullColors.SheetBottom))
            )
            .border(width = 1.dp, color = LullColors.SheetBorder, shape = shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* absorb backdrop taps */ }
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        // Grab handle
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(LullColors.WarmCream.copy(alpha = 0.18f))
                .align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Sound sanctuary",
                    fontFamily = FontFamily.Serif,
                    fontSize = 26.sp,
                    color = LullColors.WarmCream
                )
                Text(
                    text = "Softly blend your night",
                    fontSize = 12.5.sp,
                    color = LullColors.SoftCream.copy(alpha = 0.65f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            SleepPill(onClick = onTogglePlay) {
                PlayPauseIcon(isPlaying = isPlaying, color = accent, size = 12.dp)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (isPlaying) "Pause" else "Play",
                    fontSize = 12.sp,
                    color = LullColors.WarmCream.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        LullFaderRow("Soft rain", rain, onRainChange) { RainIcon(LullColors.SoftCream, 18.dp) }
        Spacer(Modifier.height(14.dp))
        LullFaderRow("Distant waves", waves, onWavesChange) { WavesIcon(LullColors.SoftCream, 18.dp) }
        Spacer(Modifier.height(14.dp))
        LullFaderRow("Cedar wind", wind, onWindChange) { WindIcon(LullColors.SoftCream, 18.dp) }
        Spacer(Modifier.height(14.dp))
        LullFaderRow("Warm hum", hum, onHumChange) { SoundBarsIcon(LullColors.SoftCream, 18.dp) }

        Spacer(Modifier.height(18.dp))

        // Presets
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SleepPill(onClick = { onSelectPreset(0.86f, 0.12f, 0.22f, 0.10f) }) {
                Text("Heavy rain", fontSize = 12.sp, color = LullColors.SoftCream)
            }
            SleepPill(onClick = { onSelectPreset(0.0f, 0.0f, 0.0f, 0.12f) }) {
                Text("Quiet room", fontSize = 12.sp, color = LullColors.SoftCream)
            }
            SleepPill(onClick = { onSelectPreset(0.08f, 0.84f, 0.24f, 0.18f) }) {
                Text("Deep sea", fontSize = 12.sp, color = LullColors.SoftCream)
            }
        }

        Spacer(Modifier.height(14.dp))

        // Breathing cadence row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Breath",
                fontSize = 11.5.sp,
                color = LullColors.DimCream,
                modifier = Modifier.padding(end = 2.dp)
            )
            BreathCadence.entries.forEach { option ->
                val selected = option == cadence
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) accent.copy(alpha = 0.16f) else LullColors.PillFill)
                        .border(
                            1.dp,
                            if (selected) accent.copy(alpha = 0.45f) else LullColors.PillBorder,
                            CircleShape
                        )
                        .clickable { onSelectCadence(option) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = option.label,
                        fontSize = 11.5.sp,
                        color = if (selected) LullColors.WarmCream else LullColors.SoftCream.copy(alpha = 0.72f)
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Timer & fade preview row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SleepPill(
                fillColor = accent.copy(alpha = 0.09f),
                onClick = onCycleTimer
            ) {
                TimerIcon(color = LullColors.WarmCream.copy(alpha = 0.85f), size = 14.dp)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (timerMinutes == 0) "Play until morning" else "Fade out in $timerMinutes min",
                    fontSize = 12.sp,
                    color = LullColors.WarmCream.copy(alpha = 0.9f)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Test fade",
                fontSize = 11.5.sp,
                color = accent.copy(alpha = 0.82f),
                modifier = Modifier
                    .clickable { onPreviewFade() }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun LullFaderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    icon: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                icon()
                Spacer(Modifier.width(10.dp))
                Text(text = label, fontSize = 13.5.sp, color = LullColors.WarmCream.copy(alpha = 0.9f))
            }
            Text(
                text = "${(value * 100).roundToInt()}%",
                fontSize = 12.sp,
                color = LullColors.SoftCream.copy(alpha = 0.68f)
            )
        }
        Spacer(Modifier.height(8.dp))
        LullSlider(value = value, onValueChange = onValueChange)
    }
}

@Composable
private fun LullSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(frac)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(frac)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val h = 7.dp.toPx()
            val y = size.height / 2f
            val thumbR = 7.dp.toPx()
            val activeW = size.width * value.coerceIn(0f, 1f)

            drawLine(
                color = LullColors.SliderTrack,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = h,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            if (activeW > 1f) {
                drawLine(
                    color = LullColors.SliderFill,
                    start = Offset(0f, y),
                    end = Offset(activeW, y),
                    strokeWidth = h,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
            drawCircle(
                color = Color(0xFFE5C397),
                radius = thumbR,
                center = Offset(activeW.coerceIn(thumbR, size.width - thumbR), y)
            )
        }
    }
}

@Composable
private fun BedsideClockOverlay(onWake: () -> Unit) {
    var timeText by remember { mutableStateOf(formatCurrentTime()) }
    var driftStep by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            timeText = formatCurrentTime()
            delay(15_000L)
        }
    }

    // Gentle OLED burn-in drift every 2 minutes (±3 dp)
    LaunchedEffect(Unit) {
        while (true) {
            delay(120_000L)
            driftStep = (driftStep + 1) % 4
        }
    }

    val driftOffset = when (driftStep) {
        0 -> IntOffset(0, 0)
        1 -> IntOffset(3, -2)
        2 -> IntOffset(-2, 3)
        else -> IntOffset(-3, -2)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LullColors.BedsideObsidian)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onWake
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to LullColors.BedsideEmber,
                    0.50f to Color(0x362C190B),
                    1.0f to Color.Transparent,
                    center = Offset(size.width * 0.5f, size.height * 0.62f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.5f, size.height * 0.62f)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset { driftOffset }
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = timeText,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Light,
                fontSize = 72.sp,
                letterSpacing = (-1).sp,
                color = LullColors.BedsideClock
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Sleep gently",
                fontSize = 12.5.sp,
                letterSpacing = 1.6.sp,
                color = LullColors.BedsideSub
            )
        }

        Text(
            text = "Tap softly to wake screen",
            fontSize = 12.sp,
            letterSpacing = 0.4.sp,
            color = LullColors.BedsideHint,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp)
        )
    }
}

@Composable
private fun SleepPill(
    onClick: () -> Unit,
    fillColor: Color = LullColors.PillFill,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(fillColor)
            .border(width = 1.dp, color = LullColors.PillBorder, shape = CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        content()
    }
}

private fun easeInOutSine(t: Float): Float {
    val clamped = t.coerceIn(0f, 1f)
    return (-(cos(PI * clamped) - 1.0) / 2.0).toFloat()
}

private fun formatCurrentTime(): String {
    return SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
}
