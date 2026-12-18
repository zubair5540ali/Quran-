package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AsrMadhhab
import com.example.data.CalculationMethod
import com.example.data.CityLocation
import com.example.data.NoorayaUserState
import com.example.data.PrayerName
import com.example.data.PrayerSchedule
import com.example.ui.components.CircleGlassBackButton
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CelestialBlueBright
import com.example.ui.theme.CelestialIndigoBottom
import com.example.ui.theme.CelestialIndigoTop
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmerald
import com.example.ui.theme.NoorayaGold
import com.example.ui.theme.QiblaAmber
import com.example.ui.theme.SukoonViolet
import com.example.ui.theme.WidgetsSky

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    userState: NoorayaUserState,
    schedule: PrayerSchedule,
    dayOffset: Int,
    onBack: () -> Unit,
    onShiftDay: (Int) -> Unit,
    onTogglePrayerNotification: (PrayerName) -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onDetectGpsLocation: ((Boolean, String) -> Unit) -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onSelectAsrMadhhab: (AsrMadhhab) -> Unit,
    onSetHijriAdjustment: (Int) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    var showCitySheet by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }
    var showAsrSheet by remember { mutableStateOf(false) }
    var showHijriSheet by remember { mutableStateOf(false) }

    val fivePrayers = schedule.entries.filter { it.name != PrayerName.SUNRISE }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleGlassBackButton(onClick = onBack)
                Text(
                    text = "Prayer times",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = { showCitySheet = true },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(extra.goldContainer)
                        .testTag("prayer_location_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Change Location",
                        tint = extra.gold
                    )
                }
            }
        }

        // Celestial Hero Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(CelestialBlueBright.copy(alpha = 0.85f), CelestialIndigoTop, CelestialIndigoBottom)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                onClick = { showCitySheet = true },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Black.copy(alpha = 0.28f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.NearMe, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(userState.selectedCity.name, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Black.copy(alpha = 0.28f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.NightsStay, null, tint = NoorayaGold, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(schedule.hijriDate.formatted, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "● Next prayer · ${schedule.nextPrayer.name.displayName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NoorayaGold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = schedule.nextPrayer.formattedTime,
                                        style = MaterialTheme.typography.displayLarge,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.Black.copy(alpha = 0.3f)
                                    ) {
                                        Text(
                                            text = "in ${schedule.timeRemainingLabel}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = schedule.nextPrayer.name.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 26.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { schedule.progressToNext },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = NoorayaGold,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            fivePrayers.forEach { entry ->
                                val active = entry.name == schedule.currentPrayer
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) NoorayaGold.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.22f),
                                    border = if (active) BorderStroke(1.dp, NoorayaGold) else null
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(entry.name.displayName, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(entry.formattedTime, style = MaterialTheme.typography.labelSmall, color = if (active) NoorayaGold else Color.White.copy(alpha = 0.8f), maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Day Switcher & Prayer Rows Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, extra.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onShiftDay(-1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous Day")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when (dayOffset) {
                                    0 -> "Today"
                                    1 -> "Tomorrow"
                                    -1 -> "Yesterday"
                                    else -> "${if (dayOffset > 0) "+" else ""}$dayOffset days"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${schedule.dateLabel} · ${schedule.hijriDate.formatted}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onShiftDay(1) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next Day")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    schedule.entries.forEachIndexed { idx, entry ->
                        val isCurrent = dayOffset == 0 && entry.name == schedule.currentPrayer
                        val notifOn = entry.name in userState.prayerNotifications

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCurrent) extra.goldContainer.copy(alpha = 0.65f) else Color.Transparent,
                            border = if (isCurrent) BorderStroke(1.dp, extra.gold.copy(alpha = 0.6f)) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when (entry.name) {
                                                PrayerName.FAJR -> SukoonViolet.copy(alpha = 0.2f)
                                                PrayerName.DHUHR -> QiblaAmber.copy(alpha = 0.2f)
                                                PrayerName.ASR -> WidgetsSky.copy(alpha = 0.2f)
                                                PrayerName.MAGHRIB -> Color(0xFFE06D53).copy(alpha = 0.2f)
                                                else -> NoorayaEmerald.copy(alpha = 0.2f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = prayerIcon(entry.name),
                                        contentDescription = null,
                                        tint = if (isCurrent) extra.gold else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = entry.name.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isCurrent) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = extra.gold
                                            ) {
                                                Text(
                                                    text = "Now",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.Black,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = entry.rangeLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = entry.formattedTime,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isCurrent) extra.gold else MaterialTheme.colorScheme.onSurface
                                )
                                if (entry.name != PrayerName.SUNRISE) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { onTogglePrayerNotification(entry.name) }
                                    ) {
                                        Icon(
                                            imageVector = if (notifOn) Icons.Filled.Notifications else Icons.Filled.NotificationsOff,
                                            contentDescription = "Toggle ${entry.name.displayName} reminder",
                                            tint = if (notifOn) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (idx < schedule.entries.lastIndex) {
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }

        // Islamic Calendar Events
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ISLAMIC CALENDAR",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extra.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        schedule.upcomingEvents.forEachIndexed { idx, event ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(extra.goldContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.CalendarMonth, null, tint = extra.gold, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(event.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(event.dateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = extra.goldContainer
                                ) {
                                    Text(
                                        text = if (event.daysRemaining == 0) "Today" else "In ${event.daysRemaining} days",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extra.gold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            if (idx < schedule.upcomingEvents.lastIndex) {
                                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
        }

        // Prayer Settings Section
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "SETTINGS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extra.cardBorder)
                ) {
                    Column {
                        PrayerSettingRow(
                            icon = Icons.Filled.NearMe,
                            iconTint = WidgetsSky,
                            title = "Location",
                            subtitle = "${userState.selectedCity.name}, ${userState.selectedCity.country}",
                            onClick = { showCitySheet = true }
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        PrayerSettingRow(
                            icon = Icons.Filled.Calculate,
                            iconTint = SukoonViolet,
                            title = "Calculation method",
                            subtitle = userState.calculationMethod.title,
                            onClick = { showMethodSheet = true }
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        PrayerSettingRow(
                            icon = Icons.Filled.WbSunny,
                            iconTint = QiblaAmber,
                            title = "Asr time",
                            subtitle = userState.asrMadhhab.title,
                            onClick = { showAsrSheet = true }
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        PrayerSettingRow(
                            icon = Icons.Filled.Schedule,
                            iconTint = NoorayaEmerald,
                            title = "Hijri date adjustment",
                            subtitle = "${if (userState.hijriAdjustment > 0) "+" else ""}${userState.hijriAdjustment} day",
                            onClick = { showHijriSheet = true }
                        )
                    }
                }

                Text(
                    text = "Approximate. Follow your local mosque when it differs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showCitySheet) {
        CitySelectorBottomSheet(
            selectedCity = userState.selectedCity,
            onSelectCity = {
                onSelectCity(it)
                showCitySheet = false
            },
            onDetectGpsLocation = onDetectGpsLocation,
            onDismiss = { showCitySheet = false }
        )
    }

    if (showMethodSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMethodSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Calculation method", style = MaterialTheme.typography.headlineMedium)
                CalculationMethod.entries.forEach { method ->
                    val selected = method == userState.calculationMethod
                    Surface(
                        onClick = {
                            onSelectMethod(method)
                            showMethodSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) extra.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) extra.gold else extra.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(method.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (selected) Icon(Icons.Filled.Check, null, tint = extra.gold)
                        }
                    }
                }
            }
        }
    }

    if (showAsrSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAsrSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Asr time juristic method", style = MaterialTheme.typography.headlineMedium)
                AsrMadhhab.entries.forEach { madhhab ->
                    val selected = madhhab == userState.asrMadhhab
                    Surface(
                        onClick = {
                            onSelectAsrMadhhab(madhhab)
                            showAsrSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) extra.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) extra.gold else extra.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(madhhab.title, style = MaterialTheme.typography.titleSmall)
                            if (selected) Icon(Icons.Filled.Check, null, tint = extra.gold)
                        }
                    }
                }
            }
        }
    }

    if (showHijriSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHijriSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Hijri date adjustment", style = MaterialTheme.typography.headlineMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (-2..2).forEach { offset ->
                        val selected = offset == userState.hijriAdjustment
                        Surface(
                            onClick = {
                                onSetHijriAdjustment(offset)
                                showHijriSheet = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) extra.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (selected) extra.gold else extra.cardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${if (offset > 0) "+" else ""}$offset",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) extra.gold else MaterialTheme.colorScheme.onSurface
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
private fun PrayerSettingRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
