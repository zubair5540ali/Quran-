package com.example.data

import com.example.ui.theme.AppearanceMode

enum class CalculationMethod(
    val id: String,
    val title: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    KARACHI("karachi", "University of Islamic Sciences, Karachi", 18.0, 18.0),
    MWL("mwl", "Muslim World League", 18.0, 17.0),
    ISNA("isna", "Islamic Society of North America (ISNA)", 15.0, 15.0),
    UMM_AL_QURA("umm_al_qura", "Umm al-Qura University, Makkah", 18.5, 0.0, 90),
    EGYPT("egypt", "Egyptian General Authority of Survey", 19.5, 17.5)
}

enum class AsrMadhhab(val id: String, val title: String, val shadowFactor: Int) {
    HANAFI("hanafi", "Hanafi", 2),
    SHAFI("shafi", "Standard (Shafi'i, Maliki, Hanbali)", 1)
}

enum class AppLanguage(val id: String, val label: String) {
    ENGLISH("en", "English"),
    ARABIC("ar", "العربية"),
    URDU("ur", "اردو")
}

enum class AudioQuality(val id: String, val label: String, val bitrate: String) {
    STANDARD("standard", "Standard", "64kbps"),
    HIGH("high", "High (Studio HD)", "128kbps")
}

data class CityLocation(
    val id: String,
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

enum class PrayerName(val displayName: String, val arabicName: String) {
    FAJR("Fajr", "الفَجْر"),
    SUNRISE("Sunrise", "الشُّرُوق"),
    DHUHR("Dhuhr", "الظُّهْر"),
    ASR("Asr", "العَصْر"),
    MAGHRIB("Maghrib", "المَغْرِب"),
    ISHA("Isha", "العِشَاء")
}

data class PrayerTimeEntry(
    val name: PrayerName,
    val timeMillis: Long,
    val formattedTime: String,
    val rangeLabel: String
)

data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val monthName: String,
    val year: Int,
    val formatted: String
)

data class IslamicEvent(
    val title: String,
    val dateLabel: String,
    val daysRemaining: Int
)

data class PrayerSchedule(
    val dateLabel: String,
    val hijriDate: HijriDateInfo,
    val entries: List<PrayerTimeEntry>,
    val currentPrayer: PrayerName,
    val nextPrayer: PrayerTimeEntry,
    val currentEndsFormatted: String,
    val timeRemainingLabel: String,
    val progressToNext: Float,
    val upcomingEvents: List<IslamicEvent>
)

data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val meaning: String,
    val revelationType: String,
    val ayahCount: Int,
    val pageStart: Int,
    val juzStart: Int
)

data class JuzInfo(
    val number: Int,
    val arabicTitle: String,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyah: Int
)

data class AyahItem(
    val surahNumber: Int,
    val numberInSurah: Int,
    val arabicText: String,
    val englishText: String,
    val urduText: String = "",
    val page: Int = 1,
    val juz: Int = 1
)

data class ReciterInfo(
    val id: String,
    val name: String,
    val country: String,
    val flagEmoji: String,
    val style: String,
    val everyAyahFolder: String,
    val mp3QuranServer: String,
    val imageUrl: String,
    val accentHex: Long,
    val isPopular: Boolean = false,
    val isReciterOfDay: Boolean = false
)

data class HadithBook(
    val id: String,
    val categoryTag: String,
    val title: String,
    val arabicTitle: String,
    val author: String,
    val chaptersCount: Int,
    val hadithCount: Int,
    val coverColorHex: Long,
    val apiEdition: String
)

data class HadithItem(
    val bookId: String,
    val hadithNumber: Int,
    val chapterTitle: String,
    val arabicText: String,
    val englishText: String,
    val narrator: String,
    val grade: String = "Sahih"
)

data class DuaItem(
    val id: String,
    val category: String,
    val title: String,
    val arabicText: String,
    val transliteration: String,
    val translation: String,
    val reference: String,
    val targetCount: Int
)

data class AsmaName(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val reflection: String
)

data class SukoonVerse(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val arabicText: String,
    val englishText: String
)

data class SukoonMood(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentColorHex: Long,
    val encouragementTitle: String,
    val encouragementBody: String,
    val verses: List<SukoonVerse>,
    val duaArabic: String,
    val duaTransliteration: String,
    val duaMeaning: String
)

data class DownloadPack(
    val id: String,
    val title: String,
    val subtitle: String,
    val sizeLabel: String,
    val totalItems: Int
)

data class DownloadProgress(
    val packId: String,
    val isDownloading: Boolean = false,
    val completedItems: Int = 0,
    val totalItems: Int = 114,
    val isCompleted: Boolean = false,
    val bytesUsed: Long = 0L
)

data class AudioPlayerState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val reciter: ReciterInfo? = null,
    val surah: SurahInfo? = null,
    val currentAyah: Int = 1,
    val totalAyahs: Int = 7,
    val ayahs: List<AyahItem> = emptyList(),
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val speed: Float = 1.0f,
    val repeatAyah: Boolean = false,
    val repeatSurah: Boolean = false,
    val shuffle: Boolean = false,
    val errorMessage: String? = null
)

data class NoorayaUserState(
    val selectedCity: CityLocation,
    val calculationMethod: CalculationMethod = CalculationMethod.KARACHI,
    val asrMadhhab: AsrMadhhab = AsrMadhhab.HANAFI,
    val hijriAdjustment: Int = 0,
    val prayerNotifications: Set<PrayerName> = setOf(
        PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
    ),
    val appearanceMode: AppearanceMode = AppearanceMode.NIGHT,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val audioQuality: AudioQuality = AudioQuality.STANDARD,
    val surahRemindersEnabled: Boolean = true,
    val khatamDailyGoal: Int = 4,
    val lastReadSurah: Int = 2,
    val lastReadAyah: Int = 5,
    val readSurahsProgress: Map<Int, Int> = mapOf(1 to 7, 2 to 5),
    val favoriteSurahs: Set<Int> = emptySet(),
    val bookmarkedAyahs: Set<String> = emptySet(),
    val bookmarkedHadiths: Set<String> = emptySet(),
    val favoriteReciters: Set<String> = setOf("alafasy", "sudais"),
    val downloadedPacks: Set<String> = emptySet(),
    val downloadedBooks: Set<String> = setOf("nawawi"),
    val todaySukoonFeelingId: String = "grateful",
    val todayListeningMinutes: Int = 0,
    val weekListeningMinutes: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0),
    val streakDays: Int = 0
)
