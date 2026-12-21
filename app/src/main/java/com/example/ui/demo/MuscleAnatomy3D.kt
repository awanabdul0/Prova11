package com.example.ui.demo

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MuscleAmber
import com.example.ui.theme.MuscleCoral

enum class AnatomyZone(val label: String) {
    CHEST("Petto"),
    FRONT_DELT("Spalle"),
    REAR_DELT("Spalle post."),
    BICEPS("Bicipiti"),
    TRICEPS("Tricipiti"),
    FOREARMS("Avambracci"),
    ABS("Addome"),
    OBLIQUES("Obliqui"),
    TRAPS("Trapezio"),
    UPPER_BACK("Schiena alta"),
    LATS("Dorsali"),
    LOWER_BACK("Lombari"),
    GLUTES("Glutei"),
    QUADS("Quadricipiti"),
    HAMSTRINGS("Femorali"),
    CALVES("Polpacci")
}

data class MuscleActivationMap(
    val primary: Set<AnatomyZone>,
    val secondary: Set<AnatomyZone>
)

object MuscleAnatomyResolver {

    fun fromExercise(exercise: ExerciseEntity): MuscleActivationMap {
        val primary = resolveNames(exercise.primaryMuscles)
        val secondary = resolveNames(exercise.secondaryMuscles) - primary
        if (primary.isEmpty() && secondary.isEmpty()) {
            return fromExerciseName(exercise.name)
        }
        return MuscleActivationMap(primary, secondary)
    }

    fun fromExercises(exercises: List<ExerciseEntity>): MuscleActivationMap {
        val primary = mutableSetOf<AnatomyZone>()
        val secondary = mutableSetOf<AnatomyZone>()
        exercises.forEach {
            val map = fromExercise(it)
            primary.addAll(map.primary)
            secondary.addAll(map.secondary)
        }
        return MuscleActivationMap(primary, secondary - primary)
    }

    fun fromExerciseName(name: String): MuscleActivationMap {
        val n = name.lowercase()
        return when {
            n.contains("diamante") -> MuscleActivationMap(
                setOf(AnatomyZone.TRICEPS, AnatomyZone.CHEST),
                setOf(AnatomyZone.FRONT_DELT, AnatomyZone.ABS)
            )
            n.contains("push") || n.contains("piegament") -> MuscleActivationMap(
                setOf(AnatomyZone.CHEST, AnatomyZone.TRICEPS),
                setOf(AnatomyZone.FRONT_DELT, AnatomyZone.ABS)
            )
            n.contains("pike") -> MuscleActivationMap(
                setOf(AnatomyZone.FRONT_DELT, AnatomyZone.TRICEPS),
                setOf(AnatomyZone.CHEST, AnatomyZone.TRAPS)
            )
            n.contains("superman") || n.contains("y-t-w") -> MuscleActivationMap(
                setOf(AnatomyZone.UPPER_BACK, AnatomyZone.TRAPS, AnatomyZone.LOWER_BACK),
                setOf(AnatomyZone.REAR_DELT, AnatomyZone.GLUTES)
            )
            n.contains("squat") || n.contains("affond") -> MuscleActivationMap(
                setOf(AnatomyZone.QUADS, AnatomyZone.GLUTES),
                setOf(AnatomyZone.HAMSTRINGS, AnatomyZone.CALVES, AnatomyZone.ABS)
            )
            n.contains("ponte") || n.contains("glute") -> MuscleActivationMap(
                setOf(AnatomyZone.GLUTES, AnatomyZone.HAMSTRINGS),
                setOf(AnatomyZone.LOWER_BACK)
            )
            n.contains("polpacc") || n.contains("calf") -> MuscleActivationMap(
                setOf(AnatomyZone.CALVES),
                emptySet()
            )
            n.contains("plank") || n.contains("hollow") || n.contains("climber") -> MuscleActivationMap(
                setOf(AnatomyZone.ABS, AnatomyZone.OBLIQUES),
                setOf(AnatomyZone.FRONT_DELT, AnatomyZone.QUADS)
            )
            else -> MuscleActivationMap(setOf(AnatomyZone.CHEST, AnatomyZone.ABS), emptySet())
        }
    }

