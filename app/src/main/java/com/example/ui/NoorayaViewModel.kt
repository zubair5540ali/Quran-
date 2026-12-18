package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Geocoder
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AsrMadhhab
import com.example.data.AudioPlayerManager
import com.example.data.AudioPlayerState
import com.example.data.AudioQuality
import com.example.data.AyahItem
import com.example.data.CalculationMethod
import com.example.data.CityLocation
import com.example.data.DownloadProgress
import com.example.data.HadithBook
import com.example.data.HadithItem
import com.example.data.NoorayaPreferences
import com.example.data.NoorayaUserState
import com.example.data.PrayerName
import com.example.data.PrayerSchedule
import com.example.data.QuranCatalog
import com.example.data.QuranRepository
import com.example.data.ReciterInfo
import com.example.data.RecitersAndHadithCatalog
import com.example.data.SurahInfo
import com.example.domain.PrayerCalculator
import com.example.ui.theme.AppearanceMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

data class SurahReaderUiState(
    val surah: SurahInfo = QuranCatalog.surahs.first(),
    val ayahs: List<AyahItem> = emptyList(),
    val isLoading: Boolean = false,
    val initialAyah: Int = 1,
    val showUrdu: Boolean = false,
    val showEnglish: Boolean = true,
    val arabicFontScale: Float = 1.0f
)

data class HadithLookupState(
    val isLoading: Boolean = false,
    val result: HadithItem? = null,
    val error: String? = null
)

class NoorayaViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = NoorayaPreferences(application)
    private val repository = QuranRepository(application)
    val audioManager = AudioPlayerManager(repository) {
        prefs.incrementListeningMinute()
    }

    val userState: StateFlow<NoorayaUserState> = prefs.userStateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = NoorayaUserState(selectedCity = QuranCatalog.cities.first())
    )

    private val _ticker = MutableStateFlow(System.currentTimeMillis())
    private val _prayerDayOffset = MutableStateFlow(0)
    val prayerDayOffset: StateFlow<Int> = _prayerDayOffset.asStateFlow()

    val prayerSchedule: StateFlow<PrayerSchedule> = combine(
        userState,
        _prayerDayOffset,
        _ticker
    ) { state, offset, now ->
        PrayerCalculator.calculateSchedule(
            city = state.selectedCity,
            method = state.calculationMethod,
            asrMadhhab = state.asrMadhhab,
            hijriAdjustment = state.hijriAdjustment,
            dayOffset = offset,
            nowMillis = now
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PrayerCalculator.calculateSchedule(
            city = QuranCatalog.cities.first(),
            method = CalculationMethod.KARACHI,
            asrMadhhab = AsrMadhhab.HANAFI,
            hijriAdjustment = 0
        )
    )

    val audioState: StateFlow<AudioPlayerState> = audioManager.state

    private val _surahReaderState = MutableStateFlow(SurahReaderUiState())
    val surahReaderState: StateFlow<SurahReaderUiState> = _surahReaderState.asStateFlow()

    private val _downloadProgressMap = MutableStateFlow<Map<String, DownloadProgress>>(emptyMap())
    val downloadProgressMap: StateFlow<Map<String, DownloadProgress>> = _downloadProgressMap.asStateFlow()

    private val _cacheBytes = MutableStateFlow(repository.getCacheStorageBytes())
    val cacheBytes: StateFlow<Long> = _cacheBytes.asStateFlow()

    private val _hadithLookup = MutableStateFlow(HadithLookupState())
    val hadithLookup: StateFlow<HadithLookupState> = _hadithLookup.asStateFlow()

    private val activeDownloadJobs = mutableMapOf<String, Job>()

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                _ticker.value = System.currentTimeMillis()
            }
        }
    }

    fun shiftPrayerDay(delta: Int) {
        _prayerDayOffset.update { (it + delta).coerceIn(-30, 30) }
    }

    fun resetPrayerDay() {
        _prayerDayOffset.value = 0
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch { prefs.selectCity(city) }
    }

    @SuppressLint("MissingPermission")
    fun detectDeviceLocation(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            val loc = runCatching {
                lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }.getOrNull()

            if (loc == null) {
                onResult(false, "Unable to read GPS coordinates yet. Choose a city from the list.")
                return@launch
            }

            val cityName = withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    val list = Geocoder(ctx, Locale.ENGLISH).getFromLocation(loc.latitude, loc.longitude, 1)
                    list?.firstOrNull()?.locality ?: list?.firstOrNull()?.subAdminArea ?: "Current Location"
                }.getOrDefault("Current Location")
            }

            val gpsCity = CityLocation(
                id = "gps",
                name = cityName,
                region = "GPS",
                country = "",
                latitude = loc.latitude,
                longitude = loc.longitude,
                timeZoneId = TimeZone.getDefault().id
            )
            prefs.selectCity(gpsCity)
            onResult(true, "Location updated to $cityName")
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch { prefs.setCalculationMethod(method) }
    }

    fun setAsrMadhhab(madhhab: AsrMadhhab) {
        viewModelScope.launch { prefs.setAsrMadhhab(madhhab) }
    }

    fun setHijriAdjustment(days: Int) {
        viewModelScope.launch { prefs.setHijriAdjustment(days) }
    }

    fun togglePrayerNotification(prayer: PrayerName) {
        viewModelScope.launch { prefs.togglePrayerNotification(prayer) }
    }

    fun setAppearanceMode(mode: AppearanceMode) {
        viewModelScope.launch { prefs.setAppearanceMode(mode) }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { prefs.setAppLanguage(language) }
    }

    fun setAudioQuality(quality: AudioQuality) {
        viewModelScope.launch { prefs.setAudioQuality(quality) }
    }

    fun setSurahReminders(enabled: Boolean) {
        viewModelScope.launch { prefs.setSurahReminders(enabled) }
    }

    fun setKhatamGoal(pagesPerDay: Int) {
        viewModelScope.launch { prefs.setKhatamGoal(pagesPerDay) }
    }

    fun openSurah(surahNumber: Int, initialAyah: Int = 1) {
        val surah = QuranCatalog.surahs.find { it.number == surahNumber } ?: QuranCatalog.surahs.first()
        _surahReaderState.update {
            it.copy(surah = surah, isLoading = true, initialAyah = initialAyah)
        }
        viewModelScope.launch {
            val ayahs = repository.getSurahAyahs(surahNumber)
            _surahReaderState.update {
                it.copy(ayahs = ayahs, isLoading = false)
            }
            prefs.updateReadingProgress(surahNumber, initialAyah)
            _cacheBytes.value = repository.getCacheStorageBytes()
        }
    }

    fun recordReadingAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { prefs.updateReadingProgress(surahNumber, ayahNumber) }
    }

    fun toggleEnglishTranslation() {
        _surahReaderState.update { it.copy(showEnglish = !it.showEnglish) }
    }

    fun toggleUrduTranslation() {
        _surahReaderState.update { it.copy(showUrdu = !it.showUrdu) }
    }

    fun adjustArabicFontScale(delta: Float) {
        _surahReaderState.update {
            it.copy(arabicFontScale = (it.arabicFontScale + delta).coerceIn(0.8f, 1.6f))
        }
    }

    fun toggleFavoriteSurah(surahNumber: Int) {
        viewModelScope.launch { prefs.toggleFavoriteSurah(surahNumber) }
    }

    fun toggleBookmarkAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { prefs.toggleBookmarkAyah(surahNumber, ayahNumber) }
    }

    fun toggleBookmarkHadith(bookId: String, hadithNumber: Int) {
        viewModelScope.launch { prefs.toggleBookmarkHadith(bookId, hadithNumber) }
    }

    fun toggleFavoriteReciter(reciterId: String) {
        viewModelScope.launch { prefs.toggleFavoriteReciter(reciterId) }
    }

    fun selectSukoonFeeling(feelingId: String) {
        viewModelScope.launch { prefs.setSukoonFeeling(feelingId) }
    }

    fun playReciterSurah(reciter: ReciterInfo, surahNumber: Int, startAyah: Int = 1) {
        val surah = QuranCatalog.surahs.find { it.number == surahNumber } ?: QuranCatalog.surahs.first()
        audioManager.playSurahAyah(reciter, surah, startAyah)
    }

    fun playSurahAyah(surahNumber: Int, ayahNumber: Int) {
        val surah = QuranCatalog.surahs.find { it.number == surahNumber } ?: QuranCatalog.surahs.first()
        val reciter = audioState.value.reciter
            ?: RecitersAndHadithCatalog.reciters.first()
        audioManager.playSurahAyah(reciter, surah, ayahNumber)
    }

    fun startPackDownload(packId: String) {
        if (activeDownloadJobs[packId]?.isActive == true) return
        val pack = QuranCatalog.downloadPacks.find { it.id == packId } ?: return
        val surahRange = if (packId == "juz_amma_pack") (78..114).toList() else (1..114).toList()

        activeDownloadJobs[packId] = viewModelScope.launch {
            _downloadProgressMap.update {
                it + (packId to DownloadProgress(packId, isDownloading = true, completedItems = 0, totalItems = surahRange.size))
            }
            var count = 0
            for (s in surahRange) {
                if (!isActive) break
                repository.downloadSurahToCache(s)
                count++
                _downloadProgressMap.update {
                    it + (packId to DownloadProgress(
                        packId = packId,
                        isDownloading = count < surahRange.size,
                        completedItems = count,
                        totalItems = surahRange.size,
                        isCompleted = count == surahRange.size,
                        bytesUsed = repository.getCacheStorageBytes()
                    ))
                }
                _cacheBytes.value = repository.getCacheStorageBytes()
            }
            if (count == surahRange.size) {
                prefs.markPackDownloaded(packId, true)
            }
        }
    }

    fun cancelPackDownload(packId: String) {
        activeDownloadJobs[packId]?.cancel()
        activeDownloadJobs.remove(packId)
        _downloadProgressMap.update { it - packId }
    }

    fun clearAllDownloads() {
        activeDownloadJobs.values.forEach { it.cancel() }
        activeDownloadJobs.clear()
        repository.clearPackCache()
        _downloadProgressMap.value = emptyMap()
        _cacheBytes.value = 0L
        viewModelScope.launch {
            QuranCatalog.downloadPacks.forEach { prefs.markPackDownloaded(it.id, false) }
        }
    }

    fun markBookDownloaded(bookId: String) {
        viewModelScope.launch { prefs.markBookDownloaded(bookId) }
    }

    fun lookupHadith(book: HadithBook, number: Int) {
        viewModelScope.launch {
            _hadithLookup.value = HadithLookupState(isLoading = true)
            val item = repository.fetchHadithByNumber(book, number)
            _hadithLookup.value = if (item != null) {
                HadithLookupState(isLoading = false, result = item)
            } else {
                HadithLookupState(isLoading = false, error = "Hadith #$number in ${book.title} could not be loaded offline. Try a bundled Hadith or check internet connection.")
            }
        }
    }

    fun clearHadithLookup() {
        _hadithLookup.value = HadithLookupState()
    }
}
