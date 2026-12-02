package com.example

import com.example.model.DateSelection
import com.example.model.DayKey
import com.example.model.Formatters
import com.example.model.QuickPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GalleryLogicTest {

  @Test
  fun `utc picker millis round trip preserves exact calendar day`() {
    val nov2 = DayKey(2026, 11, 2)
    val utcMs = nov2.toUtcPickerMillis()
    val roundTripped = DayKey.fromUtcPickerMillis(utcMs)
    assertEquals(nov2, roundTripped)
  }

  @Test
  fun `single day start and end bounds cover exact 24h local day`() {
    val nov6 = DayKey(2026, 11, 6)
    val startMs = nov6.startOfDayMs()
    val endMs = nov6.endOfDayExclusiveMs()
    assertTrue(endMs > startMs)
    assertEquals(nov6, DayKey.fromLocalEpochMs(startMs))
    assertEquals(nov6, DayKey.fromLocalEpochMs(endMs - 1L))
    assertEquals(DayKey(2026, 11, 7), DayKey.fromLocalEpochMs(endMs))
  }

  @Test
  fun `date range stepping shifts by full span`() {
    val range = DateSelection.DateRange(DayKey(2026, 11, 2), DayKey(2026, 11, 6))
    val prev = range.stepBackward()
    assertEquals(DayKey(2026, 10, 28), prev.startDate)
    assertEquals(DayKey(2026, 11, 1), prev.endDate)
    assertFalse(range.isSingleDay())
  }

  @Test
  fun `presets and formatters produce expected values`() {
    val last7 = DateSelection.fromPreset(QuickPreset.LAST_7_DAYS)
    assertEquals(DayKey.today().minusDays(6), last7.startDate)
    assertEquals(DayKey.today(), last7.endDate)
    assertEquals("0:45", Formatters.formatDuration(45_000L))
    assertEquals("2m 5s", Formatters.formatTotalDuration(125_000L))
  }
}
