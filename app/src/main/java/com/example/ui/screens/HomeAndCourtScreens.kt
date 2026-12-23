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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourtInfo
import com.example.data.FutsalCatalog
import com.example.data.formatRupiah
import com.example.ui.AppRoute
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.FutsalCard
import com.example.ui.components.SegmentedTabRow
import com.example.ui.components.StatusPill
import com.example.ui.components.SuccessPill
import com.example.ui.components.WarningPill
import com.example.ui.theme.FutsalAccent
import com.example.ui.theme.FutsalOnSuccessContainer
import com.example.ui.theme.FutsalSuccess
import com.example.ui.theme.FutsalSuccessContainer
import com.example.ui.theme.MonoMdStyle

@Composable
fun HomeScreen(
    displayName: String,
    unreadNotifCount: Int,
    onNavigate: (AppRoute) -> Unit,
    onOpenCourt: (String) -> Unit,
    onBookCourt: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstName = displayName.substringBefore(" ").ifBlank { "Member" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Greeting Header matching 4._Beranda.html
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onNavigate(AppRoute.PROFILE) }
                        .testTag("home_profile_header"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_avatar_player_1798002312904),
                        contentDescription = "Foto profil $displayName",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    )
                    Column {
                        Text(
                            text = "Halo, $firstName!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = FutsalAccent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "FutsalGo Arena Purwokerto",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onNavigate(AppRoute.HISTORY_NOTIF) }
                        .testTag("home_notifications_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifikasi",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (unreadNotifCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(FutsalAccent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unreadNotifCount.coerceAtMost(9).toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Venue Status Banner
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = FutsalSuccessContainer,
                        border = BorderStroke(1.5.dp, FutsalSuccess.copy(alpha = 0.45f)),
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
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Arena Buka Hari Ini • 07:00 – 23:00",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FutsalOnSuccessContainer,
                                )
                                Text(
                                    text = "2 lapangan aktif • 9 slot kosong tersedia",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FutsalOnSuccessContainer.copy(alpha = 0.9f),
                                )
                            }
                            StatusPill(
                                text = "BUKA",
                                containerColor = FutsalSuccess,
                                contentColor = Color.White,
                            )
                        }
                    }
                }

                // FutsalAI Highlight Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onNavigate(AppRoute.TRAINING) }
                            .testTag("home_futsalai_banner"),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(FutsalAccent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Program Personal FutsalAI",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Susun sesi latihan otomatis sesuai target shooting, dribbling & stamina.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }

                // Quick Menu Grid (4 actions)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Menu Cepat",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QuickActionTile(
                                icon = Icons.Filled.CalendarToday,
                                label = "Booking",
                                iconBg = MaterialTheme.colorScheme.surfaceContainerLow,
                                iconTint = MaterialTheme.colorScheme.primary,
                                tag = "quick_action_booking",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppRoute.BOOKING) },
                            )
                            QuickActionTile(
                                icon = Icons.Filled.QrCode2,
                                label = "Tiket QR",
                                iconBg = FutsalSuccessContainer,
                                iconTint = FutsalSuccess,
                                tag = "quick_action_qr",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppRoute.QR_TICKET) },
                            )
                            QuickActionTile(
                                icon = Icons.Filled.FitnessCenter,
                                label = "Latihan",
                                iconBg = MaterialTheme.colorScheme.secondaryContainer,
                                iconTint = FutsalAccent,
                                tag = "quick_action_training",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppRoute.TRAINING) },
                            )
                            QuickActionTile(
                                icon = Icons.Filled.BarChart,
                                label = "Progres",
                                iconBg = MaterialTheme.colorScheme.surfaceContainerLow,
                                iconTint = MaterialTheme.colorScheme.primary,
                                tag = "quick_action_progress",
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppRoute.PROGRESS) },
                            )
                        }
                    }
                }

                // Section Title for Courts
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Pilih Lapangan",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Lihat Detail",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onOpenCourt(FutsalCatalog.courts.first().id) }
                                .padding(horizontal = 8.dp, vertical = 12.dp)
                                .testTag("home_see_courts"),
                        )
                    }
                }

                // Court Cards
                FutsalCatalog.courts.forEach { court ->
                    item(key = court.id) {
                        CourtSummaryCard(
                            court = court,
                            onDetail = { onOpenCourt(court.id) },
                            onBook = { onBookCourt(court.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    iconBg: Color,
    iconTint: Color,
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
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CourtSummaryCard(
    court: CourtInfo,
    onDetail: () -> Unit,
    onBook: () -> Unit,
) {
    FutsalCard(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onDetail)
            .testTag("court_card_${court.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(6.dp)),
        ) {
            Image(
                painter = painterResource(court.imageRes),
                contentDescription = court.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            ) {
                if (court.isLowAvailability) {
                    WarningPill(text = court.openSlotsLabel)
                } else {
                    SuccessPill(text = court.openSlotsLabel)
                }
            }
        }

        Text(
            text = court.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = court.shortFacilities,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Harga Sewa",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${formatRupiah(court.pricePerHour)}/jam",
                    style = MonoMdStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onDetail,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("court_detail_btn_${court.id}"),
                ) {
                    Text(
                        text = "Info",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Button(
                    onClick = onBook,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("court_book_btn_${court.id}"),
                ) {
                    Text(
                        text = "Pesan",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun CourtInfoScreen(
    selectedCourtId: String,
    onSelectCourt: (String) -> Unit,
    onBack: () -> Unit,
    onProceedBooking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val court = FutsalCatalog.courts.firstOrNull { it.id == selectedCourtId } ?: FutsalCatalog.courts.first()
    val selectedIndex = FutsalCatalog.courts.indexOfFirst { it.id == court.id }.coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        ContextualTopBar(
            title = "Informasi Lapangan",
            subtitle = "FutsalGo Arena Purwokerto",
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
                        firstLabel = "Lapangan A",
                        secondLabel = "Lapangan B",
                        selectedIndex = selectedIndex,
                        onSelect = { idx -> onSelectCourt(FutsalCatalog.courts[idx].id) },
                        firstTag = "court_info_tab_a",
                        secondTag = "court_info_tab_b",
                    )
                }

                item {
                    FutsalCard {
                        Image(
                            painter = painterResource(court.imageRes),
                            contentDescription = court.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = court.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (court.isLowAvailability) {
                                WarningPill(text = court.openSlotsLabel)
                            } else {
                                SuccessPill(text = court.openSlotsLabel)
                            }
                        }
                        Text(
                            text = court.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Tarif Sewa per Jam",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${formatRupiah(court.pricePerHour)}/jam",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                item {
                    FutsalCard {
                        Text(
                            text = "Spesifikasi & Fasilitas",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        SpecRow(Icons.Filled.Straighten, "Ukuran Lapangan", court.dimension)
                        SpecRow(Icons.Filled.LightMode, "Pencahayaan", court.lighting)
                        SpecRow(Icons.Filled.WbTwilight, "Jenis Permukaan", court.floorSpec.removePrefix("Lantai: "))
                        SpecRow(Icons.Filled.AccessTime, "Jam Operasional", "${court.operatingHours} WIB")
                        SpecRow(Icons.Filled.LocalParking, "Fasilitas Pendukung", court.amenities)
                    }
                }

                item {
                    Button(
                        onClick = onProceedBooking,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("court_info_book_now"),
                    ) {
                        Text(
                            text = "Pesan ${court.shortName} Sekarang",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