    private fun resolveNames(names: List<String>): Set<AnatomyZone> {
        val result = mutableSetOf<AnatomyZone>()
        names.forEach { raw ->
            val t = raw.lowercase()
            when {
                t.contains("pettor") || t.contains("petto") || t.contains("chest") -> result += AnatomyZone.CHEST
                t.contains("tricip") -> result += AnatomyZone.TRICEPS
                t.contains("bicip") -> result += AnatomyZone.BICEPS
                t.contains("avambr") -> result += AnatomyZone.FOREARMS
                t.contains("poster") && t.contains("spall") || t.contains("deltoide post") -> result += AnatomyZone.REAR_DELT
                t.contains("spall") || t.contains("deltoid") -> {
                    result += AnatomyZone.FRONT_DELT
                    result += AnatomyZone.REAR_DELT
                }
                t.contains("obliq") -> result += AnatomyZone.OBLIQUES
                t.contains("addom") || t.contains("core") || t.contains("retto") || t.contains("trasvers") -> result += AnatomyZone.ABS
                t.contains("trapez") -> result += AnatomyZone.TRAPS
                t.contains("lomb") || t.contains("erettor") -> result += AnatomyZone.LOWER_BACK
                t.contains("dorsal") -> result += AnatomyZone.LATS
                t.contains("schiena") || t.contains("romboid") -> {
                    result += AnatomyZone.UPPER_BACK
                    result += AnatomyZone.LATS
                }
                t.contains("glute") -> result += AnatomyZone.GLUTES
                t.contains("quadric") -> result += AnatomyZone.QUADS
                t.contains("femor") -> result += AnatomyZone.HAMSTRINGS
                t.contains("polpacc") || t.contains("cavigl") -> result += AnatomyZone.CALVES
            }
        }
        return result
    }
}

