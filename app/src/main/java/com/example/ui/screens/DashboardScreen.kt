package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ActiveWorkoutState
import com.example.data.model.RoutineWithExercises
import com.example.data.model.SessionWithSets
import com.example.data.model.UserProfile
import com.example.data.model.computeBadges
import com.example.data.model.computeRankProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.RankProgressCard
import com.example.ui.theme.MonoFontFamily

@Composable
fun DashboardScreen(
    profile: UserProfile,
    routines: List<RoutineWithExercises>,
    sessions: List<SessionWithSets>,
    activeWorkout: ActiveWorkoutState?,
    exerciseCount: Int,
    onStartRoutine: (RoutineWithExercises) -> Unit,
    onResumeWorkout: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenTikTok: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenProfileShare: () -> Unit,
    onOpenShareRoutine: (RoutineWithExercises) -> Unit,
    modifier: Modifier = Modifier
) {
    val rankProgress = remember(profile.xp) { computeRankProgress(profile.xp) }
    val unlockedCount = remember(profile) { computeBadges(profile).count { it.unlocked } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Minimal Glass Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ciao, ${profile.name}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Casa • Senza attrezzi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                GlassCard(
                    cornerRadius = 99.dp,
                    strong = true,
                    onClick = onOpenProfileShare,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("profile_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Profilo e badge",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Sleek Rank & XP Glass Card
        item {
            RankProgressCard(
                rankProgress = rankProgress,
                onClick = onOpenProfileShare
            )
        }

        // Hero Home Workout Card
        item {
            GlassCard(
                cornerRadius = 22.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_training),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE8070A10),
                                        Color(0xAA070A10),
                                        Color(0x28070A10)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (activeWorkout != null) "IN CORSO" else "OGGI • +15 XP / SERIE",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeWorkout?.routineName
                                        ?: routines.firstOrNull()?.routine?.name
                                        ?: "Allenamento",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color(0xFFF4F7FB),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (activeWorkout != null) {
                                        "${activeWorkout.completedSetsCount}/${activeWorkout.totalSetsCount} serie"
                                    } else {
                                        "$exerciseCount esercizi a casa"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                    color = Color(0xFFC8D3E0)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (activeWorkout != null) onResumeWorkout()
                                    else routines.firstOrNull()?.let(onStartRoutine) ?: onOpenCatalog()
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hero_start_workout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (activeWorkout != null) "Riprendi" else "Avvia",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Minimal Glass Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassStatTile(sessions.size.toString(), "Sessioni", Modifier.weight(1f))
                GlassStatTile(profile.totalSetsCompleted.toString(), "Serie", Modifier.weight(1f))
                GlassStatTile("$unlockedCount/8", "Badge", Modifier.weight(1f), onClick = onOpenProfileShare)
            }
        }

        // Quick Glass Tools
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickGlassAction(
                    title = "TikTok",
                    subtitle = "Importa",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenTikTok,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_tiktok_card")
                )
                QuickGlassAction(
                    title = "Coach AI",
                    subtitle = "Chiedi ora",
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onOpenCoach,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_coach_card")
                )
            }
        }

        // Routines Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Schede",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = onOpenProfileShare,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("manage_share_button")
                ) {
                    Text("Badge", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        items(routines, key = { it.routine.id }) { item ->
            RoutineGlassCard(
                routineWithExercises = item,
                onStart = { onStartRoutine(item) },
                onShare = { onOpenShareRoutine(item) }
            )
        }
    }
}

@Composable
private fun GlassStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    GlassCard(
        cornerRadius = 16.dp,
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickGlassAction(
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 16.dp,
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(3.dp)
                    .background(accentColor, RoundedCornerShape(99.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RoutineGlassCard(
    routineWithExercises: RoutineWithExercises,
    onStart: () -> Unit,
    onShare: () -> Unit
) {
    val routine = routineWithExercises.routine
    GlassCard(
        cornerRadius = 18.dp,
        onClick = onStart,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${routine.focusTag}  •  ${routineWithExercises.items.size} es  •  ${routine.estimatedMinutes} min",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            IconButton(onClick = onShare) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Condividi",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
            Surface(
                onClick = onStart,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Avvia ${routine.name}",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
