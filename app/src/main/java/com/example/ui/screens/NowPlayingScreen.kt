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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AudioPlayerState
import com.example.ui.components.ReciterAvatar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaGold

@Composable
fun NowPlayingScreen(
    audioState: AudioPlayerState,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPreviousAyah: () -> Unit,
    onSeekDelta: (Long) -> Unit,
    onSeekTo: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleRepeatAyah: () -> Unit,
    onToggleRepeatSurah: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSelectAyah: (Int) -> Unit
) {
    val extra = LocalNoorayaColors.current
    val surah = audioState.surah
    val reciter = audioState.reciter
    var showTranslation by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    LaunchedEffect(audioState.currentAyah, audioState.ayahs) {
        if (audioState.ayahs.isNotEmpty()) {
            val idx = audioState.ayahs.indexOfFirst { it.numberInSurah == audioState.currentAyah }
            if (idx >= 0) {
                listState.animateScrollToItem((idx - 1).coerceAtLeast(0))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F272B), Color(0xFF0E1014))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onCollapse,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Icon(Icons.Filled.KeyboardArrowDown, "Collapse player", tint = Color.White)
            }
            Text(
                text = "NOW PLAYING",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.72f),
                letterSpacing = 1.6.sp
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.08f)
            ) {
                Text(
                    text = "HD",
                    style = MaterialTheme.typography.labelMedium,
                    color = NoorayaGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Read-Along Glass Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(26.dp),
            color = Color.White.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = surah?.arabicName ?: "الفاتحة",
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        color = NoorayaGold
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "Ayah ${audioState.currentAyah} of ${audioState.totalAyahs}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (audioState.ayahs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NoorayaGold)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(audioState.ayahs, key = { it.numberInSurah }) { ayah ->
                            val isCurrent = ayah.numberInSurah == audioState.currentAyah
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectAyah(ayah.numberInSurah) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${ayah.arabicText}  ﴿${ayah.numberInSurah}﴾",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = if (isCurrent) 28.sp else 23.sp,
                                    lineHeight = if (isCurrent) 46.sp else 38.sp,
                                    color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.30f),
                                    textAlign = TextAlign.Center
                                )
                                if (showTranslation && isCurrent && ayah.englishText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = ayah.englishText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NoorayaGold.copy(alpha = 0.92f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Track Metadata
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah?.englishName ?: "Al-Fatihah",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (reciter != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ReciterAvatar(reciter = reciter, size = 24.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = reciter.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            if (audioState.isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = NoorayaGold,
                    strokeWidth = 2.dp
                )
            }
        }

        if (audioState.errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = audioState.errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = extra.gold
            )
        }

        // Seek Slider
        val duration = audioState.durationMs.coerceAtLeast(1L)
        Slider(
            value = audioState.positionMs.toFloat().coerceIn(0f, duration.toFloat()),
            onValueChange = { onSeekTo(it.toLong()) },
            valueRange = 0f..duration.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = NoorayaGold,
                activeTrackColor = NoorayaGold,
                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatDurationMs(audioState.positionMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
            Text("-${formatDurationMs((duration - audioState.positionMs).coerceAtLeast(0L))}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Main Playback Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onSeekDelta(-10_000L) }) {
                Icon(Icons.Filled.Replay10, "Back 10s", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            IconButton(onClick = onPreviousAyah) {
                Icon(Icons.Filled.SkipPrevious, "Previous Ayah", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Surface(
                onClick = onTogglePlayPause,
                shape = CircleShape,
                color = NoorayaGold,
                modifier = Modifier
                    .size(68.dp)
                    .testTag("now_playing_play_pause")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (audioState.isPlaying) "Pause" else "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            IconButton(onClick = onNextAyah) {
                Icon(Icons.Filled.SkipNext, "Next Ayah", tint = Color.White, modifier = Modifier.size(32.dp))
            }
            IconButton(onClick = { onSeekDelta(10_000L) }) {
                Icon(Icons.Filled.Forward10, "Forward 10s", tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Utility Pill Row
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.08f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        Icons.Filled.Shuffle,
                        "Shuffle",
                        tint = if (audioState.shuffle) NoorayaGold else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = { showTranslation = !showTranslation }) {
                    Icon(
                        Icons.Filled.Translate,
                        "Toggle translation",
                        tint = if (showTranslation) NoorayaGold else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Surface(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.08f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Speed, null, tint = NoorayaGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${audioState.speed}x", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
                Surface(
                    onClick = onToggleRepeatAyah,
                    shape = RoundedCornerShape(12.dp),
                    color = if (audioState.repeatAyah) NoorayaGold.copy(alpha = 0.2f) else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.RepeatOne,
                            "Repeat Ayah",
                            tint = if (audioState.repeatAyah) NoorayaGold else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ayah", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
                IconButton(onClick = onToggleRepeatSurah) {
                    Icon(
                        Icons.Filled.Repeat,
                        "Repeat Surah",
                        tint = if (audioState.repeatSurah) NoorayaGold else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSecs = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSecs / 60L
    val secs = totalSecs % 60L
    return "%d:%02d".format(mins, secs)
}
