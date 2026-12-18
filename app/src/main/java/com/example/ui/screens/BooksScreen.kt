package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HadithBook
import com.example.data.HadithItem
import com.example.data.NoorayaUserState
import com.example.data.RecitersAndHadithCatalog
import com.example.ui.HadithLookupState
import com.example.ui.components.CircleGlassBackButton
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmeraldDark
import com.example.ui.theme.NoorayaGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(
    userState: NoorayaUserState,
    hadithLookup: HadithLookupState,
    onOpenBook: (HadithBook) -> Unit,
    onLookupHadith: (HadithBook, Int) -> Unit,
    onClearLookup: () -> Unit,
    onMarkBookDownloaded: (String) -> Unit,
    onToggleBookmarkHadith: (String, Int) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    var hadithQuery by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf(RecitersAndHadithCatalog.hadithBooks.first()) }
    var showBookDropdown by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 0.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header & Search
        item(span = { GridItemSpan(2) }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(NoorayaEmeraldDark.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hadith Library",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "كُتُبُ الْحَدِيثِ النَّبَوِيِّ",
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            color = extra.gold
                        )
                    }
                    IconButton(
                        onClick = { showBookmarksSheet = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(extra.goldContainer)
                            .border(1.dp, extra.gold.copy(alpha = 0.4f), CircleShape)
                            .testTag("hadith_bookmarks_btn")
                    ) {
                        Icon(Icons.Filled.Bookmark, "Hadith Bookmarks", tint = extra.gold, modifier = Modifier.size(18.dp))
                    }
                }

                // Hadith # Search + Book Picker + Go Button
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extra.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(
                            value = hadithQuery,
                            onValueChange = { hadithQuery = it.filter { c -> c.isDigit() } },
                            placeholder = { Text("Hadith #", style = MaterialTheme.typography.bodyMedium) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Box {
                            Surface(
                                onClick = { showBookDropdown = true },
                                shape = RoundedCornerShape(14.dp),
                                color = extra.cardElevated
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedBook.title.split(" ").last(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Icon(Icons.Filled.KeyboardArrowDown, null, modifier = Modifier.size(16.dp))
                                }
                            }
                            DropdownMenu(
                                expanded = showBookDropdown,
                                onDismissRequest = { showBookDropdown = false }
                            ) {
                                RecitersAndHadithCatalog.hadithBooks.forEach { book ->
                                    DropdownMenuItem(
                                        text = { Text(book.title) },
                                        onClick = {
                                            selectedBook = book
                                            showBookDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                val num = hadithQuery.toIntOrNull() ?: 1
                                onLookupHadith(selectedBook, num)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NoorayaGold),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("hadith_go_btn")
                        ) {
                            Text("Go", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Lookup Result Card if active
        if (hadithLookup.isLoading || hadithLookup.result != null || hadithLookup.error != null) {
            item(span = { GridItemSpan(2) }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extra.gold.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when {
                            hadithLookup.isLoading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = extra.gold, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Fetching Hadith...")
                                }
                            }
                            hadithLookup.error != null -> {
                                Text(hadithLookup.error, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "Dismiss",
                                    color = extra.gold,
                                    modifier = Modifier.clickable { onClearLookup() }
                                )
                            }
                            hadithLookup.result != null -> {
                                val item = hadithLookup.result
                                HadithDetailCard(
                                    hadith = item,
                                    isBookmarked = "${item.bookId}:${item.hadithNumber}" in userState.bookmarkedHadiths,
                                    onToggleBookmark = { onToggleBookmarkHadith(item.bookId, item.hadithNumber) }
                                )
                                Text(
                                    "Close result",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extra.gold,
                                    modifier = Modifier.clickable { onClearLookup() }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2-Column Leather-Bound Book Grid
        items(RecitersAndHadithCatalog.hadithBooks, key = { it.id }) { book ->
            val isDownloaded = book.id in userState.downloadedBooks
            HadithBookCoverTile(
                book = book,
                isDownloaded = isDownloaded,
                onClick = { onOpenBook(book) },
                onDownloadClick = { onMarkBookDownloaded(book.id) }
            )
        }
    }

    if (showBookmarksSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBookmarksSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Saved Hadith Bookmarks", style = MaterialTheme.typography.headlineMedium)
                val saved = userState.bookmarkedHadiths.mapNotNull { key ->
                    val parts = key.split(":")
                    val bId = parts.getOrNull(0)
                    val num = parts.getOrNull(1)?.toIntOrNull()
                    RecitersAndHadithCatalog.bundledHadiths.find { it.bookId == bId && it.hadithNumber == num }
                }
                if (saved.isEmpty()) {
                    Text(
                        "Tap the bookmark icon on any Hadith to save it here for quick reflection.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(saved, key = { "${it.bookId}:${it.hadithNumber}" }) { hadith ->
                            HadithDetailCard(
                                hadith = hadith,
                                isBookmarked = true,
                                onToggleBookmark = { onToggleBookmarkHadith(hadith.bookId, hadith.hadithNumber) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HadithBookCoverTile(
    book: HadithBook,
    isDownloaded: Boolean,
    onClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    val coverColor = Color(book.coverColorHex)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("hadith_book_${book.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.72f),
            shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 14.dp, bottomEnd = 14.dp),
            shadowElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                coverColor.copy(alpha = 0.72f),
                                coverColor,
                                coverColor.copy(alpha = 0.92f)
                            )
                        )
                    )
            ) {
                // Spine & Gold 8-Pointed Star Ornament
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Book spine line on left
                    val spineX = 16.dp.toPx()
                    drawLine(
                        color = Color.Black.copy(alpha = 0.35f),
                        start = Offset(spineX, 0f),
                        end = Offset(spineX, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                    // Gold decorative hinge bands
                    listOf(0.06f, 0.92f).forEach { yRatio ->
                        drawLine(
                            color = NoorayaGold.copy(alpha = 0.65f),
                            start = Offset(4.dp.toPx(), size.height * yRatio),
                            end = Offset(spineX - 2.dp.toPx(), size.height * yRatio),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                    // Inner gold border frame
                    val pad = 10.dp.toPx()
                    drawRect(
                        color = NoorayaGold.copy(alpha = 0.32f),
                        topLeft = Offset(spineX + 6.dp.toPx(), pad),
                        size = Size(size.width - spineX - pad - 6.dp.toPx(), size.height - 2 * pad),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Center Rub el Hizb 8-pointed star
                    val cx = (spineX + size.width) / 2f
                    val cy = size.height * 0.50f
                    val side = size.width * 0.44f
                    val tl = Offset(cx - side / 2f, cy - side / 2f)
                    drawRect(
                        color = NoorayaGold.copy(alpha = 0.55f),
                        topLeft = tl,
                        size = Size(side, side),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    rotate(45f, pivot = Offset(cx, cy)) {
                        drawRect(
                            color = NoorayaGold.copy(alpha = 0.55f),
                            topLeft = tl,
                            size = Size(side, side),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }

                // Category header & download button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 8.dp, top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = book.categoryTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        letterSpacing = 1.6.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable { onDownloadClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Filled.Check else Icons.Filled.ArrowDownward,
                            contentDescription = "Offline status",
                            tint = if (isDownloaded) Color(0xFF69E09C) else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Center Arabic Calligraphy
                Text(
                    text = book.arabicTitle,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NoorayaGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 18.dp, end = 8.dp)
                )

                // Cream Footer Author Ribbon
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 8.dp, bottom = 10.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFECE6D4)
                ) {
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF2B2418),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Column {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${book.chaptersCount} ${if (book.chaptersCount == 1) "chapter" else "chapters"} · ${book.hadithCount} hadith",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HadithReaderScreen(
    bookId: String,
    userState: NoorayaUserState,
    hadithLookup: HadithLookupState,
    onBack: () -> Unit,
    onLookupHadith: (HadithBook, Int) -> Unit,
    onToggleBookmarkHadith: (String, Int) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val extra = LocalNoorayaColors.current
    val book = remember(bookId) {
        RecitersAndHadithCatalog.hadithBooks.find { it.id == bookId }
            ?: RecitersAndHadithCatalog.hadithBooks.first()
    }
    val hadiths = remember(bookId) {
        RecitersAndHadithCatalog.bundledHadiths.filter { it.bookId == bookId }
    }
    var numberInput by remember { mutableStateOf("") }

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleGlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                Text("${book.author} · ${book.hadithCount} hadith", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(book.arabicTitle, fontFamily = AmiriFontFamily, fontSize = 20.sp, color = extra.gold)
        }

        // Quick Number Lookup Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = numberInput,
                onValueChange = { numberInput = it.filter { c -> c.isDigit() } },
                placeholder = { Text("Jump to Hadith # (1–${book.hadithCount})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val n = numberInput.toIntOrNull() ?: 1
                    onLookupHadith(book, n)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NoorayaGold),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Find", color = Color.Black, fontWeight = FontWeight.Bold)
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
            if (hadithLookup.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = extra.gold)
                    }
                }
            } else if (hadithLookup.result != null && hadithLookup.result.bookId == book.id) {
                item {
                    HadithDetailCard(
                        hadith = hadithLookup.result,
                        isBookmarked = "${book.id}:${hadithLookup.result.hadithNumber}" in userState.bookmarkedHadiths,
                        onToggleBookmark = { onToggleBookmarkHadith(book.id, hadithLookup.result.hadithNumber) }
                    )
                }
            }

            items(hadiths, key = { "${it.bookId}:${it.hadithNumber}" }) { item ->
                HadithDetailCard(
                    hadith = item,
                    isBookmarked = "${item.bookId}:${item.hadithNumber}" in userState.bookmarkedHadiths,
                    onToggleBookmark = { onToggleBookmarkHadith(item.bookId, item.hadithNumber) }
                )
            }
        }
    }
}

@Composable
fun HadithDetailCard(
    hadith: HadithItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    val context = LocalContext.current
    val extra = LocalNoorayaColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, extra.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extra.goldContainer
                ) {
                    Text(
                        text = "#${hadith.hadithNumber} · ${hadith.chapterTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.gold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Row {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark Hadith",
                            tint = if (isBookmarked) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val shareText = "${hadith.arabicText}\n\n${hadith.englishText}\n— ${hadith.narrator} (Hadith #${hadith.hadithNumber})"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Hadith"))
                        }
                    ) {
                        Icon(Icons.Filled.Share, "Share Hadith", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (hadith.arabicText.isNotBlank()) {
                Text(
                    text = hadith.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 38.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(
                text = hadith.englishText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = hadith.narrator,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = hadith.grade,
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.emerald
                )
            }
        }
    }
}
