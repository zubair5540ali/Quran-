package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.AudioPlayerState
import com.example.data.ReciterInfo
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmerald
import com.example.ui.theme.NoorayaGold

enum class NoorayaTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    QURAN("quran", "Quran", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    RECITERS("reciters", "Reciters", Icons.Filled.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    BOOKS("books", "Books", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    SETTINGS("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun NoorayaFloatingBottomBar(
    currentRoute: String?,
    onSelectTab: (NoorayaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalNoorayaColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            shape = RoundedCornerShape(34.dp),
            color = extra.navBarBackground,
            border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = 0.9f)),
            shadowElevation = 14.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NoorayaTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val tint by animateColorAsState(
                        targetValue = if (selected) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "tabTint"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(27.dp))
                            .background(
                                if (selected) extra.gold.copy(alpha = 0.14f) else Color.Transparent
                            )
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = tint,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoorayaMiniPlayerBar(
    audioState: AudioPlayerState,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surah = audioState.surah ?: return
    val reciter = audioState.reciter ?: return
    val extra = LocalNoorayaColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onOpenPlayer() }
            .testTag("mini_player_bar"),
        shape = RoundedCornerShape(20.dp),
        color = extra.cardElevated,
        border = BorderStroke(1.dp, extra.gold.copy(alpha = 0.35f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReciterAvatar(reciter = reciter, size = 40.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${surah.englishName} · Ayah ${audioState.currentAyah}/${surah.ayahCount}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = reciter.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.gold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier.testTag("mini_player_play_pause")
            ) {
                Icon(
                    imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (audioState.isPlaying) "Pause" else "Play",
                    tint = extra.gold
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("mini_player_close")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close player",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun RubElHizbBadge(
    numberText: String,
    accentColor: Color = NoorayaEmerald,
    size: Dp = 40.dp
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val side = this.size.minDimension * 0.68f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val topLeft = Offset(center.x - side / 2f, center.y - side / 2f)
            val stroke = Stroke(width = 1.6.dp.toPx())
            drawRect(
                color = accentColor.copy(alpha = 0.22f),
                topLeft = topLeft,
                size = androidx.compose.ui.geometry.Size(side, side)
            )
            drawRect(
                color = accentColor,
                topLeft = topLeft,
                size = androidx.compose.ui.geometry.Size(side, side),
                style = stroke
            )
            rotate(45f, pivot = center) {
                drawRect(
                    color = accentColor.copy(alpha = 0.22f),
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(side, side)
                )
                drawRect(
                    color = accentColor,
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(side, side),
                    style = stroke
                )
            }
        }
        Text(
            text = numberText,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ReciterAvatar(
    reciter: ReciterInfo,
    size: Dp = 64.dp,
    borderColor: Color? = null
) {
    val initials = reciter.name
        .split(" ")
        .filter { it.isNotBlank() && !it.startsWith("Al-") }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { reciter.name.take(2).uppercase() }

    val fallbackBg = Brush.linearGradient(
        listOf(
            Color(reciter.accentHex),
            Color(reciter.accentHex).copy(alpha = 0.55f)
        )
    )

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (borderColor != null) Modifier.border(2.dp, borderColor, CircleShape)
                else Modifier
            )
            .background(fallbackBg),
        contentAlignment = Alignment.Center
    ) {
        if (reciter.imageUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = reciter.imageUrl,
                contentDescription = reciter.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = {
                    MonogramAvatarContent(initials = initials, size = size)
                },
                error = {
                    MonogramAvatarContent(initials = initials, size = size)
                }
            )
        } else {
            MonogramAvatarContent(initials = initials, size = size)
        }
    }
}

@Composable
private fun MonogramAvatarContent(initials: String, size: Dp) {
    Text(
        text = initials,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = (size.value * 0.32f).sp
    )
}

@Composable
fun NoorayaGoldBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalNoorayaColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.testTag("gold_badge_button"),
        shape = RoundedCornerShape(20.dp),
        color = extra.goldContainer.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, extra.gold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = extra.gold,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "GOLD",
                style = MaterialTheme.typography.labelMedium,
                color = extra.gold,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
fun CircleGlassBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalNoorayaColors.current
    IconButton(
        onClick = onClick,
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
            .border(1.dp, extra.cardBorder, CircleShape)
            .testTag("back_button")
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )
    }
}
