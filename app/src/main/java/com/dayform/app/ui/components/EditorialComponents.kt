package com.dayform.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.util.Locale
import com.dayform.app.domain.DayFormClock
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.dayform.app.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens

object EditorialIcons {
    val all: List<Pair<String, ImageVector>> = listOf(
        "sparkle" to Icons.Rounded.AutoAwesome,
        "heart" to Icons.Rounded.Favorite,
        "school" to Icons.Rounded.School,
        "work" to Icons.Rounded.Work,
        "fitness" to Icons.Rounded.FitnessCenter,
        "run" to Icons.Rounded.DirectionsRun,
        "finance" to Icons.Rounded.AccountBalanceWallet,
        "book" to Icons.Rounded.MenuBook,
        "journal" to Icons.Rounded.Book,
        "water" to Icons.Rounded.LocalDrink,
        "mind" to Icons.Rounded.SelfImprovement,
        "spa" to Icons.Rounded.Spa,
        "social" to Icons.Rounded.Group,
        "palette" to Icons.Rounded.Palette,
        "brush" to Icons.Rounded.Brush,
        "music" to Icons.Rounded.MusicNote,
        "code" to Icons.Rounded.Code,
        "food" to Icons.Rounded.Restaurant,
        "sun" to Icons.Rounded.WbSunny,
        "moon" to Icons.Rounded.NightsStay,
        "timer" to Icons.Rounded.Timer,
        "star" to Icons.Rounded.Star,
        "celebrate" to Icons.Rounded.Celebration,
        "compass" to Icons.Rounded.CompassCalibration
    )

    fun byKey(key: String?): ImageVector {
        return all.firstOrNull { it.first == key }?.second ?: Icons.Rounded.AutoAwesome
    }
}

