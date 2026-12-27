package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.HolidayCountdownKind
import com.example.data.model.HolidayCountdownState
import com.example.data.model.computeAllHolidayCountdowns
import com.example.ui.theme.PixgramTheme
import kotlinx.coroutines.delay
import java.util.Locale

private data class HolidayVisualPalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val accent: Color
)

private fun paletteForHoliday(kind: HolidayCountdownKind): HolidayVisualPalette = when (kind) {
    HolidayCountdownKind.CHRISTMAS -> HolidayVisualPalette(
        gradientStart = Color(0xFF0F4C2E),
        gradientEnd = Color(0xFF8C1D24),
        accent = Color(0xFFFFD56B)
    )
    HolidayCountdownKind.NEW_YEAR -> HolidayVisualPalette(
        gradientStart = Color(0xFF141E46),
        gradientEnd = Color(0xFF43306E),
        accent = Color(0xFFF6C453)
    )
    HolidayCountdownKind.CHINESE_NEW_YEAR -> HolidayVisualPalette(
        gradientStart = Color(0xFF8B1414),
        gradientEnd = Color(0xFFC45C12),
        accent = Color(0xFFFFDF73)
    )
    HolidayCountdownKind.ISLAMIC_NEW_YEAR -> HolidayVisualPalette(
        gradientStart = Color(0xFF0B4F4A),
        gradientEnd = Color(0xFF163557),
        accent = Color(0xFF7BE3CE)
    )
}

private fun tagKeyForHoliday(kind: HolidayCountdownKind): String = when (kind) {
    HolidayCountdownKind.CHRISTMAS -> "christmas"
    HolidayCountdownKind.NEW_YEAR -> "new_year"
    HolidayCountdownKind.CHINESE_NEW_YEAR -> "chinese_new_year"
    HolidayCountdownKind.ISLAMIC_NEW_YEAR -> "islamic_new_year"
}

