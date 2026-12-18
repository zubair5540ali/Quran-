package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlayerState
import com.example.data.NoorayaUserState
import com.example.ui.SurahReaderUiState
import com.example.ui.components.CircleGlassBackButton
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmerald
import com.example.ui.theme.NoorayaEmeraldDark

@Composable
fun QuranReaderScreen(
    readerState: SurahReaderUiState,
    userState: NoorayaUserState,
    audioState: AudioPlayerState,
    onBack: () -> Unit,
    onToggleEnglish: () -> Unit,
    onToggleUrdu: () -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onBookmarkAyah: (Int, Int) -> Unit,
    onPlayAyah: (Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onRecordReadAyah: (Int, Int) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    val extra = LocalNoorayaColors.current
    val listState = rememberLazyListState()

    LaunchedEffect(readerState.ayahs, readerState.initialAyah) {
        if (readerState.ayahs.isNotEmpty() && readerState.initialAyah > 1) {
            val idx = readerState.ayahs.indexOfFirst { it.numberInSurah == readerState.initialAyah }
            if (idx >= 0) {
                listState.scrollToItem(idx + 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleGlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = readerState.surah.englishName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${readerState.surah.revelationType} · ${readerState.surah.ayahCount} Ayahs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = readerState.surah.arabicName,
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                color = extra.gold
            )
        }

        // Toolbar Chips (Translation + Font Size + Play Surah)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = readerState.showEnglish,
                onClick = onToggleEnglish,
                label = { Text("English") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = extra.emeraldContainer,
                    selectedLabelColor = extra.emerald
                )
            )
            FilterChip(
                selected = readerState.showUrdu,
                onClick = onToggleUrdu,
                label = { Text("Urdu") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = extra.emeraldContainer,
                    selectedLabelColor = extra.emerald
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { onAdjustFontScale(-0.1f) }) {
                Icon(Icons.Filled.TextDecrease, "Smaller text", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { onAdjustFontScale(0.1f) }) {
                Icon(Icons.Filled.TextIncrease, "Larger text", modifier = Modifier.size(18.dp))
            }
        }

        if (readerState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = extra.gold)
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = bottomContentPadding + 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (readerState.surah.number != 9) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, extra.cardBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(NoorayaEmeraldDark.copy(alpha = 0.55f), Color.Transparent)
                                        )
                                    )
                                    .padding(vertical = 16.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 26.sp,
                                    color = extra.gold
                                )
                            }
                        }
                    }
                }

                items(readerState.ayahs, key = { "${it.surahNumber}:${it.numberInSurah}" }) { ayah ->
                    val isBookmarked = "${ayah.surahNumber}:${ayah.numberInSurah}" in userState.bookmarkedAyahs
                    val isPlayingThis = audioState.isPlaying &&
                        audioState.surah?.number == ayah.surahNumber &&
                        audioState.currentAyah == ayah.numberInSurah

                    Surface(
                        onClick = { onRecordReadAyah(ayah.surahNumber, ayah.numberInSurah) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ayah_card_${ayah.numberInSurah}"),
                        shape = RoundedCornerShape(20.dp),
                        color = if (isPlayingThis) extra.goldContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (isPlayingThis) extra.gold else extra.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = NoorayaEmerald.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, NoorayaEmerald.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "${ayah.surahNumber}:${ayah.numberInSurah}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NoorayaEmerald,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (isPlayingThis) onTogglePlayPause()
                                            else onPlayAyah(ayah.surahNumber, ayah.numberInSurah)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = "Play Ayah ${ayah.numberInSurah}",
                                            tint = extra.gold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onBookmarkAyah(ayah.surahNumber, ayah.numberInSurah) }
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = "Bookmark Ayah",
                                            tint = if (isBookmarked) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val text = "${ayah.arabicText}\n\n${ayah.englishText}\n(${readerState.surah.englishName} ${ayah.surahNumber}:${ayah.numberInSurah}) — Nooraya"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, text)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Ayah"))
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = "Share Ayah",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = ayah.arabicText,
                                fontFamily = AmiriFontFamily,
                                fontSize = (26f * readerState.arabicFontScale).sp,
                                lineHeight = (44f * readerState.arabicFontScale).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (readerState.showEnglish && ayah.englishText.isNotBlank()) {
                                Text(
                                    text = ayah.englishText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (readerState.showUrdu && ayah.urduText.isNotBlank()) {
                                Text(
                                    text = ayah.urduText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 18.sp,
                                    lineHeight = 30.sp,
                                    color = extra.gold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
