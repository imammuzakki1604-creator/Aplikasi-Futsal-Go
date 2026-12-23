package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppNotification
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.UserProfile
import com.example.data.formatRupiah
import com.example.ui.AppMode
import com.example.ui.DataUiState
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.FutsalCard
import com.example.ui.components.SegmentedTabRow
import com.example.ui.components.StatusPill
import com.example.ui.components.SuccessPill
import com.example.ui.components.WarningPill
import com.example.ui.theme.FutsalAccent
import com.example.ui.theme.FutsalOnSuccessContainer
import com.example.ui.theme.FutsalSuccessContainer
import com.example.ui.theme.MonoMdStyle

@Composable
fun HistoryAndNotifScreen(
    bookingsState: DataUiState<List<Booking>>,
    notificationsState: DataUiState<List<AppNotification>>,
    onBack: () -> Unit,
    onOpenBookingPayment: (Booking) -> Unit,
    onOpenBookingQr: (Booking) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Riwayat Booking, 1 = Notifikasi
    val notifications = (notificationsState as? DataUiState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { !it.read }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Riwayat & Notifikasi",
            subtitle = "Pemesanan lapangan & info terbaru",
            onBack = onBack,
            trailing = if (unreadCount > 0) {
                { WarningPill(text = "$unreadCount Baru") }
            } else {
                null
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
                        firstLabel = "Riwayat Booking",
                        secondLabel = if (unreadCount > 0) "Notifikasi ($unreadCount)" else "Notifikasi",
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                        firstTag = "history_tab_bookings",
                        secondTag = "history_tab_notifications",
                    )
                }

                if (selectedTab == 0) {
                    when (bookingsState) {
                        is DataUiState.Loading -> item {
                            FutsalCard { Text("Memuat riwayat pemesanan...", style = MaterialTheme.typography.bodyMedium) }
                        }
                        is DataUiState.Error -> item {
                            FutsalCard(borderColor = MaterialTheme.colorScheme.error) {
                                Text(bookingsState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        is DataUiState.Success -> {
                            val list = bookingsState.data
                            if (list.isEmpty()) {
                                item {
                                    FutsalCard {
                                        Text(
                                            text = "Belum ada riwayat pemesanan.",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = "Setelah Anda mengunci slot lapangan, daftar transaksi dan tiket QR akan muncul di sini.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            } else {
                                items(list, key = { it.id }) { booking ->
                                    BookingHistoryCard(
                                        booking = booking,
                                        onPay = { onOpenBookingPayment(booking) },
                                        onQr = { onOpenBookingQr(booking) },
                                    )
                                }
                            }
                        }
                    }
                } else {
                    when (notificationsState) {
                        is DataUiState.Loading -> item {
                            FutsalCard { Text("Memuat notifikasi...", style = MaterialTheme.typography.bodyMedium) }
                        }
                        is DataUiState.Error -> item {
                            FutsalCard(borderColor = MaterialTheme.colorScheme.error) {
                                Text(notificationsState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        is DataUiState.Success -> {
                            val list = notificationsState.data
                            if (list.isEmpty()) {
                                item {
                                    FutsalCard {
                                        Text(
                                            text = "Belum ada notifikasi.",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = "Info pembayaran, evaluasi Coach, dan pembaruan jadwal akan masuk ke halaman ini.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            } else {
                                items(list, key = { it.id }) { notif ->
                                    FutsalCard(
                                        borderColor = if (!notif.read) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        containerColor = if (!notif.read) {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLowest
                                        },
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                if (!notif.read) onMarkNotificationRead(notif.id)
                                            }
                                            .testTag("notif_item_${notif.id}"),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (!notif.read) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = if (!notif.read) Icons.Filled.NotificationsActive else Icons.Filled.Notifications,
                                                    contentDescription = null,
                                                    tint = if (!notif.read) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(
                                                        text = notif.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                    if (!notif.read) {
                                                        StatusPill(
                                                            text = "BARU",
                                                            containerColor = FutsalAccent,
                                                            contentColor = Color.White,
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = notif.body,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                if (!notif.read) {
                                                    Text(
                                                        text = "Ketuk untuk tandai sudah dibaca",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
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
        }
    }
}

@Composable
private fun BookingHistoryCard(
    booking: Booking,
    onPay: () -> Unit,
    onQr: () -> Unit,
) {
    val status = BookingStatus.fromRaw(booking.status)
    FutsalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "#${booking.bookingCode}",
                style = MonoMdStyle,
                color = MaterialTheme.colorScheme.primary,
            )
            when (status) {
                BookingStatus.CONFIRMED, BookingStatus.COMPLETED -> SuccessPill(text = bookingStatusLabel(booking.status))
                BookingStatus.CANCELLED -> StatusPill(
                    text = bookingStatusLabel(booking.status),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                )
                else -> WarningPill(text = bookingStatusLabel(booking.status))
            }
        }
        Text(
            text = booking.courtName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "${booking.dateLabel} • ${booking.timeSlots.joinToString(", ")} WIB",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatRupiah(booking.totalPrice),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (status == BookingStatus.PENDING_PAYMENT) {
                    OutlinedButton(
                        onClick = onPay,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("history_pay_${booking.bookingCode}"),
                    ) {
                        Text("Bayar", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Button(
                    onClick = onQr,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("history_qr_${booking.bookingCode}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCode2,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("QR", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    displayName: String,
    email: String,
    userProfile: UserProfile?,
    isOwnerAccount: Boolean,
    currentMode: AppMode,
    bookingCount: Int,
    unreadNotifCount: Int,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit,
    onUpdateProfile: (name: String, preferredPosition: String) -> Unit,
    onSubmitCoachApplication: (name: String, specialty: String) -> Unit,
    onSwitchMode: (AppMode) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var showCoachDialog by rememberSaveable { mutableStateOf(false) }

    val preferredPosition = userProfile?.preferredPosition?.ifBlank { "Pivot" } ?: "Pivot"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Profil Pengguna",
            subtitle = "Kelola akun & perpindahan peran",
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
                // Identity Card
                item {
                    FutsalCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_avatar_player_1798002312904),
                                contentDescription = "Avatar $displayName",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(
                                        text = "Posisi: $preferredPosition",
                                        containerColor = FutsalSuccessContainer,
                                        contentColor = FutsalOnSuccessContainer,
                                    )
                                    if (email.equals("gitinggamer345@gmail.com", ignoreCase = true)) {
                                        StatusPill(
                                            text = "Owner",
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_edit_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profil", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Shortcuts to History & Notifications
                item {
                    FutsalCard {
                        Text(
                            text = "Aktivitas Saya",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        ProfileActionRow(
                            icon = Icons.Filled.History,
                            title = "Riwayat Pemesanan",
                            subtitle = "$bookingCount transaksi tersimpan",
                            tag = "profile_open_history",
                            onClick = onOpenHistory,
                        )
                        ProfileActionRow(
                            icon = Icons.Filled.Notifications,
                            title = "Notifikasi",
                            subtitle = if (unreadNotifCount > 0) "$unreadNotifCount belum dibaca" else "Semua sudah dibaca",
                            tag = "profile_open_notifications",
                            onClick = onOpenHistory,
                        )
                        ProfileActionRow(
                            icon = Icons.Filled.SportsSoccer,
                            title = "Daftar Menjadi Coach",
                            subtitle = "Kirim pengajuan verifikasi ke Owner",
                            tag = "profile_apply_coach",
                            onClick = { showCoachDialog = true },
                        )
                    }
                }

                // Role Mode Switcher (Owner All Access only)
                if (isOwnerAccount) {
                    item {
                        FutsalCard {
                            Text(
                                text = "Mode Aplikasi (Akses Penuh Owner)",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Akun Owner memiliki akses penuh untuk membuka panel Member, Coach, dan Dashboard Owner.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                RoleModeButton(
                                    icon = Icons.Filled.Person,
                                    label = "Member",
                                    selected = currentMode == AppMode.MEMBER,
                                    tag = "mode_switch_member",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSwitchMode(AppMode.MEMBER) },
                                )
                                RoleModeButton(
                                    icon = Icons.Filled.Groups,
                                    label = "Coach",
                                    selected = currentMode == AppMode.COACH,
                                    tag = "mode_switch_coach",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSwitchMode(AppMode.COACH) },
                                )
                                RoleModeButton(
                                    icon = Icons.Filled.Storefront,
                                    label = "Owner",
                                    selected = currentMode == AppMode.OWNER,
                                    tag = "mode_switch_owner",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSwitchMode(AppMode.OWNER) },
                                )
                            }
                        }
                    }
                } else {
                    item {
                        FutsalCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Text(
                                text = "Hak Akses Akun: Member",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Anda memiliki akses penuh ke pemesanan lapangan, pembayaran, Tiket QR offline, program latihan, dan progres. Ajukan menjadi Coach melalui menu di atas bila ingin akses evaluasi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Sign Out
                item {
                    Button(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("profile_sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Keluar dari Akun", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var nameInput by rememberSaveable { mutableStateOf(displayName) }
        var posInput by rememberSaveable { mutableStateOf(preferredPosition) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profil", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_name_input"),
                    )
                    OutlinedTextField(
                        value = posInput,
                        onValueChange = { posInput = it },
                        label = { Text("Posisi Favorit (Pivot / Flank / Anchor / Kiper)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_position_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput.trim().ifBlank { displayName }, posInput.trim().ifBlank { "Pivot" })
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("edit_profile_save_button"),
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Batal") }
            },
        )
    }

    if (showCoachDialog) {
        var specialty by rememberSaveable { mutableStateOf("Finishing & Taktik Pivot") }
        AlertDialog(
            onDismissRequest = { showCoachDialog = false },
            title = { Text("Pengajuan Coach", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Kirim pengajuan agar Owner FutsalGo dapat memverifikasi profil pelatih Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = specialty,
                        onValueChange = { specialty = it },
                        label = { Text("Spesialisasi Melatih") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("coach_apply_specialty_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitCoachApplication(displayName, specialty.trim().ifBlank { "Teknik Dasar Futsal" })
                        showCoachDialog = false
                    },
                    modifier = Modifier.testTag("coach_apply_submit_button"),
                ) {
                    Text("Kirim Pengajuan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCoachDialog = false }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RoleModeButton(
    icon: ImageVector,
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
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
