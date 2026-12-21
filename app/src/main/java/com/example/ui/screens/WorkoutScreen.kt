package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ActiveExerciseState
import com.example.data.model.ActiveWorkoutState
import com.example.data.model.Difficulty
import com.example.data.model.ExerciseCategory
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineWithExercises
import com.example.data.model.XP_PER_SET
import com.example.data.model.XP_WORKOUT_BONUS
import com.example.data.model.SessionWithSets
import com.example.data.model.encodeStringList
import com.example.ui.components.ForzaPillBadge
import com.example.ui.components.RestTimerRing
import com.example.ui.demo.ExerciseLiveDemoCard
import com.example.ui.demo.MuscleAnatomy3DCard
import com.example.ui.demo.MuscleAnatomyResolver
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutScreen(
    activeWorkout: ActiveWorkoutState?,
    restTimer: com.example.ui.viewmodel.RestTimerState,
    routines: List<RoutineWithExercises>,
    exercises: List<ExerciseEntity>,
    sessions: List<SessionWithSets>,
    onStartRoutine: (RoutineWithExercises) -> Unit,
    onAddExerciseToActive: (ExerciseEntity) -> Unit,
    onAddSet: (Int) -> Unit,
    onUpdateSetValues: (Int, String, String?, String?) -> Unit,
    onToggleSetDone: (Int, String) -> Unit,
    onFinishWorkout: (Boolean, String) -> Unit,
    onCancelWorkout: () -> Unit,
    onStartTimer: (Int) -> Unit,
    onToggleTimerPause: () -> Unit,
    onAdjustTimer: (Int) -> Unit,
    onResetTimer: () -> Unit,
    onDeleteSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Sessione/Timer, 1 = Storico
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var demoExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var sessionNotes by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent)
    ) {
        // Minimal Sub-tabs
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                modifier = Modifier.testTag("workout_tab_session")
            ) {
                Text("Sessione")
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                modifier = Modifier.testTag("workout_tab_history")
            ) {
                Text("Storico")
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Rest Timer Card (always accessible!)
                item {
                    RestTimerCard(
                        restTimer = restTimer,
                        onStartPreset = onStartTimer,
                        onTogglePause = onToggleTimerPause,
                        onAdjust = onAdjustTimer,
                        onReset = onResetTimer
                    )
                }

                if (activeWorkout == null) {
                    item {
                        Text(
                            text = "Schede",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    items(routines, key = { it.routine.id }) { item ->
                        Surface(
                            onClick = { onStartRoutine(item) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.routine.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${item.items.size} esercizi • ${item.routine.focusTag}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Avvia ${item.routine.name}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { showAddExerciseDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Allenamento libero")
                        }
                    }
                } else {
                    // Active Workout Banner
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (activeWorkout.isTestSandbox)
                                MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(
                                1.dp,
                                if (activeWorkout.isTestSandbox) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (activeWorkout.isTestSandbox) {
                                            Icon(
                                                imageVector = Icons.Rounded.Science,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        ForzaPillBadge(
                                            text = if (activeWorkout.isTestSandbox) "SCHEDA DI TEST (SANDBOX)" else "IN CORSO",
                                            containerColor = if (activeWorkout.isTestSandbox)
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                            contentColor = if (activeWorkout.isTestSandbox)
                                                MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = onCancelWorkout) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Annulla sessione")
                                    }
                                }
                                Text(
                                    text = activeWorkout.routineName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${activeWorkout.completedSetsCount}/${activeWorkout.totalSetsCount} serie  •  +${activeWorkout.completedSetsCount * 15} XP",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (activeWorkout.isTestSandbox) {
                                    Text(
                                        text = "Questa scheda condivisa non si mescola al tuo storico personale finché non scegli di salvarla.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }

                    // Active Exercises
                    itemsIndexed(activeWorkout.exercises, key = { idx, ex -> "${ex.exerciseId}_$idx" }) { index, ex ->
                        ActiveExerciseCard(
                            exercise = ex,
                            onAddSet = { onAddSet(index) },
                            onUpdateSet = { setId, reps, kg -> onUpdateSetValues(index, setId, reps, kg) },
                            onToggleDone = { setId -> onToggleSetDone(index, setId) },
                            onStartRest = { onStartTimer(ex.restSeconds) },
                            onOpenDemo = {
                                demoExercise = exercises.firstOrNull { it.id == ex.exerciseId }
                                    ?: ExerciseEntity(
                                        id = ex.exerciseId,
                                        name = ex.name,
                                        category = ExerciseCategory.IMPORTATI.name,
                                        difficulty = Difficulty.INTERMEDIO.name,
                                        equipment = "Senza attrezzi",
                                        shortDescription = ex.note,
                                        tutorialStepsJson = encodeStringList(emptyList()),
                                        commonMistakesJson = encodeStringList(emptyList()),
                                        primaryMusclesJson = encodeStringList(emptyList()),
                                        secondaryMusclesJson = encodeStringList(emptyList()),
                                        benefitsJson = encodeStringList(emptyList()),
                                        defaultSets = ex.sets.size.coerceAtLeast(1),
                                        defaultReps = ex.targetReps,
                                        defaultRestSeconds = ex.restSeconds
                                    )
                            }
                        )
                    }

                    // Add exercise + finish buttons
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { showAddExerciseDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Aggiungi esercizio")
                            }
                            Button(
                                onClick = { showFinishDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("finish_workout_button")
                            ) {
                                Text("Termina", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            // Local History Tab
            HistoryTabContent(
                sessions = sessions,
                onDeleteSession = onDeleteSession
            )
        }
    }

    if (showAddExerciseDialog) {
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = { Text("Aggiungi esercizio") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(exercises, key = { it.id }) { ex ->
                        Surface(
                            onClick = {
                                onAddExerciseToActive(ex)
                                showAddExerciseDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(ex.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${ex.categoryEnum.label} • ${ex.defaultSets}x${ex.defaultReps}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) { Text("Chiudi") }
            }
        )
    }

    if (showFinishDialog && activeWorkout != null) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = {
                Text(if (activeWorkout.isTestSandbox) "Fine scheda di test" else "Salva nello storico locale")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (activeWorkout.isTestSandbox) {
                            "Hai completato ${activeWorkout.completedSetsCount} serie di test. Vuoi chiudere o salvare nel tuo storico?"
                        } else {
                            val earned = activeWorkout.completedSetsCount * XP_PER_SET + XP_WORKOUT_BONUS
                            "Hai completato ${activeWorkout.completedSetsCount} serie (+$earned XP con bonus sessione)."
                        }
                    )
                    OutlinedTextField(
                        value = sessionNotes,
                        onValueChange = { sessionNotes = it },
                        label = { Text("Note sessione (opzionale)") },
                        placeholder = { Text("es. Ottime sensazioni sui push-up!") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onFinishWorkout(true, sessionNotes)
                        sessionNotes = ""
                        showFinishDialog = false
                        selectedTab = 1
                    }
                ) {
                    Text("Salva nel mio storico")
                }
            },
            dismissButton = {
                if (activeWorkout.isTestSandbox) {
                    TextButton(
                        onClick = {
                            onFinishWorkout(false, "")
                            sessionNotes = ""
                            showFinishDialog = false
                        }
                    ) {
                        Text("Chiudi senza salvare")
                    }
                } else {
                    TextButton(onClick = { showFinishDialog = false }) { Text("Annulla") }
                }
            }
        )
    }

    demoExercise?.let { target ->
        Dialog(
            onDismissRequest = { demoExercise = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DEMO TECNICA LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = target.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { demoExercise = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Chiudi demo")
                        }
                    }
                    var modalTab by remember(target.id) { mutableIntStateOf(0) }
                    val activation = remember(target) { MuscleAnatomyResolver.fromExercise(target) }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = modalTab == 0,
                            onClick = { modalTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) { Text("Muscoli 3D") }
                        SegmentedButton(
                            selected = modalTab == 1,
                            onClick = { modalTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) { Text("Demo live") }
                    }
                    if (modalTab == 0) {
                        MuscleAnatomy3DCard(
                            activation = activation,
                            title = "Parti migliorate",
                            stageHeight = 220.dp
                        )
                    } else {
                        ExerciseLiveDemoCard(
                            exercise = target,
                            height = 240.dp
                        )
                    }
                    if (target.tutorialSteps.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            target.tutorialSteps.take(3).forEachIndexed { idx, step ->
                                Text(
                                    text = "${idx + 1}. $step",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { demoExercise = null },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Torna all'allenamento")
                    }
                }
            }
        }
    }
}

@Composable
private fun RestTimerCard(
    restTimer: com.example.ui.viewmodel.RestTimerState,
    onStartPreset: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onAdjust: (Int) -> Unit,
    onReset: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RestTimerRing(
                progress = restTimer.progress,
                remainingSeconds = restTimer.remainingSeconds,
                isRunning = restTimer.isRunning,
                finishedPulse = restTimer.finishedPulse,
                size = 148.dp
            )

            // Main Timer Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onAdjust(-15) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("-15s", fontFamily = MonoFontFamily)
                }
                Button(
                    onClick = onTogglePause,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (restTimer.isRunning) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("rest_timer_toggle_button")
                ) {
                    Icon(
                        imageVector = if (restTimer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (restTimer.isRunning) "Pausa" else "Avvia"
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (restTimer.isRunning) "Pausa" else "Avvia")
                }
                OutlinedButton(
                    onClick = { onAdjust(+15) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("+15s", fontFamily = MonoFontFamily)
                }
                IconButton(onClick = onReset) {
                    Icon(Icons.Rounded.Replay, contentDescription = "Reset timer")
                }
            }

            // Quick Presets
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(30, 45, 60, 90, 120, 180)) { sec ->
                    val label = if (sec >= 60 && sec % 60 == 0) "${sec / 60}m" else "${sec}s"
                    FilterChip(
                        selected = restTimer.totalSeconds == sec,
                        onClick = { onStartPreset(sec) },
                        label = { Text(label, fontFamily = MonoFontFamily) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: ActiveExerciseState,
    onAddSet: () -> Unit,
    onUpdateSet: (String, String?, String?) -> Unit,
    onToggleDone: (String) -> Unit,
    onStartRest: () -> Unit,
    onOpenDemo: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Target: ${exercise.targetReps}  •  Recupero ${exercise.restSeconds}s",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenDemo,
                    modifier = Modifier.testTag("workout_demo_button_${exercise.exerciseId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = "Apri demo live per ${exercise.name}",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onStartRest) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Avvia recupero ${exercise.restSeconds} secondi",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            if (exercise.note.isNotBlank()) {
                Text(
                    text = "Nota: ${exercise.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Header labels (Bodyweight home: only SET + REPS + DONE/+15 XP)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(40.dp))
                Text("REPS / TEMPO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Text("+15 XP", style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily), color = MaterialTheme.colorScheme.tertiary)
            }

            exercise.sets.forEach { set ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(36.dp)
                            .background(
                                if (set.completed) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${set.setNumber}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = if (set.completed) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedTextField(
                        value = set.repsText,
                        onValueChange = { onUpdateSet(set.id, it, "0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Checkbox(
                        checked = set.completed,
                        onCheckedChange = { onToggleDone(set.id) },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }

            TextButton(onClick = onAddSet, modifier = Modifier.height(48.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Aggiungi serie")
            }
        }
    }
}

@Composable
private fun HistoryTabContent(
    sessions: List<SessionWithSets>,
    onDeleteSession: (String) -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.ITALIAN) }

    if (sessions.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Nessuna sessione salvata",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(sessions, key = { it.session.id }) { item ->
            var expanded by remember { mutableStateOf(false) }
            val session = item.session
            val mins = (session.durationSeconds / 60).coerceAtLeast(1)
            Surface(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.routineName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = dateFormat.format(Date(session.finishedAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteSession(session.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Elimina sessione",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Dettagli"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ForzaPillBadge(text = "${session.completedSets} serie")
                        ForzaPillBadge(
                            text = "+${session.completedSets * XP_PER_SET + XP_WORKOUT_BONUS} XP",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                        ForzaPillBadge(
                            text = "${mins} min",
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (session.notes.isNotBlank()) {
                        Text(
                            text = session.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Spacer(modifier = Modifier.height(4.dp))
                            item.sets.groupBy { it.exerciseName }.forEach { (name, logs) ->
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                logs.sortedBy { it.setNumber }.forEach { log ->
                                    Text(
                                        text = "  Serie ${log.setNumber}: ${log.reps} reps",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface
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
