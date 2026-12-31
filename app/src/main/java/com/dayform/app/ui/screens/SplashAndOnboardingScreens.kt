package com.dayform.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import com.dayform.app.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayform.app.ui.components.EditorialBackdrop
import com.dayform.app.ui.components.EditorialCard
import com.dayform.app.ui.components.EditorialSparkleOrnament
import com.dayform.app.ui.theme.DayFormColors
import com.dayform.app.ui.theme.LocalDayFormTokens
import com.dayform.app.ui.theme.PlayfairDisplayFamily
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onGetStarted: () -> Unit
) {
    val accent = LocalDayFormTokens.current.primaryAccent
    EditorialBackdrop(
        topAccent = accent,
        secondaryAccent = DayFormColors.MustardYellow,
        tertiaryAccent = DayFormColors.Teal
    ) {
        // Bold editorial top-right burgundy sweep
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = accent,
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.92f, size.height * 0.04f)
            )
            drawCircle(
                color = DayFormColors.ForestGreen,
                radius = size.width * 0.24f,
                center = Offset(size.width * 0.12f, size.height * 0.98f)
            )
            drawCircle(
                color = DayFormColors.MustardYellow,
                radius = size.width * 0.18f,
                center = Offset(size.width * 0.88f, size.height * 0.94f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialSparkleOrnament(
                    color = DayFormColors.Teal,
                    modifier = Modifier.size(26.dp)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DayFormColors.SoftYellow,
                    border = BorderStroke(1.dp, DayFormColors.MustardYellow)
                ) {
                    Text(
                        text = "EDITION 2027",
                        style = MaterialTheme.typography.labelSmall,
                        color = DayFormColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "REDEMPTION",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontSize = 48.sp,
                        letterSpacing = 2.sp
                    ),
                    color = accent,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Shape your days.\nDefine your life.",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Normal
                    ),
                    color = DayFormColors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Vintage Editorial Stepped Pyramid & Sunburst Emblem
                Image(
                    painter = painterResource(id = R.drawable.splash_sunburst_emblem),
                    contentDescription = "Redemption Emblem",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(248.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Your personal productivity companion for 2027.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = DayFormColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = DayFormColors.readableOn(accent)
                    )
                ) {
                    Text(
                        text = "Get Started",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "100% OFFLINE • PRIVATE LOCAL JOURNAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = DayFormColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun EditorialSplashArtwork(
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Pale lavender pill frame
        drawRoundRect(
            color = DayFormColors.PaleLavender,
            topLeft = Offset(w * 0.08f, h * 0.06f),
            size = Size(w * 0.84f, h * 0.88f),
            cornerRadius = CornerRadius(w * 0.42f, w * 0.42f)
        )
        // Mustard sun disc
        drawCircle(
            color = DayFormColors.MustardYellow,
            radius = w * 0.25f,
            center = Offset(w * 0.68f, h * 0.34f)
        )
        // Deep Burgundy geometric circle
        drawCircle(
            color = accent,
            radius = w * 0.30f,
            center = Offset(w * 0.42f, h * 0.56f)
        )
        // Teal arch
        drawRoundRect(
            color = DayFormColors.Teal.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.54f, h * 0.44f),
            size = Size(w * 0.30f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f)
        )
        // Classical sculpted column / bust silhouette in warm ivory
        val bustPath = Path().apply {
            moveTo(w * 0.28f, h * 0.86f)
            lineTo(w * 0.32f, h * 0.66f)
            quadraticTo(w * 0.36f, h * 0.60f, w * 0.38f, h * 0.53f)
            quadraticTo(w * 0.35f, h * 0.42f, w * 0.41f, h * 0.30f)
            quadraticTo(w * 0.48f, h * 0.22f, w * 0.55f, h * 0.30f)
            quadraticTo(w * 0.60f, h * 0.38f, w * 0.56f, h * 0.50f)
            quadraticTo(w * 0.54f, h * 0.58f, w * 0.60f, h * 0.66f)
            lineTo(w * 0.63f, h * 0.86f)
            close()
        }
        drawPath(bustPath, color = DayFormColors.WarmIvory)
        drawPath(
            bustPath,
            color = DayFormColors.TextPrimary,
            style = Stroke(width = 2.dp.toPx())
        )
        // Editorial orbit line
        drawArc(
            color = DayFormColors.BurntOrange,
            startAngle = 15f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(w * 0.10f, h * 0.14f),
            size = Size(w * 0.80f, h * 0.72f),
            style = Stroke(width = 2.2.dp.toPx())
        )
        // Sparkle star
        val sx = w * 0.78f
        val sy = h * 0.18f
        val sr = w * 0.08f
        val sparkle = Path().apply {
            moveTo(sx, sy - sr)
            quadraticTo(sx, sy, sx + sr, sy)
            quadraticTo(sx, sy, sx, sy + sr)
            quadraticTo(sx, sy, sx - sr, sy)
            quadraticTo(sx, sy, sx, sy - sr)
            close()
        }
        drawPath(sparkle, color = accent)
    }
}

private data class OnboardingPage(
    val issueLabel: String,
    val title: String,
    val description: String,
    val accent: Color,
    val surface: Color,
    val secondary: Color
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                issueLabel = "CHAPTER 01 • HABITS",
                title = "Build habits\nthat stick",
                description = "Design positive and negative habits with flexible daily, weekly, monthly, or custom intervals and honest streak tracking.",
                accent = DayFormColors.ForestGreen,
                surface = DayFormColors.PaleMint,
                secondary = DayFormColors.MustardYellow
            ),
            OnboardingPage(
                issueLabel = "CHAPTER 02 • TASKS",
                title = "Organise tasks\nwith clarity",
                description = "Break goals into subtasks, prioritise with colour-coded urgency, schedule recurring work, and stay ahead of deadlines.",
                accent = DayFormColors.DeepBurgundy,
                surface = DayFormColors.LightRose,
                secondary = DayFormColors.DustyRose
            ),
            OnboardingPage(
                issueLabel = "CHAPTER 03 • ACADEMICS",
                title = "Track VIT classes,\nsyllabus & dates",
                description = "View your daily timetable, important semester dates, module-by-module syllabus progress, and internal marks.",
                accent = DayFormColors.BurntOrange,
                surface = DayFormColors.SoftPeach,
                secondary = DayFormColors.Teal
            ),
            OnboardingPage(
                issueLabel = "CHAPTER 04 • ANALYTICS",
                title = "Track progress\nwith honesty",
                description = "Explore genuine heatmaps, weekly charts, and consistency metrics built strictly from your recorded days.",
                accent = DayFormColors.CobaltBlue,
                surface = DayFormColors.SoftBlue,
                secondary = DayFormColors.Lavender
            ),
            OnboardingPage(
                issueLabel = "CHAPTER 05 • 2027",
                title = "Shape your 2027\nfrom Day 01",
                description = "Begin your 2027 editorial journal on January 1 with offline reminders, timetable import, and a Year in Review.",
                accent = DayFormColors.Teal,
                surface = DayFormColors.SoftYellow,
                secondary = DayFormColors.DeepBurgundy
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pages[pagerState.currentPage]

    EditorialBackdrop(
        topAccent = currentPage.accent,
        secondaryAccent = currentPage.secondary,
        tertiaryAccent = DayFormColors.Lavender
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REDEMPTION",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFamily,
                        letterSpacing = 1.5.sp
                    ),
                    color = DayFormColors.DeepBurgundy
                )
                TextButton(onClick = onFinish) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = DayFormColors.TextSecondary
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                val page = pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    EditorialCard(
                        containerColor = page.surface,
                        borderColor = page.accent.copy(alpha = 0.45f),
                        accentStripeColor = page.accent,
                        shadowTint = page.accent,
                        contentPadding = PaddingValues(24.dp)
                    ) {
                        Text(
                            text = page.issueLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = page.accent
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OnboardingPageGraphic(
                                index = index,
                                accent = page.accent,
                                secondary = page.secondary,
                                modifier = Modifier.size(165.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = page.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = DayFormColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = page.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = DayFormColors.TextSecondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pages.forEachIndexed { idx, p ->
                        val selected = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (selected) 26.dp else 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (selected) currentPage.accent else DayFormColors.Hairline)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (pagerState.currentPage < pages.lastIndex) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onFinish()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = currentPage.accent,
                        contentColor = DayFormColors.readableOn(currentPage.accent)
                    ),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = if (pagerState.currentPage == pages.lastIndex) "Begin 2027" else "Continue",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageGraphic(
    index: Int,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (index) {
            0 -> {
                // Stacked colourful habit bars + check disc
                drawRoundRect(
                    color = DayFormColors.WarmIvory,
                    topLeft = Offset(w * 0.08f, h * 0.14f),
                    size = Size(w * 0.84f, h * 0.20f),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(w * 0.08f, h * 0.41f),
                    size = Size(w * 0.68f, h * 0.20f),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.08f, h * 0.68f),
                    size = Size(w * 0.84f, h * 0.20f),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
                drawCircle(
                    color = DayFormColors.WarmIvory,
                    radius = w * 0.12f,
                    center = Offset(w * 0.80f, h * 0.51f)
                )
            }
            1 -> {
                // Layered editorial task cards
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(w * 0.18f, h * 0.08f),
                    size = Size(w * 0.68f, h * 0.72f),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
                drawRoundRect(
                    color = DayFormColors.WarmIvory,
                    topLeft = Offset(w * 0.10f, h * 0.18f),
                    size = Size(w * 0.72f, h * 0.72f),
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
                drawCircle(
                    color = accent,
                    radius = w * 0.14f,
                    center = Offset(w * 0.26f, h * 0.38f)
                )
                drawRoundRect(
                    color = DayFormColors.MustardYellow,
                    topLeft = Offset(w * 0.44f, h * 0.33f),
                    size = Size(w * 0.30f, h * 0.10f),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                drawRoundRect(
                    color = DayFormColors.Hairline,
                    topLeft = Offset(w * 0.20f, h * 0.58f),
                    size = Size(w * 0.52f, h * 0.08f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }
            2 -> {
                // Sunrise arch & timer dial
                drawArc(
                    color = accent,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.12f, h * 0.18f),
                    size = Size(w * 0.76f, h * 0.76f)
                )
                drawCircle(
                    color = secondary,
                    radius = w * 0.20f,
                    center = Offset(w * 0.50f, h * 0.62f)
                )
                drawLine(
                    color = DayFormColors.TextPrimary,
                    start = Offset(w * 0.06f, h * 0.80f),
                    end = Offset(w * 0.94f, h * 0.80f),
                    strokeWidth = 3.dp.toPx()
                )
            }
            3 -> {
                // Magazine analytics bar chart
                val heights = listOf(0.35f, 0.58f, 0.48f, 0.78f, 0.66f)
                val colors = listOf(
                    DayFormColors.MustardYellow,
                    DayFormColors.Lavender,
                    DayFormColors.Teal,
                    accent,
                    DayFormColors.BurntOrange
                )
                heights.forEachIndexed { idx, ratio ->
                    val bw = w * 0.12f
                    val x = w * 0.10f + idx * (bw + w * 0.05f)
                    val bh = h * 0.72f * ratio
                    drawRoundRect(
                        color = colors[idx],
                        topLeft = Offset(x, h * 0.86f - bh),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(8.dp.toPx())
                    )
                }
            }
            else -> {
                // 2027 starburst & compass
                drawCircle(
                    color = accent.copy(alpha = 0.22f),
                    radius = w * 0.42f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                drawCircle(
                    color = secondary,
                    radius = w * 0.28f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                drawCircle(
                    color = DayFormColors.WarmIvory,
                    radius = w * 0.14f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
            }
        }
    }
}

@Composable
fun AppLockGateScreen(
    onVerifyPin: (String) -> Boolean
) {
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val accent = LocalDayFormTokens.current.primaryAccent

    EditorialBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = DayFormColors.SoftYellow,
                border = BorderStroke(1.5.dp, accent),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Redemption Locked",
                style = MaterialTheme.typography.headlineLarge,
                color = DayFormColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Enter your 4-digit passcode",
                style = MaterialTheme.typography.bodyMedium,
                color = DayFormColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(4) { idx ->
                    val filled = idx < entered.length
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (filled) accent else Color.Transparent)
                            .border(2.dp, accent, CircleShape)
                    )
                }
            }

            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = DayFormColors.CherryRed
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "DEL")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        row.forEach { key ->
                            if (key.isEmpty()) {
                                Spacer(modifier = Modifier.size(68.dp))
                            } else {
                                Surface(
                                    onClick = {
                                        errorMsg = null
                                        if (key == "DEL") {
                                            if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                        } else if (entered.length < 4) {
                                            val next = entered + key
                                            entered = next
                                            if (next.length == 4) {
                                                if (!onVerifyPin(next)) {
                                                    errorMsg = "Incorrect PIN. Try again."
                                                    entered = ""
                                                }
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    color = DayFormColors.PaperCream,
                                    border = BorderStroke(1.2.dp, DayFormColors.Hairline),
                                    modifier = Modifier.size(68.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.Rounded.Backspace,
                                                contentDescription = "Delete",
                                                tint = DayFormColors.TextPrimary
                                            )
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = DayFormColors.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
