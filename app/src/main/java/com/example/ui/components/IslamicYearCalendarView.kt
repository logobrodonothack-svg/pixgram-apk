package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CivilCalendarSystem
import com.example.data.model.HijriCalendarDay
import com.example.data.model.HijriYearCalendar
import com.example.data.model.HijriYearMonthCalendar
import com.example.ui.theme.PixgramTheme

private val IslamicHeroStart = Color(0xFF0B4F4A)
private val IslamicHeroEnd = Color(0xFF163557)
private val IslamicHeroAccent = Color(0xFF7BE3CE)
private val WeekdayHeaders = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun IslamicYearHeroBanner(
    yearCalendar: HijriYearCalendar,
    activeDay: HijriCalendarDay,
    selectedSystem: CivilCalendarSystem,
    onSelectSystem: (CivilCalendarSystem) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, IslamicHeroAccent.copy(alpha = 0.45f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("islamic_309_hero_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(IslamicHeroStart, IslamicHeroEnd)))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🌙", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = yearCalendar.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = IslamicHeroAccent
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.30f)
                ) {
                    Text(
                        text = stringResource(
                            if (yearCalendar.isLeapYear) {
                                R.string.hijri_309_year_badge_leap
                            } else {
                                R.string.hijri_309_year_badge_common
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = activeDay.hijriDate.formatFull(),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Text(
                    text = "${activeDay.hijriDate.formatArabicSubtitle()} • ${activeDay.weekdayName}, ${activeDay.formatCivilShort()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
                Text(
                    text = yearCalendar.civilSpanLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = IslamicHeroAccent.copy(alpha = 0.9f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CivilCalendarSystem.entries.forEach { system ->
                    val selected = system == selectedSystem
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(
                            0.75.dp,
                            if (selected) IslamicHeroAccent else Color.White.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectSystem(system) }
                            .testTag("islamic_309_system_${system.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = system.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) IslamicHeroStart else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(
                    if (selectedSystem == CivilCalendarSystem.JULIAN) {
                        R.string.hijri_calendar_system_note_julian
                    } else {
                        R.string.hijri_calendar_system_note_gregorian
                    }
                ),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
fun IslamicYearOverviewCard(
    months: List<HijriYearMonthCalendar>,
    selectedMonthIndex: Int,
    onSelectMonth: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("islamic_309_overview_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Event,
                    contentDescription = null,
                    tint = IslamicHeroStart,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.hijri_309_overview_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
            }
            Text(
                text = stringResource(R.string.hijri_309_overview_hint),
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedInk
            )

            months.forEachIndexed { index, month ->
                val isSelected = index == selectedMonthIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) IslamicHeroStart.copy(alpha = 0.12f) else Color.Transparent
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.5.dp,
                            color = if (isSelected) IslamicHeroStart.copy(alpha = 0.55f) else palette.hairline,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectMonth(index) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("islamic_309_month_row_${month.hijriMonthOneBased}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) IslamicHeroStart else IslamicHeroStart.copy(alpha = 0.12f)
                            )
                    ) {
                        Text(
                            text = month.hijriMonthOneBased.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) Color.White else IslamicHeroStart
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${month.meta.englishName} (${month.meta.arabicName})",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSelected) IslamicHeroStart else palette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${month.civilSpanLabel} • ${month.lengthDays} days",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = palette.mutedInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun IslamicMonthCalendarCard(
    month: HijriYearMonthCalendar,
    selectedHijriDay: Int?,
    showNavigation: Boolean,
    canGoPrev: Boolean = true,
    canGoNext: Boolean = true,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDaySelected: (HijriCalendarDay) -> Unit,
    onCopySummary: () -> Unit,
    onShareSummary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val totalSlots = month.leadingEmptyCells + month.days.size
    val rowCount = (totalSlots + 6) / 7

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = modifier
            .fillMaxWidth()
            .testTag("islamic_309_calendar_card_${month.hijriMonthOneBased}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showNavigation) {
                    IconButton(
                        onClick = onPrevMonth,
                        enabled = canGoPrev,
                        modifier = Modifier.testTag("islamic_309_prev_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.hijri_calendar_prev_month),
                            tint = if (canGoPrev) palette.ink else palette.mutedInk.copy(alpha = 0.35f)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = if (showNavigation) Alignment.CenterHorizontally else Alignment.Start
                ) {
                    Text(
                        text = month.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                    Text(
                        text = "${month.arabicTitle} • ${month.civilSpanLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IslamicHeroStart
                    )
                }
                if (showNavigation) {
                    IconButton(
                        onClick = onNextMonth,
                        enabled = canGoNext,
                        modifier = Modifier.testTag("islamic_309_next_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.hijri_calendar_next_month),
                            tint = if (canGoNext) palette.ink else palette.mutedInk.copy(alpha = 0.35f)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onShareSummary,
                        modifier = Modifier.testTag("islamic_309_share_month_${month.hijriMonthOneBased}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.web_share_link_action),
                            tint = palette.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                WeekdayHeaders.forEach { dayName ->
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.mutedInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in 0 until rowCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayIndex = cellIndex - month.leadingEmptyCells
                            if (dayIndex in month.days.indices) {
                                val day = month.days[dayIndex]
                                val isSelected = selectedHijriDay == day.hijriDate.day
                                val isCivilMonthStart = day.civilDay == 1
                                val bgColor = when {
                                    isSelected -> IslamicHeroStart
                                    isCivilMonthStart -> IslamicHeroAccent.copy(alpha = 0.25f)
                                    day.occasionLabel != null -> palette.actionBlue.copy(alpha = 0.14f)
                                    else -> palette.canvas
                                }
                                val borderColor = when {
                                    isSelected -> IslamicHeroAccent
                                    isCivilMonthStart -> IslamicHeroStart.copy(alpha = 0.65f)
                                    day.occasionLabel != null -> palette.actionBlue.copy(alpha = 0.55f)
                                    else -> palette.hairline.copy(alpha = 0.6f)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bgColor)
                                        .border(0.75.dp, borderColor, RoundedCornerShape(8.dp))
                                        .clickable { onDaySelected(day) }
                                        .padding(vertical = 4.dp, horizontal = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = day.hijriDate.day.toString(),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (isSelected) Color.White else palette.ink
                                        )
                                        val civilLabel = if (isCivilMonthStart || day.hijriDate.day == 1) {
                                            "${day.civilDay} ${shortCivilMonth(day.civilMonthOneBased)}"
                                        } else {
                                            day.civilDay.toString()
                                        }
                                        Text(
                                            text = civilLabel,
                                            fontSize = 9.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = if (isCivilMonthStart) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                isSelected -> IslamicHeroAccent
                                                isCivilMonthStart -> IslamicHeroStart
                                                day.occasionLabel != null -> palette.actionBlue
                                                else -> palette.mutedInk
                                            },
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SmallLegendDot(
                    color = IslamicHeroAccent.copy(alpha = 0.55f),
                    label = stringResource(R.string.hijri_calendar_legend_civil_start)
                )
                SmallLegendDot(
                    color = palette.actionBlue.copy(alpha = 0.45f),
                    label = stringResource(R.string.hijri_calendar_legend_occasion)
                )
            }

            val occasions = month.days.filter { it.occasionLabel != null }
            if (occasions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    occasions.forEach { occDay ->
                        Text(
                            text = "• ${occDay.hijriDate.formatFull()}: ${occDay.occasionLabel} (${occDay.formatCivilShort()})",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.ink
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onCopySummary,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.actionBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.ai_copy_action),
                        color = palette.actionBlue
                    )
                }
                TextButton(
                    onClick = onShareSummary,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.actionBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.web_share_link_action),
                        color = palette.actionBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallLegendDot(color: Color, label: String) {
    val palette = PixgramTheme.palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.mutedInk
        )
    }
}

private fun shortCivilMonth(monthOneBased: Int): String = when (monthOneBased) {
    1 -> "Jan"
    2 -> "Feb"
    3 -> "Mar"
    4 -> "Apr"
    5 -> "May"
    6 -> "Jun"
    7 -> "Jul"
    8 -> "Aug"
    9 -> "Sep"
    10 -> "Oct"
    11 -> "Nov"
    12 -> "Dec"
    else -> ""
}
