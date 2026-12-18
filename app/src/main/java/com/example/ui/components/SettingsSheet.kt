package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ClockSettings
import com.example.model.EnvironmentMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsBottomSheet(
  settings: ClockSettings,
  isSpeakingAnnouncement: Boolean,
  onDismiss: () -> Unit,
  onToggle24Hour: (Boolean) -> Unit,
  onToggleShowSeconds: (Boolean) -> Unit,
  onSelectEnvironment: (EnvironmentMode) -> Unit,
  onToggleBatterySaver: (Boolean) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onToggleHourlySpeech: (Boolean) -> Unit,
  onSpeakHourNow: () -> Unit,
  onStopSpeech: () -> Unit,
  onToggleKeepScreenOn: (Boolean) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    modifier = Modifier.testTag("settings_bottom_sheet"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.settings_title),
          style = MaterialTheme.typography.headlineMedium,
        )
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Favorite,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "${settings.tapCount} Boops",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      Text(
        text = "Environment Theme",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        EnvironmentMode.entries.forEach { mode ->
          val selected = settings.environmentMode == mode
          Surface(
            onClick = { onSelectEnvironment(mode) },
            shape = RoundedCornerShape(14.dp),
            color =
              if (selected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border =
              if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
              else null,
            modifier = Modifier.heightIn(min = 48.dp).testTag("env_mode_${mode.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = iconForEnvironment(mode),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = mode.label, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

      SettingToggleRow(
        icon = Icons.Rounded.Schedule,
        title = "24-Hour Format",
        subtitle = "Display 13:00–23:59 instead of AM/PM",
        checked = settings.use24HourFormat,
        testTag = "toggle_24_hour",
        onCheckedChange = onToggle24Hour,
      )

      SettingToggleRow(
        icon = Icons.Rounded.Timer,
        title = "Show Seconds",
        subtitle = "Show live seconds next to the clock",
        checked = settings.showSeconds,
        testTag = "toggle_show_seconds",
        onCheckedChange = onToggleShowSeconds,
      )

      SettingToggleRow(
        icon = Icons.Rounded.BatterySaver,
        title = "Battery Saver Mode",
        subtitle = "Reduces animation frame rate & pauses ambient background drift",
        checked = settings.batterySaverEnabled,
        testTag = "toggle_battery_saver",
        onCheckedChange = onToggleBatterySaver,
      )

      SettingToggleRow(
        icon = Icons.Rounded.VolumeUp,
        title = "Playful Sound Chimes",
        subtitle = "Offline marimba tones when tapping the monkey",
        checked = settings.soundEnabled,
        testTag = "toggle_sound",
        onCheckedChange = onToggleSound,
      )

      SettingToggleRow(
        icon = Icons.Rounded.RecordVoiceOver,
        title = "Hourly Voice Announcement",
        subtitle = "Speaks the current hour aloud at each new hour",
        checked = settings.hourlySpeechEnabled,
        testTag = "toggle_hourly_speech",
        onCheckedChange = onToggleHourlySpeech,
      )

      Surface(
        onClick = { if (isSpeakingAnnouncement) onStopSpeech() else onSpeakHourNow() },
        shape = RoundedCornerShape(14.dp),
        color =
          if (isSpeakingAnnouncement) MaterialTheme.colorScheme.errorContainer
          else MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_speak_stop_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = if (isSpeakingAnnouncement) Icons.Rounded.Stop else Icons.Rounded.RecordVoiceOver,
            contentDescription = null,
            tint =
              if (isSpeakingAnnouncement) MaterialTheme.colorScheme.onErrorContainer
              else MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (isSpeakingAnnouncement) "Stop Hour Announcement" else "Speak Hour Announcement Now",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color =
              if (isSpeakingAnnouncement) MaterialTheme.colorScheme.onErrorContainer
              else MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }

      SettingToggleRow(
        icon = Icons.Rounded.ScreenLockPortrait,
        title = "Keep Screen On",
        subtitle = "Ideal when using your phone or tablet as a desk clock",
        checked = settings.keepScreenOn,
        testTag = "toggle_keep_screen_on",
        onCheckedChange = onToggleKeepScreenOn,
      )

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun SettingToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.weight(1f).padding(end = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}

private fun iconForEnvironment(mode: EnvironmentMode): ImageVector =
  when (mode) {
    EnvironmentMode.AUTO -> Icons.Rounded.BrightnessAuto
    EnvironmentMode.MORNING -> Icons.Rounded.WbTwilight
    EnvironmentMode.NOON -> Icons.Rounded.WbSunny
    EnvironmentMode.AFTERNOON -> Icons.Rounded.LightMode
    EnvironmentMode.SUNSET -> Icons.Rounded.WbTwilight
    EnvironmentMode.NIGHT -> Icons.Rounded.DarkMode
    EnvironmentMode.LATE_NIGHT -> Icons.Rounded.Bedtime
  }
