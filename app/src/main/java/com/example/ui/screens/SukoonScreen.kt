package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlayerState
import com.example.data.NoorayaUserState
import com.example.data.RecitersAndHadithCatalog
import com.example.data.SpiritualCatalog
import com.example.data.SukoonMood
import com.example.ui.components.CircleGlassBackButton
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmerald
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SukoonViolet

@Composable
fun SukoonScreen(
    userState: NoorayaUserState,
    onBack: () -> Unit,
    onSelectMood: (SukoonMood) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    val todayMood = SpiritualCatalog.sukoonMoods.find { it.id == userState.todaySukoonFeelingId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleGlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Sukoon",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "سكون",
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                color = extra.gold
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomContentPadding + 20.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extra.cardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(SukoonViolet.copy(alpha = 0.22f), Color.Transparent)
                                )
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SukoonViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Spa, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Text(
                            text = "How is your heart today?",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Choose a feeling. A verse, a dua and a calm recitation are waiting for you.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (todayMood != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(todayMood.accentColorHex).copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, Color(todayMood.accentColorHex).copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "Today you felt: ${todayMood.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(todayMood.accentColorHex),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(SpiritualCatalog.sukoonMoods, key = { it.id }) { mood ->
                val accent = Color(mood.accentColorHex)
                Surface(
                    onClick = { onSelectMood(mood) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .testTag("sukoon_mood_${mood.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(accent.copy(alpha = 0.16f), Color.Transparent)
                                )
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = moodIcon(mood.id),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = mood.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mood.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SukoonDetailScreen(
    moodId: String,
    audioState: AudioPlayerState,
    onBack: () -> Unit,
    onPlayVerse: (Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    val extra = LocalNoorayaColors.current
    val mood = remember(moodId) {
        SpiritualCatalog.sukoonMoods.find { it.id == moodId } ?: SpiritualCatalog.sukoonMoods.first()
    }
    var verseIndex by remember(moodId) { mutableIntStateOf(0) }
    val verse = mood.verses[verseIndex.coerceIn(0, mood.verses.lastIndex)]
    val accent = Color(mood.accentColorHex)

    val isPlayingThisVerse = audioState.isPlaying &&
        audioState.surah?.number == verse.surahNumber &&
        audioState.currentAyah == verse.ayahNumber

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = bottomContentPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleGlassBackButton(onClick = onBack)
            Text(
                text = mood.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(
                onClick = {
                    val shareText = "${verse.arabicText}\n\n\"${verse.englishText}\"\n(${verse.surahName} ${verse.surahNumber}:${verse.ayahNumber}) — Nooraya Sukoon"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Verse"))
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, extra.cardBorder, CircleShape)
            ) {
                Icon(Icons.Filled.Share, "Share verse", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
            }
        }

        // Colored Encouragement Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = accent.copy(alpha = 0.88f)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(moodIcon(mood.id), null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = mood.encouragementTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                Text(
                    text = mood.encouragementBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Text(
            text = "A VERSE FOR YOUR HEART",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.sp
        )

        // Verse Card with Recitation Player
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, extra.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "${verse.surahName} · ${verse.ayahNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        mood.verses.indices.forEach { idx ->
                            Box(
                                modifier = Modifier
                                    .width(if (idx == verseIndex) 18.dp else 6.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (idx == verseIndex) accent else extra.cardBorder)
                            )
                        }
                    }
                }

                Text(
                    text = verse.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 44.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = verse.englishText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Verse Controls + Play Recitation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            verseIndex = (verseIndex - 1 + mood.verses.size) % mood.verses.size
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(extra.cardElevated)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous verse")
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    Surface(
                        onClick = {
                            if (isPlayingThisVerse) onTogglePlayPause()
                            else onPlayVerse(verse.surahNumber, verse.ayahNumber)
                        },
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("sukoon_play_verse")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlayingThisVerse) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "Play recitation",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    IconButton(
                        onClick = {
                            verseIndex = (verseIndex + 1) % mood.verses.size
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(extra.cardElevated)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next verse")
                    }
                }

                Text(
                    text = "Recitation voice: ${(audioState.reciter ?: RecitersAndHadithCatalog.reciters.first()).name}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text(
            text = "A DUA FOR YOUR HEART",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.sp
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, extra.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = mood.duaArabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 36.sp,
                    color = extra.gold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = mood.duaTransliteration,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = mood.duaMeaning,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun moodIcon(id: String): ImageVector = when (id) {
    "anxious" -> Icons.Filled.Air
    "sad" -> Icons.Filled.WaterDrop
    "guidance" -> Icons.Filled.Explore
    "grateful" -> Icons.Filled.Favorite
    "lost" -> Icons.Filled.Spa
    "angry" -> Icons.Filled.LocalFireDepartment
    else -> Icons.Filled.AutoAwesome
}
