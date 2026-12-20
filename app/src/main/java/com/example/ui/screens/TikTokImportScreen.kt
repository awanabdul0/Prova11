package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ai.RecognizedExerciseDraft
import com.example.data.model.RoutineWithExercises
import com.example.ui.components.ForzaPillBadge
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.TikTokImportState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TikTokImportScreen(
    urlInput: String,
    notesInput: String,
    mediaUri: Uri?,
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
    // Zero-permission Android Photo Picker (images & short video clips)
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onMediaPicked(uri)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tiktok_scanner),
                        contentDescription = "Importa da TikTok con riconoscimento AI",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xE60B0D0E), Color(0x990B0D0E), Color(0x440B0D0E))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        ForzaPillBadge(
                            text = "IMPORTA DA TIKTOK",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                            contentColor = MaterialTheme.colorScheme.secondary,
                            icon = Icons.Rounded.AutoAwesome
                        )
                        Column {
                            Text(
                                text = "Estrai e aggiungi alla scheda",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color(0xFFF5F7F2)
                            )
                            Text(
                                text = "Incolla un link TikTok o usa screenshot e note come fallback rapido.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD0D7DA)
                            )
                        }
                    }
                }
            }
        }

        // Step 1: Link Input
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("1. Incolla link TikTok", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = onUrlChange,
                        placeholder = { Text("https://www.tiktok.com/@creator/video/...") },
                        singleLine = true,
                        trailingIcon = {
                            if (urlInput.isNotEmpty()) {
                                IconButton(onClick = { onUrlChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Pulisci link")
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tiktok_url_input")
                    )
                    Button(
                        onClick = onAnalyzeLink,
                        enabled = importState !is TikTokImportState.CheckingLink && importState !is TikTokImportState.AnalyzingWithAi,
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
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Lettura metadati TikTok...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Prova estrazione dal link", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Fallback Banner if link wasn't directly readable
        if (importState is TikTokImportState.FallbackPrompt) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Fallback rapido attivato",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = importState.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Analyzing state
        if (importState is TikTokImportState.AnalyzingWithAi) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Column {
                            Text(
                                text = "Gemini sta riconoscendo l'esercizio...",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Generazione di tutorial, muscoli, errori comuni e serie consigliate.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Error state
        if (importState is TikTokImportState.Error) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = importState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onReset) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Riprova")
                        }
                    }
                }
            }
        }

        // Draft Preview Card
        if (importState is TikTokImportState.DraftReady) {
            item {
                RecognizedDraftCard(
                    draft = importState.draft,
                    originLabel = importState.originLabel,
                    sourceUrl = importState.sourceUrl,
                    routines = routines,
                    onSave = onSaveExercise,
                    onDiscard = onReset
                )
            }
        }

        // Step 2: Quick Fallback (Text/Notes + Screenshot/Clip)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (importState is TikTokImportState.FallbackPrompt) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Notes, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("2. Fallback rapido: note o screenshot", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = onNotesChange,
                        label = { Text("Didascalia, nome esercizio o note del video") },
                        placeholder = { Text("Es. Pike push-up rialzati 4x8 per spalle esplosive...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tiktok_notes_input")
                    )
                    OutlinedButton(
                        onClick = onAnalyzeNotes,
                        enabled = importState !is TikTokImportState.AnalyzingWithAi,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tiktok_analyze_notes_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Riconosci da testo / note")
                    }

                    // Screenshot / Short Clip Picker
                    if (mediaUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        ) {
                            AsyncImage(
                                model = mediaUri,
                                contentDescription = "Anteprima screenshot selezionato",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = { onMediaPicked(null) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .background(Color(0x99000000), RoundedCornerShape(999.dp))
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Rimuovi media", tint = Color.White)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                mediaPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tiktok_pick_media_button")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (mediaUri == null) "Screenshot / clip" else "Cambia")
                        }
                        if (mediaUri != null) {
                            Button(
                                onClick = onAnalyzeMedia,
                                enabled = importState !is TikTokImportState.AnalyzingWithAi,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tiktok_analyze_media_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analizza frame")
                            }
                        }
                    }
                    Text(
                        text = "Suggerimento: puoi anche toccare \"Condividi\" direttamente da TikTok e scegliere ForzaLab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecognizedDraftCard(
    draft: RecognizedExerciseDraft,
    originLabel: String,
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
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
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
                ForzaPillBadge(
                    text = originLabel,
                    icon = Icons.Rounded.CheckCircle,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDiscard) {
                    Icon(Icons.Rounded.Close, contentDescription = "Scarta bozza")
                }
            }

            Text(
                text = draft.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = draft.shortDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ForzaPillBadge(text = draft.category.label)
                ForzaPillBadge(
                    text = draft.difficulty.label,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondary
                )
                draft.primaryMuscles.forEach { muscle ->
                    ForzaPillBadge(
                        text = muscle,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (draft.tutorialSteps.isNotEmpty()) {
                Text("Passaggi principali", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                draft.tutorialSteps.take(4).forEachIndexed { idx, step ->
                    Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (draft.confidenceNote.isNotBlank()) {
                Text(
                    text = "Nota AI: ${draft.confidenceNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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
                    label = { Text("Rec (s)") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier.weight(1f)
                )
            }

            if (routines.isNotEmpty()) {
                Text("Aggiungi anche alla scheda:", style = MaterialTheme.typography.labelLarge)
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
                    .height(50.dp)
                    .testTag("save_tiktok_exercise_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedRoutineId != null) "Salva nel catalogo e aggiungi" else "Salva nel catalogo",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
