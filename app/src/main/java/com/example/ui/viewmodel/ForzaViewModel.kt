package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.LoadedMediaResult
import com.example.core.MediaLoader
import com.example.core.RestNotifier
import com.example.data.ai.GeminiCoachService
import com.example.data.ai.RecognizedExerciseDraft
import com.example.data.db.ForzaDatabase
import com.example.data.local.UserProfileStore
import com.example.data.model.ActiveExerciseState
import com.example.data.model.ActiveSetState
import com.example.data.model.ActiveWorkoutState
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineShareCodec
import com.example.data.model.RoutineWithExercises
import com.example.data.model.SessionWithSets
import com.example.data.model.SharedRoutinePayload
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutRoutineEntity
import com.example.data.model.WorkoutSessionEntity
import com.example.data.model.WorkoutSetLogEntity
import com.example.data.model.XP_PER_SET
import com.example.data.model.XP_WORKOUT_BONUS
import com.example.data.model.computeBadges
import com.example.data.model.computeRankProgress
import com.example.data.repository.ForzaRepository
import com.example.data.tiktok.TikTokExtractorService
import com.example.data.tiktok.TikTokLinkResult
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "ForzaViewModel"

data class RestTimerState(
    val totalSeconds: Int = 60,
    val remainingSeconds: Int = 60,
    val isRunning: Boolean = false,
    val finishedPulse: Boolean = false
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 0f else (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val isError: Boolean = false
)

data class WorkoutRewardSummary(
    val routineName: String,
    val xpEarned: Int,
    val completedSets: Int,
    val newRankTitle: String?,
    val newlyUnlockedBadges: List<String>,
    val trainedExerciseIds: List<String>
)

sealed interface TikTokImportState {
    data object Idle : TikTokImportState
    data object CheckingLink : TikTokImportState
    data class MetadataLoaded(val info: TikTokLinkResult.MetadataFound) : TikTokImportState
    data class FallbackPrompt(val reason: String, val url: String) : TikTokImportState
    data object AnalyzingWithAi : TikTokImportState
    data class DraftReady(
        val draft: RecognizedExerciseDraft,
        val sourceUrl: String,
        val originLabel: String
    ) : TikTokImportState
    data class Error(val message: String) : TikTokImportState
}

class ForzaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ForzaRepository = ForzaRepository(
        dao = ForzaDatabase.getInstance(application).forzaDao(),
        profileStore = UserProfileStore(application)
    )
    private val aiService = GeminiCoachService()
    private val tikTokService = TikTokExtractorService()

    val exercises: StateFlow<List<ExerciseEntity>> = repository.exercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<RoutineWithExercises>> = repository.routines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<SessionWithSets>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    // Active Workout & Sandbox Test Shared Routine
    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _pendingSharedPreview = MutableStateFlow<SharedRoutinePayload?>(null)
    val pendingSharedPreview: StateFlow<SharedRoutinePayload?> = _pendingSharedPreview.asStateFlow()

    private val _rewardSummary = MutableStateFlow<WorkoutRewardSummary?>(null)
    val rewardSummary: StateFlow<WorkoutRewardSummary?> = _rewardSummary.asStateFlow()

    fun dismissRewardSummary() {
        _rewardSummary.value = null
    }

    // Rest Timer
    private val _restTimer = MutableStateFlow(RestTimerState(60, 60, false))
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()
    private var timerJob: Job? = null

    // TikTok Import
    private val _tikTokUrlInput = MutableStateFlow("")
    val tikTokUrlInput: StateFlow<String> = _tikTokUrlInput.asStateFlow()

    private val _tikTokNotesInput = MutableStateFlow("")
    val tikTokNotesInput: StateFlow<String> = _tikTokNotesInput.asStateFlow()

    private val _tikTokMediaUri = MutableStateFlow<Uri?>(null)
    val tikTokMediaUri: StateFlow<Uri?> = _tikTokMediaUri.asStateFlow()

    private val _tikTokMediaPreview = MutableStateFlow<LoadedMediaResult?>(null)
    val tikTokMediaPreview: StateFlow<LoadedMediaResult?> = _tikTokMediaPreview.asStateFlow()

    private val _tikTokMediaLoading = MutableStateFlow(false)
    val tikTokMediaLoading: StateFlow<Boolean> = _tikTokMediaLoading.asStateFlow()

    private val _tikTokState = MutableStateFlow<TikTokImportState>(TikTokImportState.Idle)
    val tikTokState: StateFlow<TikTokImportState> = _tikTokState.asStateFlow()

    // AI Coach Chat
    private val aiHistory = mutableListOf<Content>()
    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                isUser = false,
                text = "Ciao! Chiedimi tecnica, varianti o recupero."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isCoachResponding = MutableStateFlow(false)
    val isCoachResponding: StateFlow<Boolean> = _isCoachResponding.asStateFlow()

    private val _coachPrefill = MutableStateFlow<String?>(null)
    val coachPrefill: StateFlow<String?> = _coachPrefill.asStateFlow()

    // Transient messages (snackbar/toast)
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private fun emitMessage(msg: String) {
        _events.tryEmit(msg)
    }

    fun showMessage(msg: String) {
        emitMessage(msg)
    }

    private val _openTikTokSignal = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val openTikTokSignal: SharedFlow<Unit> = _openTikTokSignal.asSharedFlow()

    // === Profile ===
    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            emitMessage("Profilo locale salvato")
        }
    }

    // === Incoming Shared Intents / Deep Links ===
    fun handleIncomingTextOrLink(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return
        if (trimmed.contains("forzalab://routine?data=")) {
            RoutineShareCodec.parseFromAnyInput(trimmed)
                .onSuccess { payload ->
                    _pendingSharedPreview.value = payload
                    emitMessage("Scheda di test ricevuta: ${payload.name}")
                }
                .onFailure { err ->
                    emitMessage(err.message ?: "Link scheda non valido")
                }
            return
        }
        val url = tikTokService.extractFirstUrl(trimmed)
        if (url != null && tikTokService.isLikelyTikTokUrl(url)) {
            _tikTokUrlInput.value = url
            _tikTokNotesInput.value = trimmed.replace(url, "").trim()
            _openTikTokSignal.tryEmit(Unit)
            emitMessage("Link TikTok importato in ForzaLab")
        } else if (trimmed.startsWith("{") && trimmed.contains("\"exercises\"")) {
            RoutineShareCodec.parseFromAnyInput(trimmed)
                .onSuccess { payload ->
                    _pendingSharedPreview.value = payload
                    emitMessage("Scheda JSON ricevuta: ${payload.name}")
                }
                .onFailure {
                    emitMessage("Testo ricevuto non riconosciuto come scheda valida")
                }
        }
    }

    fun dismissSharedPreview() {
        _pendingSharedPreview.value = null
    }

    fun parseSharedInput(rawInput: String): Result<SharedRoutinePayload> {
        return RoutineShareCodec.parseFromAnyInput(rawInput).onSuccess {
            _pendingSharedPreview.value = it
        }
    }

    fun startSharedTestWorkout(payload: SharedRoutinePayload) {
        val activeExercises = payload.exercises.map { ex ->
            ActiveExerciseState(
                exerciseId = ex.exerciseId,
                name = ex.name,
                targetReps = ex.targetReps,
                restSeconds = ex.restSeconds,
                note = ex.notes,
                sets = (1..ex.targetSets.coerceIn(1, 10)).map { setNum ->
                    ActiveSetState(
                        id = UUID.randomUUID().toString(),
                        setNumber = setNum,
                        repsText = ex.targetReps.filter { it.isDigit() || it == '-' }.ifBlank { "10" }.substringBefore("-"),
                        weightKgText = "0"
                    )
                }
            )
        }
        _activeWorkout.value = ActiveWorkoutState(
            routineId = null,
            routineName = payload.name,
            isTestSandbox = true,
            exercises = activeExercises
        )
        _pendingSharedPreview.value = null
        emitMessage("Modalità test avviata (separata dal tuo storico personale)")
    }

    fun importSharedRoutineIntoPersonal(payload: SharedRoutinePayload, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.importSharedRoutineToPersonal(payload)
            _pendingSharedPreview.value = null
            emitMessage("Scheda \"${payload.name}\" aggiunta alle tue schede personali")
            onDone(id)
        }
    }

    fun buildExportPayload(routine: RoutineWithExercises): SharedRoutinePayload {
        val catalogMap = exercises.value.associateBy { it.id }
        return RoutineShareCodec.buildPayload(
            routine = routine,
            catalogById = catalogMap,
            authorLabel = userProfile.value.name
        )
    }

    // === Routines & Catalog ===
    fun createRoutine(name: String, description: String, focusTag: String, estimatedMinutes: Int) {
        if (name.isBlank()) {
            emitMessage("Inserisci un nome per la scheda")
            return
        }
        viewModelScope.launch {
            repository.createRoutine(name, description, focusTag, estimatedMinutes)
            emitMessage("Scheda \"$name\" creata")
        }
    }

    fun updateRoutine(routine: WorkoutRoutineEntity) {
        viewModelScope.launch {
            repository.updateRoutine(routine)
            emitMessage("Scheda aggiornata")
        }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            repository.deleteRoutine(routineId)
            emitMessage("Scheda eliminata")
        }
    }

    fun addExerciseToRoutine(
        routineId: String,
        exercise: ExerciseEntity,
        sets: Int = exercise.defaultSets,
        reps: String = exercise.defaultReps,
        restSeconds: Int = exercise.defaultRestSeconds,
        notes: String = ""
    ) {
        viewModelScope.launch {
            repository.addExerciseToRoutine(routineId, exercise, sets, reps, restSeconds, notes)
            emitMessage("${exercise.name} aggiunto alla scheda")
        }
    }

    fun removeRoutineExercise(id: String) {
        viewModelScope.launch {
            repository.removeRoutineExercise(id)
        }
    }

    fun deleteCustomExercise(exerciseId: String) {
        viewModelScope.launch {
            repository.deleteCustomExercise(exerciseId)
            emitMessage("Esercizio personalizzato eliminato")
        }
    }

    // === Active Workout Session ===
    fun startRoutineWorkout(routineWithExercises: RoutineWithExercises) {
        val activeExercises = routineWithExercises.sortedItems.map { item ->
            ActiveExerciseState(
                exerciseId = item.exerciseId,
                name = item.exerciseName,
                targetReps = item.targetReps,
                restSeconds = item.restSeconds,
                note = item.notes,
                sets = (1..item.targetSets.coerceIn(1, 10)).map { setNum ->
                    val defaultReps = item.targetReps.substringBefore("-").filter { it.isDigit() }.ifBlank { "10" }
                    ActiveSetState(
                        id = UUID.randomUUID().toString(),
                        setNumber = setNum,
                        repsText = defaultReps,
                        weightKgText = "0"
                    )
                }
            )
        }
        _activeWorkout.value = ActiveWorkoutState(
            routineId = routineWithExercises.routine.id,
            routineName = routineWithExercises.routine.name,
            isTestSandbox = false,
            exercises = activeExercises
        )
    }

    fun startQuickExerciseWorkout(exercise: ExerciseEntity) {
        val defaultReps = exercise.defaultReps.substringBefore("-").filter { it.isDigit() }.ifBlank { "10" }
        _activeWorkout.value = ActiveWorkoutState(
            routineId = null,
            routineName = "Serie rapida: ${exercise.name}",
            isTestSandbox = false,
            exercises = listOf(
                ActiveExerciseState(
                    exerciseId = exercise.id,
                    name = exercise.name,
                    targetReps = exercise.defaultReps,
                    restSeconds = exercise.defaultRestSeconds,
                    sets = (1..exercise.defaultSets.coerceIn(1, 8)).map { n ->
                        ActiveSetState(UUID.randomUUID().toString(), n, defaultReps, "0")
                    }
                )
            )
        )
    }

    fun addExerciseToActiveWorkout(exercise: ExerciseEntity) {
        val current = _activeWorkout.value ?: ActiveWorkoutState(
            routineId = null,
            routineName = "Allenamento libero",
            isTestSandbox = false,
            exercises = emptyList()
        )
        val defaultReps = exercise.defaultReps.substringBefore("-").filter { it.isDigit() }.ifBlank { "10" }
        val newItem = ActiveExerciseState(
            exerciseId = exercise.id,
            name = exercise.name,
            targetReps = exercise.defaultReps,
            restSeconds = exercise.defaultRestSeconds,
            sets = (1..exercise.defaultSets.coerceIn(1, 6)).map { n ->
                ActiveSetState(UUID.randomUUID().toString(), n, defaultReps, "0")
            }
        )
        _activeWorkout.value = current.copy(exercises = current.exercises + newItem)
        emitMessage("${exercise.name} aggiunto alla sessione")
    }

    fun addSetToActiveExercise(exerciseIndex: Int) {
        _activeWorkout.update { session ->
            session ?: return@update null
            val updated = session.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex) ex else {
                    val last = ex.sets.lastOrNull()
                    val newSet = ActiveSetState(
                        id = UUID.randomUUID().toString(),
                        setNumber = ex.sets.size + 1,
                        repsText = last?.repsText ?: "10",
                        weightKgText = last?.weightKgText ?: "0"
                    )
                    ex.copy(sets = ex.sets + newSet)
                }
            }
            session.copy(exercises = updated)
        }
    }

    fun updateActiveSetValues(
        exerciseIndex: Int,
        setId: String,
        repsText: String? = null,
        weightText: String? = null
    ) {
        _activeWorkout.update { session ->
            session ?: return@update null
            val updated = session.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex) ex else {
                    ex.copy(
                        sets = ex.sets.map { s ->
                            if (s.id != setId) s else s.copy(
                                repsText = repsText ?: s.repsText,
                                weightKgText = weightText ?: s.weightKgText
                            )
                        }
                    )
                }
            }
            session.copy(exercises = updated)
        }
    }

    fun toggleSetCompleted(exerciseIndex: Int, setId: String) {
        var restToStart: Int? = null
        var deltaXp = 0
        var categoryTag = "CORPO_LIBERO"
        _activeWorkout.update { session ->
            session ?: return@update null
            val updated = session.exercises.mapIndexed { idx, ex ->
                if (idx != exerciseIndex) ex else {
                    categoryTag = exercises.value.firstOrNull { it.id == ex.exerciseId }?.category ?: "CORPO_LIBERO"
                    ex.copy(
                        sets = ex.sets.map { s ->
                            if (s.id != setId) s else {
                                val nextDone = !s.completed
                                deltaXp = if (nextDone) XP_PER_SET else -XP_PER_SET
                                if (nextDone) restToStart = ex.restSeconds
                                s.copy(completed = nextDone)
                            }
                        }
                    )
                }
            }
            session.copy(exercises = updated)
        }
        if (deltaXp != 0) {
            val prevProfile = userProfile.value
            val prevRank = computeRankProgress(prevProfile.xp).current
            viewModelScope.launch {
                repository.awardSetXp(deltaXp, if (deltaXp > 0) 1 else -1, categoryTag)
                if (deltaXp > 0) {
                    val newRank = computeRankProgress(prevProfile.xp + deltaXp).current
                    if (newRank != prevRank) {
                        emitMessage("+$deltaXp XP • Nuovo rango: ${newRank.title}!")
                    } else {
                        emitMessage("+$deltaXp XP")
                    }
                }
            }
        }
        restToStart?.let { startRestTimer(it) }
    }

    fun finishActiveWorkout(saveToPersonalHistory: Boolean, notes: String = "") {
        val current = _activeWorkout.value ?: return
        val now = System.currentTimeMillis()
        val durationSec = ((now - current.startedAt) / 1000L).toInt().coerceAtLeast(1)
        val doneSets = current.completedSetsCount
        val trainedIds = current.exercises
            .filter { ex -> ex.sets.any { it.completed } }
            .map { it.exerciseId }
            .ifEmpty { current.exercises.map { it.exerciseId } }

        if (saveToPersonalHistory) {
            val prevProfile = userProfile.value
            val prevRank = computeRankProgress(prevProfile.xp).current
            val prevBadges = computeBadges(prevProfile).filter { it.unlocked }.map { it.id }.toSet()

            val sessionId = "session_${UUID.randomUUID()}"
            val setLogs = mutableListOf<WorkoutSetLogEntity>()
            current.exercises.forEach { ex ->
                ex.sets.filter { it.completed }.forEach { s ->
                    setLogs += WorkoutSetLogEntity(
                        id = "log_${UUID.randomUUID()}",
                        sessionId = sessionId,
                        exerciseId = ex.exerciseId,
                        exerciseName = ex.name,
                        setNumber = s.setNumber,
                        reps = s.repsText.toIntOrNull() ?: 0,
                        weightKg = 0.0,
                        note = ex.note
                    )
                }
            }
            val sessionEntity = WorkoutSessionEntity(
                id = sessionId,
                routineName = if (current.isTestSandbox) "${current.routineName} (Test)" else current.routineName,
                routineId = current.routineId,
                startedAt = current.startedAt,
                finishedAt = now,
                durationSeconds = durationSec,
                totalVolumeKg = doneSets.toDouble(),
                completedSets = doneSets,
                notes = notes.trim()
            )
            val bonusXp = if (doneSets > 0) XP_WORKOUT_BONUS else 0
            val estimatedAfter = prevProfile.copy(
                xp = prevProfile.xp + bonusXp,
                totalWorkoutsCompleted = prevProfile.totalWorkoutsCompleted + 1
            )
            val nextRank = computeRankProgress(estimatedAfter.xp).current
            val unlockedNow = computeBadges(estimatedAfter)
                .filter { it.unlocked && it.id !in prevBadges }
                .map { it.title }

            viewModelScope.launch {
                repository.saveCompletedSession(sessionEntity, setLogs)
                if (bonusXp > 0) {
                    repository.awardWorkoutBonus(bonusXp)
                }
                _rewardSummary.value = WorkoutRewardSummary(
                    routineName = current.routineName,
                    xpEarned = doneSets * XP_PER_SET + bonusXp,
                    completedSets = doneSets,
                    newRankTitle = if (nextRank != prevRank) nextRank.title else null,
                    newlyUnlockedBadges = unlockedNow,
                    trainedExerciseIds = trainedIds
                )
            }
        } else {
            emitMessage("Test chiuso")
        }
        stopRestTimer()
        _activeWorkout.value = null
    }

    fun cancelActiveWorkout() {
        stopRestTimer()
        _activeWorkout.value = null
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            emitMessage("Allenamento rimosso dallo storico")
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllSessions()
            emitMessage("Storico locale svuotato")
        }
    }

    // === Rest Timer ===
    fun startRestTimer(seconds: Int) {
        timerJob?.cancel()
        val target = seconds.coerceIn(5, 600)
        _restTimer.value = RestTimerState(
            totalSeconds = target,
            remainingSeconds = target,
            isRunning = true,
            finishedPulse = false
        )
        runTimerLoop()
    }

    fun toggleRestTimerPause() {
        val current = _restTimer.value
        if (current.isRunning) {
            timerJob?.cancel()
            _restTimer.value = current.copy(isRunning = false)
        } else if (current.remainingSeconds > 0) {
            _restTimer.value = current.copy(isRunning = true, finishedPulse = false)
            runTimerLoop()
        } else {
            startRestTimer(current.totalSeconds)
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val current = _restTimer.value
        val nextRem = (current.remainingSeconds + deltaSeconds).coerceIn(0, 600)
        val nextTotal = maxOf(current.totalSeconds, nextRem).coerceAtLeast(10)
        _restTimer.value = current.copy(
            totalSeconds = if (deltaSeconds > 0 && nextRem > current.totalSeconds) nextRem else nextTotal,
            remainingSeconds = nextRem,
            finishedPulse = false
        )
    }

    fun stopRestTimer() {
        timerJob?.cancel()
        val base = userProfile.value.defaultRestSeconds
        _restTimer.value = RestTimerState(base, base, false, false)
    }

    private fun runTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_restTimer.value.remainingSeconds > 0) {
                delay(1000L)
                _restTimer.update { state ->
                    if (!state.isRunning) return@update state
                    val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                    state.copy(remainingSeconds = next, isRunning = next > 0)
                }
            }
            _restTimer.update { it.copy(isRunning = false, finishedPulse = true) }
            val prof = userProfile.value
            RestNotifier.notifyTimerFinished(
                context = getApplication(),
                vibrate = prof.vibrationEnabled,
                sound = prof.soundEnabled
            )
            emitMessage("Recupero terminato! Pronto per la prossima serie.")
        }
    }

    // === TikTok Importer ===
    fun updateTikTokUrl(url: String) {
        _tikTokUrlInput.value = url
    }

    fun updateTikTokNotes(notes: String) {
        _tikTokNotesInput.value = notes
    }

    fun updateTikTokMediaUri(uri: Uri?) {
        _tikTokMediaUri.value = uri
        if (uri == null) {
            _tikTokMediaPreview.value = null
            _tikTokMediaLoading.value = false
            return
        }
        viewModelScope.launch {
            _tikTokMediaLoading.value = true
            _tikTokMediaPreview.value = null
            MediaLoader.loadForAi(getApplication(), uri)
                .onSuccess { loaded ->
                    _tikTokMediaPreview.value = loaded
                    emitMessage(
                        if (loaded.isVideoFrame) "Clip pronta" else "Screenshot pronto"
                    )
                }
                .onFailure { err ->
                    _tikTokMediaUri.value = null
                    _tikTokState.value = TikTokImportState.Error(
                        err.message ?: "Impossibile leggere lo screenshot o la clip selezionata."
                    )
                }
            _tikTokMediaLoading.value = false
        }
    }

    fun resetTikTokImport() {
        _tikTokState.value = TikTokImportState.Idle
        _tikTokMediaUri.value = null
        _tikTokMediaPreview.value = null
        _tikTokMediaLoading.value = false
        _tikTokNotesInput.value = ""
    }

    fun analyzeTikTokLink() {
        val url = _tikTokUrlInput.value.trim()
        if (url.isBlank()) {
            _tikTokState.value = TikTokImportState.FallbackPrompt(
                reason = "Incolla un link TikTok oppure usa direttamente il fallback con note o screenshot.",
                url = ""
            )
            return
        }
        viewModelScope.launch {
            _tikTokState.value = TikTokImportState.CheckingLink
            when (val result = tikTokService.fetchMetadata(url)) {
                is TikTokLinkResult.MetadataFound -> {
                    _tikTokState.value = TikTokImportState.MetadataLoaded(result)
                    val combinedText = buildString {
                        appendLine("Titolo / didascalia TikTok: ${result.title}")
                        if (result.authorName.isNotBlank()) appendLine("Autore: @${result.authorName}")
                        if (_tikTokNotesInput.value.isNotBlank()) {
                            appendLine("Note aggiuntive: ${_tikTokNotesInput.value}")
                        }
                    }
                    val thumb = result.thumbnailBitmap
                    if (thumb != null) {
                        _tikTokState.value = TikTokImportState.AnalyzingWithAi
                        try {
                            val draft = aiService.extractExerciseFromImage(
                                bitmap = thumb,
                                jpegBytes = null,
                                extraNotes = combinedText,
                                sourceUrl = result.url
                            )
                            _tikTokState.value = TikTokImportState.DraftReady(
                                draft = draft,
                                sourceUrl = result.url,
                                originLabel = "${result.sourceMethod} + anteprima video"
                            )
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.w(TAG, "Multimodal TikTok thumbnail failed, falling back to text-only", e)
                            analyzeTextWithAi(
                                text = combinedText,
                                sourceUrl = result.url,
                                originLabel = "${result.sourceMethod} (@${result.authorName.ifBlank { "creator" }})"
                            )
                        }
                    } else {
                        analyzeTextWithAi(
                            text = combinedText,
                            sourceUrl = result.url,
                            originLabel = "${result.sourceMethod} (@${result.authorName.ifBlank { "creator" }})"
                        )
                    }
                }
                is TikTokLinkResult.FallbackNeeded -> {
                    _tikTokUrlInput.value = result.url.ifBlank { url }
                    _tikTokState.value = TikTokImportState.FallbackPrompt(
                        reason = result.reason,
                        url = result.url
                    )
                }
            }
        }
    }

    fun analyzeTikTokFallbackNotes() {
        val notes = _tikTokNotesInput.value.trim()
        if (notes.isBlank()) {
            emitMessage("Scrivi o incolla il testo/nome dell'esercizio dal video")
            return
        }
        viewModelScope.launch {
            analyzeTextWithAi(
                text = notes,
                sourceUrl = _tikTokUrlInput.value.trim(),
                originLabel = "Testo / note incollate"
            )
        }
    }

    fun analyzeTikTokFallbackMedia() {
        val cached = _tikTokMediaPreview.value
        val uri = _tikTokMediaUri.value
        if (cached == null && uri == null) {
            emitMessage("Seleziona prima uno screenshot o una clip breve")
            return
        }
        viewModelScope.launch {
            _tikTokState.value = TikTokImportState.AnalyzingWithAi
            try {
                val loaded = cached ?: MediaLoader.loadForAi(getApplication(), uri!!).getOrElse { err ->
                    _tikTokState.value = TikTokImportState.Error(
                        err.message ?: "Impossibile leggere lo screenshot o estrarre un fotogramma dal video."
                    )
                    return@launch
                }
                _tikTokMediaPreview.value = loaded
                val draft = aiService.extractExerciseFromImage(
                    bitmap = loaded.bitmap,
                    jpegBytes = loaded.jpegBytes,
                    extraNotes = _tikTokNotesInput.value.trim(),
                    sourceUrl = _tikTokUrlInput.value.trim()
                )
                _tikTokState.value = TikTokImportState.DraftReady(
                    draft = draft,
                    sourceUrl = _tikTokUrlInput.value.trim(),
                    originLabel = if (loaded.isVideoFrame) "Frame video analizzato con Gemini"
                    else "Screenshot analizzato con Gemini"
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "TikTok image AI timed out", e)
                _tikTokState.value = TikTokImportState.Error("Analisi scaduta. Riprova tra qualche secondo.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "TikTok image AI failed", e)
                _tikTokState.value = TikTokImportState.Error(
                    "Errore analisi immagine (${e.javaClass.simpleName}): ${e.localizedMessage ?: "verifica la connessione e riprova."}"
                )
            }
        }
    }

    private suspend fun analyzeTextWithAi(text: String, sourceUrl: String, originLabel: String) {
        _tikTokState.value = TikTokImportState.AnalyzingWithAi
        try {
            val draft = aiService.extractExerciseFromText(text, sourceUrl)
            _tikTokState.value = TikTokImportState.DraftReady(
                draft = draft,
                sourceUrl = sourceUrl,
                originLabel = originLabel
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "TikTok text AI timed out", e)
            _tikTokState.value = TikTokImportState.Error("Analisi scaduta. Riprova tra qualche secondo.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "TikTok text AI failed", e)
            _tikTokState.value = TikTokImportState.Error(
                "Errore riconoscimento AI (${e.javaClass.simpleName}): ${e.localizedMessage ?: "verifica la connessione e riprova."}"
            )
        }
    }

    fun saveRecognizedExercise(
        draft: RecognizedExerciseDraft,
        sourceUrl: String,
        targetRoutineId: String?,
        sets: Int,
        reps: String,
        restSeconds: Int
    ) {
        viewModelScope.launch {
            val entity = draft.copy(
                defaultSets = sets.coerceIn(1, 15),
                defaultReps = reps.ifBlank { draft.defaultReps },
                defaultRestSeconds = restSeconds.coerceIn(15, 300)
            ).toEntity(sourceUrl = sourceUrl)
            repository.saveExercise(entity)
            if (targetRoutineId != null) {
                repository.addExerciseToRoutine(
                    routineId = targetRoutineId,
                    exercise = entity,
                    targetSets = entity.defaultSets,
                    targetReps = entity.defaultReps,
                    restSeconds = entity.defaultRestSeconds,
                    notes = if (sourceUrl.isNotBlank()) "Importato da TikTok" else ""
                )
                emitMessage("\"${entity.name}\" salvato e aggiunto alla scheda!")
            } else {
                emitMessage("\"${entity.name}\" salvato nel catalogo!")
            }
            _tikTokState.value = TikTokImportState.Idle
            _tikTokMediaUri.value = null
            _tikTokMediaPreview.value = null
            _tikTokNotesInput.value = ""
        }
    }

    // === Gemini AI Coach ===
    fun queueCoachPrompt(prompt: String) {
        _coachPrefill.value = prompt
    }

    fun consumeCoachPrefill(): String? {
        val value = _coachPrefill.value
        _coachPrefill.value = null
        return value
    }

    fun sendCoachMessage(rawMessage: String) {
        val message = rawMessage.trim()
        if (message.isEmpty() || _isCoachResponding.value) return

        val userMsg = ChatMessage(isUser = true, text = message)
        val assistantMsgId = UUID.randomUUID().toString()
        val loadingMsg = ChatMessage(id = assistantMsgId, isUser = false, text = "", isStreaming = true)

        _chatMessages.update { it + userMsg + loadingMsg }
        _isCoachResponding.value = true

        viewModelScope.launch {
            val profile = userProfile.value
            val profileContext = "${profile.name}, livello ${profile.level}, obiettivo: ${profile.goal}, recupero default: ${profile.defaultRestSeconds}s"
            try {
                val reply = aiService.sendCoachMessageStream(
                    history = aiHistory.takeLast(8),
                    userMessage = message,
                    profileContext = profileContext,
                    onPartialText = { partial ->
                        _chatMessages.update { list ->
                            list.map { item ->
                                if (item.id == assistantMsgId) {
                                    item.copy(text = partial, isStreaming = true, isError = false)
                                } else item
                            }
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    aiHistory.add(content("user") { text(message) })
                    aiHistory.add(content("model") { text(reply) })
                    _chatMessages.update { list ->
                        list.map { item ->
                            if (item.id == assistantMsgId) {
                                item.copy(text = reply, isStreaming = false, isError = false)
                            } else item
                        }
                    }
                } else {
                    _chatMessages.update { list ->
                        list.map { item ->
                            if (item.id == assistantMsgId) {
                                item.copy(
                                    text = "Il modello ha restituito una risposta vuota. Riprova.",
                                    isStreaming = false,
                                    isError = true
                                )
                            } else item
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Coach AI timed out", e)
                _chatMessages.update { list ->
                    list.map { item ->
                        if (item.id == assistantMsgId) {
                            item.copy(
                                text = "Richiesta scaduta per timeout. Controlla la connessione e riprova.",
                                isStreaming = false,
                                isError = true
                            )
                        } else item
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Coach AI error", e)
                _chatMessages.update { list ->
                    list.map { item ->
                        if (item.id == assistantMsgId) {
                            item.copy(
                                text = "Errore Gemini: ${e.localizedMessage ?: "servizio non raggiungibile"}",
                                isStreaming = false,
                                isError = true
                            )
                        } else item
                    }
                }
            } finally {
                _isCoachResponding.value = false
            }
        }
    }

    fun clearCoachChat() {
        aiHistory.clear()
        _chatMessages.value = listOf(
            ChatMessage(
                isUser = false,
                text = "Nuova chat pronta."
            )
        )
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
