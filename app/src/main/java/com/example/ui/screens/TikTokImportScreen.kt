package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.LoadedMediaResult
import com.example.data.ai.RecognizedExerciseDraft
import com.example.data.model.ExerciseEntity
import com.example.data.model.RoutineWithExercises
import com.example.data.model.encodeStringList
import com.example.ui.demo.ExerciseLiveDemoCard
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.TikTokImportState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TikTokImportScreen(
    urlInput: String,
    notesInput: String,
    mediaUri: Uri?,
    mediaPreview: LoadedMediaResult?,
    mediaLoading: Boolean,
    importState: TikTokImportState,
    routines: List<RoutineWithExercises>,
    onUrlChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onMediaPicked: (Uri?) -> Unit,
    onAnalyzeLink: () -> Unit,
    onAnalyzeNotes: () -> Unit,
    onAnalyzeMedia: () -> Unit,
    onSaveExercise: (RecognizedExerciseDraft, String, String?, Int, String, Int) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showTextInput by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onMediaPicked(uri) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onMediaPicked(uri) }

    val fileImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onMediaPicked(uri) }

    val isBusy = importState is TikTokImportState.CheckingLink || importState is TikTokImportState.AnalyzingWithAi

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Importa",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Link TikTok, screenshot o testo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Single Clean Input Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(spring(stiffness = 340f, dampingRatio = 0.85f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = onUrlChange,
                        placeholder = { Text("Incolla link TikTok...") },
                        singleLine = true,
                        trailingIcon = {
                            if (urlInput.isNotEmpty()) {
                                IconButton(onClick = { onUrlChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Pulisci")
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        val pasted = cb?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                        if (pasted.isNotBlank()) onUrlChange(pasted.trim())
                                    }
                                ) {
                                    Icon(Icons.Rounded.ContentPaste, contentDescription = "Incolla")
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tiktok_url_input")
                    )

                    Button(
                        onClick = onAnalyzeLink,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tiktok_analyze_link_button")
                    ) {
                        if (importState is TikTokImportState.CheckingLink) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Estrai", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Compact Media Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tiktok_pick_image_button")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Foto", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                videoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tiktok_pick_video_button")
                        ) {
                            Icon(Icons.Rounded.VideoFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clip", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { fileImagePicker.launch(arrayOf("image/*")) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tiktok_pick_file_button")
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("File", maxLines = 1)
                        }
                    }

                    // Preview if selected
                    if (mediaLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        }
                    } else if (mediaPreview != null || mediaUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        ) {
                            if (mediaPreview != null) {
                                Image(
                                    bitmap = mediaPreview.bitmap.asImageBitmap(),
                                    contentDescription = "Screenshot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                AsyncImage(
                                    model = mediaUri,
                                    contentDescription = "Media",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            IconButton(
                                onClick = { onMediaPicked(null) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .background(Color(0x99000000), CircleShape)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Rimuovi", tint = Color.White)
                            }
                        }

                        Button(
                            onClick = onAnalyzeMedia,
                            enabled = !isBusy && !mediaLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tiktok_analyze_media_button")
                        ) {
                            Text("Analizza foto", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Inline status feedback (clean & compact)
        when (importState) {
            is TikTokImportState.AnalyzingWithAi -> item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Analisi AI...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is TikTokImportState.FallbackPrompt -> item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = importState.reason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            is TikTokImportState.Error -> item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = importState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onReset) {
                            Icon(Icons.Rounded.Close, contentDescription = "Chiudi")
                        }
                    }
                }
            }
            is TikTokImportState.DraftReady -> item {
                RecognizedDraftCard(
                    draft = importState.draft,
                    sourceUrl = importState.sourceUrl,
                    routines = routines,
                    onSave = onSaveExercise,
                    onDiscard = onReset
                )
            }
            else -> Unit
        }

        // Optional text / note fallback (compact expandable card)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(spring(stiffness = 340f, dampingRatio = 0.85f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Oppure da testo", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(
                            onClick = { showTextInput = !showTextInput },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (showTextInput) "Chiudi" else "Scrivi")
                        }
                    }
                    AnimatedVisibility(visible = showTextInput || notesInput.isNotBlank() || importState is TikTokImportState.FallbackPrompt) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = notesInput,
                                onValueChange = onNotesChange,
                                placeholder = { Text("Es. Pike push-up rialzati 4x8") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tiktok_notes_input")
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Pike push-up", "Face pull", "Bulgarian squat").forEach { sample ->
                                    SuggestionChip(
                                        onClick = { onNotesChange(sample) },
                                        label = { Text(sample, style = MaterialTheme.typography.bodySmall) },
                                        modifier = Modifier.height(48.dp)
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onAnalyzeNotes,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("tiktok_analyze_notes_button")
                            ) {
                                Text("Riconosci")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecognizedDraftCard(
    draft: RecognizedExerciseDraft,
    sourceUrl: String,
    routines: List<RoutineWithExercises>,
    onSave: (RecognizedExerciseDraft, String, String?, Int, String, Int) -> Unit,
    onDiscard: () -> Unit
) {
    var selectedRoutineId by remember(routines) { mutableStateOf(routines.firstOrNull()?.routine?.id) }
    var setsText by remember(draft) { mutableStateOf(draft.defaultSets.toString()) }
    var repsText by remember(draft) { mutableStateOf(draft.defaultReps) }
    var restText by remember(draft) { mutableStateOf(draft.defaultRestSeconds.toString()) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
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
                Text(
                    text = draft.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDiscard) {
                    Icon(Icons.Rounded.Close, contentDescription = "Scarta")
                }
            }

            val previewEntity = remember(draft, sourceUrl) {
                ExerciseEntity(
                    id = "draft_preview_${draft.name.lowercase().replace(" ", "_")}",
                    name = draft.name,
                    category = draft.category.name,
                    difficulty = draft.difficulty.name,
                    equipment = draft.equipment,
                    shortDescription = draft.shortDescription,
                    tutorialStepsJson = encodeStringList(draft.tutorialSteps),
                    commonMistakesJson = encodeStringList(draft.commonMistakes),
                    primaryMusclesJson = encodeStringList(draft.primaryMuscles),
                    secondaryMusclesJson = encodeStringList(draft.secondaryMuscles),
                    benefitsJson = encodeStringList(draft.benefits),
                    defaultSets = draft.defaultSets,
                    defaultReps = draft.defaultReps,
                    defaultRestSeconds = draft.defaultRestSeconds,
                    sourceUrl = sourceUrl,
                    isCustom = true
                )
            }
            ExerciseLiveDemoCard(exercise = previewEntity, height = 186.dp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = setsText,
                    onValueChange = { setsText = it.filter(Char::isDigit) },
                    label = { Text("Serie") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it },
                    label = { Text("Reps") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = restText,
                    onValueChange = { restText = it.filter(Char::isDigit) },
                    label = { Text("Rec") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier.weight(1f)
                )
            }

            if (routines.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    routines.forEach { item ->
                        FilterChip(
                            selected = selectedRoutineId == item.routine.id,
                            onClick = {
                                selectedRoutineId = if (selectedRoutineId == item.routine.id) null else item.routine.id
                            },
                            label = { Text(item.routine.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            border = null,
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onSave(
                        draft,
                        sourceUrl,
                        selectedRoutineId,
                        setsText.toIntOrNull() ?: draft.defaultSets,
                        repsText,
                        restText.toIntOrNull() ?: draft.defaultRestSeconds
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_tiktok_exercise_button")
            ) {
                Text("Salva", fontWeight = FontWeight.Bold)
            }
        }
    }
}
