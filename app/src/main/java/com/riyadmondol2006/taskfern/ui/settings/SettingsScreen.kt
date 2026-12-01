package com.riyadmondol2006.taskfern.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.text.format.DateUtils
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessAlarm
import androidx.compose.material.icons.outlined.AddToHomeScreen
import androidx.compose.material.icons.outlined.AlarmAdd
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.riyadmondol2006.taskfern.AppContainer
import com.riyadmondol2006.taskfern.BuildConfig
import com.riyadmondol2006.taskfern.R
import com.riyadmondol2006.taskfern.data.prefs.Accent
import com.riyadmondol2006.taskfern.data.prefs.SettingsRepository
import com.riyadmondol2006.taskfern.data.prefs.ThemeMode
import com.riyadmondol2006.taskfern.reminders.Notifications
import com.riyadmondol2006.taskfern.ui.common.Formatters
import com.riyadmondol2006.taskfern.ui.common.LocalSnackbarHost
import com.riyadmondol2006.taskfern.ui.common.TimePickerDialog
import com.riyadmondol2006.taskfern.ui.common.showMessage
import com.riyadmondol2006.taskfern.ui.common.taskfernViewModel
import com.riyadmondol2006.taskfern.ui.navigation.AppNavigator
import com.riyadmondol2006.taskfern.ui.navigation.SmartViewKey
import com.riyadmondol2006.taskfern.ui.theme.seed
import com.riyadmondol2006.taskfern.update.UpdateResult
import com.riyadmondol2006.taskfern.widget.WidgetPinning
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime

class SettingsViewModel(private val c: AppContainer) : ViewModel() {
    val settings = c.settings.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Writes run in the app scope so leaving the screen never cancels a half-applied change. */
    private fun write(block: suspend SettingsRepository.() -> Unit) {
        c.appScope.launch { c.settings.block() }
    }

    fun setThemeMode(mode: ThemeMode) = write { setThemeMode(mode) }
    fun setAmoledBlack(value: Boolean) = write { setAmoledBlack(value) }
    fun setDynamicColor(value: Boolean) = write { setDynamicColor(value) }
    fun setAccent(accent: Accent) = write { setAccent(accent) }
    fun setUserName(name: String) = write { setUserName(name) }
    fun setAutoReminder(value: Boolean) = write { setAutoReminder(value) }
    fun setWeekStartsMonday(value: Boolean) = write { setWeekStartsMonday(value) }
    fun setShowCompletedToday(value: Boolean) = write { setShowCompletedToday(value) }
    fun setShowToday(value: Boolean) = write { setShowToday(value) }
    fun setShowTomorrow(value: Boolean) = write { setShowTomorrow(value) }
    fun setShowThisWeek(value: Boolean) = write { setShowThisWeek(value) }
    fun setShowImportant(value: Boolean) = write { setShowImportant(value) }
    fun setShowRecentlyCreated(value: Boolean) = write { setShowRecentlyCreated(value) }
    fun setShowShopping(value: Boolean) = write { setShowShopping(value) }
    fun setTrashRetentionDays(days: Int) = write { setTrashRetentionDays(days) }
    fun setShowShoppingPrices(value: Boolean) = write { setShowShoppingPrices(value) }
    fun setCurrencySymbol(value: String) = write { setCurrencySymbol(value) }
    fun setFocusMinutes(value: Int) = write { setFocusMinutes(value) }
    fun setDayStartMinutes(value: Int) = write { setDayStartMinutes(value) }

    /** Tasks without a time remind at this time, so every alarm is rebuilt. */
    fun setDefaultReminderMinutes(minutes: Int) = write {
        setDefaultReminderMinutes(minutes)
        c.reminders.rescheduleAll(catchUp = false)
    }

    fun setDailyAgendaEnabled(value: Boolean) = write {
        setDailyAgendaEnabled(value)
        c.scheduleDailyWork()
    }

    fun setDailyAgendaMinutes(minutes: Int) = write {
        setDailyAgendaMinutes(minutes)
        c.scheduleDailyWork()
    }

    fun canScheduleExact(): Boolean = c.reminders.canScheduleExact()

    val checkingForUpdate = c.updates.checking
    fun setUpdateCheck(value: Boolean) = write { setUpdateCheck(value) }

    /** A newer version opens the update popup (hosted by the root UI); other results are for a short message. */
    suspend fun checkForUpdateNow(): UpdateResult = c.updates.checkNow()
}

/** What Android currently allows; re-read every time the screen resumes. */
private data class SystemAccess(
    val notificationsAllowed: Boolean,
    /** Android 13+: the runtime permission was refused for good, so only system settings can turn it on. */
    val notificationsBlocked: Boolean,
    val exactAlarms: Boolean,
    val batteryUnrestricted: Boolean,
)

private const val UI_PREFS = "settings_screen"
private const val KEY_ASKED_NOTIFICATIONS = "asked_notifications"

private fun readAccess(context: Context, activity: android.app.Activity?, exact: Boolean): SystemAccess {
    val allowed = Notifications.canPost(context)
    val blocked = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val asked = context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ASKED_NOTIFICATIONS, false)
        val rationale = activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
        !granted && asked && !rationale
    } else {
        false
    }
    val power = context.getSystemService(PowerManager::class.java)
    return SystemAccess(
        notificationsAllowed = allowed,
        notificationsBlocked = blocked,
        exactAlarms = exact,
        batteryUnrestricted = power?.isIgnoringBatteryOptimizations(context.packageName) == true,
    )
}

