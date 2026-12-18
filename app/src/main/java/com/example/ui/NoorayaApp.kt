package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.NoorayaFloatingBottomBar
import com.example.ui.components.NoorayaMiniPlayerBar
import com.example.ui.components.NoorayaTab
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.BooksScreen
import com.example.ui.screens.DuasAzkarScreen
import com.example.ui.screens.HadithReaderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranDownloadsScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.ReciterDetailScreen
import com.example.ui.screens.RecitersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SukoonDetailScreen
import com.example.ui.screens.SukoonScreen
import com.example.ui.theme.NoorayaTheme

private object Routes {
    const val PRAYER_TIMES = "prayer_times"
    const val QIBLA = "qibla"
    const val SUKOON = "sukoon"
    const val SUKOON_DETAIL = "sukoon_detail/{moodId}"
    const val AZKAR = "azkar"
    const val ASMA = "asma"
    const val QURAN_READER = "quran_reader"
    const val QURAN_DOWNLOADS = "quran_downloads"
    const val RECITER_DETAIL = "reciter_detail/{reciterId}"
    const val HADITH_READER = "hadith_reader/{bookId}"
    const val NOW_PLAYING = "now_playing"
}

@Composable
fun NoorayaApp(
    viewModel: NoorayaViewModel = viewModel()
) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val schedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val prayerDayOffset by viewModel.prayerDayOffset.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val surahReaderState by viewModel.surahReaderState.collectAsStateWithLifecycle()
    val downloadProgressMap by viewModel.downloadProgressMap.collectAsStateWithLifecycle()
    val cacheBytes by viewModel.cacheBytes.collectAsStateWithLifecycle()
    val hadithLookup by viewModel.hadithLookup.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in NoorayaTab.entries.map { it.route } ||
        currentRoute in listOf(
            Routes.PRAYER_TIMES, Routes.QURAN_DOWNLOADS,
            Routes.RECITER_DETAIL, Routes.HADITH_READER
        )
    val showMiniPlayer = audioState.surah != null && currentRoute != Routes.NOW_PLAYING

    val bottomPadding = when {
        showBottomBar && showMiniPlayer -> 158.dp
        showBottomBar -> 92.dp
        showMiniPlayer -> 80.dp
        else -> 16.dp
    }

    NoorayaTheme(appearanceMode = userState.appearanceMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = NoorayaTab.HOME.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(NoorayaTab.HOME.route) {
                    HomeScreen(
                        userState = userState,
                        schedule = schedule,
                        onOpenPrayerSchedule = {
                            viewModel.resetPrayerDay()
                            navController.navigate(Routes.PRAYER_TIMES)
                        },
                        onOpenQibla = { navController.navigate(Routes.QIBLA) },
                        onOpenSukoon = { navController.navigate(Routes.SUKOON) },
                        onOpenAzkar = { navController.navigate(Routes.AZKAR) },
                        onOpenAsma = { navController.navigate(Routes.ASMA) },
                        onOpenReciter = { reciter ->
                            navController.navigate("reciter_detail/${reciter.id}")
                        },
                        onSeeAllReciters = {
                            navController.navigate(NoorayaTab.RECITERS.route) {
                                launchSingleTop = true
                            }
                        },
                        onSelectCity = viewModel::selectCity,
                        onDetectGpsLocation = viewModel::detectDeviceLocation,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(NoorayaTab.QURAN.route) {
                    QuranScreen(
                        userState = userState,
                        onOpenSurah = { surahNum, ayahNum ->
                            viewModel.openSurah(surahNum, ayahNum)
                            navController.navigate(Routes.QURAN_READER)
                        },
                        onOpenDownloads = { navController.navigate(Routes.QURAN_DOWNLOADS) },
                        onToggleFavoriteSurah = viewModel::toggleFavoriteSurah,
                        onSetKhatamGoal = viewModel::setKhatamGoal,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(NoorayaTab.RECITERS.route) {
                    RecitersScreen(
                        userState = userState,
                        onOpenReciter = { reciter ->
                            navController.navigate("reciter_detail/${reciter.id}")
                        },
                        onListenReciter = { reciter, surahNum ->
                            viewModel.playReciterSurah(reciter, surahNum, 1)
                            navController.navigate(Routes.NOW_PLAYING)
                        },
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(NoorayaTab.BOOKS.route) {
                    BooksScreen(
                        userState = userState,
                        hadithLookup = hadithLookup,
                        onOpenBook = { book ->
                            viewModel.clearHadithLookup()
                            navController.navigate("hadith_reader/${book.id}")
                        },
                        onLookupHadith = viewModel::lookupHadith,
                        onClearLookup = viewModel::clearHadithLookup,
                        onMarkBookDownloaded = viewModel::markBookDownloaded,
                        onToggleBookmarkHadith = viewModel::toggleBookmarkHadith,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(NoorayaTab.SETTINGS.route) {
                    SettingsScreen(
                        userState = userState,
                        onSetAppearance = viewModel::setAppearanceMode,
                        onSetLanguage = viewModel::setAppLanguage,
                        onSetAudioQuality = viewModel::setAudioQuality,
                        onToggleSurahReminders = viewModel::setSurahReminders,
                        onOpenDownloads = { navController.navigate(Routes.QURAN_DOWNLOADS) },
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(Routes.PRAYER_TIMES) {
                    PrayerTimesScreen(
                        userState = userState,
                        schedule = schedule,
                        dayOffset = prayerDayOffset,
                        onBack = { navController.popBackStack() },
                        onShiftDay = viewModel::shiftPrayerDay,
                        onTogglePrayerNotification = viewModel::togglePrayerNotification,
                        onSelectCity = viewModel::selectCity,
                        onDetectGpsLocation = viewModel::detectDeviceLocation,
                        onSelectMethod = viewModel::setCalculationMethod,
                        onSelectAsrMadhhab = viewModel::setAsrMadhhab,
                        onSetHijriAdjustment = viewModel::setHijriAdjustment,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(Routes.QIBLA) {
                    QiblaScreen(
                        userState = userState,
                        onBack = { navController.popBackStack() },
                        onSelectCity = viewModel::selectCity,
                        onDetectGpsLocation = viewModel::detectDeviceLocation,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(Routes.SUKOON) {
                    SukoonScreen(
                        userState = userState,
                        onBack = { navController.popBackStack() },
                        onSelectMood = { mood ->
                            viewModel.selectSukoonFeeling(mood.id)
                            navController.navigate("sukoon_detail/${mood.id}")
                        },
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(
                    route = Routes.SUKOON_DETAIL,
                    arguments = listOf(navArgument("moodId") { type = NavType.StringType })
                ) { entry ->
                    val moodId = entry.arguments?.getString("moodId") ?: "grateful"
                    SukoonDetailScreen(
                        moodId = moodId,
                        audioState = audioState,
                        onBack = { navController.popBackStack() },
                        onPlayVerse = { s, a -> viewModel.playSurahAyah(s, a) },
                        onTogglePlayPause = viewModel.audioManager::togglePlayPause,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(Routes.AZKAR) {
                    DuasAzkarScreen(
                        onBack = { navController.popBackStack() },
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(Routes.ASMA) {
                    AsmaUlHusnaScreen(
                        onBack = { navController.popBackStack() },
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(Routes.QURAN_READER) {
                    QuranReaderScreen(
                        readerState = surahReaderState,
                        userState = userState,
                        audioState = audioState,
                        onBack = { navController.popBackStack() },
                        onToggleEnglish = viewModel::toggleEnglishTranslation,
                        onToggleUrdu = viewModel::toggleUrduTranslation,
                        onAdjustFontScale = viewModel::adjustArabicFontScale,
                        onBookmarkAyah = viewModel::toggleBookmarkAyah,
                        onPlayAyah = { s, a ->
                            viewModel.playSurahAyah(s, a)
                        },
                        onTogglePlayPause = viewModel.audioManager::togglePlayPause,
                        onRecordReadAyah = viewModel::recordReadingAyah,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(Routes.QURAN_DOWNLOADS) {
                    QuranDownloadsScreen(
                        userState = userState,
                        progressMap = downloadProgressMap,
                        cacheBytes = cacheBytes,
                        onBack = { navController.popBackStack() },
                        onStartDownload = viewModel::startPackDownload,
                        onCancelDownload = viewModel::cancelPackDownload,
                        onClearAll = viewModel::clearAllDownloads,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(
                    route = Routes.RECITER_DETAIL,
                    arguments = listOf(navArgument("reciterId") { type = NavType.StringType })
                ) { entry ->
                    val reciterId = entry.arguments?.getString("reciterId") ?: "alafasy"
                    ReciterDetailScreen(
                        reciterId = reciterId,
                        userState = userState,
                        onBack = { navController.popBackStack() },
                        onToggleFavoriteReciter = viewModel::toggleFavoriteReciter,
                        onPlaySurah = { reciter, surahNum ->
                            viewModel.playReciterSurah(reciter, surahNum, 1)
                            navController.navigate(Routes.NOW_PLAYING)
                        },
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(
                    route = Routes.HADITH_READER,
                    arguments = listOf(navArgument("bookId") { type = NavType.StringType })
                ) { entry ->
                    val bookId = entry.arguments?.getString("bookId") ?: "nawawi"
                    HadithReaderScreen(
                        bookId = bookId,
                        userState = userState,
                        hadithLookup = hadithLookup,
                        onBack = { navController.popBackStack() },
                        onLookupHadith = viewModel::lookupHadith,
                        onToggleBookmarkHadith = viewModel::toggleBookmarkHadith,
                        bottomContentPadding = bottomPadding
                    )
                }

                composable(Routes.NOW_PLAYING) {
                    NowPlayingScreen(
                        audioState = audioState,
                        onCollapse = { navController.popBackStack() },
                        onTogglePlayPause = viewModel.audioManager::togglePlayPause,
                        onNextAyah = viewModel.audioManager::nextAyah,
                        onPreviousAyah = viewModel.audioManager::previousAyah,
                        onSeekDelta = viewModel.audioManager::seekDelta,
                        onSeekTo = viewModel.audioManager::seekTo,
                        onCycleSpeed = viewModel.audioManager::cycleSpeed,
                        onToggleRepeatAyah = viewModel.audioManager::toggleRepeatAyah,
                        onToggleRepeatSurah = viewModel.audioManager::toggleRepeatSurah,
                        onToggleShuffle = viewModel.audioManager::toggleShuffle,
                        onSelectAyah = { ayahNum ->
                            val r = audioState.reciter
                            val s = audioState.surah
                            if (r != null && s != null) {
                                viewModel.playReciterSurah(r, s.number, ayahNum)
                            }
                        }
                    )
                }
            }

            // Persistent Bottom Bar + Mini Player overlay
            if (showBottomBar || showMiniPlayer) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .then(if (!showBottomBar) Modifier.navigationBarsPadding().padding(bottom = 10.dp) else Modifier),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (showMiniPlayer) {
                        NoorayaMiniPlayerBar(
                            audioState = audioState,
                            onOpenPlayer = { navController.navigate(Routes.NOW_PLAYING) },
                            onTogglePlay = viewModel.audioManager::togglePlayPause,
                            onDismiss = viewModel.audioManager::stopAndDismiss
                        )
                        if (showBottomBar) {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    if (showBottomBar) {
                        val activeTabRoute = when (currentRoute) {
                            Routes.PRAYER_TIMES -> NoorayaTab.HOME.route
                            Routes.QURAN_DOWNLOADS -> NoorayaTab.QURAN.route
                            Routes.RECITER_DETAIL -> NoorayaTab.RECITERS.route
                            Routes.HADITH_READER -> NoorayaTab.BOOKS.route
                            else -> currentRoute
                        }
                        NoorayaFloatingBottomBar(
                            currentRoute = activeTabRoute,
                            onSelectTab = { tab ->
                                navController.navigate(tab.route) {
                                    popUpTo(NoorayaTab.HOME.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
