package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Stadium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.AppRoute
import com.example.ui.theme.FutsalOnSuccessContainer
import com.example.ui.theme.FutsalOnWarningContainer
import com.example.ui.theme.FutsalSuccessContainer
import com.example.ui.theme.FutsalWarningContainer
import kotlin.math.abs

@Composable
fun FutsalCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SuccessPill(text: String, modifier: Modifier = Modifier) {
    StatusPill(
        text = text,
        containerColor = FutsalSuccessContainer,
        contentColor = FutsalOnSuccessContainer,
        modifier = modifier,
    )
}

@Composable
fun WarningPill(text: String, modifier: Modifier = Modifier) {
    StatusPill(
        text = text,
        containerColor = FutsalWarningContainer,
        contentColor = FutsalOnWarningContainer,
        modifier = modifier,
    )
}

@Composable
fun SegmentedTabRow(
    firstLabel: String,
    secondLabel: String,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    firstTag: String = "tab_first",
    secondTag: String = "tab_second",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(firstLabel to firstTag, secondLabel to secondTag).forEachIndexed { idx, (label, tag) ->
            val selected = selectedIndex == idx
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 10.dp, horizontal = 8.dp)
                    .testTag(tag),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun ContextualTopBar(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onBack != null) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onBack)
                            .testTag("back_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailing()
            }
        }
        HorizontalDivider(thickness = 1.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

private data class NavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
    val isActive: Boolean,
    val onClick: () -> Unit,
)

@Composable
fun MemberBottomBar(
    currentRoute: AppRoute,
    onNavigate: (AppRoute) -> Unit,
) {
    val items = listOf(
        NavItem(
            label = "Beranda",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            tag = "nav_home",
            isActive = currentRoute == AppRoute.HOME || currentRoute == AppRoute.COURT_INFO,
            onClick = { onNavigate(AppRoute.HOME) },
        ),
        NavItem(
            label = "Booking",
            selectedIcon = Icons.Filled.CalendarToday,
            unselectedIcon = Icons.Outlined.CalendarToday,
            tag = "nav_booking",
            isActive = currentRoute == AppRoute.BOOKING || currentRoute == AppRoute.PAYMENT || currentRoute == AppRoute.QR_TICKET,
            onClick = { onNavigate(AppRoute.BOOKING) },
        ),
        NavItem(
            label = "Latihan",
            selectedIcon = Icons.Filled.FitnessCenter,
            unselectedIcon = Icons.Outlined.FitnessCenter,
            tag = "nav_training",
            isActive = currentRoute == AppRoute.TRAINING || currentRoute == AppRoute.TRAINING_LOG,
            onClick = { onNavigate(AppRoute.TRAINING) },
        ),
        NavItem(
            label = "Progres",
            selectedIcon = Icons.Filled.BarChart,
            unselectedIcon = Icons.Outlined.BarChart,
            tag = "nav_progress",
            isActive = currentRoute == AppRoute.PROGRESS,
            onClick = { onNavigate(AppRoute.PROGRESS) },
        ),
        NavItem(
            label = "Profil",
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person,
            tag = "nav_profile",
            isActive = currentRoute == AppRoute.PROFILE || currentRoute == AppRoute.HISTORY_NOTIF,
            onClick = { onNavigate(AppRoute.PROFILE) },
        ),
    )
    FutsalBottomBarContainer(items)
}

@Composable
fun CoachBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    val items = listOf(
        NavItem(
            label = "Permintaan",
            selectedIcon = Icons.Filled.Assignment,
            unselectedIcon = Icons.Outlined.Assignment,
            tag = "coach_nav_requests",
            isActive = selectedTab == 0,
            onClick = { onSelectTab(0) },
        ),
        NavItem(
            label = "Riwayat",
            selectedIcon = Icons.Filled.History,
            unselectedIcon = Icons.Outlined.History,
            tag = "coach_nav_history",
            isActive = selectedTab == 1,
            onClick = { onSelectTab(1) },
        ),
        NavItem(
            label = "Profil",
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person,
            tag = "coach_nav_profile",
            isActive = selectedTab == 2,
            onClick = { onSelectTab(2) },
        ),
    )
    FutsalBottomBarContainer(items)
}

@Composable
fun OwnerBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    val items = listOf(
        NavItem(
            label = "Dashboard",
            selectedIcon = Icons.Filled.Dashboard,
            unselectedIcon = Icons.Outlined.Dashboard,
            tag = "owner_nav_dashboard",
            isActive = selectedTab == 0,
            onClick = { onSelectTab(0) },
        ),
        NavItem(
            label = "Lapangan",
            selectedIcon = Icons.Filled.Stadium,
            unselectedIcon = Icons.Outlined.Stadium,
            tag = "owner_nav_courts",
            isActive = selectedTab == 1,
            onClick = { onSelectTab(1) },
        ),
        NavItem(
            label = "Jadwal",
            selectedIcon = Icons.Filled.EventBusy,
            unselectedIcon = Icons.Outlined.EventBusy,
            tag = "owner_nav_schedule",
            isActive = selectedTab == 2,
            onClick = { onSelectTab(2) },
        ),
        NavItem(
            label = "Bayar",
            selectedIcon = Icons.Filled.Payments,
            unselectedIcon = Icons.Outlined.Payments,
            tag = "owner_nav_payments",
            isActive = selectedTab == 3,
            onClick = { onSelectTab(3) },
        ),
        NavItem(
            label = "Coach",
            selectedIcon = Icons.Filled.Groups,
            unselectedIcon = Icons.Outlined.Groups,
            tag = "owner_nav_coaches",
            isActive = selectedTab == 4,
            onClick = { onSelectTab(4) },
        ),
    )
    FutsalBottomBarContainer(items)
}

@Composable
private fun FutsalBottomBarContainer(items: List<NavItem>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        HorizontalDivider(thickness = 1.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val tint = if (item.isActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .height(52.dp)
                        .clickable(onClick = item.onClick)
                        .testTag(item.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (item.isActive) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun FutsalQrCode(
    code: String,
    modifier: Modifier = Modifier,
    qrSize: Dp = 172.dp,
) {
    val modules = remember(code) {
        val grid = 21
        val matrix = Array(grid) { BooleanArray(grid) }
        fun drawFinder(startR: Int, startC: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = r in 2..4 && c in 2..4
                    matrix[startR + r][startC + c] = isBorder || isCenter
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(0, grid - 7)
        drawFinder(grid - 7, 0)
        // Timing patterns
        for (i in 8 until grid - 8) {
            matrix[6][i] = i % 2 == 0
            matrix[i][6] = i % 2 == 0
        }
        // Deterministic data pattern from bookingCode
        var hash = abs(code.hashCode()).let { if (it == 0) 1337 else it }
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= grid - 8
                val inBottomLeft = r >= grid - 8 && c < 8
                val isTiming = r == 6 || c == 6
                if (!inTopLeft && !inTopRight && !inBottomLeft && !isTiming) {
                    hash = abs(hash * 1103515245 + 12345)
                    matrix[r][c] = ((hash shr 16) and 1) == 1 || ((r + c + code.length) % 5 == 0)
                }
            }
        }
        matrix
    }

    val moduleColor = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(qrSize)) {
            val gridCount = modules.size
            val cellSize = size.width / gridCount
            drawRect(color = Color.White, size = size)
            for (r in 0 until gridCount) {
                for (c in 0 until gridCount) {
                    if (modules[r][c]) {
                        drawRect(
                            color = moduleColor,
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = Size(cellSize + 0.5f, cellSize + 0.5f),
                        )
                    }
                }
            }
        }
    }
}
