package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoorayaUserState
import com.example.data.QuranCatalog
import com.example.ui.components.RubElHizbBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmerald
import com.example.ui.theme.NoorayaEmeraldBright
import com.example.ui.theme.NoorayaEmeraldDark
import kotlin.math.roundToInt

@Composable
fun QuranScreen(
    userState: NoorayaUserState,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenDownloads: () -> Unit,
    onToggleFavoriteSurah: (Int) -> Unit,
    onSetKhatamGoal: (Int) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedSegment by remember { mutableIntStateOf(0) } // 0=Surahs, 1=Juz, 2=Favourites, 3=Bookmarks
    var showKhatamDialog by remember { mutableStateOf(false) }

    val continueSurah = remember(userState.lastReadSurah) {
        QuranCatalog.surahs.find { it.number == userState.lastReadSurah } ?: QuranCatalog.surahs[1]
    }
    val continueProgress = (userState.lastReadAyah.toFloat() / continueSurah.ayahCount.toFloat()).coerceIn(0f, 1f)

    // Total Quran progress % based on surahs read
    val totalAyahsRead = remember(userState.readSurahsProgress) {
        userState.readSurahsProgress.values.sum()
    }
    val khatamPercent = ((totalAyahsRead.toFloat() / 6236f) * 100f).roundToInt().coerceIn(0, 100)

    val filteredSurahs = remember(searchQuery, selectedSegment, userState.favoriteSurahs) {
        val base = when (selectedSegment) {
            2 -> QuranCatalog.surahs.filter { it.number in userState.favoriteSurahs }
            else -> QuranCatalog.surahs
        }
        if (searchQuery.isBlank()) base
        else base.filter {
            it.englishName.contains(searchQuery, ignoreCase = true) ||
                it.meaning.contains(searchQuery, ignoreCase = true) ||
                it.arabicName.contains(searchQuery) ||
                it.number.toString() == searchQuery.trim()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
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
                        text = "Quran",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "القُرْآنُ الكَرِيمُ",
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        color = extra.emerald
                    )
                }
                IconButton(
                    onClick = onOpenDownloads,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("quran_downloads_icon")
                ) {
                    Icon(Icons.Filled.Download, "Offline Downloads", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Search Bar with Jump-to-Ayah (#)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Surah, juz, page or 2:255") },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    trailingIcon = {
                        Surface(
                            onClick = {
                                val parts = searchQuery.trim().split(":")
                                val s = parts.getOrNull(0)?.toIntOrNull()
                                val a = parts.getOrNull(1)?.toIntOrNull() ?: 1
                                if (s != null && s in 1..114) {
                                    onOpenSurah(s, a)
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = extra.cardElevated
                        ) {
                            Text(
                                text = "#",
                                style = MaterialTheme.typography.titleSmall,
                                color = extra.emerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = extra.emerald,
                        unfocusedBorderColor = extra.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_field")
                )
            }
        }

        // Continue Reading Emerald Card
        item {
            Surface(
                onClick = { onOpenSurah(continueSurah.number, userState.lastReadAyah) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("continue_reading_card"),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, NoorayaEmeraldBright.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(NoorayaEmerald, NoorayaEmeraldDark)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "Continue reading",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFB7F0D3)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = continueSurah.englishName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Ayah ${userState.lastReadAyah} · Page ${continueSurah.pageStart}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            Text(
                                text = continueSurah.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 28.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LinearProgressIndicator(
                                progress = { continueProgress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = extra.gold,
                                trackColor = Color.White.copy(alpha = 0.2f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${userState.lastReadAyah}/${continueSurah.ayahCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = "Open reader",
                                    tint = NoorayaEmeraldDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Khatam & Offline Cards
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { showKhatamDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("khatam_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extra.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = extra.cardBorder,
                                    style = Stroke(width = 4.dp.toPx())
                                )
                                drawArc(
                                    color = NoorayaEmerald,
                                    startAngle = -90f,
                                    sweepAngle = (khatamPercent / 100f) * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "$khatamPercent%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column {
                            Text("Khatam", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "${userState.khatamDailyGoal} pages/day goal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    onClick = onOpenDownloads,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("offline_quran_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extra.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(NoorayaEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Download, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text("Offline", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                if (userState.downloadedPacks.isEmpty()) "Download Quran"
                                else "${userState.downloadedPacks.size} pack(s) saved",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Segmented Tabs: Surahs | Juz | Favourites | Bookmarks
        item {
            val segments = listOf("Surahs", "Juz", "Favourites", "Bookmarks")
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, extra.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    segments.forEachIndexed { idx, label ->
                        val active = idx == selectedSegment
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (active) extra.cardElevated else Color.Transparent)
                                .clickable { selectedSegment = idx }
                                .testTag("quran_tab_${label.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // List Content
        when (selectedSegment) {
            0, 2 -> {
                if (filteredSurahs.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (selectedSegment == 2) "Tap the star on any Surah to add it to Favourites."
                                else "No matching Surahs found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        val isFav = surah.number in userState.favoriteSurahs
                        Surface(
                            onClick = { onOpenSurah(surah.number, 1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("surah_row_${surah.number}"),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, extra.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RubElHizbBadge(numberText = surah.number.toString(), accentColor = NoorayaEmerald)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = surah.englishName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${surah.meaning} · ${surah.revelationType} · ${surah.ayahCount} ayahs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = surah.arabicName,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { onToggleFavoriteSurah(surah.number) }
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "Favorite ${surah.englishName}",
                                        tint = if (isFav) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                items(QuranCatalog.juzList, key = { it.number }) { juz ->
                    Surface(
                        onClick = { onOpenSurah(juz.startSurahNumber, juz.startAyah) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, extra.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RubElHizbBadge(numberText = juz.number.toString(), accentColor = extra.gold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Juz ${juz.number}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Starts at ${juz.startSurahName} ${juz.startSurahNumber}:${juz.startAyah}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = juz.arabicTitle,
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                color = extra.gold
                            )
                        }
                    }
                }
            }

            3 -> {
                val bookmarks = userState.bookmarkedAyahs.toList().sorted()
                if (bookmarks.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Bookmark any Ayah while reading to see it saved here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(bookmarks, key = { it }) { key ->
                        val parts = key.split(":")
                        val sNum = parts.getOrNull(0)?.toIntOrNull() ?: 1
                        val aNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
                        val surah = QuranCatalog.surahs.find { it.number == sNum }
                        Surface(
                            onClick = { onOpenSurah(sNum, aNum) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, extra.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Bookmark, null, tint = extra.gold)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(surah?.englishName ?: "Surah $sNum", style = MaterialTheme.typography.titleMedium)
                                    Text("Ayah $aNum", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(surah?.arabicName ?: "", fontFamily = AmiriFontFamily, fontSize = 20.sp, color = extra.gold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKhatamDialog) {
        var sliderVal by remember { mutableIntStateOf(userState.khatamDailyGoal) }
        AlertDialog(
            onDismissRequest = { showKhatamDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Khatam Daily Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pages per day: $sliderVal (Finishes 604 pages in ${(604 / sliderVal).coerceAtLeast(1)} days)")
                    Slider(
                        value = sliderVal.toFloat(),
                        onValueChange = { sliderVal = it.roundToInt().coerceIn(1, 30) },
                        valueRange = 1f..30f
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetKhatamGoal(sliderVal)
                        showKhatamDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NoorayaEmerald)
                ) {
                    Text("Save Goal", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showKhatamDialog = false }) { Text("Cancel") }
            }
        )
    }
}
