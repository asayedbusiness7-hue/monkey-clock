package com.example

import com.example.model.MonkeyReaction
import com.example.model.MonkeyScenarios
import com.example.model.TimePeriod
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
  fun `time period maps dawn day sunset night accurately`() {
    assertEquals(TimePeriod.DAWN, resolveTimePeriod(6))
    assertEquals(TimePeriod.DAY, resolveTimePeriod(12))
    assertEquals(TimePeriod.SUNSET, resolveTimePeriod(18))
    assertEquals(TimePeriod.NIGHT, resolveTimePeriod(23))
    assertEquals(TimePeriod.NIGHT, resolveTimePeriod(2))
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
}
