package com.example.model

enum class TimePeriod(val label: String) {
  DAWN("Dawn"),
  DAY("Daylight"),
  SUNSET("Sunset"),
  NIGHT("Night"),
}

enum class EnvironmentMode(val label: String) {
  AUTO("Auto"),
  DAWN("Dawn"),
  DAY("Day"),
  SUNSET("Sunset"),
  NIGHT("Night"),
}

enum class MonkeyScenarioId(val hour12: Int) {
  BANANA_LUNCH(1),
  COOL_SHADES(2),
  JUNGLE_ACROBAT(3),
  TEATIME_DETECTIVE(4),
  TROPICAL_DISCO(5),
  YOGA_ZEN(6),
  MORNING_COFFEE(7),
  CHEF_BANANINI(8),
  ZOOMIES_DASH(9),
  BUBBLEGUM_POP(10),
  STAR_GAZER(11),
  PARTY_KING(12),
}

enum class MonkeyReaction(val label: String, val quips: List<String>) {
  NONE("", emptyList()),
  TICKLE_GIGGLE(
    "Tickle",
    listOf("Hee-hee! That tickles!", "Stop it, I'm dropping my banana!", "Haha! Monkey giggles!"),
  ),
  BANANA_TOSS(
    "Banana",
    listOf("Ooh ooh! Potassium power!", "Catch! Golden banana incoming!", "Best snack of the hour!"),
  ),
  BARREL_FLIP(
    "Flip",
    listOf("Weee! 360 jungle flip!", "Did you see that landing?!", "Acrobat mode activated!"),
  ),
  CHEEKY_WAVE(
    "Wave",
    listOf("Hey friend! What time is it?", "Monkey see, monkey wave!", "Right on schedule!"),
  ),
  SURPRISE_BOOP(
    "Boop",
    listOf("Boop! Nose detected!", "Whoa, gentle with the boops!", "Boop accepted!"),
  ),
  STAIR_SLIP(
    "Stair Slip",
    listOf(
      "Climbing up... WHOOPSIE!",
      "Who put a banana peel on step 4?!",
      "Almost made it to the top!",
    ),
  ),
}

data class MonkeyScenario(
  val hour12: Int,
  val id: MonkeyScenarioId,
  val title: String,
  val subtitle: String,
  val quips: List<String>,
)

object MonkeyScenarios {
  val all: List<MonkeyScenario> =
    listOf(
      MonkeyScenario(
        hour12 = 1,
        id = MonkeyScenarioId.BANANA_LUNCH,
        title = "Banana Juggler",
        subtitle = "1 o'clock means peak potassium snack time.",
        quips = listOf("One banana, two banana, three!", "Lunch o'clock is my favorite hour!"),
      ),
      MonkeyScenario(
        hour12 = 2,
        id = MonkeyScenarioId.COOL_SHADES,
        title = "Cool Shades Chill",
        subtitle = "Too cool for the jungle canopy.",
        quips = listOf("Deal with it—it's two o'clock.", "Sun's out, shades on!"),
      ),
      MonkeyScenario(
        hour12 = 3,
        id = MonkeyScenarioId.JUNGLE_ACROBAT,
        title = "Vine Acrobat",
        subtitle = "Hanging upside-down just for fun.",
        quips = listOf("Everything looks funnier upside-down!", "Look ma, no hands!"),
      ),
      MonkeyScenario(
        hour12 = 4,
        id = MonkeyScenarioId.TEATIME_DETECTIVE,
        title = "Canopy Detective",
        subtitle = "Investigating who ate the last mango.",
        quips = listOf("Elementary, my dear banana.", "Clue found: suspicious peel!"),
      ),
      MonkeyScenario(
        hour12 = 5,
        id = MonkeyScenarioId.TROPICAL_DISCO,
        title = "Tropical Disco",
        subtitle = "Five o'clock groove under the disco ball.",
        quips = listOf("Clocking out—time to boogie!", "Jungle fever on the dance floor!"),
      ),
      MonkeyScenario(
        hour12 = 6,
        id = MonkeyScenarioId.YOGA_ZEN,
        title = "Lotus Zen",
        subtitle = "Deep breaths and zero banana worries.",
        quips = listOf("Ommm... inner peace, outer peel.", "Floating through six o'clock."),
      ),
      MonkeyScenario(
        hour12 = 7,
        id = MonkeyScenarioId.MORNING_COFFEE,
        title = "Coconut Espresso",
        subtitle = "Warm jungle brew to wake the tail up.",
        quips = listOf("Don't talk to me until sip three.", "Fresh roasted coconut brew!"),
      ),
      MonkeyScenario(
        hour12 = 8,
        id = MonkeyScenarioId.CHEF_BANANINI,
        title = "Chef Bananini",
        subtitle = "Flipping golden banana pancakes!",
        quips = listOf("Order up: extra fluffy!", "Watch that pancake flip!"),
      ),
      MonkeyScenario(
        hour12 = 9,
        id = MonkeyScenarioId.ZOOMIES_DASH,
        title = "Nine O'Clock Zoomies",
        subtitle = "Unexplained burst of pure monkey speed.",
        quips = listOf("Gotta dash, branches to climb!", "Zoom zoom zoom!"),
      ),
      MonkeyScenario(
        hour12 = 10,
        id = MonkeyScenarioId.BUBBLEGUM_POP,
        title = "Bubblegum Pop",
        subtitle = "Going for the jungle world record.",
        quips = listOf("Wait for it... POP!", "Pinkest bubble in the treetops!"),
      ),
      MonkeyScenario(
        hour12 = 11,
        id = MonkeyScenarioId.STAR_GAZER,
        title = "Cosmic Stargazer",
        subtitle = "Spotting banana-shaped constellations.",
        quips = listOf("I see the Big Dipper... or a mango!", "Counting shooting stars!"),
      ),
      MonkeyScenario(
        hour12 = 12,
        id = MonkeyScenarioId.PARTY_KING,
        title = "Crown O'Clock",
        subtitle = "Twelve chimes & full confetti royalty!",
        quips = listOf("All hail the King of Noon & Midnight!", "Confetti time!"),
      ),
    )

  fun forHour12(hour12: Int): MonkeyScenario {
    val normalized = ((hour12 - 1).mod(12)) + 1
    return all.first { it.hour12 == normalized }
  }
}

fun resolveTimePeriod(hour24: Int): TimePeriod {
  return when (hour24) {
    in 5..7 -> TimePeriod.DAWN
    in 8..16 -> TimePeriod.DAY
    in 17..19 -> TimePeriod.SUNSET
    else -> TimePeriod.NIGHT
  }
}

data class ClockSettings(
  val use24HourFormat: Boolean = false,
  val showSeconds: Boolean = true,
  val environmentMode: EnvironmentMode = EnvironmentMode.AUTO,
  val batterySaverEnabled: Boolean = false,
  val soundEnabled: Boolean = true,
  val keepScreenOn: Boolean = false,
  val tapCount: Int = 0,
)

data class MonkeyClockUiState(
  val hour24: Int = 12,
  val hour12: Int = 12,
  val minute: Int = 0,
  val second: Int = 0,
  val isAm: Boolean = true,
  val dateLabel: String = "",
  val previewHour12: Int? = null,
  val activeScenario: MonkeyScenario = MonkeyScenarios.forHour12(12),
  val timePeriod: TimePeriod = TimePeriod.DAY,
  val activeReaction: MonkeyReaction = MonkeyReaction.NONE,
  val speechBubbleText: String? = null,
  val settings: ClockSettings = ClockSettings(),
) {
  val isPreviewing: Boolean
    get() = previewHour12 != null
}
