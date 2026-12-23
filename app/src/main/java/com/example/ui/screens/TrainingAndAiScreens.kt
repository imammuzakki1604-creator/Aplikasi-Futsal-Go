package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AiProgram
import com.example.data.BasicTrainingCategory
import com.example.data.FutsalCatalog
import com.example.data.GeneratedAiProgram
import com.example.ui.AiUiState
import com.example.ui.DataUiState
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.FutsalCard
import com.example.ui.components.SegmentedTabRow
import com.example.ui.components.StatusPill
import com.example.ui.components.SuccessPill
import com.example.ui.theme.FutsalAccent
import com.example.ui.theme.FutsalOnSuccessContainer
import com.example.ui.theme.FutsalSuccessContainer
import com.example.ui.theme.MonoSmStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainingScreen(
    aiProgramResult: AiUiState<GeneratedAiProgram>,
    aiProgramsState: DataUiState<List<AiProgram>>,
    onBack: () -> Unit,
    onGenerateProgram: (goal: String, level: String, frequency: String, duration: String) -> Unit,
    onOpenTrainingLog: (skillCategory: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Program Dasar, 1 = FutsalAI Personal
    var expandedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }

    var selectedGoal by rememberSaveable { mutableStateOf(FutsalCatalog.aiGoals.first()) }
    var selectedLevel by rememberSaveable { mutableStateOf(FutsalCatalog.aiLevels[1]) }
    var selectedFreq by rememberSaveable { mutableStateOf(FutsalCatalog.aiFrequencies[1]) }
    var selectedDuration by rememberSaveable { mutableStateOf(FutsalCatalog.aiDurations[1]) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Program Latihan",
            subtitle = if (selectedTab == 0) "5 kategori dasar offline" else "Rencana personal FutsalAI",
            onBack = onBack,
            trailing = {
                if (selectedTab == 0) {
                    StatusPill(
                        text = "Offline",
                        containerColor = FutsalSuccessContainer,
                        contentColor = FutsalOnSuccessContainer,
                        leadingIcon = Icons.Filled.CloudOff,
                    )
                } else {
                    StatusPill(
                        text = "FutsalAI",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = FutsalAccent,
                        leadingIcon = Icons.Filled.AutoAwesome,
                    )
                }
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SegmentedTabRow(
                        firstLabel = "Program Dasar",
                        secondLabel = "FutsalAI Personal",
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                        firstTag = "training_tab_basic",
                        secondTag = "training_tab_ai",
                    )
                }

                if (selectedTab == 0) {
                    item {
                        FutsalCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Catat Hasil Latihan Mandiri",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Simpan skor 0–100 dan pantau perkembangan di halaman Progres.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onOpenTrainingLog("Shooting") },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("training_open_log_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EditNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Catat", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    items(FutsalCatalog.basicTrainingCategories, key = { it.id }) { category ->
                        BasicCategoryCard(
                            category = category,
                            expanded = expandedCategoryId == category.id,
                            onToggle = {
                                expandedCategoryId = if (expandedCategoryId == category.id) null else category.id
                            },
                            onLogSkill = { onOpenTrainingLog(category.skillKey) },
                        )
                    }
                } else {
                    // FutsalAI Personal Form (matching 11._Program_Personal_AI.html)
                    item {
                        FutsalCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = FutsalAccent,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = "Generator Program FutsalAI",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            Text("Tujuan Utama", style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FutsalCatalog.aiGoals.forEach { goal ->
                                    SelectableChip(
                                        label = goal,
                                        selected = selectedGoal == goal,
                                        tag = "ai_goal_${goal.take(8).lowercase().replace(" ", "_")}",
                                        onClick = { selectedGoal = goal },
                                    )
                                }
                            }

                            Text("Tingkat Pemain", style = MaterialTheme.typography.titleMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FutsalCatalog.aiLevels.forEach { lvl ->
                                    SelectableChip(
                                        label = lvl,
                                        selected = selectedLevel == lvl,
                                        tag = "ai_level_${lvl.lowercase()}",
                                        modifier = Modifier.weight(1f),
                                        onClick = { selectedLevel = lvl },
                                    )
                                }
                            }

                            Text("Frekuensi & Durasi", style = MaterialTheme.typography.titleMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FutsalCatalog.aiFrequencies.forEach { freq ->
                                    SelectableChip(
                                        label = freq,
                                        selected = selectedFreq == freq,
                                        tag = "ai_freq_${freq.take(1)}",
                                        modifier = Modifier.weight(1f),
                                        onClick = { selectedFreq = freq },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FutsalCatalog.aiDurations.forEach { dur ->
                                    SelectableChip(
                                        label = dur,
                                        selected = selectedDuration == dur,
                                        tag = "ai_dur_${dur.take(2)}",
                                        modifier = Modifier.weight(1f),
                                        onClick = { selectedDuration = dur },
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    onGenerateProgram(selectedGoal, selectedLevel, selectedFreq, selectedDuration)
                                },
                                enabled = aiProgramResult !is AiUiState.Loading,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FutsalAccent,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("generate_ai_program_button"),
                            ) {
                                if (aiProgramResult is AiUiState.Loading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("FutsalAI sedang menyusun...", style = MaterialTheme.typography.labelLarge)
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Susun Program FutsalAI", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    // Active AI Result
                    when (aiProgramResult) {
                        is AiUiState.Error -> item {
                            FutsalCard(
                                borderColor = MaterialTheme.colorScheme.error,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                            ) {
                                Text(
                                    text = "FutsalAI Belum Berhasil",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Text(
                                    text = aiProgramResult.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                        is AiUiState.Success -> item {
                            val prog = aiProgramResult.data
                            FutsalCard(borderColor = MaterialTheme.colorScheme.primary) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = prog.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    SuccessPill(text = "Tersimpan")
                                }
                                Text(
                                    text = "${prog.level} • ${prog.frequency} • ${prog.durationLabel}",
                                    style = MonoSmStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = prog.focusSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                prog.drills.forEachIndexed { idx, drill ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                text = "${idx + 1}. $drill",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        else -> Unit
                    }

                    // Saved AI Program History
                    item {
                        Text(
                            text = "Riwayat Program Tersimpan",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    when (aiProgramsState) {
                        is DataUiState.Loading -> item {
                            FutsalCard { Text("Memuat riwayat program AI...", style = MaterialTheme.typography.bodySmall) }
                        }
                        is DataUiState.Error -> item {
                            FutsalCard { Text(aiProgramsState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                        }
                        is DataUiState.Success -> {
                            if (aiProgramsState.data.isEmpty()) {
                                item {
                                    FutsalCard {
                                        Text(
                                            text = "Belum ada program tersimpan. Tekan \"Susun Program FutsalAI\" di atas.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            } else {
                                items(aiProgramsState.data, key = { it.id }) { saved ->
                                    FutsalCard {
                                        Text(saved.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            text = "${saved.level} • ${saved.frequency} • ${saved.durationLabel}",
                                            style = MonoSmStyle,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(saved.focusSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BasicCategoryCard(
    category: BasicTrainingCategory,
    expanded: Boolean,
    onToggle: () -> Unit,
    onLogSkill: () -> Unit,
) {
    FutsalCard(
        borderColor = if (category.isAccent) FutsalAccent.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onToggle)
            .testTag("basic_cat_${category.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (category.isAccent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = if (category.isAccent) FutsalAccent else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = category.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Tutup detail" else "Lihat detail",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                category.drills.forEachIndexed { idx, drill ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${idx + 1}. ${drill.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${drill.durationMinutes} mnt • ${drill.reps}",
                                    style = MonoSmStyle,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = drill.instruction,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = onLogSkill,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("log_skill_${category.id}"),
                ) {
                    Text("Catat Hasil ${category.skillKey}", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
internal fun SelectableChip(
    label: String,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.5.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
