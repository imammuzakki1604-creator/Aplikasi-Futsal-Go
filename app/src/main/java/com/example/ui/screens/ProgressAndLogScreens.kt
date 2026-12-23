package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CachedTrainingLogEntity
import com.example.data.FutsalCatalog
import com.example.data.TrainingLog
import com.example.ui.AiUiState
import com.example.ui.DataUiState
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.FutsalCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SuccessPill
import com.example.ui.theme.FutsalAccent
import com.example.ui.theme.FutsalOnSuccessContainer
import com.example.ui.theme.FutsalSuccessContainer
import com.example.ui.theme.MonoMdStyle
import com.example.ui.theme.MonoSmStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainingLogScreen(
    initialSkill: String,
    logsState: DataUiState<List<TrainingLog>>,
    cachedLogs: List<CachedTrainingLogEntity>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveLog: (skill: String, score: Int, durationMinutes: Int, notes: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSkill by rememberSaveable { mutableStateOf(initialSkill.ifBlank { "Shooting" }) }
    var scoreSlider by rememberSaveable { mutableFloatStateOf(78f) }
    var durationInput by rememberSaveable { mutableStateOf("45") }
    var notesInput by rememberSaveable { mutableStateOf("") }

    val displayLogs = when (logsState) {
        is DataUiState.Success -> logsState.data
        else -> cachedLogs.map {
            TrainingLog(
                id = it.id,
                userId = it.userId,
                skillCategory = it.skillCategory,
                score = it.score.toLong(),
                durationMinutes = it.durationMinutes.toLong(),
                notes = it.notes,
                dateLabel = it.dateLabel,
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Catatan Hasil Latihan",
            subtitle = "Simpan progres & sinkronisasi offline",
            onBack = onBack,
            trailing = {
                StatusPill(
                    text = "SQLite",
                    containerColor = FutsalSuccessContainer,
                    contentColor = FutsalOnSuccessContainer,
                    leadingIcon = Icons.Filled.CloudDone,
                )
            },
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    FutsalCard {
                        Text(
                            text = "Pilih Kategori Keterampilan",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FutsalCatalog.skillCategories.forEach { skill ->
                                SelectableChip(
                                    label = skill,
                                    selected = selectedSkill == skill,
                                    tag = "log_skill_chip_${skill.lowercase()}",
                                    onClick = { selectedSkill = skill },
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Skor Pencapaian", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${scoreSlider.toInt()} / 100",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = scoreSlider,
                            onValueChange = { scoreSlider = it },
                            valueRange = 0f..100f,
                            modifier = Modifier.testTag("log_score_slider"),
                        )

                        OutlinedTextField(
                            value = durationInput,
                            onValueChange = { new -> durationInput = new.filter { it.isDigit() }.take(3) },
                            label = { Text("Durasi Latihan (menit)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("log_duration_input"),
                        )

                        OutlinedTextField(
                            value = notesInput,
                            onValueChange = { notesInput = it },
                            label = { Text("Catatan Singkat (opsional)") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("log_notes_input"),
                        )

                        Button(
                            onClick = {
                                val duration = durationInput.toIntOrNull()?.coerceIn(5, 240) ?: 45
                                onSaveLog(selectedSkill, scoreSlider.toInt(), duration, notesInput.trim())
                                notesInput = ""
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("log_save_button"),
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text("Simpan Catatan Latihan", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                item {
                    Text(
                        text = "Riwayat Catatan (${displayLogs.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                if (displayLogs.isEmpty()) {
                    item {
                        FutsalCard {
                            Text(
                                text = "Belum ada catatan latihan tersimpan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    items(displayLogs, key = { it.id }) { log ->
                        FutsalCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.skillCategory, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${log.dateLabel} • ${log.durationMinutes} menit",
                                        style = MonoSmStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                SuccessPill(text = "${log.score}/100")
                            }
                            if (log.notes.isNotBlank()) {
                                Text(
                                    text = log.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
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
fun ProgressScreen(
    logsState: DataUiState<List<TrainingLog>>,
    aiAdviceResult: AiUiState<String>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onAskAiAdvice: (skill: String, recentScores: List<Int>) -> Unit,
    onRequestCoachEvaluation: (skill: String, latestScore: Int, durationMinutes: Int) -> Unit,
    onOpenLogForm: (skill: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSkill by rememberSaveable { mutableStateOf("Shooting") }
    val allLogs = (logsState as? DataUiState.Success)?.data.orEmpty()
    val filteredLogs = allLogs.filter { it.skillCategory.equals(selectedSkill, ignoreCase = true) }
    val recentScores = filteredLogs.take(4).reversed().map { it.score.toInt() }
    val avgScore = if (filteredLogs.isNotEmpty()) filteredLogs.map { it.score }.average().toInt() else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Analisis Perkembangan",
            subtitle = "Pantau grafik skor & evaluasi Coach",
            onBack = onBack,
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Skill filter chips
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FutsalCatalog.skillCategories.forEach { skill ->
                            SelectableChip(
                                label = skill,
                                selected = selectedSkill == skill,
                                tag = "progress_filter_${skill.lowercase()}",
                                onClick = { selectedSkill = skill },
                            )
                        }
                    }
                }

                // 4-Period Bar Chart Card
                item {
                    FutsalCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Grafik $selectedSkill",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${filteredLogs.size} catatan sesi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (filteredLogs.isNotEmpty()) {
                                SuccessPill(text = "Rata-rata $avgScore")
                            }
                        }

                        if (recentScores.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Belum ada data skor untuk $selectedSkill.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    OutlinedButton(
                                        onClick = { onOpenLogForm(selectedSkill) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("progress_empty_add_log"),
                                    ) {
                                        Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Tambah Catatan $selectedSkill", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .padding(top = 12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                recentScores.forEachIndexed { idx, score ->
                                    val barFraction = (score / 100f).coerceIn(0.12f, 1f)
                                    val barColor = if (idx == recentScores.lastIndex) {
                                        FutsalAccent
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = score.toString(),
                                            style = MonoMdStyle,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(34.dp)
                                                .height((96f * barFraction).dp)
                                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                                .background(barColor),
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "S${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Live FutsalAI Recommendation Card
                item {
                    FutsalCard(
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = FutsalAccent,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Rekomendasi FutsalAI",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        when (aiAdviceResult) {
                            is AiUiState.Idle -> Text(
                                text = "Tekan tombol di bawah agar FutsalAI menganalisis perkembangan $selectedSkill Anda secara real-time.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            is AiUiState.Loading -> Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Menganalisis data latihan...", style = MaterialTheme.typography.bodyMedium)
                            }
                            is AiUiState.Error -> Text(
                                text = aiAdviceResult.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                            is AiUiState.Success -> Text(
                                text = aiAdviceResult.data,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        OutlinedButton(
                            onClick = { onAskAiAdvice(selectedSkill, recentScores) },
                            enabled = aiAdviceResult !is AiUiState.Loading,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("progress_ask_ai_button"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Analisis dengan FutsalAI", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Request Coach Evaluation & Add Log Actions
                item {
                    FutsalCard {
                        Text(
                            text = "Tindak Lanjut Latihan",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Button(
                            onClick = {
                                val latest = filteredLogs.firstOrNull()
                                onRequestCoachEvaluation(
                                    selectedSkill,
                                    latest?.score?.toInt() ?: 75,
                                    latest?.durationMinutes?.toInt() ?: 45,
                                )
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("progress_request_coach_button"),
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Minta Evaluasi Coach", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onOpenLogForm(selectedSkill) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("progress_open_log_form"),
                        ) {
                            Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Catat Hasil Latihan Baru", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
