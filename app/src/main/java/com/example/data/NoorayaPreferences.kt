package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppearanceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.noorayaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nooraya_prefs")

class NoorayaPreferences(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val CUSTOM_CITY_NAME = stringPreferencesKey("custom_city_name")
        val CUSTOM_LAT = stringPreferencesKey("custom_lat")
        val CUSTOM_LON = stringPreferencesKey("custom_lon")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_MADHHAB = stringPreferencesKey("asr_madhhab")
        val HIJRI_ADJ = intPreferencesKey("hijri_adj")
        val PRAYER_NOTIFS = stringSetPreferencesKey("prayer_notifs")
        val APPEARANCE = stringPreferencesKey("appearance")
        val LANGUAGE = stringPreferencesKey("language")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val SURAH_REMINDERS = booleanPreferencesKey("surah_reminders")
        val KHATAM_GOAL = intPreferencesKey("khatam_goal")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val FAV_SURAHS = stringSetPreferencesKey("fav_surahs")
        val BOOKMARK_AYAHS = stringSetPreferencesKey("bookmark_ayahs")
        val BOOKMARK_HADITHS = stringSetPreferencesKey("bookmark_hadiths")
        val FAV_RECITERS = stringSetPreferencesKey("fav_reciters")
        val DOWNLOADED_PACKS = stringSetPreferencesKey("downloaded_packs")
        val DOWNLOADED_BOOKS = stringSetPreferencesKey("downloaded_books")
        val SUKOON_FEELING = stringPreferencesKey("sukoon_feeling")
        val TODAY_LISTEN_MINS = intPreferencesKey("today_listen_mins")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val READ_PROGRESS = stringSetPreferencesKey("read_progress")
    }

    val userStateFlow: Flow<NoorayaUserState> = context.noorayaDataStore.data.map { prefs ->
        val cityId = prefs[Keys.CITY_ID] ?: "raiwind"
        val baseCity = QuranCatalog.cities.find { it.id == cityId } ?: QuranCatalog.cities.first()
        val city = if (cityId == "gps") {
            CityLocation(
                id = "gps",
                name = prefs[Keys.CUSTOM_CITY_NAME] ?: "Current Location",
                region = "GPS",
                country = "",
                latitude = prefs[Keys.CUSTOM_LAT]?.toDoubleOrNull() ?: baseCity.latitude,
                longitude = prefs[Keys.CUSTOM_LON]?.toDoubleOrNull() ?: baseCity.longitude,
                timeZoneId = java.util.TimeZone.getDefault().id
            )
        } else {
            baseCity
        }

        val method = CalculationMethod.entries.find { it.id == prefs[Keys.CALC_METHOD] }
            ?: CalculationMethod.KARACHI
        val madhhab = AsrMadhhab.entries.find { it.id == prefs[Keys.ASR_MADHHAB] }
            ?: AsrMadhhab.HANAFI
        val appearance = AppearanceMode.entries.find { it.name == prefs[Keys.APPEARANCE] }
            ?: AppearanceMode.NIGHT
        val language = AppLanguage.entries.find { it.id == prefs[Keys.LANGUAGE] }
            ?: AppLanguage.ENGLISH
        val quality = AudioQuality.entries.find { it.id == prefs[Keys.AUDIO_QUALITY] }
            ?: AudioQuality.STANDARD

        val notifSet = prefs[Keys.PRAYER_NOTIFS]?.mapNotNull { name ->
            PrayerName.entries.find { it.name == name }
        }?.toSet() ?: setOf(
            PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA
        )

        val progressMap = (prefs[Keys.READ_PROGRESS] ?: setOf("1:7", "2:5"))
            .mapNotNull { entry ->
                val parts = entry.split(":")
                val s = parts.getOrNull(0)?.toIntOrNull()
                val a = parts.getOrNull(1)?.toIntOrNull()
                if (s != null && a != null) s to a else null
            }.toMap()

        val listenMins = prefs[Keys.TODAY_LISTEN_MINS] ?: 0

        NoorayaUserState(
            selectedCity = city,
            calculationMethod = method,
            asrMadhhab = madhhab,
            hijriAdjustment = prefs[Keys.HIJRI_ADJ] ?: 0,
            prayerNotifications = notifSet,
            appearanceMode = appearance,
            appLanguage = language,
            audioQuality = quality,
            surahRemindersEnabled = prefs[Keys.SURAH_REMINDERS] ?: true,
            khatamDailyGoal = prefs[Keys.KHATAM_GOAL] ?: 4,
            lastReadSurah = prefs[Keys.LAST_SURAH] ?: 2,
            lastReadAyah = prefs[Keys.LAST_AYAH] ?: 5,
            readSurahsProgress = progressMap,
            favoriteSurahs = prefs[Keys.FAV_SURAHS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
            bookmarkedAyahs = prefs[Keys.BOOKMARK_AYAHS] ?: emptySet(),
            bookmarkedHadiths = prefs[Keys.BOOKMARK_HADITHS] ?: emptySet(),
            favoriteReciters = prefs[Keys.FAV_RECITERS] ?: setOf("alafasy", "sudais"),
            downloadedPacks = prefs[Keys.DOWNLOADED_PACKS] ?: emptySet(),
            downloadedBooks = prefs[Keys.DOWNLOADED_BOOKS] ?: setOf("nawawi"),
            todaySukoonFeelingId = prefs[Keys.SUKOON_FEELING] ?: "grateful",
            todayListeningMinutes = listenMins,
            weekListeningMinutes = listOf(0, 0, 0, 0, 0, 0, listenMins),
            streakDays = prefs[Keys.STREAK_DAYS] ?: if (listenMins > 0) 1 else 0
        )
    }

    suspend fun selectCity(city: CityLocation) {
        context.noorayaDataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = city.id
            if (city.id == "gps") {
                prefs[Keys.CUSTOM_CITY_NAME] = city.name
                prefs[Keys.CUSTOM_LAT] = city.latitude.toString()
                prefs[Keys.CUSTOM_LON] = city.longitude.toString()
            }
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.noorayaDataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun setAsrMadhhab(madhhab: AsrMadhhab) {
        context.noorayaDataStore.edit { it[Keys.ASR_MADHHAB] = madhhab.id }
    }

    suspend fun setHijriAdjustment(days: Int) {
        context.noorayaDataStore.edit { it[Keys.HIJRI_ADJ] = days.coerceIn(-2, 2) }
    }

    suspend fun togglePrayerNotification(prayer: PrayerName) {
        context.noorayaDataStore.edit { prefs ->
            val current = prefs[Keys.PRAYER_NOTIFS] ?: setOf(
                PrayerName.FAJR.name, PrayerName.DHUHR.name, PrayerName.ASR.name, PrayerName.MAGHRIB.name, PrayerName.ISHA.name
            )
            prefs[Keys.PRAYER_NOTIFS] = if (prayer.name in current) current - prayer.name else current + prayer.name
        }
    }

    suspend fun setAppearanceMode(mode: AppearanceMode) {
        context.noorayaDataStore.edit { it[Keys.APPEARANCE] = mode.name }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.noorayaDataStore.edit { it[Keys.LANGUAGE] = language.id }
    }

    suspend fun setAudioQuality(quality: AudioQuality) {
        context.noorayaDataStore.edit { it[Keys.AUDIO_QUALITY] = quality.id }
    }

    suspend fun setSurahReminders(enabled: Boolean) {
        context.noorayaDataStore.edit { it[Keys.SURAH_REMINDERS] = enabled }
    }

    suspend fun setKhatamGoal(pagesPerDay: Int) {
        context.noorayaDataStore.edit { it[Keys.KHATAM_GOAL] = pagesPerDay.coerceIn(1, 40) }
    }

    suspend fun updateReadingProgress(surahNumber: Int, ayahNumber: Int) {
        context.noorayaDataStore.edit { prefs ->
            prefs[Keys.LAST_SURAH] = surahNumber
            prefs[Keys.LAST_AYAH] = ayahNumber
            val existing = (prefs[Keys.READ_PROGRESS] ?: setOf("1:7", "2:5")).toMutableSet()
            existing.removeAll { it.startsWith("$surahNumber:") }
            existing.add("$surahNumber:$ayahNumber")
            prefs[Keys.READ_PROGRESS] = existing
        }
    }

    suspend fun toggleFavoriteSurah(surahNumber: Int) {
        context.noorayaDataStore.edit { prefs ->
            val key = surahNumber.toString()
            val cur = prefs[Keys.FAV_SURAHS] ?: emptySet()
            prefs[Keys.FAV_SURAHS] = if (key in cur) cur - key else cur + key
        }
    }

    suspend fun toggleBookmarkAyah(surahNumber: Int, ayahNumber: Int) {
        context.noorayaDataStore.edit { prefs ->
            val key = "$surahNumber:$ayahNumber"
            val cur = prefs[Keys.BOOKMARK_AYAHS] ?: emptySet()
            prefs[Keys.BOOKMARK_AYAHS] = if (key in cur) cur - key else cur + key
        }
    }

    suspend fun toggleBookmarkHadith(bookId: String, hadithNumber: Int) {
        context.noorayaDataStore.edit { prefs ->
            val key = "$bookId:$hadithNumber"
            val cur = prefs[Keys.BOOKMARK_HADITHS] ?: emptySet()
            prefs[Keys.BOOKMARK_HADITHS] = if (key in cur) cur - key else cur + key
        }
    }

    suspend fun toggleFavoriteReciter(reciterId: String) {
        context.noorayaDataStore.edit { prefs ->
            val cur = prefs[Keys.FAV_RECITERS] ?: setOf("alafasy", "sudais")
            prefs[Keys.FAV_RECITERS] = if (reciterId in cur) cur - reciterId else cur + reciterId
        }
    }

    suspend fun markPackDownloaded(packId: String, downloaded: Boolean) {
        context.noorayaDataStore.edit { prefs ->
            val cur = prefs[Keys.DOWNLOADED_PACKS] ?: emptySet()
            prefs[Keys.DOWNLOADED_PACKS] = if (downloaded) cur + packId else cur - packId
        }
    }

    suspend fun markBookDownloaded(bookId: String) {
        context.noorayaDataStore.edit { prefs ->
            val cur = prefs[Keys.DOWNLOADED_BOOKS] ?: setOf("nawawi")
            prefs[Keys.DOWNLOADED_BOOKS] = cur + bookId
        }
    }

    suspend fun setSukoonFeeling(feelingId: String) {
        context.noorayaDataStore.edit { it[Keys.SUKOON_FEELING] = feelingId }
    }

    suspend fun incrementListeningMinute() {
        context.noorayaDataStore.edit { prefs ->
            val next = (prefs[Keys.TODAY_LISTEN_MINS] ?: 0) + 1
            prefs[Keys.TODAY_LISTEN_MINS] = next
            if ((prefs[Keys.STREAK_DAYS] ?: 0) == 0) {
                prefs[Keys.STREAK_DAYS] = 1
            }
        }
    }
}
