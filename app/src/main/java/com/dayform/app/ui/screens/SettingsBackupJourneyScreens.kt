package com.dayform.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.dayform.app.R
import com.dayform.app.data.backup.DayFormBackupBundle
import com.dayform.app.data.local.CategoryEntity
import com.dayform.app.data.local.HabitEntity
import com.dayform.app.data.local.HabitLogEntity
import com.dayform.app.data.local.JourneyPrepNoteEntity
import com.dayform.app.data.local.RoutineLogEntity
import com.dayform.app.data.local.TaskEntity
import com.dayform.app.data.local.TaskLogEntity
import com.dayform.app.data.local.TimerSessionEntity
import com.dayform.app.notifications.ReminderScheduler
import com.dayform.app.data.preferences.FontSizeOption
import com.dayform.app.data.preferences.UserPreferences
import com.dayform.app.domain.AnalyticsEngine
import com.dayform.app.domain.DayFormClock
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialColorSwatchRow
import com.dayform.app.ui.components.EditorialEmptyState
import com.dayform.app.ui.components.EditorialSectionHeader
import com.dayform.app.ui.components.EditorialTag
import com.dayform.app.ui.components.EditorialTimePickerDialog
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import com.dayform.app.ui.theme.PlayfairDisplayFamily
import com.dayform.app.update.AppUpdater
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onOpenDrawer: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenAppUpdate: () -> Unit,
    onSetAccentKey: (String) -> Unit,
    onSetFontSize: (FontSizeOption) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetQuietHours: (Boolean, String, String) -> Unit,
    onSetWeekStart: (Int) -> Unit,
    onSet24Hour: (Boolean) -> Unit,
    onSetDayStartHour: (Int) -> Unit,
    onSetAppLock: (Boolean, String?) -> Unit
) {
    val context = LocalContext.current
    val accent = LocalDayFormTokens.current.primaryAccent
    var quietStart by remember(prefs.quietHoursStart) { mutableStateOf(prefs.quietHoursStart) }
    var quietEnd by remember(prefs.quietHoursEnd) { mutableStateOf(prefs.quietHoursEnd) }
    var showQuietStartPicker by remember { mutableStateOf(false) }
    var showQuietEndPicker by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    var hasNotifPerm by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }

    EditorialBackdrop(
        topAccent = DayFormColors.DeepBurgundy,
        secondaryAccent = DayFormColors.DustyRose,
        tertiaryAccent = DayFormColors.MustardYellow
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onOpenDrawer,
                        shape = RoundedCornerShape(12.dp),
                        color = DayFormColors.PaperCream,
                        border = BorderStroke(1.dp, DayFormColors.Hairline),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("PREFERENCES", style = MaterialTheme.typography.labelSmall, color = accent)
                        Text("Settings", style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }

            // Appearance (Light Only!)
            item {
                EditorialCard(containerColor = DayFormColors.PaperCream, shadowTint = accent) {
                    Text("APPEARANCE", style = MaterialTheme.typography.labelMedium, color = accent)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Theme", style = MaterialTheme.typography.titleMedium)
                            Text("Redemption Editorial Light (Light mode only)", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                        }
                        EditorialTag(text = "Retro Light", accentColor = accent)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Primary Accent Colour", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    EditorialColorSwatchRow(
                        selectedKey = prefs.accentKey,
                        onSelect = { onSetAccentKey(it.key) },
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Font Size", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FontSizeOption.entries.forEach { opt ->
                            FilterChip(
                                selected = prefs.fontSizeOption == opt.name,
                                onClick = { onSetFontSize(opt) },
                                label = { Text(opt.label) }
                            )
                        }
                    }
                }
            }

            // Notifications & Quiet Hours
            item {
                EditorialCard(containerColor = DayFormColors.SoftPeach.copy(alpha = 0.7f), borderColor = DayFormColors.BurntOrange) {
                    Text("NOTIFICATIONS & QUIET HOURS", style = MaterialTheme.typography.labelMedium, color = DayFormColors.DeepBurgundy)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                        OutlinedButton(onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Text("Grant Android Notification Permission")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    if (!ReminderScheduler.canScheduleExactAlarms(context)) {
                        OutlinedButton(onClick = { ReminderScheduler.openExactAlarmSettings(context) }) {
                            Text("Allow Exact Background Alarms")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Enable Reminders", style = MaterialTheme.typography.titleMedium)
                        Switch(checked = prefs.notificationsEnabled, onCheckedChange = onSetNotifications)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Quiet Hours", style = MaterialTheme.typography.titleMedium)
                        Switch(
                            checked = prefs.quietHoursEnabled,
                            onCheckedChange = { onSetQuietHours(it, quietStart, quietEnd) }
                        )
                    }
                    if (prefs.quietHoursEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                onClick = { showQuietStartPicker = true },
                                shape = RoundedCornerShape(12.dp),
                                color = DayFormColors.PaperCream,
                                border = BorderStroke(1.dp, DayFormColors.Hairline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text("Start", style = MaterialTheme.typography.labelSmall, color = DayFormColors.TextSecondary)
                                    Text(DayFormClock.formatTime(quietStart, prefs.use24HourFormat), style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Surface(
                                onClick = { showQuietEndPicker = true },
                                shape = RoundedCornerShape(12.dp),
                                color = DayFormColors.PaperCream,
                                border = BorderStroke(1.dp, DayFormColors.Hairline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text("End", style = MaterialTheme.typography.labelSmall, color = DayFormColors.TextSecondary)
                                    Text(DayFormClock.formatTime(quietEnd, prefs.use24HourFormat), style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { ReminderScheduler.scheduleTestNotification(context, delaySeconds = 5L) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Send Test Background Alert (5s)")
                    }
                }
            }

            // Calendar & Time Preferences
            item {
                EditorialCard(containerColor = DayFormColors.PaleLavender.copy(alpha = 0.7f), borderColor = DayFormColors.Lavender) {
                    Text("CALENDAR & TIME", style = MaterialTheme.typography.labelMedium, color = DayFormColors.DeepBurgundy)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Week Starts On", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1 to "Monday", 7 to "Sunday", 6 to "Saturday").forEach { (dow, lbl) ->
                            FilterChip(selected = prefs.weekStartDay == dow, onClick = { onSetWeekStart(dow) }, label = { Text(lbl) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("24-Hour Time Format", style = MaterialTheme.typography.titleMedium)
                        Switch(checked = prefs.use24HourFormat, onCheckedChange = onSet24Hour)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Custom Day Start Hour (${prefs.customDayStartHour}:00 AM)", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0, 2, 4, 5).forEach { hr ->
                            FilterChip(selected = prefs.customDayStartHour == hr, onClick = { onSetDayStartHour(hr) }, label = { Text("${hr}AM") })
                        }
                    }
                }
            }

            // Security & Data
            item {
                EditorialCard(containerColor = DayFormColors.PaleMint.copy(alpha = 0.75f), borderColor = DayFormColors.ForestGreen) {
                    Text("SECURITY & DATA", style = MaterialTheme.typography.labelMedium, color = DayFormColors.ForestGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("App Lock (4-Digit PIN)", style = MaterialTheme.typography.titleMedium)
                            Text("Keep your local journal private", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                        }
                        Switch(
                            checked = prefs.appLockEnabled,
                            onCheckedChange = { enable ->
                                if (enable) showPinDialog = true else onSetAppLock(false, null)
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenBackup,
                        colors = ButtonDefaults.buttonColors(containerColor = DayFormColors.ForestGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Backup, Export CSV & Restore")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onOpenAppUpdate,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Update Redemption (Keep Data)")
                    }
                }
            }

            // Developer Info Card
            item {
                EditorialCard(
                    containerColor = DayFormColors.PaperCream,
                    borderColor = DayFormColors.DeepBurgundy.copy(alpha = 0.45f),
                    accentStripeColor = DayFormColors.DeepBurgundy,
                    shadowTint = DayFormColors.MustardYellow
                ) {
                    Text("DEVELOPER INFO", style = MaterialTheme.typography.labelMedium, color = DayFormColors.DeepBurgundy)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .border(2.5.dp, DayFormColors.DeepBurgundy, CircleShape)
                                .padding(3.dp)
                                .border(1.5.dp, DayFormColors.MustardYellow, CircleShape)
                                .padding(2.dp)
                                .clip(CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.dev_nithesh),
                                contentDescription = "Developer Nithesh Kumar T",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Nithesh Kumar T",
                                style = MaterialTheme.typography.headlineSmall,
                                color = DayFormColors.TextPrimary
                            )
                            Text(
                                text = "Developer • Built for his personal use",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DayFormColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                EditorialTag(text = "Redemption", accentColor = DayFormColors.DeepBurgundy)
                                EditorialTag(text = "24MIS0319", accentColor = DayFormColors.CobaltBlue)
                                EditorialTag(text = "VIT Vellore", accentColor = DayFormColors.ForestGreen)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuietStartPicker) {
        EditorialTimePickerDialog(
            initialTime24 = quietStart,
            use24Hour = prefs.use24HourFormat,
            title = "Quiet Hours Start",
            accentColor = accent,
            onDismiss = { showQuietStartPicker = false },
            onConfirm = { picked ->
                quietStart = picked
                onSetQuietHours(true, picked, quietEnd)
                showQuietStartPicker = false
            }
        )
    }

    if (showQuietEndPicker) {
        EditorialTimePickerDialog(
            initialTime24 = quietEnd,
            use24Hour = prefs.use24HourFormat,
            title = "Quiet Hours End",
            accentColor = accent,
            onDismiss = { showQuietEndPicker = false },
            onConfirm = { picked ->
                quietEnd = picked
                onSetQuietHours(true, quietStart, picked)
                showQuietEndPicker = false
            }
        )
    }

    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("Set 4-Digit App PIN") },
            text = {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4) pin = it.filter(Char::isDigit) },
                    label = { Text("4-digit PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pin.length == 4) {
                            onSetAppLock(true, pin)
                            showPinDialog = false
                        }
                    },
                    enabled = pin.length == 4
                ) { Text("Enable Lock") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun BackupRestoreScreen(
    onBack: () -> Unit,
    onExportJson: suspend () -> String,
    onExportCsv: suspend () -> String,
    onParseBackup: (String) -> Result<DayFormBackupBundle>,
    onRestoreBackup: suspend (DayFormBackupBundle) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = LocalDayFormTokens.current.primaryAccent
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var pendingRestore by remember { mutableStateOf<DayFormBackupBundle?>(null) }

    val jsonExporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val data = onExportJson()
                    context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray()) }
                }.onSuccess {
                    statusMessage = "Full Redemption backup exported successfully."
                }.onFailure {
                    statusMessage = "Export failed: ${it.localizedMessage}"
                }
            }
        }
    }

    val csvExporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val data = onExportCsv()
                    context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray()) }
                }.onSuccess {
                    statusMessage = "CSV summary exported successfully."
                }.onFailure {
                    statusMessage = "CSV export failed: ${it.localizedMessage}"
                }
            }
        }
    }

    val jsonImporter = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.mapCatching { raw ->
                onParseBackup(raw).getOrThrow()
            }.onSuccess { bundle ->
                pendingRestore = bundle
            }.onFailure {
                statusMessage = "Invalid backup file: ${it.localizedMessage}"
            }
        }
    }

    EditorialBackdrop(topAccent = DayFormColors.ForestGreen, secondaryAccent = DayFormColors.Teal) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("LOCAL DATA VAULT", style = MaterialTheme.typography.labelSmall, color = DayFormColors.ForestGreen)
                    Text("Backup & Restore", style = MaterialTheme.typography.headlineLarge)
                }
            }

            EditorialCard(containerColor = DayFormColors.PaleMint, borderColor = DayFormColors.ForestGreen, shadowTint = DayFormColors.ForestGreen) {
                Text("Export Full Backup (JSON)", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Saves all habits, logs, tasks, routines, journal entries, timer history, VIT timetable, and settings offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DayFormColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { jsonExporter.launch("redemption_backup_2027.json") },
                    colors = ButtonDefaults.buttonColors(containerColor = DayFormColors.ForestGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save JSON Backup")
                }
            }

            EditorialCard(containerColor = DayFormColors.SoftYellow, borderColor = DayFormColors.MustardYellow) {
                Text("Export Summary (CSV)", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Export habits, logs, tasks, and timer sessions as a spreadsheet-ready CSV.", style = MaterialTheme.typography.bodyMedium, color = DayFormColors.TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { csvExporter.launch("redemption_summary_2027.csv") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Export CSV File")
                }
            }

            EditorialCard(containerColor = DayFormColors.SoftPeach, borderColor = DayFormColors.BurntOrange) {
                Text("Restore From Backup", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Select a previously exported Redemption JSON file to inspect and restore locally.", style = MaterialTheme.typography.bodyMedium, color = DayFormColors.TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { jsonImporter.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Choose Backup File")
                }
            }

            if (statusMessage != null) {
                EditorialCard(containerColor = DayFormColors.PaperCream) {
                    Text(statusMessage!!, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    pendingRestore?.let { bundle ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            containerColor = DayFormColors.WarmIvory,
            title = { Text("Confirm Restore") },
            text = {
                Text(
                    "Found ${bundle.habits.size} habits, ${bundle.tasks.size} tasks, ${bundle.routines.size} routines, ${bundle.journalEntries.size} journal entries, and ${bundle.classSlots.size} academic slots.\n\nRestoring replaces current local data."
                )
            },
            confirmButton = {
                Button(onClick = {
                    val b = bundle
                    pendingRestore = null
                    scope.launch {
                        onRestoreBackup(b)
                        statusMessage = "Restore completed successfully."
                    }
                }) { Text("Restore") }
            },
            dismissButton = { TextButton(onClick = { pendingRestore = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AppUpdateScreen(
    savedUpdateUrl: String,
    onSaveUpdateUrl: (String) -> Unit,
    onExportBackupJson: suspend () -> String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = LocalDayFormTokens.current.primaryAccent
    val versionInfo = remember { AppUpdater.getCurrentVersion(context) }
    var urlText by remember(savedUpdateUrl) {
        mutableStateOf(savedUpdateUrl.ifBlank { AppUpdater.DEFAULT_GITHUB_UPDATE_URL })
    }
    var isWorking by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var lastAutoBackupTs by remember { mutableStateOf(AppUpdater.getLastAutoBackupTimestamp(context)) }
    val localApk = remember { AppUpdater.findLocalUpdateApk(context) }

    val apkPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isWorking = true
            statusText = "Saving automatic pre-update safety backup..."
            scope.launch {
                runCatching {
                    val json = onExportBackupJson()
                    AppUpdater.saveAutoBackupBeforeUpdate(context, json)
                    lastAutoBackupTs = AppUpdater.getLastAutoBackupTimestamp(context)
                    statusText = "Preparing in-place APK update..."
                    val file = AppUpdater.copyApkFromUri(context, uri)
                    val launched = AppUpdater.launchInPlaceInstaller(context, file)
                    if (!launched) {
                        statusText = "Allow 'Install unknown apps' for Redemption in Settings, then tap Update again."
                    } else {
                        statusText = "System updater opened! Your habits, tasks, journal, and VIT data stay intact."
                    }
                }.onFailure {
                    statusText = "Update error: ${it.localizedMessage}"
                }
                isWorking = false
            }
        }
    }

    EditorialBackdrop(topAccent = accent, secondaryAccent = DayFormColors.ForestGreen) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("IN-PLACE UPGRADES", style = MaterialTheme.typography.labelSmall, color = accent)
                        Text("Update Redemption", style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }

            item {
                EditorialCard(
                    containerColor = DayFormColors.PaleMint,
                    borderColor = DayFormColors.ForestGreen,
                    shadowTint = DayFormColors.ForestGreen
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = DayFormColors.ForestGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Zero Data Loss Protection", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Current Version: v${versionInfo.versionName} (Build ${versionInfo.versionCode})",
                        style = MaterialTheme.typography.labelLarge,
                        color = DayFormColors.ForestGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Every update automatically saves a pre-update JSON safety backup and installs directly over Redemption so all your habits, tasks, journal, and VIT semester data are preserved.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DayFormColors.TextSecondary
                    )
                    if (lastAutoBackupTs != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        val formatted = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(lastAutoBackupTs!!))
                        EditorialTag(text = "Last Auto-Backup: $formatted", accentColor = DayFormColors.ForestGreen)
                    }
                }
            }

            item {
                EditorialCard(containerColor = DayFormColors.SoftYellow, borderColor = DayFormColors.MustardYellow) {
                    Text("Option 1: Install New APK In-Place", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (localApk != null) "Detected ${localApk.name} in Downloads! Tap below to update immediately without uninstalling."
                        else "Pick a new Redemption .apk file (or place redemption_update.apk in Downloads) to upgrade without losing data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DayFormColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (localApk != null) {
                        Button(
                            enabled = !isWorking,
                            onClick = {
                                isWorking = true
                                scope.launch {
                                    runCatching {
                                        val json = onExportBackupJson()
                                        AppUpdater.saveAutoBackupBeforeUpdate(context, json)
                                        lastAutoBackupTs = AppUpdater.getLastAutoBackupTimestamp(context)
                                        val launched = AppUpdater.launchInPlaceInstaller(context, localApk)
                                        statusText = if (launched) "Installer opened! Tap Update to keep all data."
                                        else "Allow 'Install unknown apps' for Redemption, then tap again."
                                    }.onFailure {
                                        statusText = "Error: ${it.localizedMessage}"
                                    }
                                    isWorking = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DayFormColors.DeepBurgundy),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Install Detected Update (${localApk.name})")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    OutlinedButton(
                        enabled = !isWorking,
                        onClick = { apkPicker.launch(arrayOf("application/vnd.android.package-archive", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Select Updated APK File")
                    }
                }
            }

            item {
                EditorialCard(containerColor = DayFormColors.PaperCream, borderColor = DayFormColors.Hairline) {
                    Text("Option 2: One-Tap Update From URL", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Default points to your GitHub Releases latest app-debug.apk (or paste a local Wi-Fi URL).",
                        style = MaterialTheme.typography.bodySmall,
                        color = DayFormColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = urlText,
                        onValueChange = { urlText = it },
                        label = { Text("APK Update URL") },
                        placeholder = { Text(AppUpdater.DEFAULT_GITHUB_UPDATE_URL) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        enabled = !isWorking && urlText.isNotBlank(),
                        onClick = {
                            onSaveUpdateUrl(urlText)
                            isWorking = true
                            statusText = "Creating safety backup and downloading update..."
                            scope.launch {
                                runCatching {
                                    val json = onExportBackupJson()
                                    AppUpdater.saveAutoBackupBeforeUpdate(context, json)
                                    lastAutoBackupTs = AppUpdater.getLastAutoBackupTimestamp(context)
                                    val apkFile = AppUpdater.downloadApkFromUrl(context, urlText)
                                    val launched = AppUpdater.launchInPlaceInstaller(context, apkFile)
                                    statusText = if (launched) "Update downloaded! Tap Update in the system prompt."
                                    else "Allow 'Install unknown apps' for Redemption, then tap again."
                                }.onFailure {
                                    statusText = "Update failed: ${it.localizedMessage}"
                                }
                                isWorking = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isWorking) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DayFormColors.WarmIvory)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Download & Install Update")
                    }
                }
            }

            if (statusText != null) {
                item {
                    EditorialCard(containerColor = DayFormColors.SoftPeach, borderColor = DayFormColors.BurntOrange) {
                        Text(statusText!!, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun ArchivedActivitiesScreen(
    habits: List<HabitEntity>,
    tasks: List<TaskEntity>,
    onOpenDrawer: () -> Unit,
    onRestoreHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onRestoreTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {
    val archivedHabits = remember(habits) { habits.filter { it.isArchived } }
    val archivedTasks = remember(tasks) { tasks.filter { it.status == "ARCHIVED" } }

    EditorialBackdrop(topAccent = DayFormColors.TextSecondary) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onOpenDrawer,
                        shape = RoundedCornerShape(12.dp),
                        color = DayFormColors.PaperCream,
                        border = BorderStroke(1.dp, DayFormColors.Hairline),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Menu, contentDescription = "Menu") }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("VAULT", style = MaterialTheme.typography.labelSmall, color = DayFormColors.TextSecondary)
                        Text("Archived Activities", style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }

            if (archivedHabits.isEmpty() && archivedTasks.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "Archive is empty",
                        subtitle = "Archived habits and tasks appear here so you can restore or delete them anytime.",
                        accentColor = DayFormColors.Teal
                    )
                }
            } else {
                items(archivedHabits, key = { "arch_h_${it.id}" }) { h ->
                    EditorialCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(h.title, style = MaterialTheme.typography.titleMedium)
                                EditorialTag(text = "Habit", accentColor = DayFormColors.ForestGreen)
                            }
                            Row {
                                IconButton(onClick = { onRestoreHabit(h) }) {
                                    Icon(Icons.Rounded.Restore, contentDescription = "Restore")
                                }
                                IconButton(onClick = { onDeleteHabit(h) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DayFormColors.CherryRed)
                                }
                            }
                        }
                    }
                }
                items(archivedTasks, key = { "arch_t_${it.id}" }) { t ->
                    EditorialCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.title, style = MaterialTheme.typography.titleMedium)
                                EditorialTag(text = "Task", accentColor = DayFormColors.DeepBurgundy)
                            }
                            Row {
                                IconButton(onClick = { onRestoreTask(t) }) {
                                    Icon(Icons.Rounded.Restore, contentDescription = "Restore")
                                }
                                IconButton(onClick = { onDeleteTask(t) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DayFormColors.CherryRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Journey2027Screen(
    today: LocalDate,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    tasks: List<TaskEntity>,
    taskLogs: List<TaskLogEntity>,
    routineLogs: List<RoutineLogEntity>,
    timerSessions: List<TimerSessionEntity>,
    categories: List<CategoryEntity>,
    prepNotes: List<JourneyPrepNoteEntity>,
    onBack: () -> Unit,
    onOpenYearInReview: () -> Unit,
    onSavePrepNote: (JourneyPrepNoteEntity) -> Unit,
    onDeletePrepNote: (JourneyPrepNoteEntity) -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    val isBefore2027 = DayFormClock.isBefore2027(today)
    val daysTo2027 = DayFormClock.daysUntil2027(today)
    val journeyDay = DayFormClock.journeyDayNumber(today)
    val summary = remember(today, habits, habitLogs, tasks, taskLogs, routineLogs, timerSessions, categories) {
        AnalyticsEngine.computeYearInReview(
            year = 2027,
            today = today,
            habits = habits,
            habitLogs = habitLogs,
            tasks = tasks,
            routineLogs = routineLogs,
            timerSessions = timerSessions,
            categories = categories,
            taskLogs = taskLogs
        )
    }

    var newPrepTitle by remember { mutableStateOf("") }

    EditorialBackdrop(
        topAccent = DayFormColors.DeepBurgundy,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.Teal
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                    Column {
                        Text("ASIA / KOLKATA • 2027 EDITION", style = MaterialTheme.typography.labelSmall, color = accent)
                        Text("Your 2027 Journey", style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }

            item {
                EditorialCard(
                    containerColor = DayFormColors.SoftYellow,
                    borderColor = DayFormColors.MustardYellow,
                    accentStripeColor = accent,
                    shadowTint = accent
                ) {
                    Text(
                        text = if (isBefore2027) "COUNTDOWN TO JANUARY 1, 2027" else "DAY ${String.format("%02d", journeyDay ?: 1)} OF 365",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isBefore2027) {
                            "$daysTo2027 Day${if (daysTo2027 == 1L) "" else "s"} Until Launch"
                        } else {
                            "Make it count."
                        },
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = PlayfairDisplayFamily),
                        color = DayFormColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isBefore2027) {
                            "Prepare your habits, routines, and academic timetable. Journey analytics begin strictly on January 1, 2027."
                        } else {
                            "Recorded purely from your genuine 2027 activities. Pre-2027 dates are excluded."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = DayFormColors.TextSecondary
                    )
                }
            }

            // Genuine 2027 KPI grid (always 0 before Jan 1, 2027)
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.PaleMint) {
                        Text("${summary.habitsCompleted}", style = MaterialTheme.typography.headlineLarge)
                        Text("Habits Done", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.LightRose) {
                        Text("${summary.tasksCompleted}", style = MaterialTheme.typography.headlineLarge)
                        Text("Tasks Done", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.PaleLavender) {
                        Text("${summary.consistencyPercent}%", style = MaterialTheme.typography.headlineLarge)
                        Text("Consistency", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.SoftPeach) {
                        Text("${summary.bestStreak}d", style = MaterialTheme.typography.headlineLarge)
                        Text("Best Streak", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                }
            }

            if (isBefore2027) {
                item {
                    EditorialSectionHeader(eyebrow = "PRE-2027 PREPARATION", title = "Preparation Checklist", accentColor = DayFormColors.Teal)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newPrepTitle,
                            onValueChange = { newPrepTitle = it },
                            label = { Text("Add 2027 prep note") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            if (newPrepTitle.isNotBlank()) {
                                onSavePrepNote(JourneyPrepNoteEntity(title = newPrepTitle.trim()))
                                newPrepTitle = ""
                            }
                        }) { Text("Add") }
                    }
                }
                items(prepNotes, key = { it.id }) { note ->
                    EditorialCard {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = note.isDone,
                                onCheckedChange = { onSavePrepNote(note.copy(isDone = !note.isDone)) }
                            )
                            Text(note.title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDeletePrepNote(note) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onOpenYearInReview,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.Stars, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (DayFormClock.isYearInReviewReady(today)) "Open 2027 Year in Review"
                        else "Preview 2027 Year in Review"
                    )
                }
            }
        }
    }
}

@Composable
fun YearInReviewScreen(
    today: LocalDate,
    habits: List<HabitEntity>,
    habitLogs: List<HabitLogEntity>,
    tasks: List<TaskEntity>,
    taskLogs: List<TaskLogEntity>,
    routineLogs: List<RoutineLogEntity>,
    timerSessions: List<TimerSessionEntity>,
    categories: List<CategoryEntity>,
    onBack: () -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    val ready = DayFormClock.isYearInReviewReady(today)
    val review = remember(today, habits, habitLogs, tasks, taskLogs, routineLogs, timerSessions, categories) {
        AnalyticsEngine.computeYearInReview(
            year = 2027,
            today = today,
            habits = habits,
            habitLogs = habitLogs,
            tasks = tasks,
            routineLogs = routineLogs,
            timerSessions = timerSessions,
            categories = categories,
            taskLogs = taskLogs
        )
    }

    EditorialBackdrop(
        topAccent = DayFormColors.DeepBurgundy,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.Lavender
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
                    Column {
                        Text("2027 RETROSPECTIVE", style = MaterialTheme.typography.labelSmall, color = accent)
                        Text("Year in Review", style = MaterialTheme.typography.headlineLarge)
                    }
                }
            }

            if (!ready) {
                item {
                    EditorialCard(containerColor = DayFormColors.SoftYellow, borderColor = DayFormColors.MustardYellow) {
                        Text(
                            "Full Year in Review unlocks on December 31, 2027. Currently displaying live preview from genuine 2027 records only.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                EditorialCard(
                    containerColor = DayFormColors.LightRose,
                    borderColor = accent,
                    accentStripeColor = accent,
                    shadowTint = accent
                ) {
                    Text("REDEMPTION • 2027 EDITION", style = MaterialTheme.typography.labelMedium, color = accent)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Your Year, Shaped.", style = MaterialTheme.typography.displaySmall.copy(fontFamily = PlayfairDisplayFamily))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("${review.habitsCompleted}", style = MaterialTheme.typography.headlineLarge)
                            Text("Habits Done", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                        }
                        Column {
                            Text("${review.tasksCompleted}", style = MaterialTheme.typography.headlineLarge)
                            Text("Tasks Done", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                        }
                        Column {
                            Text("${review.bestStreak}d", style = MaterialTheme.typography.headlineLarge)
                            Text("Best Streak", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.PaleMint) {
                        Text("${review.consistencyPercent}%", style = MaterialTheme.typography.headlineLarge, color = DayFormColors.ForestGreen)
                        Text("Consistency", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                    EditorialCard(modifier = Modifier.weight(1f), containerColor = DayFormColors.PaleLavender) {
                        Text("${review.focusMinutes}m", style = MaterialTheme.typography.headlineLarge, color = DayFormColors.DeepBurgundy)
                        Text("Focus Time", style = MaterialTheme.typography.bodySmall, color = DayFormColors.TextSecondary)
                    }
                }
            }

            item {
                EditorialCard(containerColor = DayFormColors.PaperCream) {
                    Text("MONTHLY HIGHLIGHTS", style = MaterialTheme.typography.labelMedium, color = DayFormColors.Teal)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (review.bestMonthName != null) {
                            "Strongest Month: ${review.bestMonthName} (${review.bestMonthCompletions} completions)"
                        } else {
                            "No monthly highlights recorded yet."
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                    if (review.topCategoryName != null) {
                        Text("Top Category: ${review.topCategoryName}", style = MaterialTheme.typography.bodyMedium, color = DayFormColors.TextSecondary)
                    }
                }
            }

            item {
                EditorialSectionHeader(eyebrow = "ACHIEVEMENTS", title = "Personal Milestones", accentColor = DayFormColors.BurntOrange)
            }

            if (review.milestones.isEmpty()) {
                item {
                    EditorialEmptyState(
                        title = "Your 2027 story awaits",
                        subtitle = "Genuine milestones appear here as you log habits, tasks, routines, and focus sessions in 2027.",
                        accentColor = DayFormColors.BurntOrange
                    )
                }
            } else {
                items(review.milestones) { m ->
                    EditorialCard(containerColor = DayFormColors.SoftPeach, borderColor = DayFormColors.BurntOrange) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = DayFormColors.BurntOrange)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(m, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}
