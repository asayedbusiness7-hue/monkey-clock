package com.example

import com.example.model.MonkeyReaction
import com.example.model.MonkeyScenarios
import com.example.model.TimePeriod
import com.example.model.buildHourlyAnnouncement
import com.example.model.resolveTimePeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MonkeyClockUnitTest {

  @Test
  fun `all 12 hours map to unique scenarios`() {
    assertEquals(12, MonkeyScenarios.all.size)
    val uniqueIds = MonkeyScenarios.all.map { it.id }.toSet()
    assertEquals(12, uniqueIds.size)

    for (hour in 1..12) {
      val scenario = MonkeyScenarios.forHour12(hour)
      assertEquals(hour, scenario.hour12)
      assertTrue(scenario.title.isNotBlank())
      assertTrue(scenario.quips.isNotEmpty())
    }
  }

  @Test
  fun `hour normalization handles 0 and 13 cleanly`() {
    assertEquals(12, MonkeyScenarios.forHour12(0).hour12)
    assertEquals(1, MonkeyScenarios.forHour12(13).hour12)
    assertEquals(12, MonkeyScenarios.forHour12(24).hour12)
  }

  @Test
  fun `time period maps all six time-of-day ranges accurately`() {
    assertEquals(TimePeriod.MORNING, resolveTimePeriod(5, 0))
    assertEquals(TimePeriod.MORNING, resolveTimePeriod(10, 59))
    assertEquals(TimePeriod.NOON, resolveTimePeriod(11, 0))
    assertEquals(TimePeriod.NOON, resolveTimePeriod(14, 59))
    assertEquals(TimePeriod.AFTERNOON, resolveTimePeriod(15, 0))
    assertEquals(TimePeriod.AFTERNOON, resolveTimePeriod(17, 29))
    assertEquals(TimePeriod.SUNSET, resolveTimePeriod(17, 30))
    assertEquals(TimePeriod.SUNSET, resolveTimePeriod(19, 29))
    assertEquals(TimePeriod.NIGHT, resolveTimePeriod(19, 30))
    assertEquals(TimePeriod.NIGHT, resolveTimePeriod(23, 59))
    assertEquals(TimePeriod.LATE_NIGHT, resolveTimePeriod(0, 0))
    assertEquals(TimePeriod.LATE_NIGHT, resolveTimePeriod(4, 59))
  }

  @Test
  fun `interactive reactions have non-empty quips`() {
    MonkeyReaction.entries
      .filter { it != MonkeyReaction.NONE }
      .forEach { reaction ->
        assertTrue(reaction.label.isNotBlank())
        assertTrue(reaction.quips.isNotEmpty())
      }
  }

  @Test
  fun `every time period maps to a matching themed scenario`() {
    assertEquals(7, MonkeyScenarios.forTimePeriod(TimePeriod.MORNING).hour12)
    assertEquals(2, MonkeyScenarios.forTimePeriod(TimePeriod.NOON).hour12)
    assertEquals(1, MonkeyScenarios.forTimePeriod(TimePeriod.AFTERNOON).hour12)
    assertEquals(3, MonkeyScenarios.forTimePeriod(TimePeriod.SUNSET).hour12)
    assertEquals(11, MonkeyScenarios.forTimePeriod(TimePeriod.NIGHT).hour12)
    assertEquals(11, MonkeyScenarios.forTimePeriod(TimePeriod.LATE_NIGHT).hour12)
  }

  @Test
  fun `every time period has a distinct full-screen motion style and activity label`() {
    val styles = TimePeriod.entries.map { it.motionStyle }.toSet()
    assertEquals(TimePeriod.entries.size, styles.size)
    TimePeriod.entries.forEach { period ->
      assertTrue(period.sceneActivity.isNotBlank())
    }
  }

  @Test
  fun `tap reactions vary across time periods and exclude none`() {
    val sequences = TimePeriod.entries.map { com.example.ui.ClockViewModel.themedTapReactions(it) }
    sequences.forEach { pool ->
      assertTrue(pool.isNotEmpty())
      assertTrue(MonkeyReaction.NONE !in pool)
    }
    assertTrue(sequences.toSet().size >= 4)
  }

  @Test
  fun `hourly speech announcement formats live 12h, 24h, noon, midnight, and preview cleanly`() {
    val morning = buildHourlyAnnouncement(7, 7, isAm = true, use24HourFormat = false, scenario = MonkeyScenarios.forHour12(7))
    assertTrue(morning.contains("7 o'clock in the morning"))
    assertTrue(morning.contains("Coconut Espresso"))

    val noon = buildHourlyAnnouncement(12, 12, isAm = false, use24HourFormat = false, scenario = MonkeyScenarios.forHour12(12))
    assertTrue(noon.contains("noon, 12 o'clock"))

    val midnight = buildHourlyAnnouncement(0, 12, isAm = true, use24HourFormat = false, scenario = MonkeyScenarios.forHour12(12))
    assertTrue(midnight.contains("midnight, 12 o'clock"))

    val hour24 = buildHourlyAnnouncement(19, 7, isAm = false, use24HourFormat = true, scenario = MonkeyScenarios.forHour12(7))
    assertTrue(hour24.contains("19 o'clock"))

    val preview = buildHourlyAnnouncement(3, 3, isAm = false, use24HourFormat = false, scenario = MonkeyScenarios.forHour12(3), isPreview = true)
    assertTrue(preview.startsWith("Previewing 3 o'clock."))
  }
}
