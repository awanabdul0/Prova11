package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.configureAppCheck
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineWithExercises
import com.example.data.model.SharedRoutinePayload
import com.example.data.model.computeRankProgress
import com.example.ui.components.ForzaPillBadge
import com.example.ui.components.GlassAtmosphereBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.RankProgressCard
import com.example.ui.demo.MuscleAnatomy3DCard
import com.example.ui.demo.MuscleAnatomyResolver
import com.example.ui.navigation.BottomTab
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExerciseDetailScreen
import com.example.ui.screens.ProfileShareScreen
import com.example.ui.screens.TikTokImportScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.ForzaLabTheme
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.ForzaViewModel
import com.example.ui.viewmodel.WorkoutRewardSummary

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: ForzaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE ViewModels, Compose UI, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        viewModel = ViewModelProvider(this)[ForzaViewModel::class.java]
        handleIntent(intent)

        setContent {
            val profile by viewModel.userProfile.collectAsStateWithLifecycle()
            ForzaLabTheme(darkTheme = profile.darkTheme) {
                ForzaLabApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val text = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!text.isNullOrBlank()) {
                        viewModel.handleIncomingTextOrLink(text)
                    }
                }
            }
            Intent.ACTION_VIEW -> {
                val dataUri = intent.data?.toString()
                if (!dataUri.isNullOrBlank()) {
                    viewModel.handleIncomingTextOrLink(dataUri)
                }
            }
        }
    }
}

