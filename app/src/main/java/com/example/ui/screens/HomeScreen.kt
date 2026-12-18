package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CityLocation
import com.example.data.NoorayaUserState
import com.example.data.PrayerName
import com.example.data.PrayerSchedule
import com.example.data.QuranCatalog
import com.example.data.ReciterInfo
import com.example.data.RecitersAndHadithCatalog
import com.example.ui.components.NoorayaGoldBadge
import com.example.ui.components.ReciterAvatar
import com.example.ui.theme.AmiriFontFamily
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
fun HomeScreen(
    userState: NoorayaUserState,
    schedule: PrayerSchedule,
    onOpenPrayerSchedule: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenSukoon: () -> Unit,
    onOpenAzkar: () -> Unit,
    onOpenAsma: () -> Unit,
    onOpenReciter: (ReciterInfo) -> Unit,
    onSeeAllReciters: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onDetectGpsLocation: ((Boolean, String) -> Unit) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    var showCitySheet by remember { mutableStateOf(false) }
    var showGoldSheet by remember { mutableStateOf(false) }

    val popularReciters = remember {
        RecitersAndHadithCatalog.reciters.filter { it.isPopular }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header: Nooraya Arabic Calligraphy + Gold Badge
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "نُوْرَايَة",
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = extra.gold
                    )
                    Text(
                        text = "Nooraya",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                NoorayaGoldBadge(onClick = { showGoldSheet = true })
            }
        }

        // Hero Celestial Prayer Card
        item {
            HeroPrayerCard(
                city = userState.selectedCity,
                schedule = schedule,
                onCityClick = { showCitySheet = true },
                onScheduleClick = onOpenPrayerSchedule,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 4 Quick Action Cards (Qibla, Sukoon, Azkar, 99 Names)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickFeatureTile(
                    title = "Qibla",
                    icon = Icons.Filled.Explore,
                    accent = QiblaAmber,
                    onClick = onOpenQibla,
                    tag = "quick_qibla",
                    modifier = Modifier.weight(1f)
                )
                QuickFeatureTile(
                    title = "Sukoon",
                    icon = Icons.Filled.Spa,
                    accent = SukoonViolet,
                    onClick = onOpenSukoon,
                    tag = "quick_sukoon",
                    modifier = Modifier.weight(1f)
                )
                QuickFeatureTile(
                    title = "Azkar",
                    icon = Icons.Filled.Favorite,
                    accent = NoorayaEmerald,
                    onClick = onOpenAzkar,
                    tag = "quick_azkar",
                    modifier = Modifier.weight(1f)
                )
                QuickFeatureTile(
                    title = "99 Names",
                    icon = Icons.Filled.AutoAwesome,
                    accent = WidgetsSky,
                    onClick = onOpenAsma,
                    tag = "quick_asma",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Popular Reciters Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular reciters",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSeeAllReciters() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("home_see_all_reciters"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "See all",
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.gold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = extra.gold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularReciters, key = { it.id }) { reciter ->
                        PopularReciterCard(
                            reciter = reciter,
                            onClick = { onOpenReciter(reciter) }
                        )
                    }
                }
            }
        }

        // Your Listening Tracker Card
        item {
            ListeningStatsCard(
                userState = userState,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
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

    if (showGoldSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGoldSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = extra.gold,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Nooraya Companion",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "All spiritual tools in this edition are unlocked for distraction-free worship: Studio-quality recitations, full offline Quran packs, 9 Hadith collections, Qibla compass, Sukoon reflections, and Daily Azkar.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { showGoldSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = extra.gold)
                ) {
                    Text("Continue", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun HeroPrayerCard(
    city: CityLocation,
    schedule: PrayerSchedule,
    onCityClick: () -> Unit,
    onScheduleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fivePrayers = schedule.entries.filter { it.name != PrayerName.SUNRISE }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_prayer_card"),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        shadowElevation = 10.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(CelestialIndigoTop, CelestialIndigoBottom)
                    )
                )
        ) {
            // Subtle night sky stars
            Canvas(modifier = Modifier.matchParentSize()) {
                val starCoords = listOf(
                    0.15f to 0.18f, 0.34f to 0.12f, 0.56f to 0.20f, 0.72f to 0.14f,
                    0.88f to 0.28f, 0.24f to 0.38f, 0.64f to 0.35f, 0.45f to 0.28f
                )
                starCoords.forEachIndexed { idx, (rx, ry) ->
                    drawCircle(
                        color = Color.White.copy(alpha = if (idx % 2 == 0) 0.32f else 0.16f),
                        radius = if (idx % 3 == 0) 2.2.dp.toPx() else 1.4.dp.toPx(),
                        center = Offset(size.width * rx, size.height * ry)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Top Row: Location chip & Hijri date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onCityClick,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.testTag("city_picker_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NearMe,
                                contentDescription = "City",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.NightsStay,
                            contentDescription = null,
                            tint = NoorayaGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${schedule.hijriDate.day} ${schedule.hijriDate.monthName} ${schedule.hijriDate.year}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Next Prayer + Countdown Ring
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = schedule.nextPrayer.name.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = schedule.nextPrayer.name.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                color = NoorayaGold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = schedule.nextPrayer.formattedTime,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF42D68A))
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "${schedule.currentPrayer.displayName} ends at ${schedule.currentEndsFormatted}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    // Circular Countdown Ring
                    Box(
                        modifier = Modifier.size(86.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val progress = schedule.progressToNext
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 5.dp.toPx()
                            val inset = strokeW / 2f
                            drawCircle(
                                color = Color.White.copy(alpha = 0.14f),
                                style = Stroke(width = strokeW)
                            )
                            drawArc(
                                color = NoorayaGold,
                                startAngle = -90f,
                                sweepAngle = (360f * progress).coerceAtLeast(24f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokeW, size.height - strokeW),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = prayerIcon(schedule.nextPrayer.name),
                                contentDescription = null,
                                tint = NoorayaGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = schedule.timeRemainingLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "left",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 5 Prayer Timeline Strip
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Gold track line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 29.dp)
                            .height(2.dp)
                            .background(NoorayaGold.copy(alpha = 0.55f))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        fivePrayers.forEach { entry ->
                            val isActive = entry.name == schedule.nextPrayer.name ||
                                entry.name == schedule.currentPrayer
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = prayerIcon(entry.name),
                                    contentDescription = entry.name.displayName,
                                    tint = if (isActive) NoorayaGold else Color.White.copy(alpha = 0.55f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(if (isActive) 12.dp else 7.dp)
                                        .clip(CircleShape)
                                        .background(if (isActive) NoorayaGold else Color.White.copy(alpha = 0.6f))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = entry.name.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isActive) NoorayaGold else Color.White.copy(alpha = 0.72f),
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = entry.formattedTime,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = if (isActive) 0.95f else 0.65f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onScheduleClick() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("full_prayer_schedule_link"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Full prayer schedule",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickFeatureTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val extra = LocalNoorayaColors.current
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(92.dp)
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, extra.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PopularReciterCard(
    reciter: ReciterInfo,
    onClick: () -> Unit
) {
    val extra = LocalNoorayaColors.current
    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(124.dp)
            .testTag("popular_reciter_${reciter.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, extra.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ReciterAvatar(
                reciter = reciter,
                size = 66.dp,
                borderColor = extra.gold.copy(alpha = 0.35f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = reciter.name,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = reciter.style,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ListeningStatsCard(
    userState: NoorayaUserState,
    modifier: Modifier = Modifier
) {
    val extra = LocalNoorayaColors.current
    val dayLabels = listOf("T", "F", "S", "S", "M", "T", "W")
    val weekTotal = userState.weekListeningMinutes.sum()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, extra.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Your listening",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Today", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${userState.todayListeningMinutes} min", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                Column {
                    Text("Streak", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (userState.streakDays > 0) QiblaAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("${userState.streakDays} days", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("This week", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$weekTotal min", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dayLabels.forEachIndexed { idx, label ->
                    val mins = userState.weekListeningMinutes.getOrElse(idx) { 0 }
                    val isToday = idx == dayLabels.lastIndex
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (mins > 0) extra.gold
                                    else extra.cardBorder
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Text(
                text = "Listen a little every day to keep your streak going.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySelectorBottomSheet(
    selectedCity: CityLocation,
    onSelectCity: (CityLocation) -> Unit,
    onDetectGpsLocation: ((Boolean, String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val extra = LocalNoorayaColors.current
    var query by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val gpsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDetectGpsLocation { ok, msg ->
                statusMessage = msg
                if (ok) onDismiss()
            }
        } else {
            statusMessage = "Location permission denied. Pick a city below."
        }
    }

    val filtered = remember(query) {
        if (query.isBlank()) QuranCatalog.cities
        else QuranCatalog.cities.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.country.contains(query, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Select Location",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                onClick = { gpsLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                shape = RoundedCornerShape(14.dp),
                color = extra.emeraldContainer,
                border = BorderStroke(1.dp, extra.emerald.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Use device GPS",
                        tint = extra.emerald
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Use device GPS location",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (statusMessage != null) {
                Text(
                    text = statusMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.gold
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search city or country...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier.height(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { city ->
                    val isSelected = city.id == selectedCity.id
                    Surface(
                        onClick = { onSelectCity(city) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) extra.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (isSelected) extra.gold else extra.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = city.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${city.region}, ${city.country}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = extra.gold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun prayerIcon(prayer: PrayerName): ImageVector = when (prayer) {
    PrayerName.FAJR -> Icons.Filled.WbTwilight
    PrayerName.SUNRISE -> Icons.Filled.WbSunny
    PrayerName.DHUHR -> Icons.Filled.WbSunny
    PrayerName.ASR -> Icons.Filled.WbSunny
    PrayerName.MAGHRIB -> Icons.Filled.WbTwilight
    PrayerName.ISHA -> Icons.Filled.NightsStay
}
