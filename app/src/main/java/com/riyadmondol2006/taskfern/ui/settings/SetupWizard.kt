package com.riyadmondol2006.taskfern.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessAlarm
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.riyadmondol2006.taskfern.R
import com.riyadmondol2006.taskfern.data.prefs.Accent
import com.riyadmondol2006.taskfern.data.prefs.DockSide
import com.riyadmondol2006.taskfern.data.prefs.ThemeMode
import com.riyadmondol2006.taskfern.ui.common.taskfernViewModel

private data class SetupCard(
    val title: Int,
    val body: Int,
    val button: Int,
    val icon: ImageVector,
    val apply: (SettingsViewModel, Context) -> Unit,
)

private const val SETUP_PREFS = "ritmo_guided_setup"
private const val SETUP_DONE = "completed_v1"

/** One explained, optional card at a time. Skipped choices remain editable later in Settings. */
@Composable
fun SetupWizard(onFinished: () -> Unit) {
    val vm = taskfernViewModel { c, _ -> SettingsViewModel(c) }
    val context = LocalContext.current
    val cards = remember(context) {
        listOf(
            SetupCard(R.string.setup_name_title, R.string.setup_name_body, R.string.setup_save_name, Icons.Outlined.Badge) { _, _ -> },
            SetupCard(R.string.setup_appearance_title, R.string.setup_appearance_body, R.string.setup_use_candy, Icons.Outlined.Palette) { v, _ -> v.setThemeMode(ThemeMode.DARK) },
            SetupCard(R.string.setup_amoled_title, R.string.setup_amoled_body, R.string.setup_enable, Icons.Outlined.DarkMode) { v, _ -> v.setAmoledBlack(true) },
            SetupCard(R.string.setup_wallpaper_title, R.string.setup_wallpaper_body, R.string.setup_keep_brand, Icons.Outlined.Palette) { v, _ -> v.setDynamicColor(false) },
            SetupCard(R.string.setup_accent_title, R.string.setup_accent_body, R.string.setup_use_candy, Icons.Outlined.Palette) { v, _ -> v.setAccent(Accent.FERN) },
            SetupCard(R.string.setup_notifications_title, R.string.setup_notifications_body, R.string.setup_enable, Icons.Outlined.NotificationsActive) { _, _ -> },
            SetupCard(R.string.setup_exact_title, R.string.setup_exact_body, R.string.setup_open_permission, Icons.Outlined.AccessAlarm) { _, c ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) c.openSetupIntent(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${c.packageName}")))
            },
            SetupCard(R.string.setup_battery_title, R.string.setup_battery_body, R.string.setup_open_permission, Icons.Outlined.BatterySaver) { _, c ->
                c.openSetupIntent(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            },
            SetupCard(R.string.setup_auto_reminder_title, R.string.setup_auto_reminder_body, R.string.setup_enable, Icons.Outlined.AccessAlarm) { v, _ -> v.setAutoReminder(true) },
            SetupCard(R.string.setup_default_reminder_title, R.string.setup_default_reminder_body, R.string.setup_use_recommended, Icons.Outlined.Schedule) { v, _ -> v.setDefaultReminderMinutes(9 * 60) },
            SetupCard(R.string.setup_snooze_title, R.string.setup_snooze_body, R.string.setup_use_recommended, Icons.Outlined.Schedule) { v, _ -> v.setSnoozeMinutes(10) },
            SetupCard(R.string.setup_fullscreen_title, R.string.setup_fullscreen_body, R.string.setup_enable, Icons.Outlined.Fullscreen) { v, _ -> v.setFullScreenReminders(true) },
            SetupCard(R.string.setup_fullscreen_permission_title, R.string.setup_fullscreen_permission_body, R.string.setup_open_permission, Icons.Outlined.Fullscreen) { _, c ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) c.openSetupIntent(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:${c.packageName}")))
            },
            SetupCard(R.string.setup_agenda_title, R.string.setup_agenda_body, R.string.setup_enable, Icons.Outlined.ViewAgenda) { v, _ -> v.setDailyAgendaEnabled(true) },
            SetupCard(R.string.setup_agenda_time_title, R.string.setup_agenda_time_body, R.string.setup_use_recommended, Icons.Outlined.Today) { v, _ -> v.setDailyAgendaMinutes(20 * 60) },
            SetupCard(R.string.setup_week_title, R.string.setup_week_body, R.string.setup_use_recommended, Icons.Outlined.CalendarMonth) { v, _ -> v.setWeekStartsMonday(true) },
            SetupCard(R.string.setup_day_start_title, R.string.setup_day_start_body, R.string.setup_use_recommended, Icons.Outlined.Bedtime) { v, _ -> v.setDayStartMinutes(0) },
            SetupCard(R.string.setup_completed_title, R.string.setup_completed_body, R.string.setup_enable, Icons.Outlined.CalendarMonth) { v, _ -> v.setShowCompletedToday(true) },
            SetupCard(R.string.setup_retention_title, R.string.setup_retention_body, R.string.setup_use_recommended, Icons.Outlined.DeleteOutline) { v, _ -> v.setTrashRetentionDays(30) },
            SetupCard(R.string.setup_shopping_title, R.string.setup_shopping_body, R.string.setup_enable, Icons.Outlined.ShoppingCart) { v, _ -> v.setShowShoppingPrices(true) },
            SetupCard(R.string.setup_currency_title, R.string.setup_currency_body, R.string.setup_use_recommended, Icons.Outlined.CurrencyExchange) { v, _ -> v.setCurrencySymbol("$") },
            SetupCard(R.string.setup_focus_title, R.string.setup_focus_body, R.string.setup_use_recommended, Icons.Outlined.Timer) { v, _ -> v.setFocusMinutes(25) },
            SetupCard(R.string.setup_dock_side_title, R.string.setup_dock_side_body, R.string.setup_use_recommended, Icons.Outlined.TouchApp) { v, _ -> v.setDockSide(DockSide.RIGHT) },
            SetupCard(R.string.setup_dock_title, R.string.setup_dock_body, R.string.setup_open_permission, Icons.Outlined.TouchApp) { v, c ->
                v.setDockEnabled(true)
                if (!com.riyadmondol2006.taskfern.dock.EdgeDock.canShow(c)) {
                    c.openSetupIntent(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${c.packageName}")))
                }
            },
            SetupCard(R.string.setup_automation_title, R.string.setup_automation_body, R.string.setup_enable, Icons.Outlined.Update) { v, _ -> v.setAutomationEnabled(true) },
            SetupCard(R.string.setup_updates_title, R.string.setup_updates_body, R.string.setup_enable, Icons.Outlined.Update) { v, _ -> v.setUpdateCheck(true) },
        )
    }
    var index by rememberSaveable { mutableStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    val moveNext: () -> Unit = {
        if (index >= cards.lastIndex) {
            context.getSharedPreferences(SETUP_PREFS, Context.MODE_PRIVATE).edit().putBoolean(SETUP_DONE, true).apply()
            onFinished()
        } else index += 1
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { moveNext() }

    LaunchedEffect(Unit) {
        if (context.getSharedPreferences(SETUP_PREFS, Context.MODE_PRIVATE).getBoolean(SETUP_DONE, false)) onFinished()
    }

    val finishOrAdvance: () -> Unit = moveNext
    val card = cards.getOrNull(index)
    if (card == null) {
        onFinished()
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.setup_kicker), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.setup_progress, index + 1, cards.size), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.setup_all_optional), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.Start) {
                Icon(card.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                Spacer(Modifier.height(16.dp))
                Text(stringResource(card.title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(card.body), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (card.title == R.string.setup_name_title) {
                    Spacer(Modifier.height(16.dp))
                    TextField(
                        value = name,
                        onValueChange = { name = it.take(40) },
                        label = { Text(stringResource(R.string.settings_name_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        if (card.title == R.string.setup_name_title) {
                            vm.setUserName(name.trim())
                            finishOrAdvance()
                        } else if (card.title == R.string.setup_notifications_title && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            card.apply(vm, context)
                            finishOrAdvance()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(if (card.title == R.string.setup_name_title) R.string.setup_save_name else card.button)) }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = finishOrAdvance, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.setup_skip))
                }
            }
        }
    }
}


private fun Context.openSetupIntent(intent: Intent) {
    try {
        if (intent.resolveActivity(packageManager) != null) startActivity(intent)
    } catch (_: Exception) {
        // Permission is optional; the card can be skipped if this Android version has no matching settings screen.
    }
}