private enum class SettingsDialog { NAME, REMINDER_TIME, AGENDA_TIME, CURRENCY, FOCUS, DAY_START }

private val FOCUS_CHOICES = listOf(15, 20, 25, 30, 45, 50, 60, 90)

@Composable
fun SettingsScreen(nav: AppNavigator) {
    val vm = taskfernViewModel { c, _ -> SettingsViewModel(c) }
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val activity = LocalActivity.current
    val snackbar = LocalSnackbarHost.current
    val scope = rememberCoroutineScope()

    var access by remember { mutableStateOf(readAccess(context, activity, vm.canScheduleExact())) }
    LifecycleResumeEffect(Unit) {
        access = readAccess(context, activity, vm.canScheduleExact())
        onPauseOrDispose { }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        access = readAccess(context, activity, vm.canScheduleExact())
        if (!granted) scope.showMessage(snackbar, resources.getString(R.string.settings_notifications_denied))
    }
    var dialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }
    val checkingForUpdate by vm.checkingForUpdate.collectAsStateWithLifecycle()
    fun checkForUpdate() {
        scope.launch {
            val message = when (vm.checkForUpdateNow()) {
                is UpdateResult.Available -> null
                UpdateResult.UpToDate -> R.string.update_up_to_date
                UpdateResult.NoReleaseYet -> R.string.update_no_release
                is UpdateResult.Failed -> R.string.update_failed
            }
            if (message != null) showMessage(snackbar, resources.getString(message))
        }
    }

    SettingsScaffold(title = stringResource(R.string.nav_settings), onBack = nav::back) { padding ->
        val s = settings ?: return@SettingsScaffold
        val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val dynamicOn = dynamicAvailable && s.dynamicColor
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            // ---- Appearance ------------------------------------------------------------------------------------------
            item {
                SettingsGroup(stringResource(R.string.settings_section_appearance)) {
                    Text(
                        stringResource(R.string.settings_theme),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    )
                    val modes = listOf(
                        ThemeMode.SYSTEM to R.string.settings_theme_system,
                        ThemeMode.LIGHT to R.string.settings_theme_light,
                        ThemeMode.DARK to R.string.settings_theme_dark,
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                        modes.forEachIndexed { i, (mode, label) ->
                            SegmentedButton(
                                selected = s.themeMode == mode,
                                onClick = { vm.setThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(i, modes.size),
                            ) { Text(stringResource(label)) }
                        }
                    }
                    SettingsSwitch(
                        title = stringResource(R.string.settings_amoled),
                        summary = stringResource(
                            if (s.themeMode == ThemeMode.LIGHT) R.string.settings_amoled_light_hint else R.string.settings_amoled_summary,
                        ),
                        icon = Icons.Outlined.DarkMode,
                        checked = s.amoledBlack,
                        enabled = s.themeMode != ThemeMode.LIGHT,
                        onCheckedChange = vm::setAmoledBlack,
                    )
                    if (dynamicAvailable) {
                        SettingsSwitch(
                            title = stringResource(R.string.settings_dynamic_color),
                            summary = stringResource(R.string.settings_dynamic_color_summary),
                            icon = Icons.Outlined.Wallpaper,
                            checked = s.dynamicColor,
                            onCheckedChange = vm::setDynamicColor,
                        )
                    } else {
                        SettingsItem(
                            title = stringResource(R.string.settings_dynamic_color),
                            summary = stringResource(R.string.settings_dynamic_color_unavailable),
                            icon = Icons.Outlined.Wallpaper,
                            enabled = false,
                        )
                    }
                    SettingsItem(
                        title = stringResource(R.string.settings_accent),
                        summary = stringResource(if (dynamicOn) R.string.settings_accent_dynamic_hint else R.string.settings_accent_summary),
                        icon = Icons.Outlined.Palette,
                        enabled = !dynamicOn,
                    )
                    AccentPicker(selected = s.accent, enabled = !dynamicOn, onSelect = vm::setAccent)
                    SettingsDivider()
                    SettingsItem(
                        title = stringResource(R.string.settings_name),
                        summary = s.userName.ifEmpty { stringResource(R.string.settings_name_empty) },
                        icon = Icons.Outlined.Badge,
                        onClick = { dialog = SettingsDialog.NAME },
                    )
                }
            }

            // ---- Reminders & notifications ---------------------------------------------------------------------------
            item {
                SettingsGroup(stringResource(R.string.settings_section_reminders)) {
                    PermissionRow(
                        icon = Icons.Outlined.NotificationsActive,
                        title = stringResource(R.string.settings_notifications),
                        ok = access.notificationsAllowed,
                        okText = stringResource(R.string.settings_status_allowed),
                        notOkText = stringResource(R.string.settings_status_off),
                        explanation = stringResource(
                            if (access.notificationsAllowed) R.string.settings_notifications_on_summary
                            else R.string.settings_notifications_off_summary,
                        ),
                        action = if (access.notificationsAllowed) null else {
                            val canAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !access.notificationsBlocked &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