@Composable
private fun ForzaLabApp(viewModel: ForzaViewModel) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()
    val pendingSharedPreview by viewModel.pendingSharedPreview.collectAsStateWithLifecycle()
    val rewardSummary by viewModel.rewardSummary.collectAsStateWithLifecycle()

    val tikTokUrl by viewModel.tikTokUrlInput.collectAsStateWithLifecycle()
    val tikTokNotes by viewModel.tikTokNotesInput.collectAsStateWithLifecycle()
    val tikTokMedia by viewModel.tikTokMediaUri.collectAsStateWithLifecycle()
    val tikTokMediaPreview by viewModel.tikTokMediaPreview.collectAsStateWithLifecycle()
    val tikTokMediaLoading by viewModel.tikTokMediaLoading.collectAsStateWithLifecycle()
    val tikTokState by viewModel.tikTokState.collectAsStateWithLifecycle()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isCoachResponding by viewModel.isCoachResponding.collectAsStateWithLifecycle()
    val coachPrefill by viewModel.coachPrefill.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(BottomTab.HOME) }
    var selectedExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showProfileShare by remember { mutableStateOf(false) }
    var exportTargetRoutine by remember { mutableStateOf<RoutineWithExercises?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(Unit) {
        viewModel.openTikTokSignal.collect {
            showProfileShare = false
            selectedExercise = null
            currentTab = BottomTab.TIKTOK
        }
    }

    val isSubScreenOpen = selectedExercise != null || showProfileShare

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    GlassAtmosphereBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                containerColor = Color.Transparent,
                bottomBar = {
                    if (!isExpanded && !isSubScreenOpen) {
                        NavigationBar(
                            containerColor = if (isDark) Color(0x990B101B) else Color(0xCCFFFFFF),
                            tonalElevation = 0.dp
                        ) {
                            BottomTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.iconFilled else tab.iconOutlined,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded && !isSubScreenOpen) {
                    NavigationRail(
                        containerColor = if (isDark) Color(0x880B101B) else Color(0xBBFFFFFF),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        BottomTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.iconFilled else tab.iconOutlined,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)

                    when {
                        showProfileShare -> {
                            ProfileShareScreen(
                                profile = profile,
                                routines = routines,
                                exportTargetRoutine = exportTargetRoutine,
                                onClearExportTarget = { exportTargetRoutine = null },
                                onBuildExportPayload = viewModel::buildExportPayload,
                                onUpdateProfile = viewModel::updateProfile,
                                onCreateRoutine = viewModel::createRoutine,
                                onDeleteRoutine = viewModel::deleteRoutine,
                                onParseImport = viewModel::parseSharedInput,
                                onStartSharedTest = { payload ->
                                    viewModel.startSharedTestWorkout(payload)
                                    showProfileShare = false
                                    currentTab = BottomTab.WORKOUT
                                },
                                onImportSharedToPersonal = viewModel::importSharedRoutineIntoPersonal,
                                onClearHistory = viewModel::clearAllHistory,
                                onShowToast = viewModel::showMessage,
                                onBack = {
                                    showProfileShare = false
                                    exportTargetRoutine = null
                                },
                                modifier = contentModifier
                            )
                        }
                        selectedExercise != null -> {
                            ExerciseDetailScreen(
                                exercise = selectedExercise!!,
                                routines = routines,
                                onBack = { selectedExercise = null },
                                onStartQuickWorkout = { ex ->
                                    viewModel.startQuickExerciseWorkout(ex)
                                    selectedExercise = null
                                    currentTab = BottomTab.WORKOUT
                                },
                                onAddToRoutine = { routineId, ex ->
                                    viewModel.addExerciseToRoutine(routineId, ex)
                                },
                                onAskAi = { prompt ->
                                    viewModel.queueCoachPrompt(prompt)
                                    selectedExercise = null
                                    currentTab = BottomTab.COACH
                                },
                                onDeleteCustom = { ex ->
                                    viewModel.deleteCustomExercise(ex.id)
                                },
                                modifier = contentModifier
                            )
                        }
                        else -> {
                            Crossfade(
                                targetState = currentTab,
                                animationSpec = androidx.compose.animation.core.tween(180),
                                label = "tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    BottomTab.HOME -> DashboardScreen(
                                        profile = profile,
                                        routines = routines,
                                        sessions = sessions,
                                        activeWorkout = activeWorkout,
                                        exerciseCount = exercises.size,
                                        onStartRoutine = { r ->
                                            viewModel.startRoutineWorkout(r)
                                            currentTab = BottomTab.WORKOUT
                                        },
                                        onResumeWorkout = { currentTab = BottomTab.WORKOUT },
                                        onOpenCatalog = { currentTab = BottomTab.CATALOG },
                                        onOpenTikTok = { currentTab = BottomTab.TIKTOK },
                                        onOpenCoach = { currentTab = BottomTab.COACH },
                                        onOpenProfileShare = {
                                            exportTargetRoutine = null
                                            showProfileShare = true
                                        },
                                        onOpenShareRoutine = { r ->
                                            exportTargetRoutine = r
                                            showProfileShare = true
                                        },
                                        modifier = contentModifier
                                    )
                                    BottomTab.CATALOG -> CatalogScreen(
                                        exercises = exercises,
                                        onExerciseClick = { selectedExercise = it },
                                        modifier = contentModifier
                                    )
                                    BottomTab.WORKOUT -> WorkoutScreen(
                                        activeWorkout = activeWorkout,
                                        restTimer = restTimer,
                                        routines = routines,
                                        exercises = exercises,
                                        sessions = sessions,
                                        onStartRoutine = viewModel::startRoutineWorkout,
                                        onAddExerciseToActive = viewModel::addExerciseToActiveWorkout,
                                        onAddSet = viewModel::addSetToActiveExercise,
                                        onUpdateSetValues = viewModel::updateActiveSetValues,
                                        onToggleSetDone = viewModel::toggleSetCompleted,
                                        onFinishWorkout = viewModel::finishActiveWorkout,
                                        onCancelWorkout = viewModel::cancelActiveWorkout,
                                        onStartTimer = viewModel::startRestTimer,
                                        onToggleTimerPause = viewModel::toggleRestTimerPause,
                                        onAdjustTimer = viewModel::adjustRestTimer,
                                        onResetTimer = viewModel::stopRestTimer,
                                        onDeleteSession = viewModel::deleteSession,
                                        modifier = contentModifier
                                    )
                                    BottomTab.TIKTOK -> TikTokImportScreen(
                                        urlInput = tikTokUrl,
                                        notesInput = tikTokNotes,
                                        mediaUri = tikTokMedia,
                                        mediaPreview = tikTokMediaPreview,
                                        mediaLoading = tikTokMediaLoading,
                                        importState = tikTokState,
                                        routines = routines,
                                        onUrlChange = viewModel::updateTikTokUrl,
                                        onNotesChange = viewModel::updateTikTokNotes,
                                        onMediaPicked = viewModel::updateTikTokMediaUri,
                                        onAnalyzeLink = viewModel::analyzeTikTokLink,
                                        onAnalyzeNotes = viewModel::analyzeTikTokFallbackNotes,
                                        onAnalyzeMedia = viewModel::analyzeTikTokFallbackMedia,
                                        onSaveExercise = viewModel::saveRecognizedExercise,
                                        onReset = viewModel::resetTikTokImport,
                                        modifier = contentModifier
                                    )
                                    BottomTab.COACH -> AiCoachScreen(
                                        messages = chatMessages,
                                        isResponding = isCoachResponding,
                                        prefillPrompt = coachPrefill,
                                        onConsumePrefill = viewModel::consumeCoachPrefill,
                                        onSendMessage = viewModel::sendCoachMessage,
                                        onClearChat = viewModel::clearCoachChat,
                                        modifier = contentModifier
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

    // Shared Routine Sandbox Preview Dialog
    pendingSharedPreview?.let { payload ->
        SharedRoutinePreviewDialog(
            payload = payload,
            onTryAsTest = {
                viewModel.startSharedTestWorkout(payload)
                showProfileShare = false
                selectedExercise = null
                currentTab = BottomTab.WORKOUT
            },
            onSaveToPersonal = {
                viewModel.importSharedRoutineIntoPersonal(payload)
            },
            onDismiss = viewModel::dismissSharedPreview
        )
    }

    // Post-Workout XP + Rank + 3D Muscle Summary Dialog
    rewardSummary?.let { summary ->
        val trainedEntities = exercises.filter { it.id in summary.trainedExerciseIds }
        val rankProg = computeRankProgress(profile.xp)
        WorkoutRewardDialog(
            summary = summary,
            rankProgress = rankProg,
            trainedExercises = trainedEntities,
            onDismiss = viewModel::dismissRewardSummary
        )
    }
}

@Composable
private fun WorkoutRewardDialog(
    summary: WorkoutRewardSummary,
    rankProgress: com.example.data.model.RankProgress,
    trainedExercises: List<ExerciseEntity>,
    onDismiss: () -> Unit
) {
    val activation = remember(trainedExercises) {
        MuscleAnatomyResolver.fromExercises(trainedExercises)
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            cornerRadius = 26.dp,
            strong = true
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "+${summary.xpEarned} XP",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = WarmAmber
                )
                Text(
                    text = if (summary.newRankTitle != null) {
                        "Nuovo rango: ${summary.newRankTitle}"
                    } else {
                        "${summary.completedSets} serie completate"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                RankProgressCard(rankProgress = rankProgress)

                if (summary.newlyUnlockedBadges.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        summary.newlyUnlockedBadges.take(2).forEach { badgeName ->
                            ForzaPillBadge(
                                text = "Badge: $badgeName",
                                containerColor = WarmAmber.copy(alpha = 0.22f),
                                contentColor = WarmAmber
                            )
                        }
                    }
                }

                MuscleAnatomy3DCard(
                    activation = activation,
                    title = "Zone migliorate",
                    stageHeight = 176.dp
                )

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Continua", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SharedRoutinePreviewDialog(
    payload: SharedRoutinePayload,
    onTryAsTest: () -> Unit,
    onSaveToPersonal: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
        },
        title = { Text("Scheda condivisa: ${payload.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ForzaPillBadge(
                    text = "Condivisa da ${payload.authorLabel} • ${payload.exercises.size} esercizi",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Puoi provarla subito in Modalità Test (senza mischiarla alle tue schede o al tuo storico) oppure salvarne una copia nel tuo profilo locale.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                payload.exercises.take(5).forEachIndexed { idx, ex ->
                    Text(
                        text = "${idx + 1}. ${ex.name} (${ex.targetSets}x${ex.targetReps})",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (payload.exercises.size > 5) {
                    Text(
                        text = "...e altri ${payload.exercises.size - 5} esercizi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onTryAsTest,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apri in Modalità Test")
                }
                OutlinedButton(
                    onClick = onSaveToPersonal,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Salva nelle mie schede")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Chiudi") }
        }
    )
}
