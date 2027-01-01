package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AccountStandingSummary
import com.example.ui.components.SuspendedAccountDialog
import com.example.ui.theme.PixgramTheme

/**
 * Normalizes profile handles from `/u/username`, `u/username`, or `@username` into bare `username`.
 */
fun normalizeProfileHandle(raw: String): String {
    var cleaned = raw.trim()
    while (cleaned.startsWith("/")) {
        cleaned = cleaned.removePrefix("/")
    }
    if (cleaned.startsWith("u/", ignoreCase = true)) {
        cleaned = cleaned.substring(2)
    }
    cleaned = cleaned.trim().removePrefix("@").trim()
    return cleaned.substringBefore("/").substringBefore("?").substringBefore("#").trim()
}

/**
 * Extracts a username from a deep link such as `pixgram://u/username` or `https://.../u/username`.
 */
fun extractProfileHandleFromUri(uri: Uri?): String? {
    if (uri == null) return null
    val scheme = uri.scheme.orEmpty().lowercase()
    val host = uri.host.orEmpty().lowercase()
    val segments = uri.pathSegments.orEmpty().filter { it.isNotBlank() }

    if (scheme == "pixgram" && host == "u" && segments.isNotEmpty()) {
        return normalizeProfileHandle(segments.first()).takeIf { it.isNotBlank() }
    }
    val uIndex = segments.indexOfFirst { it.equals("u", ignoreCase = true) }
    if (uIndex >= 0 && uIndex + 1 < segments.size) {
        return normalizeProfileHandle(segments[uIndex + 1]).takeIf { it.isNotBlank() }
    }
    return null
}

/**
 * Returns true if the requested profile route should display the Account Suspended screen.
 */
fun isAccountHandleSuspended(
    handle: String,
    isOwnProfile: Boolean,
    accountStanding: AccountStandingSummary?,
    explicitSuspended: Boolean
): Boolean {
    if (explicitSuspended) return true
    if (isOwnProfile && accountStanding?.isSuspended == true) return true
    return normalizeProfileHandle(handle).isNotBlank() &&
        explicitSuspended
}

@Composable
fun SuspendedAccountProfileScreen(
    handle: String,
    displayName: String = "",
    rulesUrl: String = GOOGLE_ACCOUNT_YOUTUBE_HELP_URL,
    isOwnProfile: Boolean = false,
    onBack: () -> Unit,
    onOpenSearch: (() -> Unit)? = null,
    onOpenRules: (String) -> Unit,
    onOpenAppeal: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val palette = PixgramTheme.palette
    val isDark = palette.canvas.luminance() < 0.5f
    val bannerColor = if (isDark) Color(0xFF3A3D42) else Color(0xFF9A9A9A)
    val avatarFillColor = if (isDark) Color(0xFF5A636E) else Color(0xFFCFD8DE)
    val overlayButtonColor = Color.Black.copy(alpha = 0.45f)

    val cleanHandle = normalizeProfileHandle(handle).ifBlank { "username" }
    var showSuspendedDialog by remember(cleanHandle, isOwnProfile) {
        mutableStateOf(isOwnProfile)
    }
    val primaryLabel = "@$cleanHandle"
    val secondaryLabel = "/u/$cleanHandle"
    val bannerCd = stringResource(R.string.profile_suspended_banner_cd)
    val avatarCd = stringResource(R.string.profile_suspended_avatar_cd)
    val rulesPrefix = stringResource(R.string.profile_suspended_body_prefix)
    val rulesLinkText = stringResource(R.string.profile_suspended_rules_link)
    val rulesSuffix = stringResource(R.string.profile_suspended_body_suffix)

    val bodyAnnotatedText = buildAnnotatedString {
        append(rulesPrefix)
        withLink(
            LinkAnnotation.Clickable(
                tag = "learn_rules",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = palette.actionBlue,
                        fontWeight = FontWeight.Medium
                    )
                ),
                linkInteractionListener = { onOpenRules(rulesUrl) }
            )
        ) {
            append(rulesLinkText)
        }
        append(rulesSuffix)
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("suspended_account_profile_screen"),
        color = palette.canvas
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            val isWide = maxWidth >= 600.dp
            val bannerHeight = if (isWide) 240.dp else 172.dp
            val avatarSize = if (isWide) 104.dp else 90.dp
            val contentStartPadding = if (isWide) 28.dp else 20.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Top gray banner with translucent circular back & search buttons
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeight)
                        .background(bannerColor)
                        .semantics { contentDescription = bannerCd }
                        .testTag("suspended_profile_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(overlayButtonColor)
                                .testTag("suspended_profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = Color.White
                            )
                        }

                        if (onOpenSearch != null) {
                            IconButton(
                                onClick = onOpenSearch,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(overlayButtonColor)
                                    .testTag("suspended_profile_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = stringResource(R.string.cd_search),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                // Centered profile container for phones & tablets
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .padding(horizontal = contentStartPadding)
                    ) {
                        // Overlapping circular neutral avatar placeholder
                        Box(
                            modifier = Modifier
                                .offset(y = -(avatarSize / 2))
                                .size(avatarSize)
                                .clip(CircleShape)
                                .background(avatarFillColor)
                                .border(4.dp, palette.canvas, CircleShape)
                                .semantics { contentDescription = avatarCd }
                                .testTag("suspended_profile_avatar")
                        )

                        Column(
                            modifier = Modifier
                                .offset(y = -(avatarSize / 2) + 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = primaryLabel,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("suspended_profile_display_handle")
                            )
                            Text(
                                text = secondaryLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("suspended_profile_username_route")
                            )
                        }

                        Spacer(modifier = Modifier.height(if (isWide) 48.dp else 44.dp))

                        // Main Account Suspended notice block matching screenshot hierarchy
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isWide) 48.dp else 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.profile_suspended_title),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 30.sp,
                                    lineHeight = 36.sp
                                ),
                                color = palette.ink,
                                modifier = Modifier.testTag("suspended_profile_title")
                            )

                            Text(
                                text = bodyAnnotatedText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    lineHeight = 23.sp
                                ),
                                color = palette.mutedInk,
                                modifier = Modifier.testTag("suspended_profile_rules_text")
                            )

                            if (isOwnProfile && onOpenAppeal != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = onOpenAppeal,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, palette.hairline),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("suspended_profile_appeal_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Balance,
                                        contentDescription = null,
                                        tint = palette.ink,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.profile_suspended_appeal_action),
                                        color = palette.ink,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }

    if (showSuspendedDialog) {
        SuspendedAccountDialog(
            username = cleanHandle,
            helpUrl = rulesUrl,
            onDismiss = { showSuspendedDialog = false },
            onGoToPixgram = { url ->
                showSuspendedDialog = false
                onOpenRules(url)
            }
        )
    }
}
