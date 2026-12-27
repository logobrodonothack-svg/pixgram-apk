package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CivilCalendarSystem
import com.example.data.model.HijriCalendarConverter
import com.example.data.model.HijriCalendarDay
import com.example.data.model.HijriCalendarMode
import com.example.data.model.HijriMonthCalendar
import com.example.ui.components.IslamicMonthCalendarCard
import com.example.ui.components.IslamicYearHeroBanner
import com.example.ui.components.IslamicYearOverviewCard
import com.example.ui.theme.PixgramTheme
import kotlinx.coroutines.launch

private val HijriHeroStart = Color(0xFF0B4F4A)
private val HijriHeroEnd = Color(0xFF163557)
private val HijriHeroAccent = Color(0xFF7BE3CE)

private val WeekdayHeaders = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun HijriCalendarScreen(
    onShareText: (text: String, title: String) -> Unit,
    onBack: () -> Unit,
    initialMode: HijriCalendarMode = HijriCalendarMode.ISLAMIC_309_AH,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val palette = PixgramTheme.palette
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var calendarMode by remember { mutableStateOf(initialMode) }
    var calendarSystem by remember { mutableStateOf(CivilCalendarSystem.JULIAN) }
    var selectedMonthIndex by remember { mutableIntStateOf(0) }
    var selectedDayOfMonth by remember { mutableIntStateOf(1) }
    var showAllMonths by remember { mutableStateOf(false) }

    var selectedIslamicMonthIndex by remember { mutableIntStateOf(0) }
    var selectedIslamicDay by remember { mutableIntStateOf(1) }
    var showAllIslamicMonths by remember { mutableStateOf(false) }

    val months = remember(calendarSystem) {
        HijriCalendarConverter.buildRequested0921To0922Months(calendarSystem)
    }
    val safeMonthIndex = selectedMonthIndex.coerceIn(0, months.lastIndex)
    val activeMonth = months[safeMonthIndex]
    val activeDay = remember(activeMonth, selectedDayOfMonth) {
        activeMonth.days.getOrElse(selectedDayOfMonth - 1) { activeMonth.firstDay }
    }

    val islamicYear309 = remember(calendarSystem) {
        HijriCalendarConverter.buildHijriYearCalendar(309, calendarSystem)
    }
    val safeIslamicMonthIndex = selectedIslamicMonthIndex.coerceIn(0, islamicYear309.months.lastIndex)
    val activeIslamicMonth = islamicYear309.months[safeIslamicMonthIndex]
    val activeIslamicDay = remember(activeIslamicMonth, selectedIslamicDay) {
        activeIslamicMonth.days.getOrElse(selectedIslamicDay - 1) { activeIslamicMonth.firstDay }
    }

    val copiedNotice = stringResource(R.string.hijri_calendar_copied_notice)
    val copyToClipboard: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Hijri Date", text))
        Toast.makeText(context, copiedNotice, Toast.LENGTH_SHORT).show()
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = palette.canvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("hijri_calendar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.ink
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.hijri_calendar_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.hijri_calendar_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedInk
                    )
                }
                IconButton(
                    onClick = {
                        val report = if (calendarMode == HijriCalendarMode.ISLAMIC_309_AH) {
                            islamicYear309.formatShareReport()
                        } else {
                            HijriCalendarConverter.formatFullReport(calendarSystem)
                        }
                        copyToClipboard(report)
                    },
                    modifier = Modifier.testTag("hijri_calendar_copy_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.ai_copy_action),
                        tint = palette.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = {
                        val report = if (calendarMode == HijriCalendarMode.ISLAMIC_309_AH) {
                            islamicYear309.formatShareReport()
                        } else {
                            HijriCalendarConverter.formatFullReport(calendarSystem)
                        }
                        onShareText(
                            report,
                            context.getString(R.string.hijri_calendar_title)
                        )
                    },
                    modifier = Modifier.testTag("hijri_calendar_share_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.web_share_link_action),
                        tint = palette.ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("hijri_calendar_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "hijri_mode_switcher") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = calendarMode == HijriCalendarMode.ISLAMIC_309_AH,
                            onClick = { calendarMode = HijriCalendarMode.ISLAMIC_309_AH },
                            label = { Text(stringResource(R.string.hijri_calendar_mode_309_ah)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HijriHeroStart,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hijri_mode_309_ah_chip")
                        )
                        FilterChip(
                            selected = calendarMode == HijriCalendarMode.CIVIL_0921_0922,
                            onClick = { calendarMode = HijriCalendarMode.CIVIL_0921_0922 },
                            label = { Text(stringResource(R.string.hijri_calendar_mode_civil)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HijriHeroStart,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hijri_mode_civil_chip")
                        )
                    }
                }

                if (calendarMode == HijriCalendarMode.ISLAMIC_309_AH) {
                    item(key = "islamic_309_hero") {
                        IslamicYearHeroBanner(
                            yearCalendar = islamicYear309,
                            activeDay = activeIslamicDay,
                            selectedSystem = calendarSystem,
                            onSelectSystem = { system -> calendarSystem = system }
                        )
                    }

                    item(key = "islamic_309_overview") {
                        IslamicYearOverviewCard(
                            months = islamicYear309.months,
                            selectedMonthIndex = safeIslamicMonthIndex,
                            onSelectMonth = { idx ->
                                selectedIslamicMonthIndex = idx
                                selectedIslamicDay = 1
                                if (showAllIslamicMonths) {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(index = 5 + idx)
                                    }
                                }
                            }
                        )
                    }

                    item(key = "islamic_309_view_toggle") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = !showAllIslamicMonths,
                                onClick = { showAllIslamicMonths = false },
                                label = { Text(stringResource(R.string.hijri_calendar_view_single_month)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HijriHeroStart,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("islamic_309_single_month_chip")
                            )
                            FilterChip(
                                selected = showAllIslamicMonths,
                                onClick = { showAllIslamicMonths = true },
                                label = { Text(stringResource(R.string.hijri_calendar_view_all_12_months)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HijriHeroStart,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("islamic_309_all_months_chip")
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = calendarSystem.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.mutedInk
                            )
                        }
                    }

                    item(key = "islamic_309_month_chips") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(
                                islamicYear309.months,
                                key = { _, m -> "ah309_${m.hijriMonthOneBased}" }
                            ) { index, month ->
                                val isSelected = index == safeIslamicMonthIndex
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) HijriHeroStart else palette.surfaceElevated,
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (isSelected) HijriHeroAccent.copy(alpha = 0.8f) else palette.hairline
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            selectedIslamicMonthIndex = index
                                            selectedIslamicDay = 1
                                            if (showAllIslamicMonths) {
                                                coroutineScope.launch {
                                                    listState.animateScrollToItem(index = 5 + index)
                                                }
                                            }
                                        }
                                        .testTag("islamic_309_month_chip_${month.hijriMonthOneBased}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "${month.hijriMonthOneBased}. ${month.chipLabel}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) Color.White else palette.ink
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showAllIslamicMonths) {
                        itemsIndexed(
                            islamicYear309.months,
                            key = { _, m -> "cal309_${m.hijriMonthOneBased}_${m.calendarSystem.name}" }
                        ) { index, month ->
                            IslamicMonthCalendarCard(
                                month = month,
                                selectedHijriDay = if (index == safeIslamicMonthIndex) selectedIslamicDay else null,
                                showNavigation = false,
                                onPrevMonth = {},
                                onNextMonth = {},
                                onDaySelected = { day ->
                                    selectedIslamicMonthIndex = index
                                    selectedIslamicDay = day.hijriDate.day
                                },
                                onCopySummary = { copyToClipboard(month.formatShareSummary()) },
                                onShareSummary = {
                                    onShareText(month.formatShareSummary(), month.title)
                                }
                            )
                        }
                    } else {
                        item(key = "islamic_309_active_month_calendar") {
                            IslamicMonthCalendarCard(
                                month = activeIslamicMonth,
                                selectedHijriDay = selectedIslamicDay,
                                showNavigation = true,
                                canGoPrev = safeIslamicMonthIndex > 0,
                                canGoNext = safeIslamicMonthIndex < islamicYear309.months.lastIndex,
                                onPrevMonth = {
                                    if (safeIslamicMonthIndex > 0) {
                                        selectedIslamicMonthIndex = safeIslamicMonthIndex - 1
                                        selectedIslamicDay = 1
                                    }
                                },
                                onNextMonth = {
                                    if (safeIslamicMonthIndex < islamicYear309.months.lastIndex) {
                                        selectedIslamicMonthIndex = safeIslamicMonthIndex + 1
                                        selectedIslamicDay = 1
                                    }
                                },
                                onDaySelected = { day ->
                                    selectedIslamicDay = day.hijriDate.day
                                },
                                onCopySummary = { copyToClipboard(activeIslamicMonth.formatShareSummary()) },
                                onShareSummary = {
                                    onShareText(activeIslamicMonth.formatShareSummary(), activeIslamicMonth.title)
                                }
                            )
                        }

                        item(key = "islamic_309_selected_day_detail") {
                            HijriSelectedDayCard(
                                day = activeIslamicDay,
                                calendarSystem = calendarSystem,
                                onCopy = {
                                    copyToClipboard(
                                        "${activeIslamicDay.hijriDate.formatFull()} = ${activeIslamicDay.formatCivilShort()} (${activeIslamicDay.weekdayName})"
                                    )
                                },
                                onShare = {
                                    onShareText(
                                        "${activeIslamicDay.hijriDate.formatFull()}\n" +
                                            "${activeIslamicDay.hijriDate.formatArabicSubtitle()} • ${activeIslamicDay.weekdayName}\n" +
                                            "${calendarSystem.label}: ${activeIslamicDay.formatCivilFull()}" +
                                            (activeIslamicDay.occasionLabel?.let { "\nOccasion: $it" } ?: ""),
                                        activeIslamicDay.hijriDate.formatFull()
                                    )
                                }
                            )
                        }
                    }
                } else {
                item(key = "hijri_hero_banner") {
                    HijriHeroBanner(
                        selectedSystem = calendarSystem,
                        onSelectSystem = { system -> calendarSystem = system },
                        activeDay = activeDay
                    )
                }

                item(key = "hijri_quick_reference") {
                    HijriQuickDatesCard(
                        months = months,
                        selectedMonthIndex = safeMonthIndex,
                        onSelectMonth = { idx ->
                            selectedMonthIndex = idx
                            selectedDayOfMonth = 1
                            if (showAllMonths) {
                                coroutineScope.launch {
                                    // Scroll directly to the selected calendar card in All 8 Months mode
                                    listState.animateScrollToItem(index = 5 + idx)
                                }
                            }
                        }
                    )
                }

                item(key = "hijri_view_mode_toggle") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !showAllMonths,
                            onClick = { showAllMonths = false },
                            label = { Text(stringResource(R.string.hijri_calendar_view_single_month)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HijriHeroStart,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hijri_view_single_month_chip")
                        )
                        FilterChip(
                            selected = showAllMonths,
                            onClick = { showAllMonths = true },
                            label = { Text(stringResource(R.string.hijri_calendar_view_all_months)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HijriHeroStart,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("hijri_view_all_months_chip")
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = calendarSystem.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.mutedInk
                        )
                    }
                }

                item(key = "hijri_month_chips") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(months, key = { _, m -> "${m.civilYear}-${m.civilMonthOneBased}" }) { index, month ->
                            val isSelected = index == safeMonthIndex
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) HijriHeroStart else palette.surfaceElevated,
                                border = BorderStroke(
                                    0.75.dp,
                                    if (isSelected) HijriHeroAccent.copy(alpha = 0.8f) else palette.hairline
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        selectedMonthIndex = index
                                        selectedDayOfMonth = 1
                                        if (showAllMonths) {
                                            coroutineScope.launch {
                                                listState.animateScrollToItem(index = 5 + index)
                                            }
                                        }
                                    }
                                    .testTag("hijri_month_chip_${month.civilYear}_${month.civilMonthOneBased}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = month.chipLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) Color.White else palette.ink
                                    )
                                }
                            }
                        }
                    }
                }

                if (showAllMonths) {
                    itemsIndexed(
                        months,
                        key = { _, m -> "cal_${m.civilYear}_${m.civilMonthOneBased}_${m.calendarSystem.name}" }
                    ) { index, month ->
                        HijriMonthCalendarCard(
                            month = month,
                            selectedDayNumber = if (index == safeMonthIndex) selectedDayOfMonth else null,
                            showNavigation = false,
                            onPrevMonth = {},
                            onNextMonth = {},
                            onDaySelected = { day ->
                                selectedMonthIndex = index
                                selectedDayOfMonth = day.civilDay
                            },
                            onCopySummary = { copyToClipboard(month.formatShareSummary()) },
                            onShareSummary = {
                                onShareText(month.formatShareSummary(), month.title)
                            }
                        )
                    }
                } else {
                    item(key = "hijri_active_month_calendar") {
                        HijriMonthCalendarCard(
                            month = activeMonth,
                            selectedDayNumber = selectedDayOfMonth,
                            showNavigation = true,
                            canGoPrev = safeMonthIndex > 0,
                            canGoNext = safeMonthIndex < months.lastIndex,
                            onPrevMonth = {
                                if (safeMonthIndex > 0) {
                                    selectedMonthIndex = safeMonthIndex - 1
                                    selectedDayOfMonth = 1
                                }
                            },
                            onNextMonth = {
                                if (safeMonthIndex < months.lastIndex) {
                                    selectedMonthIndex = safeMonthIndex + 1
                                    selectedDayOfMonth = 1
                                }
                            },
                            onDaySelected = { day ->
                                selectedDayOfMonth = day.civilDay
                            },
                            onCopySummary = { copyToClipboard(activeMonth.formatShareSummary()) },
                            onShareSummary = {
                                onShareText(activeMonth.formatShareSummary(), activeMonth.title)
                            }
                        )
                    }

                    item(key = "hijri_selected_day_detail") {
                        HijriSelectedDayCard(
                            day = activeDay,
                            calendarSystem = calendarSystem,
                            onCopy = {
                                copyToClipboard(
                                    "${activeDay.formatCivilShort()} = ${activeDay.hijriDate.formatFull()} (${activeDay.weekdayName})"
                                )
                            },
                            onShare = {
                                onShareText(
                                    "${activeDay.formatCivilFull()} (${calendarSystem.label})\n" +
                                        "Hijri date: ${activeDay.hijriDate.formatFull()}\n" +
                                        "${activeDay.hijriDate.formatArabicSubtitle()} • ${activeDay.weekdayName}" +
                                        (activeDay.occasionLabel?.let { "\nOccasion: $it" } ?: ""),
                                    activeDay.formatCivilShort()
                                )
                            }
                        )
                    }
                }
                }

                item(key = "hijri_bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun HijriHeroBanner(
    selectedSystem: CivilCalendarSystem,
    onSelectSystem: (CivilCalendarSystem) -> Unit,
    activeDay: HijriCalendarDay
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, HijriHeroAccent.copy(alpha = 0.45f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .testTag("hijri_hero_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(HijriHeroStart, HijriHeroEnd)))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🌙", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = activeDay.formatCivilShort(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = HijriHeroAccent
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.30f)
                ) {
                    Text(
                        text = activeDay.weekdayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.90f),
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
                    text = activeDay.hijriDate.formatArabicSubtitle(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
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
                            if (selected) HijriHeroAccent else Color.White.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectSystem(system) }
                            .testTag("hijri_system_${system.name.lowercase()}")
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
                                color = if (selected) HijriHeroStart else Color.White,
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
private fun HijriQuickDatesCard(
    months: List<HijriMonthCalendar>,
    selectedMonthIndex: Int,
    onSelectMonth: (Int) -> Unit
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_quick_dates_card")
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
                    tint = HijriHeroStart,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.hijri_calendar_quick_dates_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
            }
            Text(
                text = stringResource(R.string.hijri_calendar_quick_dates_hint),
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedInk
            )

            months.forEachIndexed { index, month ->
                val day = month.firstDay
                val isSelected = index == selectedMonthIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) HijriHeroStart.copy(alpha = 0.12f) else Color.Transparent
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.5.dp,
                            color = if (isSelected) HijriHeroStart.copy(alpha = 0.55f) else palette.hairline,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectMonth(index) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("hijri_quick_row_${month.civilYear}_${month.civilMonthOneBased}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(96.dp)) {
                        Text(
                            text = day.formatCivilShort(),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                        Text(
                            text = day.weekdayShort,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = day.hijriDate.formatFull(),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (isSelected) HijriHeroStart else palette.ink
                        )
                        val sub = day.occasionLabel?.let { "$it • ${day.hijriDate.monthArabicName}" }
                            ?: day.hijriDate.monthArabicName
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (day.occasionLabel != null) HijriHeroStart else palette.mutedInk,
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
private fun HijriMonthCalendarCard(
    month: HijriMonthCalendar,
    selectedDayNumber: Int?,
    showNavigation: Boolean,
    canGoPrev: Boolean = true,
    canGoNext: Boolean = true,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDaySelected: (HijriCalendarDay) -> Unit,
    onCopySummary: () -> Unit,
    onShareSummary: () -> Unit
) {
    val palette = PixgramTheme.palette
    val totalSlots = month.leadingEmptyCells + month.days.size
    val rowCount = (totalSlots + 6) / 7

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_calendar_card_${month.civilYear}_${month.civilMonthOneBased}")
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
                        modifier = Modifier.testTag("hijri_prev_month_button")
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
                        text = month.hijriSpanLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = HijriHeroStart
                    )
                }
                if (showNavigation) {
                    IconButton(
                        onClick = onNextMonth,
                        enabled = canGoNext,
                        modifier = Modifier.testTag("hijri_next_month_button")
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
                        modifier = Modifier.testTag("hijri_share_month_${month.civilYear}_${month.civilMonthOneBased}")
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

            // Weekday row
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

            // Grid rows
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
                                val isSelected = selectedDayNumber == day.civilDay
                                val bgColor = when {
                                    isSelected -> HijriHeroStart
                                    day.isHijriMonthStart -> HijriHeroAccent.copy(alpha = 0.25f)
                                    day.occasionLabel != null -> palette.actionBlue.copy(alpha = 0.14f)
                                    else -> palette.canvas
                                }
                                val borderColor = when {
                                    isSelected -> HijriHeroAccent
                                    day.isHijriMonthStart -> HijriHeroStart.copy(alpha = 0.65f)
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
                                            text = day.civilDay.toString(),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (isSelected) Color.White else palette.ink
                                        )
                                        Text(
                                            text = if (day.isHijriMonthStart) {
                                                "${day.hijriDate.day} ${day.hijriDate.monthShortName.take(3)}"
                                            } else {
                                                day.hijriDate.day.toString()
                                            },
                                            fontSize = 9.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = if (day.isHijriMonthStart) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                isSelected -> HijriHeroAccent
                                                day.isHijriMonthStart -> HijriHeroStart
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

            // Legend + quick actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LegendDot(
                    color = HijriHeroAccent.copy(alpha = 0.55f),
                    label = stringResource(R.string.hijri_calendar_legend_month_start)
                )
                LegendDot(
                    color = palette.actionBlue.copy(alpha = 0.45f),
                    label = stringResource(R.string.hijri_calendar_legend_occasion)
                )
            }

            val occasions = month.days.filter { it.occasionLabel != null }
            if (occasions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    occasions.forEach { occDay ->
                        Text(
                            text = "• ${occDay.formatCivilShort()}: ${occDay.occasionLabel} (${occDay.hijriDate.formatFull()})",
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
private fun LegendDot(color: Color, label: String) {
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

@Composable
private fun HijriSelectedDayCard(
    day: HijriCalendarDay,
    calendarSystem: CivilCalendarSystem,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, HijriHeroStart.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_selected_day_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = HijriHeroStart,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${day.weekdayName}, ${day.formatCivilFull()}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                    Text(
                        text = calendarSystem.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedInk
                    )
                }
            }
            Text(
                text = day.hijriDate.formatFull(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = HijriHeroStart
            )
            Text(
                text = "${day.hijriDate.formatArabicSubtitle()} • JDN ${day.julianDayNumber}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk
            )
            if (day.occasionLabel != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.actionBlue.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = day.occasionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.actionBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("hijri_selected_copy_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.actionBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(R.string.ai_copy_action), color = palette.actionBlue)
                }
                TextButton(
                    onClick = onShare,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("hijri_selected_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.actionBlue
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = stringResource(R.string.web_share_link_action), color = palette.actionBlue)
                }
            }
        }
    }
}