/**
 * Dual-view 3D sculpted anatomical muscle map (Front + Back) inspired by a matte-silver studio body
 * with glowing coral-red primary muscle striations and soft amber secondary highlights.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuscleAnatomy3DCard(
    activation: MuscleActivationMap,
    title: String = "Muscoli allenati",
    stageHeight: Dp = 216.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "muscle_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val primaryList = remember(activation) { activation.primary.toList() }
    val secondaryList = remember(activation) { activation.secondary.toList() }

    GlassCard(modifier = modifier.fillMaxWidth(), cornerRadius = 22.dp, strong = false) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot("Primari", MuscleCoral)
                    if (secondaryList.isNotEmpty()) {
                        LegendDot("Supporto", MuscleAmber)
                    }
                }
            }

            // Studio radial 3D stage with Front + Back sculpted figures
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF474E5A), Color(0xFF20252E), Color(0xFF101319))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Soft floor contact shadows
                    drawOval(
                        brush = Brush.radialGradient(
                            listOf(Color(0x99000000), Color.Transparent),
                            center = Offset(w * 0.27f, h * 0.90f),
                            radius = w * 0.16f
                        ),
                        topLeft = Offset(w * 0.11f, h * 0.855f),
                        size = Size(w * 0.32f, h * 0.085f)
                    )
                    drawOval(
                        brush = Brush.radialGradient(
                            listOf(Color(0x99000000), Color.Transparent),
                            center = Offset(w * 0.73f, h * 0.90f),
                            radius = w * 0.16f
                        ),
                        topLeft = Offset(w * 0.57f, h * 0.855f),
                        size = Size(w * 0.32f, h * 0.085f)
                    )

                    // Subtle divider reflection
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(w * 0.50f, h * 0.12f),
                        end = Offset(w * 0.50f, h * 0.88f),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Front figure (left)
                    drawSculptedBody(
                        cx = w * 0.27f,
                        topY = h * 0.06f,
                        bodyH = h * 0.83f,
                        isBack = false,
                        activation = activation,
                        pulse = pulse
                    )

                    // Back figure (right)
                    drawSculptedBody(
                        cx = w * 0.73f,
                        topY = h * 0.06f,
                        bodyH = h * 0.83f,
                        isBack = true,
                        activation = activation,
                        pulse = pulse
                    )
                }

                // Minimal Front / Back labels
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Text(
                        text = "FRONTE",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = Color(0xCCEEF2F6)
                    )
                    Text(
                        text = "RETRO",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = Color(0xCCEEF2F6)
                    )
                }
            }

            // Minimal active muscle pills
            if (primaryList.isNotEmpty() || secondaryList.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    primaryList.forEach { zone ->
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MuscleCoral.copy(alpha = 0.20f)
                        ) {
                            Text(
                                text = zone.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFB2A2),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    secondaryList.forEach { zone ->
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MuscleAmber.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = zone.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFD3AA),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun DrawScope.muscleHeatColor(
    zone: AnatomyZone,
    activation: MuscleActivationMap,
    pulse: Float
): Color? = when {
    zone in activation.primary -> MuscleCoral.copy(alpha = 0.82f * pulse)
    zone in activation.secondary -> MuscleAmber.copy(alpha = 0.50f * pulse)
    else -> null
}

private fun DrawScope.drawSculptedBody(
    cx: Float,
    topY: Float,
    bodyH: Float,
    isBack: Boolean,
    activation: MuscleActivationMap,
    pulse: Float
) {
    val s = bodyH / 100f // unit scale (100 units tall)

    // Matte silver sculptural body brush (inspired by reference image_1ab6b4c4.png)
    fun bodyBrush(centerX: Float, width: Float): Brush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF7B828D),
            Color(0xFFD6DBE2),
            Color(0xFFE9EDF2),
            Color(0xFF9EA6B2),
            Color(0xFF6B727D)
        ),
        startX = centerX - width * 0.5f,
        endX = centerX + width * 0.5f
    )

    val outlineStroke = Color(0x441B1F27)

    // 1. Head & Neck
    drawRoundRect(
        brush = bodyBrush(cx, 6.5f * s),
        topLeft = Offset(cx - 3.2f * s, topY + 11.2f * s),
        size = Size(6.4f * s, 5.2f * s),
        cornerRadius = CornerRadius(2f * s, 2f * s)
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE5EAF0), Color(0xFF9FA7B3), Color(0xFF5D646E)),
            center = Offset(cx - 1.2f * s, topY + 4.8f * s),
            radius = 8.5f * s
        ),
        topLeft = Offset(cx - 5.2f * s, topY + 0.5f * s),
        size = Size(10.4f * s, 12.2f * s)
    )

    // 2. Sculpted Torso Silhouette
    val torsoPath = Path().apply {
        moveTo(cx - 13.8f * s, topY + 17.5f * s)
        quadraticTo(cx, topY + 14.2f * s, cx + 13.8f * s, topY + 17.5f * s)
        cubicTo(
            cx + 14.8f * s, topY + 26f * s,
            cx + 11.4f * s, topY + 37f * s,
            cx + 9.2f * s, topY + 45.5f * s
        )
        quadraticTo(cx + 11.0f * s, topY + 51.5f * s, cx + 9.6f * s, topY + 55.0f * s)
        quadraticTo(cx, topY + 56.8f * s, cx - 9.6f * s, topY + 55.0f * s)
        quadraticTo(cx - 11.0f * s, topY + 51.5f * s, cx - 9.2f * s, topY + 45.5f * s)
        cubicTo(
            cx - 11.4f * s, topY + 37f * s,
            cx - 14.8f * s, topY + 26f * s,
            cx - 13.8f * s, topY + 17.5f * s
        )
        close()
    }
    drawPath(torsoPath, brush = bodyBrush(cx, 28f * s))
    drawPath(torsoPath, color = outlineStroke, style = Stroke(width = 0.7f * s))

    // 3. Arms (upper + forearm)
    for (dir in listOf(-1f, 1f)) {
        val shX = cx + dir * 13.6f * s
        val shY = topY + 19.8f * s
        val elX = cx + dir * 18.0f * s
        val elY = topY + 34.0f * s
        val wrX = cx + dir * 20.6f * s
        val wrY = topY + 49.0f * s

        // Deltoid cap
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFFE5EAF0), Color(0xFF9EA6B2), Color(0xFF6A717C)),
                center = Offset(shX - dir * 1f * s, shY - 0.5f * s),
                radius = 6f * s
            ),
            topLeft = Offset(shX - 4.4f * s, shY - 3.6f * s),
            size = Size(8.8f * s, 9.2f * s)
        )
        // Upper arm
        drawLine(
            brush = bodyBrush((shX + elX) * 0.5f, 7f * s),
            start = Offset(shX, shY + 1.5f * s),
            end = Offset(elX, elY),
            strokeWidth = 6.2f * s,
            cap = StrokeCap.Round
        )
        // Forearm
        drawLine(
            brush = bodyBrush((elX + wrX) * 0.5f, 5.4f * s),
            start = Offset(elX, elY),
            end = Offset(wrX, wrY),
            strokeWidth = 4.6f * s,
            cap = StrokeCap.Round
        )
        // Hand
        drawOval(
            color = Color(0xFFBCC3CD),
            topLeft = Offset(wrX - 2.3f * s, wrY - 0.8f * s),
            size = Size(4.6f * s, 5.4f * s)
        )
    }

    // 4. Legs (thigh + shin + foot)
    for (dir in listOf(-1f, 1f)) {
        val hipX = cx + dir * 6.0f * s
        val hipY = topY + 51.0f * s
        val kneeX = cx + dir * 7.2f * s
        val kneeY = topY + 72.5f * s
        val ankleX = cx + dir * 8.2f * s
        val ankleY = topY + 93.0f * s

        // Thigh
        drawLine(
            brush = bodyBrush((hipX + kneeX) * 0.5f, 10.5f * s),
            start = Offset(hipX, hipY),
            end = Offset(kneeX, kneeY),
            strokeWidth = 9.4f * s,
            cap = StrokeCap.Round
        )
        // Shin / Calf
        drawLine(
            brush = bodyBrush((kneeX + ankleX) * 0.5f, 7.6f * s),
            start = Offset(kneeX, kneeY),
            end = Offset(ankleX, ankleY),
            strokeWidth = 6.4f * s,
            cap = StrokeCap.Round
        )
        // Foot
        drawOval(
            color = Color(0xFFB3BBC6),
            topLeft = Offset(ankleX - 3.0f * s, ankleY - 1.2f * s),
            size = Size(6.2f * s, 4.0f * s)
        )
    }

    // 5. Anatomical Heat Muscle Overlays (Coral/Amber glowing striations)
    if (!isBack) {
        // === FRONT VIEW ===
        val chestCol = muscleHeatColor(AnatomyZone.CHEST, activation, pulse)
        if (chestCol != null) {
            for (dir in listOf(-1f, 1f)) {
                val pec = Path().apply {
                    moveTo(cx + dir * 1.1f * s, topY + 19.8f * s)
                    quadraticTo(cx + dir * 7.5f * s, topY + 18.0f * s, cx + dir * 11.4f * s, topY + 21.8f * s)
                    quadraticTo(cx + dir * 10.8f * s, topY + 27.6f * s, cx + dir * 6.0f * s, topY + 28.8f * s)
                    quadraticTo(cx + dir * 1.8f * s, topY + 28.6f * s, cx + dir * 0.8f * s, topY + 25.0f * s)
                    close()
                }
                drawPath(pec, brush = Brush.radialGradient(
                    listOf(chestCol, chestCol.copy(alpha = chestCol.alpha * 0.45f)),
                    center = Offset(cx + dir * 5.8f * s, topY + 23.6f * s),
                    radius = 7.5f * s
                ))
                // Fiber striation lines
                for (i in 0..2) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(cx + dir * 1.6f * s, topY + (21.6f + i * 2.2f) * s),
                        end = Offset(cx + dir * 9.8f * s, topY + (22.4f + i * 1.7f) * s),
                        strokeWidth = 0.6f * s
                    )
                }
            }
        }

        val absCol = muscleHeatColor(AnatomyZone.ABS, activation, pulse)
        if (absCol != null) {
            for (row in 0..2) {
                for (dir in listOf(-1f, 1f)) {
                    drawRoundRect(
                        color = absCol,
                        topLeft = Offset(cx + dir * 2.3f * s - 1.9f * s, topY + (30.5f + row * 4.9f) * s),
                        size = Size(3.8f * s, 4.0f * s),
                        cornerRadius = CornerRadius(1.2f * s, 1.2f * s)
                    )
                }
            }
        }

        val obliqCol = muscleHeatColor(AnatomyZone.OBLIQUES, activation, pulse)
        if (obliqCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    color = obliqCol,
                    topLeft = Offset(cx + dir * 7.6f * s - 2.3f * s, topY + 32.0f * s),
                    size = Size(4.6f * s, 13.0f * s)
                )
            }
        }

        val deltCol = muscleHeatColor(AnatomyZone.FRONT_DELT, activation, pulse)
        if (deltCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(deltCol, deltCol.copy(alpha = deltCol.alpha * 0.35f)),
                        center = Offset(cx + dir * 13.5f * s, topY + 20.6f * s),
                        radius = 5.2f * s
                    ),
                    topLeft = Offset(cx + dir * 13.5f * s - 4.0f * s, topY + 16.8f * s),
                    size = Size(8.0f * s, 8.2f * s)
                )
            }
        }

        val bicepsCol = muscleHeatColor(AnatomyZone.BICEPS, activation, pulse)
        if (bicepsCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    color = bicepsCol,
                    topLeft = Offset(cx + dir * 15.8f * s - 2.5f * s, topY + 24.0f * s),
                    size = Size(5.0f * s, 9.2f * s)
                )
            }
        }

        val forearmCol = muscleHeatColor(AnatomyZone.FOREARMS, activation, pulse)
        if (forearmCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawLine(
                    color = forearmCol,
                    start = Offset(cx + dir * 18.2f * s, topY + 35.5f * s),
                    end = Offset(cx + dir * 20.0f * s, topY + 46.5f * s),
                    strokeWidth = 3.8f * s,
                    cap = StrokeCap.Round
                )
            }
        }

        val quadCol = muscleHeatColor(AnatomyZone.QUADS, activation, pulse)
        if (quadCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(quadCol, quadCol.copy(alpha = quadCol.alpha * 0.35f)),
                        center = Offset(cx + dir * 6.5f * s, topY + 61.5f * s),
                        radius = 10f * s
                    ),
                    topLeft = Offset(cx + dir * 6.5f * s - 4.0f * s, topY + 52.0f * s),
                    size = Size(8.0f * s, 18.2f * s)
                )
            }
        }

        val calfCol = muscleHeatColor(AnatomyZone.CALVES, activation, pulse)
        if (calfCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    color = calfCol,
                    topLeft = Offset(cx + dir * 7.8f * s - 2.4f * s, topY + 75.0f * s),
                    size = Size(4.8f * s, 12.2f * s)
                )
            }
        }

        // Subtle sculptural midline
        drawLine(
            color = Color(0x33343A46),
            start = Offset(cx, topY + 20.0f * s),
            end = Offset(cx, topY + 49.0f * s),
            strokeWidth = 0.8f * s
        )
    } else {
        // === BACK VIEW ===
        val trapsCol = muscleHeatColor(AnatomyZone.TRAPS, activation, pulse)
        if (trapsCol != null) {
            val trap = Path().apply {
                moveTo(cx - 2.8f * s, topY + 14.2f * s)
                lineTo(cx + 2.8f * s, topY + 14.2f * s)
                lineTo(cx + 11.2f * s, topY + 19.6f * s)
                lineTo(cx, topY + 31.0f * s)
                lineTo(cx - 11.2f * s, topY + 19.6f * s)
                close()
            }
            drawPath(
                trap,
                brush = Brush.radialGradient(
                    listOf(trapsCol, trapsCol.copy(alpha = trapsCol.alpha * 0.45f)),
                    center = Offset(cx, topY + 21.0f * s),
                    radius = 12f * s
                )
            )
        }

        val upperBackCol = muscleHeatColor(AnatomyZone.UPPER_BACK, activation, pulse)
        val latsCol = muscleHeatColor(AnatomyZone.LATS, activation, pulse)
        val combinedLat = upperBackCol ?: latsCol
        if (combinedLat != null) {
            for (dir in listOf(-1f, 1f)) {
                val lat = Path().apply {
                    moveTo(cx + dir * 1.4f * s, topY + 22.0f * s)
                    lineTo(cx + dir * 11.6f * s, topY + 24.5f * s)
                    quadraticTo(cx + dir * 10.8f * s, topY + 34.5f * s, cx + dir * 6.4f * s, topY + 40.5f * s)
                    lineTo(cx + dir * 1.2f * s, topY + 37.5f * s)
                    close()
                }
                drawPath(
                    lat,
                    brush = Brush.radialGradient(
                        listOf(combinedLat, combinedLat.copy(alpha = combinedLat.alpha * 0.40f)),
                        center = Offset(cx + dir * 6.8f * s, topY + 30.0f * s),
                        radius = 11f * s
                    )
                )
                // Diagonal anatomical muscle fiber lines like the reference photo!
                for (i in 0..3) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.24f),
                        start = Offset(cx + dir * 1.8f * s, topY + (24.5f + i * 3.0f) * s),
                        end = Offset(cx + dir * 10.2f * s, topY + (25.5f + i * 2.2f) * s),
                        strokeWidth = 0.65f * s
                    )
                }
            }
        }

        val rearDeltCol = muscleHeatColor(AnatomyZone.REAR_DELT, activation, pulse)
        if (rearDeltCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(rearDeltCol, rearDeltCol.copy(alpha = rearDeltCol.alpha * 0.35f)),
                        center = Offset(cx + dir * 13.5f * s, topY + 20.6f * s),
                        radius = 5.2f * s
                    ),
                    topLeft = Offset(cx + dir * 13.5f * s - 4.0f * s, topY + 16.8f * s),
                    size = Size(8.0f * s, 8.2f * s)
                )
            }
        }

        val lowerBackCol = muscleHeatColor(AnatomyZone.LOWER_BACK, activation, pulse)
        if (lowerBackCol != null) {
            drawRoundRect(
                color = lowerBackCol,
                topLeft = Offset(cx - 5.2f * s, topY + 35.5f * s),
                size = Size(10.4f * s, 10.2f * s),
                cornerRadius = CornerRadius(3.5f * s, 3.5f * s)
            )
        }

        val tricepsCol = muscleHeatColor(AnatomyZone.TRICEPS, activation, pulse)
        if (tricepsCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(tricepsCol, tricepsCol.copy(alpha = tricepsCol.alpha * 0.38f)),
                        center = Offset(cx + dir * 15.8f * s, topY + 27.8f * s),
                        radius = 5.5f * s
                    ),
                    topLeft = Offset(cx + dir * 15.8f * s - 2.8f * s, topY + 23.2f * s),
                    size = Size(5.6f * s, 9.8f * s)
                )
            }
        }

        val gluteCol = muscleHeatColor(AnatomyZone.GLUTES, activation, pulse)
        if (gluteCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(gluteCol, gluteCol.copy(alpha = gluteCol.alpha * 0.42f)),
                        center = Offset(cx + dir * 4.4f * s, topY + 49.8f * s),
                        radius = 6.5f * s
                    ),
                    topLeft = Offset(cx + dir * 4.4f * s - 4.2f * s, topY + 44.8f * s),
                    size = Size(8.4f * s, 9.8f * s)
                )
            }
        }

        val hamCol = muscleHeatColor(AnatomyZone.HAMSTRINGS, activation, pulse)
        if (hamCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    color = hamCol,
                    topLeft = Offset(cx + dir * 6.6f * s - 3.6f * s, topY + 55.2f * s),
                    size = Size(7.2f * s, 15.0f * s)
                )
            }
        }

        val calfCol = muscleHeatColor(AnatomyZone.CALVES, activation, pulse)
        if (calfCol != null) {
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    color = calfCol,
                    topLeft = Offset(cx + dir * 7.8f * s - 2.8f * s, topY + 74.5f * s),
                    size = Size(5.6f * s, 13.0f * s)
                )
            }
        }

        // Sculpted spine ridge highlight (just like reference photo!)
        drawLine(
            color = Color(0x66FFFFFF),
            start = Offset(cx, topY + 15.0f * s),
            end = Offset(cx, topY + 47.0f * s),
            strokeWidth = 1.4f * s,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0x331E232B),
            start = Offset(cx, topY + 15.0f * s),
            end = Offset(cx, topY + 47.0f * s),
            strokeWidth = 0.6f * s
        )
    }
}
