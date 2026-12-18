package com.example.model

enum class ThemeMotionStyle {
  BEACH_WALK,
  LAGOON_SAIL,
  HILL_JUMP,
  TREE_BOUNCE,
  STAR_MOON_JUMP,
  COZY_SLEEPWALK,
}

enum class TimePeriod(
  val label: String,
  val sceneActivity: String,
  val motionStyle: ThemeMotionStyle,
) {
  MORNING("Morning", "Sunrise Beach Walk", ThemeMotionStyle.BEACH_WALK),
  NOON("Noon", "Lagoon Sail", ThemeMotionStyle.LAGOON_SAIL),
  AFTERNOON("Afternoon", "Hill & Vine Swing", ThemeMotionStyle.HILL_JUMP),
  SUNSET("Sunset", "Tree Vine Swing", ThemeMotionStyle.TREE_BOUNCE),
  NIGHT("Night", "Moonlit Vine & Jump", ThemeMotionStyle.STAR_MOON_JUMP),
  LATE_NIGHT("Late Night", "Midnight Tiptoe", ThemeMotionStyle.COZY_SLEEPWALK),
}

enum class EnvironmentMode(val label: String) {
  AUTO("Auto"),
  MORNING("Morning"),
  NOON("Noon"),
  AFTERNOON("Afternoon"),
  SUNSET("Sunset"),
  NIGHT("Night"),
  LATE_NIGHT("Late Night"),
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

  fun forTimePeriod(period: TimePeriod): MonkeyScenario {
    val hour =
      when (period) {
        TimePeriod.MORNING -> 7 // Coconut Espresso + Sunrise Beach Walk
        TimePeriod.NOON -> 2 // Cool Shades Chill + Lagoon Sail
        TimePeriod.AFTERNOON -> 1 // Banana Juggler + Hill & Cliff Jump
        TimePeriod.SUNSET -> 3 // Vine Acrobat + Palm Tree Bounce
        TimePeriod.NIGHT -> 11 // Cosmic Stargazer + Moonbeam Star-Jump
        TimePeriod.LATE_NIGHT -> 11 // Cozy Nightcap + Midnight Tiptoe
      }
    return forHour12(hour)
  }
}

fun resolveTimePeriod(hour24: Int, minute: Int = 0): TimePeriod {
  val totalMinutes = hour24.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59)
  return when (totalMinutes) {
    in (5 * 60)..(10 * 60 + 59) -> TimePeriod.MORNING
    in (11 * 60)..(14 * 60 + 59) -> TimePeriod.NOON
    in (15 * 60)..(17 * 60 + 29) -> TimePeriod.AFTERNOON
    in (17 * 60 + 30)..(19 * 60 + 29) -> TimePeriod.SUNSET
    in (19 * 60 + 30)..(23 * 60 + 59) -> TimePeriod.NIGHT
    else -> TimePeriod.LATE_NIGHT
  }
}

data class ClockSettings(
  val use24HourFormat: Boolean = false,
  val showSeconds: Boolean = true,
  val environmentMode: EnvironmentMode = EnvironmentMode.AUTO,
  val batterySaverEnabled: Boolean = false,
  val soundEnabled: Boolean = true,
  val hourlySpeechEnabled: Boolean = true,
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
  val timePeriod: TimePeriod = TimePeriod.NOON,
  val activeReaction: MonkeyReaction = MonkeyReaction.NONE,
  val reactionNonce: Int = 0,
  val speechBubbleText: String? = null,
  val isSpeakingAnnouncement: Boolean = false,
  val settings: ClockSettings = ClockSettings(),
) {
  val isPreviewing: Boolean
    get() = previewHour12 != null
}

fun buildHourlyAnnouncement(
  hour24: Int,
  hour12: Int,
  isAm: Boolean,
  use24HourFormat: Boolean,
  scenario: MonkeyScenario,
  isPreview: Boolean = false,
): String {
  val normalized12 = ((hour12 - 1).mod(12)) + 1
  val timePhrase =
    when {
      isPreview -> "$normalized12 o'clock"
      use24HourFormat -> "${hour24.coerceIn(0, 23)} o'clock"
      hour24 == 0 -> "midnight, 12 o'clock"
      hour24 == 12 -> "noon, 12 o'clock"
      isAm -> "$normalized12 o'clock in the morning"
      hour24 in 12..16 -> "$normalized12 o'clock in the afternoon"
      else -> "$normalized12 o'clock in the evening"
    }
  val quip = scenario.quips.firstOrNull().orEmpty()
  val prefix = if (isPreview) "Previewing $timePhrase." else "It is $timePhrase."
  return "$prefix ${scenario.title}! $quip".trim()
}
