package com.example.data

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AudioPlayerManager(
    private val repository: QuranRepository,
    private val onMinuteListened: suspend () -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var accumulatedSeconds = 0

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    fun playSurahAyah(
        reciter: ReciterInfo,
        surah: SurahInfo,
        startAyah: Int = 1,
        preloadedAyahs: List<AyahItem> = emptyList()
    ) {
        scope.launch {
            val ayahs = preloadedAyahs.ifEmpty { repository.getSurahAyahs(surah.number) }
            val boundedAyah = startAyah.coerceIn(1, surah.ayahCount)
            _state.update {
                it.copy(
                    reciter = reciter,
                    surah = surah,
                    currentAyah = boundedAyah,
                    totalAyahs = surah.ayahCount,
                    ayahs = ayahs,
                    isBuffering = true,
                    errorMessage = null
                )
            }
            startStreamingAyah(reciter, surah.number, boundedAyah)
        }
    }

    private fun startStreamingAyah(reciter: ReciterInfo, surahNumber: Int, ayahNumber: Int) {
        releasePlayer()
        val s3 = surahNumber.toString().padStart(3, '0')
        val a3 = ayahNumber.toString().padStart(3, '0')
        val url = "https://everyayah.com/data/${reciter.everyAyahFolder}/$s3$a3.mp3"

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        runCatching {
                            player.playbackParams = player.playbackParams.setSpeed(_state.value.speed)
                        }
                    }
                    player.start()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            isBuffering = false,
                            durationMs = player.duration.toLong().coerceAtLeast(0L),
                            positionMs = 0L,
                            errorMessage = null
                        )
                    }
                    startProgressLoop()
                }
                setOnCompletionListener {
                    handleAyahCompleted()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessage = "Unable to stream audio. Check internet connection."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = e.localizedMessage ?: "Audio error"
                )
            }
        }
    }

    private fun handleAyahCompleted() {
        val current = _state.value
        val reciter = current.reciter ?: return
        val surah = current.surah ?: return

        when {
            current.repeatAyah -> {
                startStreamingAyah(reciter, surah.number, current.currentAyah)
            }
            current.currentAyah < current.totalAyahs -> {
                val next = current.currentAyah + 1
                _state.update { it.copy(currentAyah = next, isBuffering = true) }
                startStreamingAyah(reciter, surah.number, next)
            }
            current.repeatSurah -> {
                _state.update { it.copy(currentAyah = 1, isBuffering = true) }
                startStreamingAyah(reciter, surah.number, 1)
            }
            else -> {
                _state.update { it.copy(isPlaying = false, positionMs = 0L) }
                progressJob?.cancel()
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp == null) {
            val cur = _state.value
            if (cur.reciter != null && cur.surah != null) {
                startStreamingAyah(cur.reciter, cur.surah.number, cur.currentAyah)
            }
            return
        }
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startProgressLoop()
            }
        }
    }

    fun nextAyah() {
        val cur = _state.value
        val reciter = cur.reciter ?: return
        val surah = cur.surah ?: return
        if (cur.currentAyah < cur.totalAyahs) {
            val next = cur.currentAyah + 1
            _state.update { it.copy(currentAyah = next, isBuffering = true) }
            startStreamingAyah(reciter, surah.number, next)
        }
    }

    fun previousAyah() {
        val cur = _state.value
        val reciter = cur.reciter ?: return
        val surah = cur.surah ?: return
        val prev = (cur.currentAyah - 1).coerceAtLeast(1)
        _state.update { it.copy(currentAyah = prev, isBuffering = true) }
        startStreamingAyah(reciter, surah.number, prev)
    }

    fun seekDelta(deltaMs: Long) {
        val mp = mediaPlayer ?: return
        runCatching {
            val target = (mp.currentPosition + deltaMs).coerceIn(0L, mp.duration.toLong().coerceAtLeast(0L))
            mp.seekTo(target.toInt())
            _state.update { it.copy(positionMs = target) }
        }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        runCatching {
            mp.seekTo(positionMs.toInt())
            _state.update { it.copy(positionMs = positionMs) }
        }
    }

    fun cycleSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val cur = _state.value.speed
        val next = speeds[(speeds.indexOf(cur) + 1) % speeds.size]
        _state.update { it.copy(speed = next) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mediaPlayer?.let { player ->
                runCatching {
                    val wasPlaying = player.isPlaying
                    player.playbackParams = player.playbackParams.setSpeed(next)
                    if (!wasPlaying) player.pause()
                }
            }
        }
    }

    fun toggleRepeatAyah() {
        _state.update { it.copy(repeatAyah = !it.repeatAyah) }
    }

    fun toggleRepeatSurah() {
        _state.update { it.copy(repeatSurah = !it.repeatSurah) }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffle = !it.shuffle) }
    }

    fun stopAndDismiss() {
        releasePlayer()
        _state.value = AudioPlayerState()
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            var tickCounter = 0
            while (isActive && _state.value.isPlaying) {
                mediaPlayer?.let { mp ->
                    runCatching {
                        if (mp.isPlaying) {
                            _state.update {
                                it.copy(
                                    positionMs = mp.currentPosition.toLong(),
                                    durationMs = mp.duration.toLong().coerceAtLeast(1L)
                                )
                            }
                        }
                    }
                }
                delay(250L)
                tickCounter++
                if (tickCounter % 4 == 0) {
                    accumulatedSeconds++
                    if (accumulatedSeconds >= 60) {
                        accumulatedSeconds = 0
                        onMinuteListened()
                    }
                }
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            reset()
            release()
        }
        mediaPlayer = null
    }
}