@Composable
fun HolidayCountdownsHomeCard(
    onOpenCountdowns: (HolidayCountdownKind?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val countdowns = remember(nowMillis) {
        computeAllHolidayCountdowns(nowMillis = nowMillis)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.9.dp, palette.hairline),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("holiday_countdowns_home_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenCountdowns(null) }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("holiday_countdowns_open_sheet_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.actionBlue.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = stringResource(R.string.holiday_countdowns_title),
                        tint = palette.actionBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.holiday_countdowns_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                    Text(
                        text = stringResource(R.string.holiday_countdowns_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.mutedInk
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                countdowns.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            HolidayMiniCountdownTile(
                                item = item,
                                onClick = { onOpenCountdowns(item.kind) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidayMiniCountdownTile(
    item: HolidayCountdownState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = paletteForHoliday(item.kind)
    val shortTitle = when (item.kind) {
        HolidayCountdownKind.CHRISTMAS -> stringResource(R.string.christmas_countdown_title)
        HolidayCountdownKind.NEW_YEAR -> stringResource(R.string.new_year_countdown_title)
        HolidayCountdownKind.CHINESE_NEW_YEAR -> stringResource(R.string.chinese_new_year_countdown_title)
        HolidayCountdownKind.ISLAMIC_NEW_YEAR -> stringResource(R.string.islamic_new_year_countdown_title)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.75.dp, visual.accent.copy(alpha = 0.45f)),
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("holiday_mini_tile_${tagKeyForHoliday(item.kind)}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(visual.gradientStart, visual.gradientEnd)
                    )
                )
                .padding(horizontal = 11.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(text = item.emoji, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = shortTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (item.isToday) {
                        stringResource(R.string.holiday_countdown_today_badge)
                    } else {
                        String.format(
                            Locale.US,
                            "%dd %02dh %02dm %02ds",
                            item.days,
                            item.hours,
                            item.minutes,
                            item.seconds
                        )
                    },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = visual.accent,
                    maxLines = 1
                )
                Text(
                    text = item.targetDateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayCountdownsSheet(
    focusedKind: HolidayCountdownKind? = null,
    isSignedIn: Boolean,
    onShareToStory: (HolidayCountdownState) -> Unit,
    onShareCountdown: (HolidayCountdownState) -> Unit,
    onOpenHijriCalendar: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = PixgramTheme.palette
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val orderedCountdowns = remember(nowMillis, focusedKind) {
        val all = computeAllHolidayCountdowns(nowMillis = nowMillis)
        if (focusedKind == null) {
            all
        } else {
            val selected = all.filter { it.kind == focusedKind }
            val rest = all.filter { it.kind != focusedKind }
            selected + rest
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.canvas
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("holiday_countdowns_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "holiday_sheet_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.holiday_countdowns_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                        Text(
                            text = stringResource(R.string.holiday_countdowns_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("holiday_countdowns_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = palette.ink
                        )
                    }
                }
            }

            items(orderedCountdowns, key = { it.kind.name }) { item ->
                HolidayDetailedCountdownCard(
                    item = item,
                    isSignedIn = isSignedIn,
                    onShareToStory = { onShareToStory(item) },
                    onShareCountdown = { onShareCountdown(item) },
                    onOpenHijriCalendar = if (item.kind == HolidayCountdownKind.ISLAMIC_NEW_YEAR) {
                        onOpenHijriCalendar
                    } else null
                )
            }

            item(key = "holiday_sheet_footer_spacer") {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun HolidayDetailedCountdownCard(
    item: HolidayCountdownState,
    isSignedIn: Boolean,
    onShareToStory: () -> Unit,
    onShareCountdown: () -> Unit,
    onOpenHijriCalendar: (() -> Unit)? = null
) {
    val visual = paletteForHoliday(item.kind)
    val tagKey = tagKeyForHoliday(item.kind)

    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.55f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("holiday_card_$tagKey")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(visual.gradientStart, visual.gradientEnd)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.34f),
                    border = BorderStroke(0.75.dp, visual.accent.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "${item.emoji} ${item.badgeText}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = visual.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = item.targetDateLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Text(
                    text = item.detailLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            if (item.isToday) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.32f),
                    border = BorderStroke(1.dp, visual.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${item.emoji} ${stringResource(R.string.holiday_countdown_today_banner)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = visual.accent,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CountdownDigitBox(
                        value = item.days.toString(),
                        unitLabel = stringResource(R.string.countdown_unit_days),
                        accent = visual.accent,
                        modifier = Modifier.weight(1f)
                    )
                    CountdownDigitBox(
                        value = String.format(Locale.US, "%02d", item.hours),
                        unitLabel = stringResource(R.string.countdown_unit_hours),
                        accent = visual.accent,
                        modifier = Modifier.weight(1f)
                    )
                    CountdownDigitBox(
                        value = String.format(Locale.US, "%02d", item.minutes),
                        unitLabel = stringResource(R.string.countdown_unit_minutes),
                        accent = visual.accent,
                        modifier = Modifier.weight(1f)
                    )
                    CountdownDigitBox(
                        value = String.format(Locale.US, "%02d", item.seconds),
                        unitLabel = stringResource(R.string.countdown_unit_seconds),
                        accent = visual.accent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { item.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = visual.accent,
                    trackColor = Color.White.copy(alpha = 0.20f)
                )
                Text(
                    text = stringResource(
                        R.string.holiday_countdown_progress_label,
                        (item.progress * 100f).toInt().coerceIn(0, 100)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.80f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onShareToStory,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = visual.gradientStart
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("holiday_story_button_$tagKey")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSignedIn) {
                            stringResource(R.string.usa_anthem_add_to_your_story)
                        } else {
                            stringResource(R.string.sign_in_page_action)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onShareCountdown,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("holiday_share_button_$tagKey")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.web_share_link_action),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.web_share_link_action))
                }
            }

            if (onOpenHijriCalendar != null) {
                OutlinedButton(
                    onClick = onOpenHijriCalendar,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, visual.accent.copy(alpha = 0.75f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = visual.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("holiday_open_hijri_calendar_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.hijri_calendar_open_from_countdown),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownDigitBox(
    value: String,
    unitLabel: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.34f),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.16f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontFeatureSettings = "tnum"
                ),
                color = accent,
                maxLines = 1
            )
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 1
            )
        }
    }
}
