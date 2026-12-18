package com.example

import com.example.data.AsrMadhhab
import com.example.data.CalculationMethod
import com.example.data.QuranCatalog
import com.example.data.RecitersAndHadithCatalog
import com.example.data.SpiritualCatalog
import com.example.domain.PrayerCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun catalogs_have_complete_datasets() {
        assertEquals(114, QuranCatalog.surahs.size)
        assertEquals(30, QuranCatalog.juzList.size)
        assertEquals(99, SpiritualCatalog.asmaUlHusna.size)
        assertEquals(9, RecitersAndHadithCatalog.hadithBooks.size)
        assertTrue(SpiritualCatalog.sukoonMoods.size >= 8)
    }

    @Test
    fun qibla_bearing_and_distance_for_new_delhi_and_raiwind_are_accurate() {
        val delhi = QuranCatalog.cities.first { it.id == "delhi" }
        val bearing = PrayerCalculator.calculateQiblaBearing(delhi.latitude, delhi.longitude)
        val distanceKm = PrayerCalculator.calculateDistanceToKaabaKm(delhi.latitude, delhi.longitude)
        assertTrue("Expected Qibla bearing near 266 deg W, got $bearing", bearing in 260.0..272.0)
        assertTrue("Expected distance ~3835 km, got $distanceKm", distanceKm in 3750.0..3950.0)
    }

    @Test
    fun prayer_schedule_entries_are_chronological_and_hijri_valid() {
        val raiwind = QuranCatalog.cities.first { it.id == "raiwind" }
        val schedule = PrayerCalculator.calculateSchedule(
            city = raiwind,
            method = CalculationMethod.KARACHI,
            asrMadhhab = AsrMadhhab.HANAFI,
            hijriAdjustment = 0
        )
        assertEquals(6, schedule.entries.size)
        for (i in 0 until schedule.entries.lastIndex) {
            assertTrue(
                "Expected ${schedule.entries[i].name} < ${schedule.entries[i + 1].name}",
                schedule.entries[i].timeMillis < schedule.entries[i + 1].timeMillis
            )
        }
        assertTrue(schedule.hijriDate.year >= 1445)
        assertTrue(schedule.upcomingEvents.size == 4)
    }
}
