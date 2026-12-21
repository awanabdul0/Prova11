package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.RankProgress
import com.example.ui.theme.MonoFontFamily

/**
 * Atmospheric Liquid Glass backdrop with soft radial aurora glows so frosted surfaces refract color.
 */
@Composable
fun GlassAtmosphereBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base vertical gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF060910), Color(0xFF0B111E), Color(0xFF070A11))
                    } else {
                        listOf(Color(0xFFEAF1FA), Color(0xFFF6F9FE), Color(0xFFE5EDF8))
                    }
                )
            )

            // Soft cyan aurora orb (top-left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isDark) Color(0x364CC9F0) else Color(0x3338BDF8),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.14f, h * 0.10f),
                    radius = w * 0.78f
                ),
                center = Offset(w * 0.14f, h * 0.10f),
                radius = w * 0.78f
            )

            // Soft coral-amber orb (mid-right, echoes the 3D muscle heat accent)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isDark) Color(0x2EFF5A3D) else Color(0x26FB923C),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.90f, h * 0.42f),
                    radius = w * 0.72f
                ),
                center = Offset(w * 0.90f, h * 0.42f),
                radius = w * 0.72f
            )

            // Soft indigo glow (bottom-left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isDark) Color(0x2C6366F1) else Color(0x1E818CF8),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.18f, h * 0.88f),
                    radius = w * 0.82f
                ),
                center = Offset(w * 0.18f, h * 0.88f),
                radius = w * 0.82f
            )
        }
        content()
    }
}

@Composable
fun glassBorderBrush(highlightAlpha: Float = 0.28f): Brush {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = highlightAlpha),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.14f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0x3394A3B8),
                Color.White.copy(alpha = 0.65f)
            )
        )
    }
}

@Composable
fun glassFillColor(strong: Boolean = false): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return when {
        isDark && strong -> Color(0x24FFFFFF)
        isDark -> Color(0x14FFFFFF)
        strong -> Color(0xDAFFFFFF)
        else -> Color(0xB8FFFFFF)
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val border = BorderStroke(1.dp, glassBorderBrush())
    val fill = glassFillColor(strong)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = fill,
            border = border,
            modifier = modifier,
            content = content
        )
    } else {
        Surface(
            shape = shape,
            color = fill,
            border = border,
            modifier = modifier,
            content = content
        )
    }
}

/**
 * Compact glass Rank / XP progress widget used on Dashboard and Profile.
 */
@Composable
fun RankProgressCard(
    rankProgress: RankProgress,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = rankProgress.progress,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.85f),
        label = "rank_xp_progress"
    )
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        strong = true,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        rankProgress.current.accentColor.copy(alpha = 0.9f),
                                        rankProgress.current.accentColor.copy(alpha = 0.35f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rankProgress.current.tierLabel.take(1),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF0A0D12)
                        )
                    }
                    Column {
                        Text(
                            text = rankProgress.current.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = rankProgress.current.tierLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = rankProgress.current.accentColor
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${rankProgress.xp} XP",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (rankProgress.next != null) "-${rankProgress.xpToNext} a ${rankProgress.next.tierLabel}" else "MAX",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            LinearProgressIndicator(
                progress = { animatedProgress },
                color = rankProgress.current.accentColor,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
            )
        }
    }
}
