package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Copyright
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AccountStandingSummary
import com.example.data.model.CopyrightStrikeLevel
import com.example.data.model.CopyrightStrikeRecord
import com.example.data.model.CopyrightStrikeResolutionState
import com.example.data.model.MAX_COPYRIGHT_STRIKES
import com.example.ui.components.SuspendedAccountDialog
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.PixgramTheme
import com.example.ui.theme.StandingGreen
import com.example.ui.theme.StrikeAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountStatusScreen(
    accountLabel: String,
    standing: AccountStandingSummary,
    onSelectStrikeLevel: (Int) -> Unit,
    onSubmitCounterNotification: (strikeId: String, explanation: String) -> Unit,
    onResolveStrike: (strikeId: String) -> Unit,
    onCompleteCopyrightSchool: () -> Unit,
    onOpenAccountRecovery: (() -> Unit)? = null,
    profileHandle: String = "",
    onViewSuspendedProfilePage: (() -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val palette = PixgramTheme.palette
    val uriHandler = LocalUriHandler.current
    var disputingStrike by remember { mutableStateOf<CopyrightStrikeRecord?>(null) }
    var disputeNote by remember { mutableStateOf("") }
    var showSuspendedNoticeDialog by remember { mutableStateOf(false) }

    val accentColor: Color = when (standing.level) {
        CopyrightStrikeLevel.NONE -> StandingGreen
        CopyrightStrikeLevel.ONE -> StrikeAmber
        CopyrightStrikeLevel.TWO -> BrandCoral
        CopyrightStrikeLevel.THREE -> palette.badgeRed
    }

    val statusDescription = when (standing.level) {
        CopyrightStrikeLevel.NONE -> stringResource(R.string.account_status_good_standing_desc)
        CopyrightStrikeLevel.ONE -> stringResource(R.string.account_status_one_strike_desc)
        CopyrightStrikeLevel.TWO -> stringResource(R.string.account_status_two_strike_desc)
        CopyrightStrikeLevel.THREE -> stringResource(R.string.account_status_three_strike_desc)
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
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("account_status_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.ink
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.account_status_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                    if (accountLabel.isNotBlank()) {
                        Text(
                            text = accountLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("account_status_header_badge")
                ) {
                    Text(
                        text = standing.counterLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Hero Copyright Strike Standing Card
                    item(key = "hero_standing_card") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_status_hero_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                accentColor.copy(alpha = 0.10f),
                                                palette.surfaceElevated
                                            )
                                        )
                                    )
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(accentColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (standing.level) {
                                                CopyrightStrikeLevel.NONE -> Icons.Filled.VerifiedUser
                                                CopyrightStrikeLevel.ONE -> Icons.Filled.Warning
                                                CopyrightStrikeLevel.TWO -> Icons.Filled.Warning
                                                CopyrightStrikeLevel.THREE -> Icons.Filled.GppBad
                                            },
                                            contentDescription = standing.headlineLabel,
                                            tint = accentColor,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = standing.counterLabel,
                                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = palette.ink,
                                            modifier = Modifier.testTag("account_status_counter_text")
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = standing.headlineLabel,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = accentColor,
                                                modifier = Modifier.testTag("account_status_headline_text")
                                            )
                                            if (standing.isSuspended) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = palette.badgeRed,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .clickable { showSuspendedNoticeDialog = true }
                                                        .testTag("account_status_suspended_badge")
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.suspended_account_badge),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = palette.canvas,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // 3-Step Strike Meter
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        for (slot in 1..MAX_COPYRIGHT_STRIKES) {
                                            val filled = slot <= standing.activeStrikeCount
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(10.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        if (filled) accentColor else palette.hairline
                                                    )
                                            )
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { standing.activeStrikeCount.toFloat() / MAX_COPYRIGHT_STRIKES.toFloat() },
                                        color = accentColor,
                                        trackColor = palette.hairline,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }

                                Text(
                                    text = statusDescription,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.ink
                                )

                                if (standing.isSuspended && onOpenAccountRecovery != null) {
                                    Button(
                                        onClick = onOpenAccountRecovery,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.badgeRed,
                                            contentColor = palette.canvas
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("account_status_appeal_suspension_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Balance,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.open_account_recovery_appeal_action),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }

                                if (standing.isSuspended && onViewSuspendedProfilePage != null) {
                                    val cleanHandle = normalizeProfileHandle(
                                        profileHandle.ifBlank { accountLabel.substringBefore("@") }
                                    ).ifBlank { "username" }
                                    OutlinedButton(
                                        onClick = onViewSuspendedProfilePage,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, palette.hairline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("account_status_view_suspended_profile_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PersonOff,
                                            contentDescription = null,
                                            tint = palette.ink,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.profile_suspended_view_page_action, cleanHandle),
                                            color = palette.ink,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Strike Level Selector & Overview (0/3 .. 3/3 Suspended Account)
                    item(key = "strike_levels_card") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.copyright_strike_levels_title),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.ink
                                )
                                Text(
                                    text = stringResource(R.string.copyright_strike_levels_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedInk
                                )

                                val levelItems = listOf(
                                    StrikeLevelTierUi(
                                        count = 0,
                                        counterLabel = stringResource(R.string.zero_of_three_copyright_strike),
                                        subLabel = stringResource(R.string.no_copyright_strike_label),
                                        tint = StandingGreen,
                                        tag = "strike_tier_0"
                                    ),
                                    StrikeLevelTierUi(
                                        count = 1,
                                        counterLabel = stringResource(R.string.one_of_three_copyright_strike),
                                        subLabel = stringResource(R.string.one_copyright_strike_label),
                                        tint = StrikeAmber,
                                        tag = "strike_tier_1"
                                    ),
                                    StrikeLevelTierUi(
                                        count = 2,
                                        counterLabel = stringResource(R.string.two_of_three_copyright_strike),
                                        subLabel = stringResource(R.string.two_copyright_strike_label),
                                        tint = BrandCoral,
                                        tag = "strike_tier_2"
                                    ),
                                    StrikeLevelTierUi(
                                        count = 3,
                                        counterLabel = stringResource(R.string.three_of_three_copyright_strike),
                                        subLabel = "${stringResource(R.string.three_copyright_strike_label)} • ${stringResource(R.string.suspended_account_badge)}",
                                        tint = palette.badgeRed,
                                        tag = "strike_tier_3"
                                    )
                                )

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    levelItems.forEach { tier ->
                                        val isSelected = standing.activeStrikeCount == tier.count
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) tier.tint.copy(alpha = 0.14f) else palette.canvas,
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                                color = if (isSelected) tier.tint else palette.hairline
                                            ),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectStrikeLevel(tier.count) }
                                                .testTag(tier.tag)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = tier.counterLabel,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (isSelected) tier.tint else palette.ink
                                                )
                                                Text(
                                                    text = tier.subLabel,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.mutedInk
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Active Strikes or No Copyright Strike State
                    if (standing.activeStrikes.isEmpty()) {
                        item(key = "no_copyright_strike_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surfaceElevated,
                                border = BorderStroke(0.75.dp, StandingGreen.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("no_copyright_strike_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = stringResource(R.string.no_copyright_strike_label),
                                        tint = StandingGreen,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.no_copyright_strike_label),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = palette.ink
                                        )
                                        Text(
                                            text = "0/3 Copyright Strike recorded. Keep posting original audio, videos, and licensed tracks.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.mutedInk
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = standing.activeStrikes,
                            key = { it.id }
                        ) { strike ->
                            CopyrightStrikeDetailCard(
                                strike = strike,
                                accentColor = accentColor,
                                onOpenDispute = {
                                    disputingStrike = strike
                                    disputeNote = strike.counterNotificationNote
                                },
                                onResolveStrike = { onResolveStrike(strike.id) }
                            )
                        }
                    }

                    // 4. Copyright School Card (helpful for 1/3 or 2/3 strikes)
                    if (standing.activeStrikeCount in 1..2) {
                        item(key = "copyright_school_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surfaceElevated,
                                border = BorderStroke(0.75.dp, palette.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.School,
                                            contentDescription = null,
                                            tint = palette.actionBlue,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.copyright_school_title),
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = palette.ink
                                            )
                                            Text(
                                                text = stringResource(R.string.copyright_school_subtitle),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.mutedInk
                                            )
                                        }
                                    }
                                    if (standing.copyrightSchoolCompleted) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = StandingGreen.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.copyright_school_completed_badge),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = StandingGreen,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = onCompleteCopyrightSchool,
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("complete_copyright_school_button")
                                        ) {
                                            Text(stringResource(R.string.copyright_school_complete_action))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Feature Eligibility Summary
                    item(key = "feature_eligibility_card") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = palette.ink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.feature_eligibility_title),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.ink
                                    )
                                }
                                FeatureAccessRow(
                                    label = "Video, Shorts & Photo Uploads",
                                    isEnabled = !standing.isSuspended,
                                    statusText = when {
                                        standing.isSuspended -> "Disabled (Suspended Account)"
                                        standing.activeStrikeCount == 2 -> "Limited (Final Warning)"
                                        else -> "Enabled"
                                    }
                                )
                                FeatureAccessRow(
                                    label = "Stories & Highlights",
                                    isEnabled = !standing.isSuspended,
                                    statusText = if (standing.isSuspended) "Disabled (3/3 Copyright Strike)" else "Enabled"
                                )
                                FeatureAccessRow(
                                    label = "Follow, Unfollow & Like Interactions",
                                    isEnabled = !standing.isSuspended,
                                    statusText = if (standing.isSuspended) "Disabled (Suspended Account)" else "Enabled"
                                )
                                FeatureAccessRow(
                                    label = "Live Sound & Music Remixing",
                                    isEnabled = standing.activeStrikeCount < 2,
                                    statusText = when {
                                        standing.isSuspended -> "Disabled"
                                        standing.activeStrikeCount == 2 -> "Restricted at 2/3 Strike"
                                        else -> "Enabled"
                                    }
                                )
                            }
                        }
                    }

                    if (standing.activeStrikeCount > 0) {
                        item(key = "reset_strikes_footer") {
                            OutlinedButton(
                                onClick = { onSelectStrikeLevel(0) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("reset_copyright_strikes_button")
                            ) {
                                Text(stringResource(R.string.reset_strikes_action))
                            }
                        }
                    }
                }
            }
        }
    }

    val activeDispute = disputingStrike
    if (activeDispute != null) {
        AlertDialog(
            onDismissRequest = { disputingStrike = null },
            containerColor = palette.canvas,
            title = {
                Text(
                    text = stringResource(R.string.counter_notification_dialog_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${activeDispute.contentTitle} (${activeDispute.claimantName})",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.ink
                    )
                    OutlinedTextField(
                        value = disputeNote,
                        onValueChange = { disputeNote = it.take(400) },
                        label = { Text(stringResource(R.string.counter_notification_dialog_hint)) },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("counter_notification_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitCounterNotification(activeDispute.id, disputeNote)
                        disputingStrike = null
                    },
                    enabled = disputeNote.trim().length >= 8,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("counter_notification_submit_button")
                ) {
                    Text(stringResource(R.string.counter_notification_submit_action))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { disputingStrike = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.cancel_action))
                }
            }
        )
    }

    if (showSuspendedNoticeDialog) {
        val cleanHandle = normalizeProfileHandle(
            profileHandle.ifBlank { accountLabel.substringBefore("@") }
        ).ifBlank { "username" }
        SuspendedAccountDialog(
            username = cleanHandle,
            onDismiss = { showSuspendedNoticeDialog = false },
            onGoToPixgram = { url ->
                showSuspendedNoticeDialog = false
                runCatching { uriHandler.openUri(url) }
            }
        )
    }
}

