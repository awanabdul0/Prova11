package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineWithExercises
import com.example.ui.components.GlassCard
import com.example.ui.demo.ExerciseLiveDemoCard
import com.example.ui.demo.MuscleAnatomy3DCard
import com.example.ui.demo.MuscleAnatomyResolver
import com.example.ui.theme.MonoFontFamily

@Composable
fun ExerciseDetailScreen(
    exercise: ExerciseEntity,
    routines: List<RoutineWithExercises>,
    onBack: () -> Unit,
    onStartQuickWorkout: (ExerciseEntity) -> Unit,
    onAddToRoutine: (String, ExerciseEntity) -> Unit,
    onAskAi: (String) -> Unit,
    onDeleteCustom: (ExerciseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var showRoutineDialog by remember { mutableStateOf(false) }
    var stageTab by remember { mutableIntStateOf(0) } // 0 = Muscoli 3D, 1 = Demo Live
    val activation = remember(exercise) { MuscleAnatomyResolver.fromExercise(exercise) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Minimal Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Indietro"
                )
            }
            Text(
                text = exercise.difficultyEnum.label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.secondary
            )
            if (exercise.isCustom) {
                IconButton(
                    onClick = {
                        onDeleteCustom(exercise)
                        onBack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Elimina",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                Box(modifier = Modifier.size(48.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Switch between 3D Muscle Anatomy Map & Live Animated Demo
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = stageTab == 0,
                            onClick = { stageTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("detail_tab_muscles")
                        ) {
                            Text("Muscoli 3D")
                        }
                        SegmentedButton(
                            selected = stageTab == 1,
                            onClick = { stageTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("detail_tab_demo")
                        ) {
                            Text("Demo live")
                        }
                    }

                    Crossfade(
                        targetState = stageTab,
                        animationSpec = tween(220),
                        label = "detail_stage_crossfade"
                    ) { tab ->
                        if (tab == 0) {
                            MuscleAnatomy3DCard(
                                activation = activation,
                                title = "Parti migliorate",
                                stageHeight = 236.dp
                            )
                        } else {
                            ExerciseLiveDemoCard(
                                exercise = exercise,
                                height = 236.dp
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${exercise.defaultSets} serie  •  ${exercise.defaultReps}  •  ${exercise.defaultRestSeconds}s  •  Casa",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Clean Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onStartQuickWorkout(exercise) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_start_exercise_button")
                        ) {
                            Text("Allena (+XP)", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = { showRoutineDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_to_routine_button")
                        ) {
                            Text("A scheda")
                        }
                    }

                    TextButton(
                        onClick = {
                            onAskAi("Come migliorare \"${exercise.name}\" a casa senza attrezzi e quali muscoli lavora?")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ask_ai_about_exercise_button")
                    ) {
                        Text("Chiedi al Coach AI", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Steps
            if (exercise.tutorialSteps.isNotEmpty()) {
                item {
                    GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Esecuzione", style = MaterialTheme.typography.titleMedium)
                            exercise.tutorialSteps.forEachIndexed { index, step ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Mistakes
            if (exercise.commonMistakes.isNotEmpty()) {
                item {
                    GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Evita", style = MaterialTheme.typography.titleMedium)
                            exercise.commonMistakes.forEach { mistake ->
                                Text(
                                    text = "•  $mistake",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Benefits
            if (exercise.benefits.isNotEmpty()) {
                item {
                    GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Risultati", style = MaterialTheme.typography.titleMedium)
                            exercise.benefits.forEach { benefit ->
                                Text(
                                    text = "•  $benefit",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRoutineDialog) {
        AlertDialog(
            onDismissRequest = { showRoutineDialog = false },
            title = { Text("Aggiungi a scheda") },
            text = {
                if (routines.isEmpty()) {
                    Text("Nessuna scheda.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        routines.forEach { item ->
                            Surface(
                                onClick = {
                                    onAddToRoutine(item.routine.id, exercise)
                                    showRoutineDialog = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item.routine.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRoutineDialog = false }) {
                    Text("Chiudi")
                }
            }
        )
    }
}
