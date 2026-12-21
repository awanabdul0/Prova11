package com.example.ui.demo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ExerciseEntity
import com.example.ui.components.ForzaPillBadge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VoltLime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Vec2(val x: Float, val y: Float) {
    operator fun plus(other: Vec2) = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2) = Vec2(x - other.x, y - other.y)
    operator fun times(s: Float) = Vec2(x * s, y * s)
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
private fun lerp(a: Vec2, b: Vec2, t: Float) = Vec2(lerp(a.x, b.x, t), lerp(a.y, b.y, t))
private fun smooth(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

@Composable
fun ExerciseLiveDemoCard(
    exercise: ExerciseEntity,
    modifier: Modifier = Modifier,
    height: Dp = 250.dp
) {
    val spec = remember(exercise.id, exercise.name, exercise.category) {
        ExerciseDemoResolver.resolve(exercise)
    }
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1f) }
    var perspective3D by remember { mutableStateOf(true) }
    var showGuides by remember { mutableStateOf(true) }
    var showFullscreen by remember { mutableStateOf(false) }
    var cyclePhase by remember { mutableFloatStateOf(0f) } // 0..1 continuous loop

    LaunchedEffect(isPlaying, speed, spec.cycleDurationMs) {
        if (!isPlaying) return@LaunchedEffect
        var lastNs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                if (lastNs != 0L) {
                    val deltaMs = (frameNs - lastNs) / 1_000_000f
                    val step = (deltaMs * speed) / spec.cycleDurationMs.toFloat()
                    cyclePhase = (cyclePhase + step) % 1f
                }
                lastNs = frameNs
            }
        }
    }

    // 0 -> 1 (eccentric/descent), pause at bottom, 1 -> 0 (concentric/push)
    val repFactor = remember(cyclePhase, spec.isIsometric) {
        if (spec.isIsometric) {
            0.5f + 0.5f * sin(cyclePhase * 2f * PI.toFloat())
        } else {
            when {
                cyclePhase < 0.42f -> smooth(cyclePhase / 0.42f)
                cyclePhase < 0.56f -> 1f
                cyclePhase < 0.94f -> 1f - smooth((cyclePhase - 0.56f) / 0.38f)
                else -> 0f
            }
        }
    }

    val phaseText = when {
        spec.isIsometric -> if (cyclePhase < 0.5f) spec.pauseCue else spec.concentricCue
        cyclePhase < 0.42f -> spec.eccentricCue
        cyclePhase < 0.56f -> spec.pauseCue
        else -> spec.concentricCue
    }
    val breathText = when {
        spec.isIsometric -> if (cyclePhase < 0.5f) spec.eccentricBreath else spec.concentricBreath
        cyclePhase < 0.48f -> spec.eccentricBreath
        else -> spec.concentricBreath
    }
    val phaseTag = when {
        spec.isIsometric -> "ISOMETRIA"
        cyclePhase < 0.42f -> "ECCENTRICA"
        cyclePhase < 0.56f -> "FERMO"
        else -> "CONCENTRICA"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0C1012),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            // Live 3D Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .clickable { isPlaying = !isPlaying }
            ) {
                LiveDemoCanvas(
                    spec = spec,
                    repFactor = repFactor,
                    rawPhase = cyclePhase,
                    perspective3D = perspective3D,
                    showGuides = showGuides,
                    modifier = Modifier.fillMaxSize()
                )

                // Minimal Top Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ForzaPillBadge(
                        text = if (isPlaying) phaseTag else "PAUSA",
                        containerColor = Color(0xBB12181B),
                        contentColor = if (isPlaying) VoltLime else Color(0xFFD0D7DA)
                    )
                    Surface(
                        onClick = { showFullscreen = true },
                        shape = CircleShape,
                        color = Color(0x9912181B),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("demo_fullscreen_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInFull,
                                contentDescription = "Espandi demo",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Minimal Bottom Cue
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xD80C1012))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = phaseText,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF1F5F4),
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = breathText,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = ElectricCyan
                    )
                }
            }

            // Phase progress bar
            LinearProgressIndicator(
                progress = { repFactor },
                color = VoltLime,
                trackColor = Color(0xFF1D2428),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )

            // Interactive Controls Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.testTag("demo_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Metti in pausa demo" else "Avvia demo",
                        tint = VoltLime
                    )
                }

                // Speed chips
                listOf(0.5f to "0.5×", 1f to "1×", 1.5f to "1.5×").forEach { (value, label) ->
                    FilterChip(
                        selected = speed == value,
                        onClick = { speed = value },
                        label = {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VoltLime,
                            selectedLabelColor = Color(0xFF0D1105),
                            containerColor = Color(0xFF171D20),
                            labelColor = Color(0xFFD0D7DA)
                        ),
                        border = null,
                        modifier = Modifier.height(48.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = { perspective3D = !perspective3D },
                    modifier = Modifier.testTag("demo_camera_angle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewInAr,
                        contentDescription = if (perspective3D) "Vista 3/4 attiva" else "Vista laterale attiva",
                        tint = if (perspective3D) ElectricCyan else Color(0xFF8C989D),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { showGuides = !showGuides },
                    modifier = Modifier.testTag("demo_guides_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Straighten,
                        contentDescription = "Mostra o nascondi linee guida posturali",
                        tint = if (showGuides) VoltLime else Color(0xFF8C989D),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showFullscreen) {
        Dialog(
            onDismissRequest = { showFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF0A0E10),
                border = BorderStroke(1.dp, Color(0xFF283238))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exercise.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "$phaseTag • $phaseText ($breathText)",
                                style = MaterialTheme.typography.bodySmall,
                                color = VoltLime
                            )
                        }
                        IconButton(onClick = { showFullscreen = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Chiudi demo", tint = Color.White)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clickable { isPlaying = !isPlaying }
                    ) {
                        LiveDemoCanvas(
                            spec = spec,
                            repFactor = repFactor,
                            rawPhase = cyclePhase,
                            perspective3D = perspective3D,
                            showGuides = showGuides,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { isPlaying = !isPlaying },
                            shape = RoundedCornerShape(14.dp),
                            color = VoltLime
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color(0xFF0D1105)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (isPlaying) "Pausa" else "Play",
                                    color = Color(0xFF0D1105),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Surface(
                            onClick = { perspective3D = !perspective3D },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF1A2226)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (perspective3D) "3/4 3D" else "Lato", color = Color.White)
                            }
                        }
                        Surface(
                            onClick = { showGuides = !showGuides },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF1A2226)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Straighten, contentDescription = null, tint = VoltLime, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Guide", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Miniature non-interactive live preview badge suitable for workout cards or quick sheet modals.
 */
@Composable
fun ExerciseLiveMiniDemo(
    exercise: ExerciseEntity,
    modifier: Modifier = Modifier
) {
    val spec = remember(exercise.id, exercise.name, exercise.category) {
        ExerciseDemoResolver.resolve(exercise)
    }
    var cyclePhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(spec.cycleDurationMs) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { frameNs ->
                if (lastNs != 0L) {
                    val deltaMs = (frameNs - lastNs) / 1_000_000f
                    cyclePhase = (cyclePhase + deltaMs / spec.cycleDurationMs.toFloat()) % 1f
                }
                lastNs = frameNs
            }
        }
    }
    val repFactor = if (spec.isIsometric) {
        0.5f + 0.5f * sin(cyclePhase * 2f * PI.toFloat())
    } else {
        when {
            cyclePhase < 0.44f -> smooth(cyclePhase / 0.44f)
            cyclePhase < 0.56f -> 1f
            cyclePhase < 0.94f -> 1f - smooth((cyclePhase - 0.56f) / 0.38f)
            else -> 0f
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0C1012))
    ) {
        LiveDemoCanvas(
            spec = spec,
            repFactor = repFactor,
            rawPhase = cyclePhase,
            perspective3D = true,
            showGuides = false,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun LiveDemoCanvas(
    spec: DemoMotionSpec,
    repFactor: Float,
    rawPhase: Float,
    perspective3D: Boolean,
    showGuides: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val floorY = h * 0.80f
        val depthOffset = if (perspective3D) Vec2(w * 0.042f, -h * 0.022f) else Vec2(0f, 0f)

        // 1. Studio radial lighting backdrop
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1A262B), Color(0xFF0D1214), Color(0xFF080A0B)),
                center = Offset(w * 0.5f, h * 0.45f),
                radius = maxOf(w, h) * 0.72f
            )
        )

        // 2. Subtle 3D perspective studio floor grid
        drawStudioFloorGrid(w, h, floorY, perspective3D)

        // Map normalized coords (0..1 x, 0..1 where 0=floor, 1=top) to screen space
        val scale = minOf(w * 0.82f, h * 0.90f)
        val cx = w * 0.5f
        fun p(nx: Float, ny: Float): Offset = Offset(cx + nx * scale, floorY - ny * scale)
        fun pFar(nx: Float, ny: Float): Offset = Offset(cx + nx * scale + depthOffset.x, floorY - ny * scale + depthOffset.y)

        val muscleGlowAlpha = (0.35f + 0.55f * repFactor).coerceIn(0.25f, 0.95f)
        val activeSet = spec.activeMuscles.toSet()

        fun drawLimb3D(
            a: Offset,
            b: Offset,
            thickness: Float,
            isFar: Boolean,
            highlight: Boolean
        ) {
            val baseColor = when {
                isFar -> Color(0xFF39444A)
                highlight -> Color(0xFF6A7D2C)
                else -> Color(0xFF8C9EA6)
            }
            val rimColor = when {
                isFar -> Color(0xFF4F5D64)
                highlight -> VoltLime
                else -> Color(0xFFE1EDF2)
            }
            // Outer glow if primary muscle is firing
            if (highlight && !isFar) {
                drawLine(
                    color = VoltLime.copy(alpha = muscleGlowAlpha * 0.42f),
                    start = a,
                    end = b,
                    strokeWidth = thickness * 1.95f,
                    cap = StrokeCap.Round
                )
            }
            // Dark shadow underside
            drawLine(
                color = Color(0xFF141A1D),
                start = a + Offset(0f, thickness * 0.14f),
                end = b + Offset(0f, thickness * 0.14f),
                strokeWidth = thickness * 1.12f,
                cap = StrokeCap.Round
            )
            // Main volumetric cylinder fill
            drawLine(
                color = baseColor,
                start = a,
                end = b,
                strokeWidth = thickness,
                cap = StrokeCap.Round
            )
            // Specular top-rim lighting
            drawLine(
                color = rimColor.copy(alpha = if (isFar) 0.35f else 0.78f),
                start = a + Offset(-thickness * 0.12f, -thickness * 0.15f),
                end = b + Offset(-thickness * 0.12f, -thickness * 0.15f),
                strokeWidth = thickness * 0.28f,
                cap = StrokeCap.Round
            )
        }

        fun drawJoint(pos: Offset, radius: Float, highlight: Boolean = false, isFar: Boolean = false) {
            if (highlight && !isFar) {
                drawCircle(
                    color = VoltLime.copy(alpha = muscleGlowAlpha * 0.35f),
                    radius = radius * 1.85f,
                    center = pos
                )
            }
            drawCircle(color = Color(0xFF12171A), radius = radius * 1.25f, center = pos)
            drawCircle(
                color = if (isFar) Color(0xFF47545B) else if (highlight) VoltLime else ElectricCyan,
                radius = radius * 0.8f,
                center = pos
            )
            if (!isFar) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.7f),
                    radius = radius * 0.28f,
                    center = pos + Offset(-radius * 0.22f, -radius * 0.22f)
                )
            }
        }

        fun drawHead(center: Offset, radius: Float) {
            drawCircle(color = Color(0xFF141A1D), radius = radius * 1.12f, center = center + Offset(0f, 2f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFCDE0E8), Color(0xFF5D6D75)),
                    center = center + Offset(-radius * 0.3f, -radius * 0.3f),
                    radius = radius * 1.4f
                ),
                radius = radius,
                center = center
            )
            // Visor / Athletic headband glow
            drawArc(
                color = ElectricCyan.copy(alpha = 0.85f),
                startAngle = -35f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 0.85f),
                size = Size(radius * 1.7f, radius * 1.7f),
                style = Stroke(width = radius * 0.2f, cap = StrokeCap.Round)
            )
        }

        fun drawFloorShadow(centerX: Float, widthPx: Float, alpha: Float = 0.55f) {
            drawOval(
                color = Color.Black.copy(alpha = alpha),
                topLeft = Offset(centerX - widthPx / 2f, floorY - 7.dp.toPx()),
                size = Size(widthPx, 14.dp.toPx())
            )
        }

        fun drawPropBarbell(center: Offset, plateRadius: Float) {
            drawCircle(color = Color(0xFF0A0D0E), radius = plateRadius * 1.1f, center = center)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF4B5960), Color(0xFF1B2226)),
                    center = center + Offset(-plateRadius * 0.3f, -plateRadius * 0.3f),
                    radius = plateRadius * 1.2f
                ),
                radius = plateRadius,
                center = center
            )
            drawCircle(color = VoltLime.copy(alpha = 0.85f), radius = plateRadius, center = center, style = Stroke(2.dp.toPx()))
            drawCircle(color = Color(0xFFD0DCE0), radius = plateRadius * 0.22f, center = center)
        }

        fun drawDumbbell(center: Offset, radius: Float) {
            drawRoundRect(
                color = Color(0xFF283238),
                topLeft = Offset(center.x - radius * 1.3f, center.y - radius * 0.8f),
                size = Size(radius * 2.6f, radius * 1.6f),
                cornerRadius = CornerRadius(radius * 0.45f)
            )
            drawCircle(color = VoltLime, radius = radius * 0.35f, center = center)
        }

        fun drawBench(leftX: Float, rightX: Float, topY: Float) {
            val l = p(leftX, topY)
            val r = p(rightX, topY)
            // Legs
            drawLine(Color(0xFF2B353B), Offset(l.x + 10f, l.y), Offset(l.x + 10f, floorY), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color(0xFF2B353B), Offset(r.x - 10f, r.y), Offset(r.x - 10f, floorY), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
            // Pad
            drawRoundRect(
                color = Color(0xFF1E262B),
                topLeft = Offset(l.x, l.y - 5.dp.toPx()),
                size = Size(r.x - l.x, 10.dp.toPx()),
                cornerRadius = CornerRadius(5.dp.toPx())
            )
            drawLine(Color(0xFF3E4E57), Offset(l.x + 4f, l.y - 3.dp.toPx()), Offset(r.x - 4f, l.y - 3.dp.toPx()), strokeWidth = 2.dp.toPx())
        }

        val limbT = (scale * 0.056f).coerceIn(10f, 22f)
        val torsoT = limbT * 1.32f
        val headR = limbT * 0.92f
        val jointR = limbT * 0.36f
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

        when (spec.type) {
            DemoMotionType.PUSH_UP_CLASSIC,
            DemoMotionType.PUSH_UP_DIAMOND,
            DemoMotionType.PUSH_UP_DECLINE,
            DemoMotionType.PUSH_UP_INCLINE,
            DemoMotionType.PUSH_UP_ARCHER,
            DemoMotionType.PUSH_UP_PSEUDO_PLANCHE,
            DemoMotionType.PUSH_UP_EXPLOSIVE -> {
                val isDecline = spec.type == DemoMotionType.PUSH_UP_DECLINE
                val isIncline = spec.type == DemoMotionType.PUSH_UP_INCLINE
                val isPlanche = spec.type == DemoMotionType.PUSH_UP_PSEUDO_PLANCHE
                val isExplosive = spec.type == DemoMotionType.PUSH_UP_EXPLOSIVE
                val isDiamond = spec.type == DemoMotionType.PUSH_UP_DIAMOND
                val isArcher = spec.type == DemoMotionType.PUSH_UP_ARCHER

                val airLift = if (isExplosive && rawPhase > 0.60f && rawPhase < 0.86f) {
                    sin(((rawPhase - 0.60f) / 0.26f) * PI.toFloat()) * 0.14f
                } else 0f

                val feetY = if (isDecline) 0.22f else 0.02f
                val handY = if (isIncline) 0.20f else if (isPlanche) 0.06f else 0.02f

                if (isDecline) drawBench(-0.56f, -0.34f, 0.20f)
                if (isIncline) drawBench(0.20f, 0.44f, 0.18f)
                if (isPlanche) {
                    // Parallettes
                    val pw = p(0.22f, 0.06f)
                    drawLine(Color(0xFF3E4E57), Offset(pw.x - 18f, pw.y), Offset(pw.x + 18f, pw.y), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(Color(0xFF283238), Offset(pw.x - 12f, pw.y), Offset(pw.x - 12f, floorY), strokeWidth = 4.dp.toPx())
                    drawLine(Color(0xFF283238), Offset(pw.x + 12f, pw.y), Offset(pw.x + 12f, floorY), strokeWidth = 4.dp.toPx())
                }

                val ankleX = -0.44f
                val wristX = when {
                    isPlanche -> 0.22f
                    isDiamond -> 0.26f
                    isArcher -> 0.30f
                    else -> 0.32f
                }
                val shoulderHighY = when {
                    isDecline -> 0.34f
                    isIncline -> 0.42f
                    isPlanche -> 0.34f
                    else -> 0.31f
                }
                val shoulderLowY = when {
                    isDecline -> 0.11f
                    isIncline -> 0.24f
                    isPlanche -> 0.14f
                    else -> 0.10f
                }
                val leanX = if (isPlanche) 0.14f else if (isArcher) 0.03f * sin(rawPhase * 2f * PI.toFloat()) else 0.0f
                val shoulderX = wristX + leanX
                val shoulderY = lerp(shoulderHighY, shoulderLowY, repFactor) + airLift
                val hip = Vec2(lerp(ankleX, shoulderX, 0.52f), lerp(feetY, shoulderY, 0.52f) + 0.01f)
                val elbow = Vec2(
                    lerp(wristX, shoulderX, 0.5f) - (if (isDiamond) 0.02f else 0.11f) * repFactor,
                    lerp(handY + airLift, shoulderY, 0.5f) + 0.04f * repFactor
                )
                val head = Vec2(shoulderX + 0.11f, shoulderY + 0.035f)
                val foot = Vec2(ankleX, feetY)
                val hand = Vec2(wristX, handY + airLift)
                val shoulder = Vec2(shoulderX, shoulderY)

                drawFloorShadow(p(0f, 0f).x, scale * 0.90f, alpha = 0.52f - airLift * 1.4f)

                if (showGuides) {
                    drawLine(
                        color = ElectricCyan.copy(alpha = 0.55f),
                        start = p(foot.x, foot.y),
                        end = p(head.x, head.y),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = dashEffect
                    )
                    if (isPlanche) {
                        drawLine(
                            color = VoltLime.copy(alpha = 0.7f),
                            start = p(wristX, handY),
                            end = p(wristX, shoulderHighY + 0.1f),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }
                }

                // Explosive motion arcs
                if (airLift > 0.02f) {
                    drawArc(
                        color = VoltLime.copy(alpha = 0.75f),
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(p(wristX, handY).x - 28f, p(wristX, handY).y - 16f),
                        size = Size(56f, 32f),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Far limbs (3D depth)
                drawLimb3D(pFar(foot.x, foot.y), pFar(hip.x, hip.y), limbT * 0.92f, true, false)
                drawLimb3D(pFar(hand.x, hand.y), pFar(elbow.x, elbow.y), limbT * 0.78f, true, false)
                drawLimb3D(pFar(elbow.x, elbow.y), pFar(shoulder.x, shoulder.y), limbT * 0.85f, true, false)

                // Core & Torso
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, ActiveMuscleGroup.CHEST in activeSet || ActiveMuscleGroup.CORE in activeSet)
                // Near Leg
                drawLimb3D(p(foot.x, foot.y), p(hip.x, hip.y), limbT, false, false)
                // Head
                drawHead(p(head.x, head.y), headR)
                // Near Arm
                drawLimb3D(p(hand.x, hand.y), p(elbow.x, elbow.y), limbT * 0.82f, false, ActiveMuscleGroup.TRICEPS in activeSet)
                drawLimb3D(p(elbow.x, elbow.y), p(shoulder.x, shoulder.y), limbT * 0.92f, false, ActiveMuscleGroup.TRICEPS in activeSet || ActiveMuscleGroup.SHOULDERS in activeSet)

                drawJoint(p(shoulder.x, shoulder.y), jointR, ActiveMuscleGroup.SHOULDERS in activeSet)
                drawJoint(p(elbow.x, elbow.y), jointR * 0.85f, ActiveMuscleGroup.TRICEPS in activeSet)
                drawJoint(p(hip.x, hip.y), jointR * 0.9f, ActiveMuscleGroup.CORE in activeSet)
            }

            DemoMotionType.PULL_UP -> {
                val barY = 0.80f
                // Bar structure
                drawLine(Color(0xFF3E4E57), p(-0.42f, barY), p(0.42f, barY), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color(0xFF283238), p(-0.40f, barY), p(-0.40f, 0f), strokeWidth = 5.dp.toPx())
                drawLine(Color(0xFF283238), p(0.40f, barY), p(0.40f, 0f), strokeWidth = 5.dp.toPx())

                val pullProgress = 1f - repFactor // 0 = hanging bottom, 1 = chin over bar
                val shoulderY = lerp(0.46f, 0.72f, pullProgress)
                val elbowY = lerp(0.63f, 0.56f, pullProgress)
                val elbowX = lerp(0.08f, 0.14f, pullProgress)
                val hipY = shoulderY - 0.23f
                val kneeY = hipY - 0.15f
                val footY = (kneeY - 0.11f).coerceAtLeast(0.04f)
                val hand = Vec2(0.02f, barY)
                val shoulder = Vec2(-0.02f, shoulderY)
                val elbow = Vec2(elbowX, elbowY)
                val hip = Vec2(-0.04f, hipY)
                val knee = Vec2(0.04f, kneeY)
                val foot = Vec2(-0.02f, footY)
                val head = Vec2(-0.02f, shoulderY + 0.095f)

                drawFloorShadow(p(0f, 0f).x, scale * 0.42f, alpha = 0.42f)
                if (showGuides) {
                    drawLine(ElectricCyan.copy(alpha = 0.5f), p(-0.2f, barY), p(0.2f, barY), 2.dp.toPx(), pathEffect = dashEffect)
                }

                drawLimb3D(pFar(hand.x, hand.y), pFar(elbow.x, elbow.y), limbT * 0.75f, true, false)
                drawLimb3D(pFar(elbow.x, elbow.y), pFar(shoulder.x, shoulder.y), limbT * 0.85f, true, false)
                drawLimb3D(pFar(hip.x, hip.y), pFar(knee.x, knee.y), limbT * 0.9f, true, false)
                drawLimb3D(pFar(knee.x, knee.y), pFar(foot.x, foot.y), limbT * 0.85f, true, false)

                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawLimb3D(p(hip.x, hip.y), p(knee.x, knee.y), limbT, false, false)
                drawLimb3D(p(knee.x, knee.y), p(foot.x, foot.y), limbT * 0.92f, false, false)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(hand.x, hand.y), p(elbow.x, elbow.y), limbT * 0.8f, false, true)
                drawLimb3D(p(elbow.x, elbow.y), p(shoulder.x, shoulder.y), limbT * 0.88f, false, true)

                drawJoint(p(shoulder.x, shoulder.y), jointR, true)
                drawJoint(p(elbow.x, elbow.y), jointR * 0.85f, true)
            }

            DemoMotionType.DIPS -> {
                val barY = 0.42f
                drawLine(Color(0xFF3E4E57), p(-0.22f, barY), p(0.22f, barY), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color(0xFF283238), p(-0.20f, barY), p(-0.20f, 0f), strokeWidth = 5.dp.toPx())
                drawLine(Color(0xFF283238), p(0.20f, barY), p(0.20f, 0f), strokeWidth = 5.dp.toPx())

                val shoulderY = lerp(0.68f, 0.46f, repFactor)
                val leanX = lerp(0.03f, 0.11f, repFactor)
                val hand = Vec2(0f, barY)
                val shoulder = Vec2(leanX, shoulderY)
                val elbow = Vec2(-0.04f - 0.08f * repFactor, lerp(0.55f, 0.48f, repFactor))
                val hip = Vec2(-0.04f, shoulderY - 0.23f)
                val knee = Vec2(-0.01f, hip.y - 0.14f)
                val foot = Vec2(-0.09f, knee.y - 0.10f)
                val head = Vec2(shoulder.x + 0.03f, shoulder.y + 0.09f)

                drawFloorShadow(p(0f, 0f).x, scale * 0.46f)
                drawLimb3D(pFar(hand.x, hand.y), pFar(elbow.x, elbow.y), limbT * 0.78f, true, false)
                drawLimb3D(pFar(elbow.x, elbow.y), pFar(shoulder.x, shoulder.y), limbT * 0.85f, true, false)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawLimb3D(p(hip.x, hip.y), p(knee.x, knee.y), limbT, false, false)
                drawLimb3D(p(knee.x, knee.y), p(foot.x, foot.y), limbT * 0.9f, false, false)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(hand.x, hand.y), p(elbow.x, elbow.y), limbT * 0.82f, false, true)
                drawLimb3D(p(elbow.x, elbow.y), p(shoulder.x, shoulder.y), limbT * 0.88f, false, true)
                drawJoint(p(shoulder.x, shoulder.y), jointR, true)
                drawJoint(p(elbow.x, elbow.y), jointR * 0.85f, true)
            }

            DemoMotionType.AUSTRALIAN_ROW -> {
                val barY = 0.42f
                drawLine(Color(0xFF3E4E57), p(0.24f, barY), p(0.24f, 0f), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(color = VoltLime, radius = 6.dp.toPx(), center = p(0.24f, barY))

                val foot = Vec2(-0.42f, 0.03f)
                val shoulderY = lerp(0.16f, 0.36f, 1f - repFactor)
                val shoulder = Vec2(0.14f, shoulderY)
                val hip = Vec2(lerp(foot.x, shoulder.x, 0.52f), lerp(foot.y, shoulder.y, 0.52f))
                val elbow = Vec2(lerp(0.24f, shoulder.x, 0.5f) - 0.08f * (1f - repFactor), lerp(barY, shoulder.y, 0.5f) - 0.04f)
                val head = Vec2(shoulder.x + 0.09f, shoulder.y + 0.05f)

                drawFloorShadow(p(-0.1f, 0f).x, scale * 0.8f)
                drawLimb3D(pFar(foot.x, foot.y), pFar(hip.x, hip.y), limbT * 0.9f, true, false)
                drawLimb3D(p(foot.x, foot.y), p(hip.x, hip.y), limbT, false, false)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(0.24f, barY), p(elbow.x, elbow.y), limbT * 0.82f, false, true)
                drawLimb3D(p(elbow.x, elbow.y), p(shoulder.x, shoulder.y), limbT * 0.88f, false, true)
                drawJoint(p(shoulder.x, shoulder.y), jointR, true)
            }

            DemoMotionType.SQUAT_BW,
            DemoMotionType.SQUAT_BARBELL -> {
                val hasBar = spec.type == DemoMotionType.SQUAT_BARBELL
                val foot = Vec2(0.02f, 0.02f)
                val knee = Vec2(lerp(0.04f, 0.19f, repFactor), lerp(0.24f, 0.22f, repFactor))
                val hip = Vec2(lerp(0.0f, -0.18f, repFactor), lerp(0.45f, 0.23f, repFactor))
                val shoulder = Vec2(lerp(0.02f, 0.01f, repFactor), lerp(0.69f, 0.45f, repFactor))
                val head = Vec2(shoulder.x + 0.03f, shoulder.y + 0.095f)
                val hand = if (hasBar) Vec2(shoulder.x - 0.03f, shoulder.y + 0.02f) else Vec2(shoulder.x + 0.22f * repFactor + 0.04f, shoulder.y - 0.12f * (1f - repFactor))
                val elbow = if (hasBar) Vec2(shoulder.x - 0.05f, shoulder.y - 0.10f) else lerp(shoulder, hand, 0.5f) + Vec2(0f, -0.02f)

                drawFloorShadow(p(0f, 0f).x, scale * 0.48f)
                if (showGuides) {
                    drawLine(ElectricCyan.copy(alpha = 0.55f), p(0.02f, 0f), p(0.02f, 0.82f), 2.dp.toPx(), pathEffect = dashEffect)
                    drawLine(VoltLime.copy(alpha = 0.4f), p(-0.28f, 0.22f), p(0.28f, 0.22f), 1.5.dp.toPx(), pathEffect = dashEffect)
                }

                // Far leg
                drawLimb3D(pFar(foot.x, foot.y), pFar(knee.x, knee.y), limbT * 0.9f, true, false)
                drawLimb3D(pFar(knee.x, knee.y), pFar(hip.x, hip.y), limbT * 0.98f, true, false)
                // Near leg
                drawLimb3D(p(foot.x, foot.y), p(knee.x, knee.y), limbT, false, true)
                drawLimb3D(p(knee.x, knee.y), p(hip.x, hip.y), limbT * 1.1f, false, true)
                // Torso
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, ActiveMuscleGroup.GLUTES in activeSet)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulder.x, shoulder.y), p(elbow.x, elbow.y), limbT * 0.82f, false, false)
                drawLimb3D(p(elbow.x, elbow.y), p(hand.x, hand.y), limbT * 0.78f, false, false)

                if (hasBar) {
                    drawPropBarbell(p(shoulder.x - 0.02f, shoulder.y + 0.02f), scale * 0.095f)
                }
                drawJoint(p(hip.x, hip.y), jointR, true)
                drawJoint(p(knee.x, knee.y), jointR, true)
            }

            DemoMotionType.BULGARIAN_SPLIT -> {
                drawBench(-0.48f, -0.28f, 0.20f)
                val frontFoot = Vec2(0.18f, 0.02f)
                val backFoot = Vec2(-0.34f, 0.22f)
                val frontKnee = Vec2(lerp(0.16f, 0.22f, repFactor), lerp(0.24f, 0.22f, repFactor))
                val hip = Vec2(lerp(-0.02f, -0.04f, repFactor), lerp(0.45f, 0.26f, repFactor))
                val backKnee = Vec2(lerp(-0.18f, -0.14f, repFactor), lerp(0.24f, 0.09f, repFactor))
                val shoulder = Vec2(hip.x + lerp(0.02f, 0.08f, repFactor), hip.y + 0.24f)
                val head = Vec2(shoulder.x + 0.03f, shoulder.y + 0.09f)

                drawFloorShadow(p(0.06f, 0f).x, scale * 0.56f)
                drawLimb3D(p(backFoot.x, backFoot.y), p(backKnee.x, backKnee.y), limbT * 0.86f, true, false)
                drawLimb3D(p(backKnee.x, backKnee.y), p(hip.x, hip.y), limbT * 0.96f, true, false)
                drawLimb3D(p(frontFoot.x, frontFoot.y), p(frontKnee.x, frontKnee.y), limbT, false, true)
                drawLimb3D(p(frontKnee.x, frontKnee.y), p(hip.x, hip.y), limbT * 1.1f, false, true)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawHead(p(head.x, head.y), headR)
                drawJoint(p(frontKnee.x, frontKnee.y), jointR, true)
                drawJoint(p(hip.x, hip.y), jointR, true)
            }

            DemoMotionType.BENCH_PRESS -> {
                drawBench(-0.34f, 0.22f, 0.24f)
                val foot = Vec2(0.38f, 0.02f)
                val knee = Vec2(0.34f, 0.24f)
                val hip = Vec2(0.14f, 0.28f)
                val shoulder = Vec2(-0.18f, 0.29f)
                val head = Vec2(-0.30f, 0.30f)
                val handY = lerp(0.62f, 0.36f, repFactor)
                val hand = Vec2(-0.16f + 0.04f * repFactor, handY)
                val elbow = Vec2(-0.19f + 0.06f * repFactor, lerp(0.45f, 0.22f, repFactor))

                drawFloorShadow(p(0f, 0f).x, scale * 0.82f)
                if (showGuides) {
                    drawLine(ElectricCyan.copy(alpha = 0.55f), p(hand.x, 0.26f), p(hand.x, 0.75f), 2.dp.toPx(), pathEffect = dashEffect)
                }

                drawLimb3D(p(foot.x, foot.y), p(knee.x, knee.y), limbT, false, false)
                drawLimb3D(p(knee.x, knee.y), p(hip.x, hip.y), limbT * 1.05f, false, false)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulder.x, shoulder.y), p(elbow.x, elbow.y), limbT * 0.88f, false, true)
                drawLimb3D(p(elbow.x, elbow.y), p(hand.x, hand.y), limbT * 0.82f, false, true)
                drawPropBarbell(p(hand.x, hand.y), scale * 0.09f)
                drawJoint(p(shoulder.x, shoulder.y), jointR, true)
            }

            DemoMotionType.RDL -> {
                val foot = Vec2(0.02f, 0.02f)
                val knee = Vec2(0.05f, 0.24f)
                val hip = Vec2(lerp(0.01f, -0.18f, repFactor), lerp(0.45f, 0.42f, repFactor))
                val shoulder = Vec2(lerp(0.02f, 0.21f, repFactor), lerp(0.69f, 0.49f, repFactor))
                val head = Vec2(shoulder.x + lerp(0.02f, 0.10f, repFactor), shoulder.y + lerp(0.09f, 0.03f, repFactor))
                val hand = Vec2(lerp(0.05f, 0.18f, repFactor), lerp(0.42f, 0.20f, repFactor))

                drawFloorShadow(p(0f, 0f).x, scale * 0.50f)
                if (showGuides) {
                    drawLine(ElectricCyan.copy(alpha = 0.55f), p(hip.x, hip.y), p(shoulder.x, shoulder.y), 2.dp.toPx(), pathEffect = dashEffect)
                }

                drawLimb3D(pFar(foot.x, foot.y), pFar(knee.x, knee.y), limbT * 0.9f, true, false)
                drawLimb3D(pFar(knee.x, knee.y), pFar(hip.x, hip.y), limbT * 0.98f, true, false)
                drawLimb3D(p(foot.x, foot.y), p(knee.x, knee.y), limbT, false, true)
                drawLimb3D(p(knee.x, knee.y), p(hip.x, hip.y), limbT * 1.1f, false, true)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulder.x, shoulder.y), p(hand.x, hand.y), limbT * 0.8f, false, false)
                drawPropBarbell(p(hand.x, hand.y), scale * 0.085f)
                drawJoint(p(hip.x, hip.y), jointR, true)
            }

            DemoMotionType.DUMBBELL_ROW -> {
                drawBench(-0.28f, 0.28f, 0.24f)
                val hip = Vec2(-0.18f, 0.44f)
                val shoulder = Vec2(0.18f, 0.46f)
                val supportHand = Vec2(0.19f, 0.26f)
                val supportKnee = Vec2(-0.16f, 0.26f)
                val foot = Vec2(-0.34f, 0.02f)
                val head = Vec2(0.30f, 0.48f)
                val pull = 1f - repFactor
                val hand = Vec2(lerp(0.18f, 0.04f, pull), lerp(0.14f, 0.34f, pull))
                val elbow = Vec2(lerp(0.18f, -0.02f, pull), lerp(0.30f, 0.56f, pull))

                drawFloorShadow(p(0f, 0f).x, scale * 0.72f)
                drawLimb3D(p(supportKnee.x, supportKnee.y), p(hip.x, hip.y), limbT * 0.95f, true, false)
                drawLimb3D(p(foot.x, foot.y), p(hip.x, hip.y), limbT, false, false)
                drawLimb3D(p(supportHand.x, supportHand.y), p(shoulder.x, shoulder.y), limbT * 0.8f, true, false)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulder.x, shoulder.y), p(elbow.x, elbow.y), limbT * 0.88f, false, true)
                drawLimb3D(p(elbow.x, elbow.y), p(hand.x, hand.y), limbT * 0.8f, false, true)
                drawDumbbell(p(hand.x, hand.y), scale * 0.036f)
                drawJoint(p(shoulder.x, shoulder.y), jointR, true)
                drawJoint(p(elbow.x, elbow.y), jointR * 0.85f, true)
            }

            DemoMotionType.MILITARY_PRESS -> {
                val foot = Vec2(0f, 0.02f)
                val knee = Vec2(0.01f, 0.25f)
                val hip = Vec2(0f, 0.45f)
                val shoulder = Vec2(0f, 0.68f)
                val head = Vec2(lerp(0.02f, -0.03f, repFactor), 0.78f)
                val press = 1f - repFactor
                val hand = Vec2(0.02f, lerp(0.62f, 0.88f, press))
                val elbow = Vec2(0.07f * (1f - press) + 0.02f, lerp(0.54f, 0.78f, press))

                drawFloorShadow(p(0f, 0f).x, scale * 0.4f)
                if (showGuides) {
                    drawLine(ElectricCyan.copy(alpha = 0.55f), p(0.02f, 0.50f), p(0.02f, 0.94f), 2.dp.toPx(), pathEffect = dashEffect)
                }

                drawLimb3D(p(foot.x, foot.y), p(knee.x, knee.y), limbT, false, false)
                drawLimb3D(p(knee.x, knee.y), p(hip.x, hip.y), limbT * 1.05f, false, false)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, false)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulder.x, shoulder.y), p(elbow.x, elbow.y), limbT * 0.88f, false, true)
                drawLimb3D(p(elbow.x, elbow.y), p(hand.x, hand.y), limbT * 0.8f, false, true)
                drawPropBarbell(p(hand.x, hand.y), scale * 0.075f)
                drawJoint(p(shoulder.x, shoulder.y), jointR, true)
            }

            DemoMotionType.LATERAL_RAISE -> {
                // Front 3D view!
                val lift = 1f - repFactor
                val hip = Vec2(0f, 0.44f)
                val shoulderL = Vec2(-0.12f, 0.67f)
                val shoulderR = Vec2(0.12f, 0.67f)
                val head = Vec2(0f, 0.79f)
                val footL = Vec2(-0.08f, 0.02f)
                val footR = Vec2(0.08f, 0.02f)
                val angle = lerp(-82f, 4f, lift) * (PI.toFloat() / 180f)
                val armLen = 0.25f
                val handL = shoulderL + Vec2(-cos(angle) * armLen, sin(angle) * armLen)
                val handR = shoulderR + Vec2(cos(angle) * armLen, sin(angle) * armLen)

                drawFloorShadow(p(0f, 0f).x, scale * 0.44f)
                drawLimb3D(p(footL.x, footL.y), p(-0.06f, 0.44f), limbT, false, false)
                drawLimb3D(p(footR.x, footR.y), p(0.06f, 0.44f), limbT, false, false)
                drawLimb3D(p(hip.x, hip.y), p(0f, 0.66f), torsoT * 1.15f, false, false)
                drawLimb3D(p(shoulderL.x, shoulderL.y), p(shoulderR.x, shoulderR.y), limbT * 1.05f, false, true)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulderL.x, shoulderL.y), p(handL.x, handL.y), limbT * 0.78f, false, true)
                drawLimb3D(p(shoulderR.x, shoulderR.y), p(handR.x, handR.y), limbT * 0.78f, false, true)
                drawDumbbell(p(handL.x, handL.y), scale * 0.032f)
                drawDumbbell(p(handR.x, handR.y), scale * 0.032f)
                drawJoint(p(shoulderL.x, shoulderL.y), jointR, true)
                drawJoint(p(shoulderR.x, shoulderR.y), jointR, true)
            }

            DemoMotionType.BICEP_CURL -> {
                val foot = Vec2(0f, 0.02f)
                val hip = Vec2(0f, 0.45f)
                val shoulder = Vec2(0f, 0.68f)
                val head = Vec2(0.02f, 0.78f)
                val elbow = Vec2(0.02f, 0.50f)
                val curl = 1f - repFactor
                val angle = lerp(-85f, 52f, curl) * (PI.toFloat() / 180f)
                val hand = elbow + Vec2(cos(angle) * 0.19f, sin(angle) * 0.19f)

                drawFloorShadow(p(0f, 0f).x, scale * 0.4f)
                drawLimb3D(p(foot.x, foot.y), p(hip.x, hip.y), limbT, false, false)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, false)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulder.x, shoulder.y), p(elbow.x, elbow.y), limbT * 0.92f, false, true)
                drawLimb3D(p(elbow.x, elbow.y), p(hand.x, hand.y), limbT * 0.8f, false, true)
                drawDumbbell(p(hand.x, hand.y), scale * 0.034f)
                drawJoint(p(elbow.x, elbow.y), jointR * 0.9f, true)
            }

            DemoMotionType.PLANK -> {
                val breathe = 0.008f * sin(rawPhase * 2f * PI.toFloat())
                val foot = Vec2(-0.42f, 0.03f)
                val elbow = Vec2(0.28f, 0.04f)
                val hand = Vec2(0.42f, 0.04f)
                val shoulder = Vec2(0.28f, 0.22f + breathe)
                val hip = Vec2(-0.07f, 0.17f + breathe)
                val head = Vec2(0.40f, 0.25f + breathe)

                drawFloorShadow(p(0f, 0f).x, scale * 0.88f)
                if (showGuides) {
                    drawLine(VoltLime.copy(alpha = 0.7f), p(foot.x, foot.y), p(head.x, head.y), 2.dp.toPx(), pathEffect = dashEffect)
                }
                drawLimb3D(pFar(foot.x, foot.y), pFar(hip.x, hip.y), limbT * 0.9f, true, false)
                drawLimb3D(p(foot.x, foot.y), p(hip.x, hip.y), limbT, false, false)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulder.x, shoulder.y), p(elbow.x, elbow.y), limbT * 0.86f, false, true)
                drawLimb3D(p(elbow.x, elbow.y), p(hand.x, hand.y), limbT * 0.78f, false, false)
                drawJoint(p(hip.x, hip.y), jointR, true)
                drawJoint(p(shoulder.x, shoulder.y), jointR, true)
            }

            DemoMotionType.HOLLOW_HOLD -> {
                val pulse = 0.015f * sin(rawPhase * 2f * PI.toFloat())
                val hip = Vec2(-0.04f, 0.06f)
                val shoulder = Vec2(0.22f, 0.18f + pulse)
                val head = Vec2(0.30f, 0.27f + pulse)
                val hand = Vec2(0.44f, 0.34f + pulse)
                val knee = Vec2(-0.24f, 0.13f + pulse)
                val foot = Vec2(-0.42f, 0.22f + pulse)

                drawFloorShadow(p(0f, 0f).x, scale * 0.54f)
                if (showGuides) {
                    drawLine(VoltLime.copy(alpha = 0.75f), p(-0.18f, 0.02f), p(0.14f, 0.02f), 3.dp.toPx())
                }
                drawLimb3D(p(foot.x, foot.y), p(knee.x, knee.y), limbT * 0.9f, false, false)
                drawLimb3D(p(knee.x, knee.y), p(hip.x, hip.y), limbT, false, true)
                drawLimb3D(p(hip.x, hip.y), p(shoulder.x, shoulder.y), torsoT, false, true)
                drawHead(p(head.x, head.y), headR)
                drawLimb3D(p(shoulder.x, shoulder.y), p(hand.x, hand.y), limbT * 0.78f, false, false)
                drawJoint(p(hip.x, hip.y), jointR, true)
            }
        }
    }
}

private fun DrawScope.drawStudioFloorGrid(
    w: Float,
    h: Float,
    floorY: Float,
    perspective3D: Boolean
) {
    val lineColor = Color(0xFF1F2B31)
    // Horizon line
    drawLine(
        color = Color(0xFF2B3A42),
        start = Offset(0f, floorY),
        end = Offset(w, floorY),
        strokeWidth = 1.5.dp.toPx()
    )
    // Perspective radial lines on floor
    val bottomY = h
    val cols = 7
    for (i in 0..cols) {
        val ratio = i.toFloat() / cols.toFloat()
        val topX = w * 0.12f + ratio * w * 0.76f
        val botX = if (perspective3D) {
            w * -0.18f + ratio * w * 1.36f
        } else topX
        drawLine(
            color = lineColor,
            start = Offset(topX, floorY),
            end = Offset(botX, bottomY),
            strokeWidth = 1.dp.toPx()
        )
    }
    // Horizontal depth lines
    for (r in 1..2) {
        val y = floorY + (bottomY - floorY) * (r / 3f)
        drawLine(
            color = lineColor.copy(alpha = 0.7f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.dp.toPx()
        )
    }
}