private data class StrikeLevelTierUi(
    val count: Int,
    val counterLabel: String,
    val subLabel: String,
    val tint: Color,
    val tag: String
)

@Composable
private fun CopyrightStrikeDetailCard(
    strike: CopyrightStrikeRecord,
    accentColor: Color,
    onOpenDispute: () -> Unit,
    onResolveStrike: () -> Unit
) {
    val palette = PixgramTheme.palette
    val dateFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }
    val issuedLabel = remember(strike.issuedAtMillis) {
        dateFormatter.format(Date(strike.issuedAtMillis))
    }
    val daysRemaining = remember(strike.expiresAtMillis) {
        TimeUnit.MILLISECONDS.toDays((strike.expiresAtMillis - System.currentTimeMillis()).coerceAtLeast(0L))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("copyright_strike_card_${strike.strikeNumber}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Copyright,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "${strike.strikeNumber} Copyright Strike • ${strike.mediaKind}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    modifier = Modifier.weight(1f)
                )
                if (strike.status == CopyrightStrikeResolutionState.COUNTER_NOTIFICATION_PENDING) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = palette.actionBlue.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = stringResource(R.string.counter_notification_pending_badge),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.actionBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = strike.contentTitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.ink
            )
            Text(
                text = "Claimant: ${strike.claimantName} • Issued $issuedLabel • Expires in ${daysRemaining}d",
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk
            )
            Text(
                text = strike.policyDetail,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDispute,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("strike_dispute_button_${strike.strikeNumber}")
                ) {
                    Text(
                        text = stringResource(R.string.submit_counter_notification_action),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onResolveStrike,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.actionBlue,
                        contentColor = palette.canvas
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("strike_resolve_button_${strike.strikeNumber}")
                ) {
                    Text(
                        text = stringResource(R.string.resolve_strike_action),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureAccessRow(
    label: String,
    isEnabled: Boolean,
    statusText: String
) {
    val palette = PixgramTheme.palette
    val color = if (isEnabled) StandingGreen else palette.badgeRed
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (isEnabled) Icons.Filled.CheckCircle else Icons.Filled.Block,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.ink,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color
        )
    }
}
