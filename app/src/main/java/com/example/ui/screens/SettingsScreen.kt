package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AudioQuality
import com.example.data.NoorayaUserState
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmerald
import com.example.ui.theme.NoorayaEmeraldDark
import com.example.ui.theme.NoorayaGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userState: NoorayaUserState,
    onSetAppearance: (AppearanceMode) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetAudioQuality: (AudioQuality) -> Unit,
    onToggleSurahReminders: (Boolean) -> Unit,
    onOpenDownloads: () -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    val extra = LocalNoorayaColors.current
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showQualitySheet by remember { mutableStateOf(false) }
    var showRedeemDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<Pair<String, String>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 0.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(vertical = 12.dp)
            )
        }

        // Nooraya Gold Emerald Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, NoorayaEmerald.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(NoorayaEmeraldDark, NoorayaEmerald.copy(alpha = 0.35f))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NoorayaEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                append("Nooraya ")
                            }
                            withStyle(SpanStyle(color = NoorayaGold, fontWeight = FontWeight.Bold)) {
                                append("Gold")
                            }
                        },
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            infoDialogTitle = "Nooraya Gold" to "All Nooraya features—Studio HD recitations, Offline Quran & Hadith libraries, Qibla compass, Sukoon, and Daily Azkar—are included for peaceful worship."
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("EXPLORE", color = Color.Black, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // General Rows
        item {
            SettingsGroupCard {
                SettingsValueRow(
                    icon = Icons.Filled.NightsStay,
                    title = "Appearance",
                    value = userState.appearanceMode.label,
                    onClick = { showAppearanceSheet = true },
                    tag = "setting_appearance"
                )
                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.5f))
                SettingsArrowRow(
                    icon = Icons.Filled.CardGiftcard,
                    title = "Redeem code",
                    onClick = { showRedeemDialog = true }
                )
                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.5f))
                SettingsValueRow(
                    icon = Icons.Filled.Language,
                    title = "App language",
                    value = userState.appLanguage.label,
                    onClick = { showLanguageSheet = true }
                )
            }
        }

        // Audio & Playback
        item {
            Text(
                text = "Audio & Playback",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        item {
            SettingsGroupCard {
                SettingsValueRow(
                    icon = Icons.Filled.GraphicEq,
                    title = "Audio Quality",
                    value = userState.audioQuality.label,
                    onClick = { showQualitySheet = true }
                )
                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(extra.cardElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Notifications, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Surah reminders", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Switch(
                        checked = userState.surahRemindersEnabled,
                        onCheckedChange = onToggleSurahReminders,
                        colors = SwitchDefaults.colors(checkedTrackColor = NoorayaEmerald)
                    )
                }
                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.5f))
                SettingsArrowRow(
                    icon = Icons.Filled.Download,
                    title = "My downloads",
                    onClick = onOpenDownloads,
                    tag = "setting_downloads"
                )
            }
        }

        // Feedback & Support
        item {
            Text(
                text = "Feedback & Support",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        item {
            SettingsGroupCard {
                SettingsArrowRow(
                    icon = Icons.Filled.Star,
                    title = "Rate Nooraya",
                    onClick = {
                        infoDialogTitle = "JazakAllahu Khayran" to "May Allah bless your daily recitation and prayers. Thank you for using Nooraya!"
                    }
                )
                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.5f))
                SettingsArrowRow(
                    icon = Icons.Filled.BugReport,
                    title = "Report a Bug",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Nooraya Bug Report (v1.0.5)")
                            putExtra(Intent.EXTRA_TEXT, "Describe the issue you encountered:")
                        }
                        context.startActivity(Intent.createChooser(intent, "Send Feedback"))
                    }
                )
                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.5f))
                SettingsArrowRow(
                    icon = Icons.Filled.Lightbulb,
                    title = "Request New Feature",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Nooraya Feature Suggestion")
                            putExtra(Intent.EXTRA_TEXT, "Share your feature idea:")
                        }
                        context.startActivity(Intent.createChooser(intent, "Send Suggestion"))
                    }
                )
            }
        }

        // About
        item {
            Text(
                text = "About",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        item {
            SettingsGroupCard {
                SettingsArrowRow(
                    icon = Icons.Filled.PrivacyTip,
                    title = "Privacy Policy",
                    onClick = {
                        infoDialogTitle = "Privacy Policy" to "Nooraya stores your reading progress, bookmarks, and downloaded packs locally on your device. Location coordinates (if granted) are used solely on-device to calculate prayer times and Qibla direction."
                    }
                )
                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.5f))
                SettingsArrowRow(
                    icon = Icons.Filled.Description,
                    title = "Terms and Conditions",
                    onClick = {
                        infoDialogTitle = "Terms and Conditions" to "Quranic text, translations, Hadith collections, and audio streams are provided for personal worship, study, and reflection."
                    }
                )
                HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.5f))
                SettingsArrowRow(
                    icon = Icons.Filled.Info,
                    title = "About app",
                    onClick = {
                        infoDialogTitle = "About Nooraya" to "Nooraya (نُوْرَايَة) is an all-in-one Islamic companion featuring accurate Prayer Times, Qibla Compass, Quran Reader & Read-Along Reciters, Hadith Library, Sukoon, Duas & Azkar, and Asma-ul-Husna."
                    }
                )
            }
        }

        // Footer Version
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Nooraya", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Version 1.0.5", style = MaterialTheme.typography.bodySmall, color = extra.textTertiary, textAlign = TextAlign.Center)
            }
        }
    }

    if (showAppearanceSheet) {
        ModalBottomSheet(onDismissRequest = { showAppearanceSheet = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Appearance", style = MaterialTheme.typography.headlineMedium)
                AppearanceMode.entries.forEach { mode ->
                    Surface(
                        onClick = {
                            onSetAppearance(mode)
                            showAppearanceSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (mode == userState.appearanceMode) extra.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (mode == userState.appearanceMode) extra.gold else extra.cardBorder)
                    ) {
                        Text(mode.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.fillMaxWidth().padding(14.dp))
                    }
                }
            }
        }
    }

    if (showLanguageSheet) {
        ModalBottomSheet(onDismissRequest = { showLanguageSheet = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("App language", style = MaterialTheme.typography.headlineMedium)
                AppLanguage.entries.forEach { lang ->
                    Surface(
                        onClick = {
                            onSetLanguage(lang)
                            showLanguageSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (lang == userState.appLanguage) extra.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (lang == userState.appLanguage) extra.gold else extra.cardBorder)
                    ) {
                        Text(lang.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.fillMaxWidth().padding(14.dp))
                    }
                }
            }
        }
    }

    if (showQualitySheet) {
        ModalBottomSheet(onDismissRequest = { showQualitySheet = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Audio Quality", style = MaterialTheme.typography.headlineMedium)
                AudioQuality.entries.forEach { q ->
                    Surface(
                        onClick = {
                            onSetAudioQuality(q)
                            showQualitySheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (q == userState.audioQuality) extra.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (q == userState.audioQuality) extra.gold else extra.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(q.label, style = MaterialTheme.typography.titleSmall)
                            Text(q.bitrate, style = MaterialTheme.typography.bodySmall, color = extra.gold)
                        }
                    }
                }
            }
        }
    }

    if (showRedeemDialog) {
        var code by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRedeemDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Redeem Code") },
            text = {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    placeholder = { Text("Enter promo code") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRedeemDialog = false
                        infoDialogTitle = "Code Applied" to "All Nooraya Gold features are active for you."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NoorayaGold)
                ) { Text("Apply", color = Color.Black) }
            },
            dismissButton = {
                TextButton(onClick = { showRedeemDialog = false }) { Text("Cancel") }
            }
        )
    }

    infoDialogTitle?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(title) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { infoDialogTitle = null }) { Text("OK", color = extra.gold) }
            }
        )
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    val extra = LocalNoorayaColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, extra.cardBorder)
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsValueRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
    tag: String = ""
) {
    val extra = LocalNoorayaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(extra.cardElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(Icons.Filled.UnfoldMore, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SettingsArrowRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    tag: String = ""
) {
    val extra = LocalNoorayaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(extra.cardElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
