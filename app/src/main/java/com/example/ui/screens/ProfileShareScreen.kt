package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.RoutineShareCodec
import com.example.data.model.RoutineWithExercises
import com.example.data.model.SharedRoutinePayload
import com.example.data.model.UserProfile
import com.example.data.model.computeBadges
import com.example.data.model.computeRankProgress
import com.example.ui.components.ForzaPillBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.RankProgressCard
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileShareScreen(
    profile: UserProfile,
    routines: List<RoutineWithExercises>,
    exportTargetRoutine: RoutineWithExercises?,
    onClearExportTarget: () -> Unit,
    onBuildExportPayload: (RoutineWithExercises) -> SharedRoutinePayload,
    onUpdateProfile: (UserProfile) -> Unit,
    onCreateRoutine: (String, String, String, Int) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onParseImport: (String) -> Result<SharedRoutinePayload>,
    onStartSharedTest: (SharedRoutinePayload) -> Unit,
    onImportSharedToPersonal: (SharedRoutinePayload) -> Unit,
    onClearHistory: () -> Unit,
    onShowToast: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var goal by remember(profile.goal) { mutableStateOf(profile.goal) }
    var level by remember(profile.level) { mutableStateOf(profile.level) }
    var defaultRest by remember(profile.defaultRestSeconds) { mutableStateOf(profile.defaultRestSeconds.toString()) }
    var vibration by remember(profile.vibrationEnabled) { mutableStateOf(profile.vibrationEnabled) }
    var sound by remember(profile.soundEnabled) { mutableStateOf(profile.soundEnabled) }
    var darkTheme by remember(profile.darkTheme) { mutableStateOf(profile.darkTheme) }

    var importInput by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var pendingJsonToSave by remember { mutableStateOf<String?>(null) }

    var activeExportPayload by remember(exportTargetRoutine) {
        mutableStateOf(exportTargetRoutine?.let(onBuildExportPayload))
    }

    val saveJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingJsonToSave
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onShowToast("File JSON esportato con successo")
            }.onFailure {
                onShowToast("Errore nel salvataggio del file JSON")
            }
        }
        pendingJsonToSave = null
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.onSuccess { content ->
                importInput = content
                onParseImport(content).onFailure { err ->
                    importError = err.message ?: "File JSON non valido"
                }.onSuccess {
                    importError = null
                }
            }.onFailure {
                importError = "Impossibile leggere il file selezionato."
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Indietro")
            }
            Text(
                text = "Ranghi & Profilo",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Rank & XP Card + Badges Grid
            item {
                val rankProgress = remember(profile.xp) { computeRankProgress(profile.xp) }
                val badges = remember(profile) { computeBadges(profile) }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RankProgressCard(rankProgress = rankProgress)
                    Text(
                        text = "Badge (${badges.count { it.unlocked }}/${badges.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    badges.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { badge ->
                                GlassCard(
                                    cornerRadius = 16.dp,
                                    strong = badge.unlocked,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (badge.unlocked) "SBLOCCATO" else badge.requirement.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                            color = if (badge.unlocked) badge.accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Architecture Separation Note
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Profilo privato • Schede condivisibili",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "I tuoi allenamenti e il tuo storico restano solo sul tuo telefono. Quando mandi un JSON o un link di test, chi lo apre può provarlo in Modalità Test senza intaccare i tuoi dati.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Personal Profile Settings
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
                        Text("Il tuo profilo locale", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nome") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = goal,
                            onValueChange = { goal = it },
                            label = { Text("Obiettivo principale") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Livello", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Principiante", "Intermedio", "Avanzato").forEach { lvl ->
                                FilterChip(
                                    selected = level == lvl,
                                    onClick = { level = lvl },
                                    label = { Text(lvl) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = defaultRest,
                            onValueChange = { defaultRest = it.filter(Char::isDigit) },
                            label = { Text("Recupero predefinito (secondi)") },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Vibrazione a fine recupero")
                            Switch(checked = vibration, onCheckedChange = { vibration = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Segnale acustico timer")
                            Switch(checked = sound, onCheckedChange = { sound = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tema scuro Obsidian")
                            Switch(checked = darkTheme, onCheckedChange = { darkTheme = it })
                        }
                        Button(
                            onClick = {
                                onUpdateProfile(
                                    UserProfile(
                                        name = name,
                                        goal = goal,
                                        level = level,
                                        defaultRestSeconds = defaultRest.toIntOrNull() ?: 75,
                                        vibrationEnabled = vibration,
                                        soundEnabled = sound,
                                        darkTheme = darkTheme
                                    )
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_profile_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salva profilo")
                        }
                    }
                }
            }

            // Routines Manager & Export
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Schede & Esportazione", style = MaterialTheme.typography.titleLarge)
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("create_routine_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Nuova")
                    }
                }
            }

            items(routines, key = { it.routine.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.routine.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${item.items.size} esercizi • ${item.routine.focusTag}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { activeExportPayload = onBuildExportPayload(item) }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Upload,
                                contentDescription = "Esporta ${item.routine.name}",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(onClick = { onDeleteRoutine(item.routine.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Elimina ${item.routine.name}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Import Routine (JSON or Deep Link)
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
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Importa scheda JSON o link di test", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedTextField(
                            value = importInput,
                            onValueChange = {
                                importInput = it
                                importError = null
                            },
                            label = { Text("Incolla JSON o link forzalab://...") },
                            minLines = 3,
                            maxLines = 6,
                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_json_input")
                        )
                        if (importError != null) {
                            Text(
                                text = importError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { openJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("File .json")
                            }
                            Button(
                                onClick = {
                                    onParseImport(importInput)
                                        .onSuccess {
                                            importError = null
                                            importInput = ""
                                        }
                                        .onFailure { err ->
                                            importError = err.message ?: "Formato non valido"
                                        }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("parse_import_button")
                            ) {
                                Text("Leggi scheda")
                            }
                        }
                    }
                }
            }

            // Danger zone: clear local history
            item {
                OutlinedButton(
                    onClick = { showClearHistoryDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Svuota storico allenamenti locale", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    // Export Dialog
    activeExportPayload?.let { payload ->
        val json = remember(payload) { RoutineShareCodec.toJsonString(payload, pretty = true) }
        val readable = remember(payload) { RoutineShareCodec.toReadableText(payload) }
        val deepLink = remember(payload) { RoutineShareCodec.toDeepLink(payload) }

        AlertDialog(
            onDismissRequest = {
                activeExportPayload = null
                onClearExportTarget()
            },
            title = { Text("Esporta \"${payload.name}\"") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Scegli come mandarla a un amico senza condividere il tuo account né il tuo storico:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ExportActionButton("Condividi testo leggibile", Icons.Rounded.Share) {
                        sharePlainText(context, payload.name, readable)
                    }
                    ExportActionButton("Condividi JSON completo", Icons.Rounded.ContentCopy) {
                        sharePlainText(context, "${payload.name}.json", json)
                    }
                    ExportActionButton("Copia link di test (forzalab://)", Icons.Rounded.Link) {
                        copyToClipboard(context, "ForzaLab Link", deepLink)
                        onShowToast("Link di test copiato negli appunti!")
                    }
                    ExportActionButton("Salva file .json sul dispositivo", Icons.Rounded.Save) {
                        pendingJsonToSave = json
                        val safeName = payload.name.lowercase().replace(Regex("[^a-z0-9]+"), "_")
                        saveJsonLauncher.launch("forzalab_${safeName}.json")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        activeExportPayload = null
                        onClearExportTarget()
                    }
                ) { Text("Chiudi") }
            }
        )
    }

    if (showCreateDialog) {
        var rName by remember { mutableStateOf("") }
        var rDesc by remember { mutableStateOf("") }
        var rFocus by remember { mutableStateOf("Generale") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Nuova scheda personale") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rName,
                        onValueChange = { rName = it },
                        label = { Text("Nome scheda") },
                        placeholder = { Text("es. Push Day Casa") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rDesc,
                        onValueChange = { rDesc = it },
                        label = { Text("Descrizione") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rFocus,
                        onValueChange = { rFocus = it },
                        label = { Text("Tag focus") },
                        placeholder = { Text("Push, Pull, Gambe...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateRoutine(rName, rDesc, rFocus, 40)
                        showCreateDialog = false
                    }
                ) { Text("Crea") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Annulla") }
            }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Svuotare lo storico?") },
            text = { Text("Tutti gli allenamenti registrati sul dispositivo verranno eliminati definitivamente.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Elimina tutto") }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) { Text("Annulla") }
            }
        )
    }
}

@Composable
private fun ExportActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

private fun sharePlainText(context: Context, title: String, content: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    context.startActivity(Intent.createChooser(intent, "Condividi scheda ForzaLab"))
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cb?.setPrimaryClip(ClipData.newPlainText(label, text))
}
