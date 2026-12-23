package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.UploadFile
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.CachedTicketEntity
import com.example.data.CourtInfo
import com.example.data.FutsalCatalog
import com.example.data.SlotAvailability
import com.example.data.formatRupiah
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.FutsalCard
import com.example.ui.components.FutsalQrCode
import com.example.ui.components.SegmentedTabRow
import com.example.ui.components.StatusPill
import com.example.ui.components.SuccessPill
import com.example.ui.components.WarningPill
import com.example.ui.theme.FutsalAccent
import com.example.ui.theme.FutsalOnSuccessContainer
import com.example.ui.theme.FutsalOnWarningContainer
import com.example.ui.theme.FutsalSuccess
import com.example.ui.theme.FutsalSuccessContainer
import com.example.ui.theme.FutsalWarningContainer
import com.example.ui.theme.MonoMdStyle
import com.example.ui.theme.MonoSmStyle
import kotlinx.coroutines.delay

@Composable
fun BookingScreen(
    selectedCourtId: String,
    isBusy: Boolean,
    onSelectCourt: (String) -> Unit,
    onBack: () -> Unit,
    onConfirmBooking: (court: CourtInfo, dateLabel: String, slots: List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val court = FutsalCatalog.courts.firstOrNull { it.id == selectedCourtId } ?: FutsalCatalog.courts.first()
    var selectedDateIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedSlots = remember(court.id, selectedDateIndex) { mutableStateListOf<String>() }
    val slotOptions = remember(court.id) { FutsalCatalog.slotsForCourt(court.id) }
    val totalPrice = selectedSlots.size * court.pricePerHour

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Pemesanan Lapangan",
            subtitle = "Pilih tanggal & jam main",
            onBack = onBack,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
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
                    SegmentedTabRow(
                        firstLabel = "Lapangan A",
                        secondLabel = "Lapangan B",
                        selectedIndex = FutsalCatalog.courts.indexOfFirst { it.id == court.id }.coerceAtLeast(0),
                        onSelect = { onSelectCourt(FutsalCatalog.courts[it].id) },
                        firstTag = "booking_court_tab_a",
                        secondTag = "booking_court_tab_b",
                    )
                }

                // Court Summary
                item {
                    FutsalCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Image(
                                painter = painterResource(court.imageRes),
                                contentDescription = court.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = court.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = court.floorSpec,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${formatRupiah(court.pricePerHour)}/jam",
                                    style = MonoMdStyle,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                // 4-Day Date Selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pilih Tanggal",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FutsalCatalog.dates.forEachIndexed { idx, date ->
                                val selected = idx == selectedDateIndex
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedDateIndex = idx }
                                        .testTag("date_option_$idx"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    },
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = date.dayShort,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = date.dayNumber,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 6-Slot Real-Time Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pilih Jam Main (WIB)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LegendChip("Tersedia", MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.colorScheme.outlineVariant)
                            LegendChip("Dipilih", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary)
                            LegendChip("Dipesan", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.outlineVariant)
                            LegendChip("Diblokir", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        val rows = slotOptions.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowItems.forEach { option ->
                                        val isSelected = option.time in selectedSlots
                                        val enabled = option.status == SlotAvailability.AVAILABLE
                                        val bgColor = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            option.status == SlotAvailability.BOOKED -> MaterialTheme.colorScheme.surfaceVariant
                                            option.status == SlotAvailability.BLOCKED -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surfaceContainerLowest
                                        }
                                        val textColor = when {
                                            isSelected -> Color.White
                                            option.status == SlotAvailability.BLOCKED -> MaterialTheme.colorScheme.onErrorContainer
                                            option.status == SlotAvailability.BOOKED -> MaterialTheme.colorScheme.onSurfaceVariant
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                        val borderColor = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            option.status == SlotAvailability.BLOCKED -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }
                                        val statusLabel = when {
                                            isSelected -> "Dipilih"
                                            option.status == SlotAvailability.BOOKED -> "Dipesan"
                                            option.status == SlotAvailability.BLOCKED -> "Diblokir"
                                            else -> "Tersedia"
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(enabled = enabled) {
                                                    if (isSelected) selectedSlots.remove(option.time)
                                                    else selectedSlots.add(option.time)
                                                }
                                                .testTag("slot_${option.time.replace(":", "")}"),
                                            shape = RoundedCornerShape(8.dp),
                                            color = bgColor,
                                            border = BorderStroke(1.5.dp, borderColor),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = option.time,
                                                    style = MonoMdStyle,
                                                    color = textColor,
                                                )
                                                Text(
                                                    text = statusLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = textColor.copy(alpha = if (isSelected) 0.95f else 0.8f),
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
        }

        // Sticky Summary Footer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedSlots.isEmpty()) {
                                "Belum ada jam dipilih"
                            } else {
                                "${selectedSlots.size} Jam • ${selectedSlots.sorted().joinToString(", ")}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatRupiah(totalPrice),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            onConfirmBooking(
                                court,
                                FutsalCatalog.dates[selectedDateIndex].fullLabel,
                                selectedSlots.sorted(),
                            )
                        },
                        enabled = selectedSlots.isNotEmpty() && !isBusy,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FutsalAccent,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("booking_lock_and_pay"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = "Kunci & Bayar",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendChip(label: String, bg: Color, border: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(bg)
                .border(1.dp, border, RoundedCornerShape(3.dp)),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun PaymentScreen(
    booking: Booking?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCopiedAccount: () -> Unit,
    onSubmitProof: (bookingId: String, proofName: String) -> Unit,
    onOpenDedicatedQr: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Pembayaran, 1 = Tiket QR
    var remainingSeconds by rememberSaveable { mutableIntStateOf(30 * 60) }
    var pickedProofName by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(booking?.id) {
        remainingSeconds = 30 * 60
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }.getOrNull() ?: "bukti_transfer_${System.currentTimeMillis() % 10000}.jpg"
            pickedProofName = fileName
        }
    }

    val timerText = remember(remainingSeconds) {
        val m = remainingSeconds / 60
        val s = remainingSeconds % 60
        "%02d:%02d".format(m, s)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Pembayaran & Tiket",
            subtitle = booking?.let { "Kode #${it.bookingCode}" } ?: "Belum ada transaksi aktif",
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
                item {
                    SegmentedTabRow(
                        firstLabel = "Pembayaran",
                        secondLabel = "Tiket QR",
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                        firstTag = "payment_tab_pay",
                        secondTag = "payment_tab_qr",
                    )
                }

                if (booking == null) {
                    item {
                        FutsalCard {
                            Text(
                                text = "Belum ada pemesanan aktif.",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Pilih lapangan dan jam main terlebih dahulu untuk mendapatkan kode pembayaran dan Tiket QR.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else if (selectedTab == 0) {
                    // Countdown Banner
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = FutsalWarningContainer,
                            border = BorderStroke(1.5.dp, FutsalAccent.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = FutsalOnWarningContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "Selesaikan pembayaran dalam",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = FutsalOnWarningContainer,
                                        )
                                        Text(
                                            text = "Slot dikunci sementara",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = FutsalOnWarningContainer.copy(alpha = 0.85f),
                                        )
                                    }
                                }
                                Text(
                                    text = timerText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = FutsalAccent,
                                )
                            }
                        }
                    }

                    // Order Summary
                    item {
                        FutsalCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Ringkasan Pesanan",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                StatusPill(
                                    text = bookingStatusLabel(booking.status),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                )
                            }
                            BookingDetailLine("Kode Booking", "#${booking.bookingCode}", mono = true)
                            BookingDetailLine("Lapangan", booking.courtName)
                            BookingDetailLine("Tanggal", booking.dateLabel)
                            BookingDetailLine("Jam Main", booking.timeSlots.joinToString(", "), mono = true)
                            BookingDetailLine("Total Transfer", formatRupiah(booking.totalPrice), highlight = true)
                        }
                    }

                    // Bank Transfer BCA Card
                    item {
                        FutsalCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalance,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Transfer Bank BCA",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "a.n. FutsalGo Arena Purwokerto",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "8230 9912 4401",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString("823099124401"))
                                            onCopiedAccount()
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("copy_bca_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Salin Nomor Rekening",
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Salin", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    // Upload Proof Card (Android Photo Picker — zero storage permissions)
                    item {
                        FutsalCard {
                            Text(
                                text = "Unggah Bukti Transfer",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Pilih tangkapan layar bukti transfer dari galeri melalui Android Photo Picker.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("upload_proof_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.UploadFile,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = pickedProofName ?: booking.paymentProofName ?: "Pilih Foto Bukti Transfer",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            Button(
                                onClick = {
                                    val proof = pickedProofName ?: booking.paymentProofName ?: "bukti_transfer_bca.jpg"
                                    onSubmitProof(booking.id, proof)
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("submit_payment_proof_button"),
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = "Kirim Bukti Pembayaran",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                } else {
                    // Inline QR Tab
                    item {
                        FutsalCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                SuccessPill(text = "Tersimpan Offline (SQLite)")
                                FutsalQrCode(code = booking.bookingCode)
                                Text(
                                    text = "#${booking.bookingCode}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${booking.courtName}\n${booking.dateLabel} • ${booking.timeSlots.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                OutlinedButton(
                                    onClick = onOpenDedicatedQr,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("open_fullscreen_qr_button"),
                                ) {
                                    Text("Buka Layar Tiket QR Penuh", style = MaterialTheme.typography.labelLarge)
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
fun QrTicketScreen(
    activeBooking: Booking?,
    cachedTickets: List<CachedTicketEntity>,
    onBack: () -> Unit,
    onBookNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ticketCode = activeBooking?.bookingCode ?: cachedTickets.firstOrNull()?.bookingCode
    val courtName = activeBooking?.courtName ?: cachedTickets.firstOrNull()?.courtName
    val dateLabel = activeBooking?.dateLabel ?: cachedTickets.firstOrNull()?.dateLabel
    val timeSlotsLabel = activeBooking?.timeSlots?.joinToString(", ") ?: cachedTickets.firstOrNull()?.timeSlotsCsv
    val totalPrice = activeBooking?.totalPrice ?: cachedTickets.firstOrNull()?.totalPrice ?: 0L
    val status = activeBooking?.status ?: cachedTickets.firstOrNull()?.status ?: BookingStatus.PENDING_PAYMENT.name

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Tiket QR Code",
            subtitle = "Akses cepat tanpa koneksi internet",
            onBack = onBack,
            trailing = {
                StatusPill(
                    text = "SQLite Offline",
                    containerColor = FutsalSuccessContainer,
                    contentColor = FutsalOnSuccessContainer,
                    leadingIcon = Icons.Filled.CloudOff,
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
                if (ticketCode == null) {
                    item {
                        FutsalCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "Belum Ada Tiket QR Aktif",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Pesan lapangan sekarang. Tiket QR otomatis tersimpan ke SQLite agar bisa dibuka saat sinyal lemah.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Button(
                                    onClick = onBookNow,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("qr_empty_book_now"),
                                ) {
                                    Text("Booking Lapangan", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                } else {
                    item {
                        FutsalCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                if (status == BookingStatus.CONFIRMED.name) {
                                    SuccessPill(text = "Terverifikasi • Siap Check-In")
                                } else {
                                    WarningPill(text = bookingStatusLabel(status))
                                }
                                FutsalQrCode(code = ticketCode, qrSize = 196.dp)
                                Text(
                                    text = "#$ticketCode",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "Tunjukkan QR Code ini ke petugas kasir FutsalGo Arena Purwokerto.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    item {
                        FutsalCard {
                            Text(
                                text = "Detail Tiket",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            BookingDetailLine("Lapangan", courtName.orEmpty())
                            BookingDetailLine("Tanggal", dateLabel.orEmpty())
                            BookingDetailLine("Slot Waktu", "${timeSlotsLabel.orEmpty()} WIB", mono = true)
                            BookingDetailLine("Total", formatRupiah(totalPrice), highlight = true)
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = FutsalSuccessContainer,
                            border = BorderStroke(1.dp, FutsalSuccess.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = FutsalSuccess,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Tiket tersimpan di memori perangkat (SQLite Offline Cache) dan tetap bisa ditampilkan tanpa internet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FutsalOnSuccessContainer,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BookingDetailLine(
    label: String,
    value: String,
    mono: Boolean = false,
    highlight: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = when {
                highlight -> MaterialTheme.typography.titleLarge
                mono -> MonoSmStyle
                else -> MaterialTheme.typography.titleSmall
            },
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

internal fun bookingStatusLabel(raw: String): String = when (BookingStatus.fromRaw(raw)) {
    BookingStatus.PENDING_PAYMENT -> "Menunggu Bayar"
    BookingStatus.AWAITING_VERIFICATION -> "Verifikasi Owner"
    BookingStatus.CONFIRMED -> "Lunas / Aktif"
    BookingStatus.COMPLETED -> "Selesai"
    BookingStatus.CANCELLED -> "Dibatalkan"
}