@Composable
fun EditorialBackdrop(
    topAccent: Color = LocalDayFormTokens.current.primaryAccent,
    secondaryAccent: Color = DayFormColors.MustardYellow,
    tertiaryAccent: Color = DayFormColors.Lavender,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DayFormColors.WarmIvory)
            .drawWithCache {
                val step = 28.dp.toPx()
                val dotRadius = 2.dp.toPx()
                val dotColor = DayFormColors.Hairline.copy(alpha = 0.42f)
                val canvasSize = this.size
                val points = buildList {
                    var y = step
                    while (y < canvasSize.height) {
                        var x = step
                        while (x < canvasSize.width) {
                            add(Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }
                val topR = 120.dp.toPx()
                val topCenter = Offset(size.width * 0.94f, 36.dp.toPx())
                val secR = 68.dp.toPx()
                val secCenter = Offset(size.width * 0.08f, size.height * 0.34f)
                val terR = 96.dp.toPx()
                val terCenter = Offset(size.width * 0.88f, size.height * 0.84f)

                onDrawBehind {
                    if (points.isNotEmpty()) {
                        drawPoints(
                            points = points,
                            pointMode = PointMode.Points,
                            color = dotColor,
                            strokeWidth = dotRadius,
                            cap = StrokeCap.Round
                        )
                    }
                    drawCircle(color = topAccent.copy(alpha = 0.14f), radius = topR, center = topCenter)
                    drawCircle(color = secondaryAccent.copy(alpha = 0.22f), radius = secR, center = secCenter)
                    drawCircle(color = tertiaryAccent.copy(alpha = 0.18f), radius = terR, center = terCenter)
                }
            }
    ) {
        content()
    }
}

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = DayFormColors.WarmIvory,
    borderColor: Color = DayFormColors.StrongBorder.copy(alpha = 0.18f),
    accentStripeColor: Color? = null,
    shadowTint: Color? = null,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (shadowTint != null) {
                    Modifier.drawBehind {
                        val cr = cornerRadius.toPx()
                        drawRoundRect(
                            color = shadowTint.copy(alpha = 0.20f),
                            topLeft = Offset(3.dp.toPx(), 4.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(cr, cr)
                        )
                    }
                } else Modifier
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (accentStripeColor != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(accentStripeColor)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun EditorialSectionHeader(
    eyebrow: String,
    title: String,
    accentColor: Color = LocalDayFormTokens.current.primaryAccent,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = eyebrow.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = DayFormColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(10.dp),
                color = DayFormColors.pastelForAccent(accentColor),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun EditorialTag(
    text: String,
    accentColor: Color,
    surfaceColor: Color = DayFormColors.pastelForAccent(accentColor),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp
            ),
            color = DayFormColors.readableOn(surfaceColor),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EditorialEmptyState(
    title: String,
    subtitle: String,
    accentColor: Color = DayFormColors.Teal,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    EditorialCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = DayFormColors.pastelForAccent(accentColor).copy(alpha = 0.65f),
        borderColor = accentColor.copy(alpha = 0.35f),
        shadowTint = accentColor,
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EditorialGeometricBadge(
                primary = accentColor,
                secondary = DayFormColors.MustardYellow,
                tertiary = DayFormColors.Lavender,
                modifier = Modifier.size(64.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = DayFormColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DayFormColors.TextSecondary
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onAction,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = DayFormColors.readableOn(accentColor)
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialGeometricBadge(
    primary: Color,
    secondary: Color,
    tertiary: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Soft arch
        drawRoundRect(
            color = secondary.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.08f, h * 0.14f),
            size = Size(w * 0.62f, h * 0.78f),
            cornerRadius = CornerRadius(w * 0.31f, w * 0.31f)
        )
        // Overlapping circle
        drawCircle(
            color = primary,
            radius = w * 0.28f,
            center = Offset(w * 0.64f, h * 0.56f)
        )
        // Editorial 4-point sparkle
        val cx = w * 0.28f
        val cy = h * 0.28f
        val r = w * 0.16f
        val path = Path().apply {
            moveTo(cx, cy - r)
            quadraticTo(cx, cy, cx + r, cy)
            quadraticTo(cx, cy, cx, cy + r)
            quadraticTo(cx, cy, cx - r, cy)
            quadraticTo(cx, cy, cx, cy - r)
            close()
        }
        drawPath(path, color = tertiary)
        drawCircle(
            color = DayFormColors.WarmIvory,
            radius = w * 0.08f,
            center = Offset(w * 0.64f, h * 0.56f)
        )
    }
}

@Composable
fun EditorialSparkleOrnament(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.46f
        val ry = size.height * 0.46f
        val path = Path().apply {
            moveTo(cx, cy - ry)
            quadraticTo(cx, cy, cx + rx, cy)
            quadraticTo(cx, cy, cx, cy + ry)
            quadraticTo(cx, cy, cx - rx, cy)
            quadraticTo(cx, cy, cx, cy - ry)
            close()
        }
        drawPath(path, color = color)
    }
}

@Composable
fun EditorialCircularProgress(
    progress: Float,
    primaryColor: Color,
    trackColor: Color = DayFormColors.Hairline,
    secondaryRingColor: Color = DayFormColors.MustardYellow,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 12.dp.toPx()
            val inset = stroke / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            // Outer decorative hairline ring
            drawArc(
                color = secondaryRingColor.copy(alpha = 0.4f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx())
            )
            // Track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            // Progress arc
            if (clamped > 0f) {
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = DayFormColors.TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = DayFormColors.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EditorialDivider(
    color: Color = DayFormColors.Hairline,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}

@Composable
fun EditorialColorSwatchRow(
    selectedKey: String,
    onSelect: (DayFormColors.AccentPair) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DayFormColors.BrandAccents.forEach { pair ->
            val selected = pair.key == selectedKey
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(pair.accent)
                    .then(
                        if (selected) {
                            Modifier.border(2.5.dp, DayFormColors.TextPrimary, CircleShape)
                        } else {
                            Modifier.border(1.dp, DayFormColors.Hairline, CircleShape)
                        }
                    )
                    .clickable { onSelect(pair) },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(pair.onAccent)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorialTimePickerDialog(
    initialTime24: String,
    use24Hour: Boolean,
    title: String = "Pick Time",
    accentColor: Color = DayFormColors.DeepBurgundy,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val parts = initialTime24.trim().split(":")
    val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9
    val initMin = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
    val state = rememberTimePickerState(
        initialHour = initHour,
        initialMinute = initMin,
        is24Hour = use24Hour
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DayFormColors.WarmIvory,
        title = {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = DayFormColors.TextPrimary)
        },
        text = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = DayFormColors.PaperCream,
                        clockDialSelectedContentColor = DayFormColors.readableOn(accentColor),
                        clockDialUnselectedContentColor = DayFormColors.TextPrimary,
                        selectorColor = accentColor,
                        containerColor = DayFormColors.WarmIvory,
                        periodSelectorBorderColor = accentColor.copy(alpha = 0.5f),
                        periodSelectorSelectedContainerColor = accentColor,
                        periodSelectorUnselectedContainerColor = DayFormColors.PaperCream,
                        periodSelectorSelectedContentColor = DayFormColors.readableOn(accentColor),
                        periodSelectorUnselectedContentColor = DayFormColors.TextPrimary,
                        timeSelectorSelectedContainerColor = DayFormColors.SoftYellow,
                        timeSelectorUnselectedContainerColor = DayFormColors.PaperCream,
                        timeSelectorSelectedContentColor = DayFormColors.TextPrimary,
                        timeSelectorUnselectedContentColor = DayFormColors.TextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val formatted = String.format(Locale.US, "%02d:%02d", state.hour, state.minute)
                    onConfirm(formatted)
                },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Text("Set Time", color = DayFormColors.readableOn(accentColor))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = DayFormColors.TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorialRemindersEditor(
    reminders: SnapshotStateList<String>,
    use24Hour: Boolean,
    accentColor: Color,
    defaultPickTime: String = "09:00"
) {
    var showPicker by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { showPicker = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = DayFormColors.readableOn(accentColor)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("+ Pick Reminder Time")
        }

        Text(
            text = "Quick presets:",
            style = MaterialTheme.typography.bodySmall,
            color = DayFormColors.TextSecondary
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(
                "08:00" to "Morning",
                "13:00" to "Lunch",
                "18:00" to "Evening",
                "21:00" to "Night"
            ).forEach { (hhMm, tag) ->
                val selected = hhMm in reminders
                val display = DayFormClock.formatTime(hhMm, use24Hour)
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (selected) reminders.remove(hhMm) else reminders.add(hhMm)
                    },
                    label = { Text("$tag • $display", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor.copy(alpha = 0.16f),
                        selectedLabelColor = accentColor
                    )
                )
            }
        }

        if (reminders.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                reminders.forEach { r ->
                    FilterChip(
                        selected = true,
                        onClick = { reminders.remove(r) },
                        label = { Text("${DayFormClock.formatTime(r, use24Hour)} ×") },
                        leadingIcon = {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }
        }
    }

    if (showPicker) {
        EditorialTimePickerDialog(
            initialTime24 = reminders.lastOrNull() ?: defaultPickTime,
            use24Hour = use24Hour,
            title = "Pick Reminder Time",
            accentColor = accentColor,
            onDismiss = { showPicker = false },
            onConfirm = { picked ->
                if (picked !in reminders) reminders.add(picked)
                showPicker = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorialDeveloperFooter(
    modifier: Modifier = Modifier
) {
    EditorialCard(
        modifier = modifier,
        containerColor = DayFormColors.PaperCream,
        borderColor = DayFormColors.DeepBurgundy.copy(alpha = 0.4f),
        accentStripeColor = DayFormColors.DeepBurgundy,
        shadowTint = DayFormColors.MustardYellow,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text("DEVELOPER INFO", style = MaterialTheme.typography.labelSmall, color = DayFormColors.DeepBurgundy)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .border(2.dp, DayFormColors.DeepBurgundy, CircleShape)
                    .padding(2.5.dp)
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
                    style = MaterialTheme.typography.titleLarge,
                    color = DayFormColors.TextPrimary
                )
                Text(
                    text = "Developer • Built for his personal use",
                    style = MaterialTheme.typography.bodySmall,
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
