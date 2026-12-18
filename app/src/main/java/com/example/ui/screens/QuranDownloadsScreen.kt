package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DownloadProgress
import com.example.data.NoorayaUserState
import com.example.data.QuranCatalog
import com.example.ui.components.CircleGlassBackButton
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmerald
import com.example.ui.theme.NoorayaEmeraldDark

@Composable
fun QuranDownloadsScreen(
    userState: NoorayaUserState,
    progressMap: Map<String, DownloadProgress>,
    cacheBytes: Long,
    onBack: () -> Unit,
    onStartDownload: (String) -> Unit,
    onCancelDownload: (String) -> Unit,
    onClearAll: () -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    val storageMb = cacheBytes / (1024.0 * 1024.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CircleGlassBackButton(onClick = onBack)
            Text(
                text = "Quran downloads",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (cacheBytes > 0L) {
                TextButton(onClick = onClearAll) {
                    Icon(Icons.Filled.DeleteOutline, null, tint = extra.gold, modifier = Modifier.size(18.dp))
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomContentPadding + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Storage Used Emerald Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NoorayaEmerald.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(NoorayaEmerald.copy(alpha = 0.65f), NoorayaEmeraldDark)
                                )
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.SdStorage, null, tint = extra.gold, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Storage used", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                            Text(
                                text = String.format("%.1f MB", storageMb),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Saved inside the app only, not in your gallery or files.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }

            items(QuranCatalog.downloadPacks, key = { it.id }) { pack ->
                val prog = progressMap[pack.id]
                val isCompleted = (pack.id in userState.downloadedPacks) || (prog?.isCompleted == true)
                val isDownloading = prog?.isDownloading == true

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("download_pack_${pack.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (isDownloading) NoorayaEmerald else extra.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(if (isDownloading || isCompleted) NoorayaEmerald else extra.cardElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (pack.id == "ayah_pack") Icons.AutoMirrored.Filled.FormatListBulleted else Icons.Filled.Translate,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pack.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(pack.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = when {
                                        isDownloading && prog != null -> {
                                            val pct = ((prog.completedItems * 100f) / prog.totalItems.coerceAtLeast(1)).toInt()
                                            "Downloading · $pct% · ${prog.completedItems} of ${prog.totalItems}"
                                        }
                                        isCompleted -> "Downloaded · Available offline"
                                        else -> pack.sizeLabel
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isDownloading || isCompleted) NoorayaEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isDownloading) {
                                IconButton(
                                    onClick = { onCancelDownload(pack.id) },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(extra.cardElevated)
                                ) {
                                    Icon(Icons.Filled.Close, "Cancel download", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                }
                            } else if (isCompleted) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(NoorayaEmerald.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Check, "Downloaded", tint = NoorayaEmerald, modifier = Modifier.size(20.dp))
                                }
                            } else {
                                IconButton(
                                    onClick = { onStartDownload(pack.id) },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(NoorayaEmerald.copy(alpha = 0.22f))
                                ) {
                                    Icon(Icons.Filled.Download, "Download ${pack.title}", tint = NoorayaEmerald, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        if (isDownloading && prog != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { prog.completedItems.toFloat() / prog.totalItems.coerceAtLeast(1).toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = NoorayaEmerald,
                                trackColor = extra.cardBorder
                            )
                        }
                    }
                }
            }
        }
    }
}
