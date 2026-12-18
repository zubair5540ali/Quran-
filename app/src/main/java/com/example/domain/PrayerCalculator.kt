package com.example.domain

import com.example.data.AsrMadhhab
import com.example.data.CalculationMethod
import com.example.data.CityLocation
import com.example.data.HijriDateInfo
import com.example.data.IslamicEvent
import com.example.data.PrayerName
import com.example.data.PrayerSchedule
import com.example.data.PrayerTimeEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object PrayerCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    private val hijriMonths = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    fun calculateQiblaBearing(lat: Double, lon: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - lon)
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val theta = atan2(y, x)
        return (Math.toDegrees(theta) + 360.0) % 360.0
    }

    fun calculateDistanceToKaabaKm(lat: Double, lon: Double): Double {
        val dLat = Math.toRadians(KAABA_LAT - lat)
        val dLon = Math.toRadians(KAABA_LON - lon)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    fun cardinalDirection(degrees: Double): String {
        val dirs = listOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
        val idx = (((degrees % 360.0) + 360.0) % 360.0 / 22.5).roundToInt() % 16
        return dirs[idx]
    }

    fun calculateSchedule(
        city: CityLocation,
        method: CalculationMethod,
        asrMadhhab: AsrMadhhab,
        hijriAdjustment: Int,
        dayOffset: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): PrayerSchedule {
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = tz.getOffset(cal.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val sun = sunPosition(jd)

        val dhuhrHour = 12.0 + tzHours - city.longitude / 15.0 - sun.equationOfTime
        val sunriseHour = dhuhrHour - sunAngleTime(0.833, city.latitude, sun.declination)
        val sunsetHour = dhuhrHour + sunAngleTime(0.833, city.latitude, sun.declination)
        val fajrHour = dhuhrHour - sunAngleTime(method.fajrAngle, city.latitude, sun.declination)
        val asrHour = dhuhrHour + asrAngleTime(asrMadhhab.shadowFactor, city.latitude, sun.declination)
        val ishaHour = if (method.ishaMinutesAfterMaghrib != null) {
            sunsetHour + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHour + sunAngleTime(method.ishaAngle, city.latitude, sun.declination)
        }

        val dayStart = Calendar.getInstance(tz).apply {
            timeInMillis = cal.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = tz }
        val dateFmt = SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).apply { timeZone = tz }

        fun toMillis(hours: Double): Long = dayStart + (hours * 3600_000.0).roundToInt()

        val fajrMs = toMillis(fajrHour)
        val sunriseMs = toMillis(sunriseHour)
        val dhuhrMs = toMillis(dhuhrHour)
        val asrMs = toMillis(asrHour)
        val maghribMs = toMillis(sunsetHour)
        val ishaMs = toMillis(ishaHour)

        val entries = listOf(
            PrayerTimeEntry(
                PrayerName.FAJR, fajrMs, timeFmt.format(Date(fajrMs)),
                "${timeFmt.format(Date(fajrMs))} - ${timeFmt.format(Date(sunriseMs))}"
            ),
            PrayerTimeEntry(
                PrayerName.SUNRISE, sunriseMs, timeFmt.format(Date(sunriseMs)),
                timeFmt.format(Date(sunriseMs))
            ),
            PrayerTimeEntry(
                PrayerName.DHUHR, dhuhrMs, timeFmt.format(Date(dhuhrMs)),
                "${timeFmt.format(Date(dhuhrMs))} - ${timeFmt.format(Date(asrMs))}"
            ),
            PrayerTimeEntry(
                PrayerName.ASR, asrMs, timeFmt.format(Date(asrMs)),
                "${timeFmt.format(Date(asrMs))} - ${timeFmt.format(Date(maghribMs))}"
            ),
            PrayerTimeEntry(
                PrayerName.MAGHRIB, maghribMs, timeFmt.format(Date(maghribMs)),
                "${timeFmt.format(Date(maghribMs))} - ${timeFmt.format(Date(ishaMs))}"
            ),
            PrayerTimeEntry(
                PrayerName.ISHA, ishaMs, timeFmt.format(Date(ishaMs)),
                "${timeFmt.format(Date(ishaMs))} - ${timeFmt.format(Date(fajrMs + 86_400_000L))}"
            )
        )

        val fivePrayers = entries.filter { it.name != PrayerName.SUNRISE }
        val (currentPrayer, nextPrayer, prevMillis) = when {
            nowMillis < fajrMs -> Triple(PrayerName.ISHA, fivePrayers[0], ishaMs - 86_400_000L)
            nowMillis < sunriseMs -> Triple(PrayerName.FAJR, fivePrayers[1], fajrMs)
            nowMillis < dhuhrMs -> Triple(PrayerName.SUNRISE, fivePrayers[1], sunriseMs)
            nowMillis < asrMs -> Triple(PrayerName.DHUHR, fivePrayers[2], dhuhrMs)
            nowMillis < maghribMs -> Triple(PrayerName.ASR, fivePrayers[3], asrMs)
            nowMillis < ishaMs -> Triple(PrayerName.MAGHRIB, fivePrayers[4], maghribMs)
            else -> {
                val tomorrowFajrMs = fajrMs + 86_400_000L
                val tomorrowFajr = PrayerTimeEntry(
                    PrayerName.FAJR,
                    tomorrowFajrMs,
                    timeFmt.format(Date(tomorrowFajrMs)),
                    ""
                )
                Triple(PrayerName.ISHA, tomorrowFajr, ishaMs)
            }
        }

        val diffMs = (nextPrayer.timeMillis - nowMillis).coerceAtLeast(0L)
        val totalSpanMs = (nextPrayer.timeMillis - prevMillis).coerceAtLeast(1L)
        val progress = (1f - diffMs.toFloat() / totalSpanMs.toFloat()).coerceIn(0f, 1f)
        val hoursLeft = diffMs / 3_600_000L
        val minsLeft = (diffMs % 3_600_000L) / 60_000L
        val remainingLabel = if (hoursLeft > 0) "${hoursLeft}h ${minsLeft}m" else "${minsLeft}m"

        val hijri = gregorianToHijri(year, month, day, hijriAdjustment)
        val events = upcomingIslamicEvents(cal.timeInMillis, hijri, tz)

        return PrayerSchedule(
            dateLabel = dateFmt.format(cal.time),
            hijriDate = hijri,
            entries = entries,
            currentPrayer = currentPrayer,
            nextPrayer = nextPrayer,
            currentEndsFormatted = nextPrayer.formattedTime,
            timeRemainingLabel = remainingLabel,
            progressToNext = progress,
            upcomingEvents = events
        )
    }

    fun gregorianToHijri(year: Int, month: Int, day: Int, adjustmentDays: Int = 0): HijriDateInfo {
        val jd = julianDayInt(year, month, day) + adjustmentDays
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0) * floor((50 * l2) / 17719.0) +
            floor(l2 / 5670.0) * floor((43 * l2) / 15238.0)).toInt()
        val l3 = l2 - (floor((30 - j) / 15.0) * floor((17719 * j) / 50.0)).toInt() -
            (floor(j / 16.0) * floor((15238 * j) / 43.0)).toInt() + 29
        val hMonth = floor((24 * l3) / 709.0).toInt().coerceIn(1, 12)
        val hDay = (l3 - floor((709 * hMonth) / 24.0).toInt()).coerceIn(1, 30)
        val hYear = 30 * n + j - 30
        val monthName = hijriMonths[hMonth - 1]
        return HijriDateInfo(
            day = hDay,
            month = hMonth,
            monthName = monthName,
            year = hYear,
            formatted = "$hDay $monthName $hYear AH"
        )
    }

    private fun upcomingIslamicEvents(nowMillis: Long, currentHijri: HijriDateInfo, tz: TimeZone): List<IslamicEvent> {
        val targets = listOf(
            Triple("Ramadan begins", 9, 1),
            Triple("Eid al-Fitr", 10, 1),
            Triple("Day of Arafah", 12, 9),
            Triple("Eid al-Adha", 12, 10)
        )
        val fmt = SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).apply { timeZone = tz }
        val results = mutableListOf<IslamicEvent>()

        for ((title, targetMonth, targetDay) in targets) {
            val targetYear = if (currentHijri.month > targetMonth ||
                (currentHijri.month == targetMonth && currentHijri.day > targetDay)
            ) currentHijri.year + 1 else currentHijri.year

            // Scan forward day by day up to 360 days to find exact Hijri match
            val scanCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
            var foundDays = 0
            for (d in 0..360) {
                val h = gregorianToHijri(
                    scanCal.get(Calendar.YEAR),
                    scanCal.get(Calendar.MONTH) + 1,
                    scanCal.get(Calendar.DAY_OF_MONTH)
                )
                if (h.year == targetYear && h.month == targetMonth && h.day == targetDay) {
                    foundDays = d
                    break
                }
                scanCal.add(Calendar.DAY_OF_YEAR, 1)
            }
            val dateStr = "${fmt.format(scanCal.time)} · $targetDay ${hijriMonths[targetMonth - 1]} $targetYear AH"
            results.add(IslamicEvent(title, dateStr, foundDays))
        }
        return results.sortedBy { it.daysRemaining }
    }

    private fun julianDayInt(y: Int, m: Int, d: Int): Int {
        var year = y
        var month = m
        if (month <= 2) {
            year -= 1
            month += 12
        }
        val a = year / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (year + 4716)).toInt() +
            floor(30.6001 * (month + 1)).toInt() + d + b - 1524
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private data class SunPos(val declination: Double, val equationOfTime: Double)

    private fun sunPosition(jd: Double): SunPos {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        return SunPos(decl, eqt)
    }

    private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
        val num = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(ratio)) / 15.0
    }

    private fun asrAngleTime(factor: Int, lat: Double, decl: Double): Double {
        val angle = -Math.toDegrees(atan(1.0 / (factor + tan(Math.toRadians(kotlin.math.abs(lat - decl))))))
        return sunAngleTime(angle, lat, decl)
    }

    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(h: Double): Double {
        val res = h - 24.0 * floor(h / 24.0)
        return if (res < 0) res + 24.0 else res
    }
}
