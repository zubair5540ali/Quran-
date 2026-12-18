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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoorayaUserState
import com.example.data.QuranCatalog
import com.example.data.ReciterInfo
import com.example.data.RecitersAndHadithCatalog
import com.example.ui.components.CircleGlassBackButton
import com.example.ui.components.ReciterAvatar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CelestialIndigoBottom
import com.example.ui.theme.CelestialIndigoTop
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaGold
import kotlin.random.Random

@Composable
fun RecitersScreen(
    userState: NoorayaUserState,
    onOpenReciter: (ReciterInfo) -> Unit,
    onListenReciter: (ReciterInfo, Int) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("All") }

    val reciterOfDay = remember {
        RecitersAndHadithCatalog.reciters.find { it.isReciterOfDay }
            ?: RecitersAndHadithCatalog.reciters.first()
    }

    val filteredReciters = remember(searchQuery, selectedCountry) {
        RecitersAndHadithCatalog.reciters.filter { r ->
            val matchCountry = selectedCountry == "All" || r.country.equals(selectedCountry, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                r.name.contains(searchQuery, ignoreCase = true) ||
                r.country.contains(searchQuery, ignoreCase = true)
            matchCountry && matchQuery
        }
    }

    val groupedByCountry = remember(filteredReciters) {
        filteredReciters.groupBy { it.country }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header + Search
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(CelestialIndigoTop.copy(alpha = 0.45f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Reciters",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search reciters") },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = extra.gold,
                        unfocusedBorderColor = extra.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Country Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RecitersAndHadithCatalog.reciterCountries, key = { it.first }) { (country, flag) ->
                    val selected = selectedCountry == country
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCountry = country },
                        label = { Text("$flag  $country") },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            selectedContainerColor = extra.goldContainer,
                            selectedLabelColor = extra.gold
                        )
                    )
                }
            }
        }

        // Reciter of the Day Spotlight Card
        if (selectedCountry == "All" && searchQuery.isBlank()) {
            item {
                Surface(
                    onClick = { onOpenReciter(reciterOfDay) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(CelestialIndigoTop.copy(alpha = 0.85f), CelestialIndigoBottom)
                                )
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = Color(0xFF7CB4FF), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "RECITER OF THE DAY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF7CB4FF),
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = reciterOfDay.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "${reciterOfDay.country} · ${reciterOfDay.style}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { onListenReciter(reciterOfDay, 1) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f)),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("reciter_of_day_listen")
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listen", color = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ReciterAvatar(
                            reciter = reciterOfDay,
                            size = 86.dp,
                            borderColor = Color(0xFF5D92E8)
                        )
                    }
                }
            }

            // Most Popular Horizontal Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Most popular",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(RecitersAndHadithCatalog.reciters.filter { it.isPopular }, key = { it.id }) { reciter ->
                            CircleReciterItem(
                                reciter = reciter,
                                onClick = { onOpenReciter(reciter) }
                            )
                        }
                    }
                }
            }

            // Playlists Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Playlists",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            val favReciter = RecitersAndHadithCatalog.reciters.find {
                                it.id in userState.favoriteReciters
                            } ?: RecitersAndHadithCatalog.reciters.first()
                            PlaylistTile(
                                title = "Favourites",
                                subtitle = "${userState.favoriteReciters.size} reciters",
                                iconBg = extra.goldContainer,
                                onClick = { onListenReciter(favReciter, 1) }
                            )
                        }
                        item {
                            PlaylistTile(
                                title = "Juz Amma",
                                subtitle = "Short Surahs (78–114)",
                                iconBg = Color(0xFF1D3A5F),
                                onClick = { onListenReciter(RecitersAndHadithCatalog.reciters.first(), 78) }
                            )
                        }
                        item {
                            PlaylistTile(
                                title = "Surah Al-Kahf",
                                subtitle = "Friday Blessing",
                                iconBg = Color(0xFF1B4D3E),
                                onClick = { onListenReciter(RecitersAndHadithCatalog.reciters[1], 18) }
                            )
                        }
                    }
                }
            }
        }

        // Country-Grouped Sections
        groupedByCountry.forEach { (country, list) ->
            item(key = "country_$country") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "From $country",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (selectedCountry == "All") {
                            Text(
                                text = "See all",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF699BF7),
                                modifier = Modifier
                                    .clickable { selectedCountry = country }
                                    .padding(4.dp)
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(list, key = { it.id }) { reciter ->
                            CircleReciterItem(
                                reciter = reciter,
                                onClick = { onOpenReciter(reciter) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CircleReciterItem(
    reciter: ReciterInfo,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(4.dp)
            .testTag("reciter_item_${reciter.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ReciterAvatar(reciter = reciter, size = 80.dp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = reciter.name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PlaylistTile(
    title: String,
    subtitle: String,
    iconBg: Color,
    onClick: () -> Unit
) {
    val extra = LocalNoorayaColors.current
    Surface(
        onClick = onClick,
        modifier = Modifier.width(140.dp),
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
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Star, null, tint = extra.gold, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
fun ReciterDetailScreen(
    reciterId: String,
    userState: NoorayaUserState,
    onBack: () -> Unit,
    onToggleFavoriteReciter: (String) -> Unit,
    onPlaySurah: (ReciterInfo, Int) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    val reciter = remember(reciterId) {
        RecitersAndHadithCatalog.reciters.find { it.id == reciterId }
            ?: RecitersAndHadithCatalog.reciters.first()
    }
    var searchSurah by remember { mutableStateOf("") }
    var juzAmmaOnly by remember { mutableStateOf(false) }
    val isFav = reciter.id in userState.favoriteReciters

    val filteredSurahs = remember(searchSurah, juzAmmaOnly) {
        QuranCatalog.surahs.filter { surah ->
            val matchJuz = !juzAmmaOnly || surah.number >= 78
            val matchQuery = searchSurah.isBlank() ||
                surah.englishName.contains(searchSurah, ignoreCase = true) ||
                surah.meaning.contains(searchSurah, ignoreCase = true) ||
                surah.number.toString() == searchSurah.trim()
            matchJuz && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Warm Hero Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(reciter.accentHex).copy(alpha = 0.55f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleGlassBackButton(onClick = onBack)
                    IconButton(
                        onClick = { onToggleFavoriteReciter(reciter.id) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favorite Reciter",
                            tint = if (isFav) NoorayaGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                ReciterAvatar(reciter = reciter, size = 112.dp, borderColor = Color.White.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = reciter.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${reciter.flagEmoji} ${reciter.country}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.GraphicEq, null, tint = extra.gold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(reciter.style, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Play & Shuffle Controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onPlaySurah(reciter, Random.nextInt(1, 115)) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Filled.Shuffle, "Shuffle play")
                    }
                    Button(
                        onClick = { onPlaySurah(reciter, 1) },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 34.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("reciter_play_all")
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = { onToggleFavoriteReciter(reciter.id) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) NoorayaGold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Search Surahs & Juz Amma Chip
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchSurah,
                    onValueChange = { searchSurah = it },
                    placeholder = { Text("Search surahs") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Surahs", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${filteredSurahs.size} surahs available",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilterChip(
                        selected = juzAmmaOnly,
                        onClick = { juzAmmaOnly = !juzAmmaOnly },
                        label = { Text("Juz Amma") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extra.goldContainer,
                            selectedLabelColor = extra.gold
                        )
                    )
                }
            }
        }

        items(filteredSurahs, key = { it.number }) { surah ->
            Surface(
                onClick = { onPlaySurah(reciter, surah.number) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, extra.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(extra.cardElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(surah.number.toString(), style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(surah.englishName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${surah.meaning} · ${surah.ayahCount} ayahs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = surah.arabicName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        color = extra.gold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Filled.PlayArrow, "Play ${surah.englishName}", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
