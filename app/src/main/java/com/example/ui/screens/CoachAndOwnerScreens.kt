package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.CoachApplication
import com.example.data.CoachApplicationStatus
import com.example.data.CoachEvaluation
import com.example.data.EvaluationStatus
import com.example.data.FutsalCatalog
import com.example.data.formatRupiah
import com.example.ui.DataUiState
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.FutsalCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SuccessPill
import com.example.ui.components.WarningPill
import com.example.ui.theme.FutsalAccent
import com.example.ui.theme.FutsalSuccess
import com.example.ui.theme.MonoMdStyle
import com.example.ui.theme.MonoSmStyle

@Composable
fun CoachDashboardScreen(
    selectedTab: Int,
    coachName: String,
    coachEmail: String,
    evaluationsState: DataUiState<List<CoachEvaluation>>,
    isBusy: Boolean,
    canSwitchModes: Boolean,
    onSubmitReview: (evalId: String, coachScore: Int, notes: String, suggestion: String) -> Unit,
    onSwitchToOwner: () -> Unit,
    onSwitchToMember: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val allEvaluations = (evaluationsState as? DataUiState.Success)?.data.orEmpty()
    val pending = allEvaluations.filter { it.status == EvaluationStatus.PENDING.name }
    val evaluated = allEvaluations.filter { it.status == EvaluationStatus.EVALUATED.name }
    var activeEval by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Panel Evaluasi Coach",
            subtitle = when (selectedTab) {
                0 -> "${pending.size} permintaan menunggu"
                1 -> "${evaluated.size} riwayat evaluasi"
                else -> coachName
            },
            trailing = if (canSwitchModes) {
                {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onSwitchToOwner,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("coach_switch_to_owner"),
                        ) {
                            Text("Owner", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = onSwitchToMember,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("coach_switch_to_member"),
                        ) {
                            Text("Member", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            } else {
                {
                    StatusPill(
                        text = "Coach",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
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
                when (selectedTab) {
                    0 -> {
                        if (pending.isEmpty()) {
                            item {
                                FutsalCard {
                                    Text(
                                        text = "Tidak ada permintaan evaluasi baru.",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = if (canSwitchModes) {
                                            "Buka mode Member → Progres → \"Minta Evaluasi Coach\" untuk mengirim permintaan uji coba."
                                        } else {
                                            "Permintaan evaluasi latihan yang dikirim oleh Member akan muncul otomatis di sini."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            items(pending, key = { it.id }) { eval ->
                                CoachPendingCard(
                                    eval = eval,
                                    expanded = activeEval == eval.id,
                                    isBusy = isBusy,
                                    onToggle = { activeEval = if (activeEval == eval.id) null else eval.id },
                                    onSubmit = { score, notes, suggestion ->
                                        onSubmitReview(eval.id, score, notes, suggestion)
                                        activeEval = null
                                    },
                                )
                            }
                        }
                    }
                    1 -> {
                        if (evaluated.isEmpty()) {
                            item {
                                FutsalCard {
                                    Text("Belum ada riwayat evaluasi Coach.", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        } else {
                            items(evaluated, key = { it.id }) { eval ->
                                FutsalCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("${eval.memberName} • ${eval.skillCategory}", style = MaterialTheme.typography.titleMedium)
                                        SuccessPill(text = "Skor ${eval.coachScore ?: eval.memberScore}")
                                    }
                                    Text(
                                        text = "Catatan: ${eval.coachNotes.orEmpty()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Saran: ${eval.coachSuggestion.orEmpty()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        item {
                            FutsalCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.img_avatar_player_1798002312904),
                                        contentDescription = coachName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                    )
                                    Column {
                                        Text(coachName, style = MaterialTheme.typography.headlineMedium)
                                        Text(coachEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        SuccessPill(text = if (canSwitchModes) "Owner • Akses Penuh" else "Akses Khusus Coach")
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    MetricBox("Menunggu", pending.size.toString(), Modifier.weight(1f))
                                    MetricBox("Selesai", evaluated.size.toString(), Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onSignOut,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("coach_sign_out_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Keluar dari Akun", style = MaterialTheme.typography.labelLarge)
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
private fun CoachPendingCard(
    eval: CoachEvaluation,
    expanded: Boolean,
    isBusy: Boolean,
    onToggle: () -> Unit,
    onSubmit: (score: Int, notes: String, suggestion: String) -> Unit,
) {
    var coachScore by rememberSaveable(eval.id) { mutableFloatStateOf(eval.memberScore.coerceIn(50L, 100L).toFloat()) }
    var coachNotes by rememberSaveable(eval.id) { mutableStateOf("") }
    var coachSuggestion by rememberSaveable(eval.id) { mutableStateOf("") }

    FutsalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${eval.memberName} • ${eval.skillCategory}", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${eval.dateLabel} • Skor mandiri: ${eval.memberScore}/100 (${eval.memberDurationMinutes} mnt)",
                    style = MonoSmStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            WarningPill(text = "Pending")
        }

        if (!expanded) {
            OutlinedButton(
                onClick = onToggle,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("coach_open_eval_${eval.id}"),
            ) {
                Text("Beri Evaluasi", style = MaterialTheme.typography.labelLarge)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Skor Evaluasi Coach", style = MaterialTheme.typography.titleSmall)
                Text("${coachScore.toInt()}/100", style = MonoMdStyle, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = coachScore,
                onValueChange = { coachScore = it },
                valueRange = 0f..100f,
                modifier = Modifier.testTag("coach_score_slider_${eval.id}"),
            )
            OutlinedTextField(
                value = coachNotes,
                onValueChange = { coachNotes = it },
                label = { Text("Catatan Teknis Coach") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coach_notes_input_${eval.id}"),
            )
            OutlinedTextField(
                value = coachSuggestion,
                onValueChange = { coachSuggestion = it },
                label = { Text("Saran Latihan Berikutnya") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coach_suggestion_input_${eval.id}"),
            )
            Button(
                onClick = {
                    onSubmit(
                        coachScore.toInt(),
                        coachNotes.trim().ifBlank { "Eksekusi teknik sudah cukup stabil." },
                        coachSuggestion.trim().ifBlank { "Tambah 15 menit latihan kaki lemah." },
                    )
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("coach_submit_eval_${eval.id}"),
            ) {
                Text("Kirim Evaluasi", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun OwnerDashboardScreen(
    selectedTab: Int,
    bookingsState: DataUiState<List<Booking>>,
    coachAppsState: DataUiState<List<CoachApplication>>,
    isBusy: Boolean,
    onUpdateBookingStatus: (Booking, BookingStatus) -> Unit,
    onUpdateCoachAppStatus: (appId: String, applicantUserId: String, CoachApplicationStatus) -> Unit,
    onSwitchToCoach: () -> Unit,
    onSwitchToMember: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bookings = (bookingsState as? DataUiState.Success)?.data.orEmpty()
    val coachApps = (coachAppsState as? DataUiState.Success)?.data.orEmpty()
    val pendingPayments = bookings.filter {
        it.status == BookingStatus.AWAITING_VERIFICATION.name || it.status == BookingStatus.PENDING_PAYMENT.name
    }
    val confirmedRevenue = bookings
        .filter { it.status == BookingStatus.CONFIRMED.name || it.status == BookingStatus.COMPLETED.name }
        .sumOf { it.totalPrice }
    var showQrLookup by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Dashboard Owner",
            subtitle = "Akses Penuh • FutsalGo Arena",
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onSwitchToCoach,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("owner_switch_to_coach"),
                    ) {
                        Text("Coach", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = onSwitchToMember,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("owner_switch_to_member"),
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Mode Member", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Member", style = MaterialTheme.typography.labelSmall)
                    }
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
                when (selectedTab) {
                    // Tab 0: Overview Dashboard
                    0 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MetricBox("Booking", bookings.size.toString(), Modifier.weight(1f))
                                MetricBox("Pending", pendingPayments.size.toString(), Modifier.weight(1f))
                            }
                        }
                        item {
                            FutsalCard(containerColor = MaterialTheme.colorScheme.primary) {
                                Text(
                                    text = "Pendapatan Terverifikasi",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Text(
                                    text = formatRupiah(confirmedRevenue),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                )
                                Button(
                                    onClick = { showQrLookup = true },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FutsalAccent,
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("owner_scan_qr_button"),
                                ) {
                                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Cek / Validasi Tiket QR", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        item {
                            FutsalCard {
                                Text("Ringkasan Operasional", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "• Lapangan Aktif: 2 (Vinyl Pro & Rumput Sintetis)\n• Pengajuan Coach Menunggu: ${coachApps.count { it.status == CoachApplicationStatus.PENDING.name }}\n• Gunakan tab Bayar untuk menyetujui bukti transfer.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // Tab 1: Lapangan
                    1 -> {
                        items(FutsalCatalog.courts, key = { it.id }) { court ->
                            FutsalCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(Icons.Filled.Stadium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(court.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${formatRupiah(court.pricePerHour)}/jam • ${court.operatingHours}", style = MonoSmStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    SuccessPill(text = "Aktif")
                                }
                            }
                        }
                    }

                    // Tab 2: Jadwal
                    2 -> {
                        FutsalCatalog.courts.forEach { court ->
                            item(key = "sched_${court.id}") {
                                FutsalCard {
                                    Text(court.shortName, style = MaterialTheme.typography.titleLarge)
                                    FutsalCatalog.slotsForCourt(court.id).forEach { slot ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text("${slot.time} WIB", style = MonoMdStyle)
                                            when (slot.status.name) {
                                                "AVAILABLE" -> SuccessPill(text = "Kosong")
                                                "BOOKED" -> StatusPill(
                                                    text = "Dipesan",
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                else -> WarningPill(text = "Diblokir")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 3: Verifikasi Bayar
                    3 -> {
                        if (pendingPayments.isEmpty()) {
                            item {
                                FutsalCard {
                                    Text("Semua pembayaran telah diverifikasi.", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        } else {
                            items(pendingPayments, key = { it.id }) { booking ->
                                FutsalCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("#${booking.bookingCode}", style = MonoMdStyle, color = MaterialTheme.colorScheme.primary)
                                        WarningPill(text = bookingStatusLabel(booking.status))
                                    }
                                    Text("${booking.courtName} • ${booking.dateLabel}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${booking.timeSlots.joinToString(", ")} WIB • ${formatRupiah(booking.totalPrice)}",
                                        style = MonoSmStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { onUpdateBookingStatus(booking, BookingStatus.CANCELLED) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("owner_reject_booking_${booking.bookingCode}"),
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Tolak")
                                        }
                                        Button(
                                            onClick = { onUpdateBookingStatus(booking, BookingStatus.CONFIRMED) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = FutsalSuccess, contentColor = Color.White),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("owner_approve_booking_${booking.bookingCode}"),
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Setujui")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Tab 4: Verifikasi Coach
                    else -> {
                        if (coachApps.isEmpty()) {
                            item {
                                FutsalCard {
                                    Text("Belum ada pengajuan Coach.", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Pengajuan dari menu Profil → \"Daftar Menjadi Coach\" akan tampil di sini.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            items(coachApps, key = { it.id }) { app ->
                                FutsalCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Filled.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Column {
                                                Text(app.applicantName, style = MaterialTheme.typography.titleMedium)
                                                Text(app.specialty, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        when (CoachApplicationStatus.fromRaw(app.status)) {
                                            CoachApplicationStatus.APPROVED -> SuccessPill(text = "Disetujui")
                                            CoachApplicationStatus.REJECTED -> StatusPill(
                                                text = "Ditolak",
                                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                            )
                                            CoachApplicationStatus.PENDING -> WarningPill(text = "Menunggu")
                                        }
                                    }
                                    if (app.status == CoachApplicationStatus.PENDING.name) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    onUpdateCoachAppStatus(
                                                        app.id,
                                                        app.userId,
                                                        CoachApplicationStatus.REJECTED,
                                                    )
                                                },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("owner_reject_coach_${app.id}"),
                                            ) {
                                                Text("Tolak")
                                            }
                                            Button(
                                                onClick = {
                                                    onUpdateCoachAppStatus(
                                                        app.id,
                                                        app.userId,
                                                        CoachApplicationStatus.APPROVED,
                                                    )
                                                },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = FutsalSuccess, contentColor = Color.White),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("owner_approve_coach_${app.id}"),
                                            ) {
                                                Text("Setujui")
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
    }

    if (showQrLookup) {
        var codeQuery by rememberSaveable { mutableStateOf("") }
        val matched = bookings.firstOrNull {
            codeQuery.isNotBlank() && it.bookingCode.equals(codeQuery.trim().removePrefix("#"), ignoreCase = true)
        }
        AlertDialog(
            onDismissRequest = { showQrLookup = false },
            title = { Text("Validasi Tiket QR", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = codeQuery,
                        onValueChange = { codeQuery = it },
                        label = { Text("Masukkan Kode Booking (cth: FG1234)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_qr_lookup_input"),
                    )
                    if (matched != null) {
                        Text(
                            text = "Ditemukan: ${matched.courtName}\n${matched.dateLabel} • ${matched.timeSlots.joinToString(", ")}\nStatus: ${bookingStatusLabel(matched.status)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else if (codeQuery.isNotBlank()) {
                        Text(
                            text = "Kode tidak ditemukan pada daftar booking Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQrLookup = false }) { Text("Tutup") }
            },
        )
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
