package com.prod.chatlist.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prod.chatlist.R
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.effects.ChatListLoadingSkeleton
import com.prod.designkit.components.image.DesignKitAvatar
import com.prod.designkit.layouts.DesignKitDivider
import com.prod.domain.matches.model.Match
import kotlin.time.Instant
import kotlin.uuid.Uuid
import org.koin.androidx.compose.koinViewModel

private val AVATAR_SIZE = 56.dp
private val UNREAD_BADGE_MIN_SIZE = 22.dp
private val EMPTY_ICON_SIZE = 64.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatListViewModel = koinViewModel(),
    onChatClick: (matchId: Uuid) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel) {
        viewModel.onScreenVisible()
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> viewModel.onScreenVisible()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> viewModel.onScreenHidden()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onScreenHidden()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DesignKitTheme.color.background)
            .testTag(ChatListTestTags.SCREEN)
    ) {
        ChatListHeader()

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                state.isLoading && state.matchedUsers.isEmpty() -> {
                    ChatListLoadingSkeleton(
                        modifier = Modifier.fillMaxWidth().testTag(ChatListTestTags.LOADING_STATE)
                    )
                }

                state.hasError && state.matchedUsers.isEmpty() -> {
                    ErrorState(
                        message = stringResource(R.string.chat_list_error_title),
                        onRetry = viewModel::refresh,
                        modifier = Modifier.fillMaxSize().testTag(ChatListTestTags.ERROR_STATE)
                    )
                }

                state.matchedUsers.isEmpty() -> {
                    ChatListEmptyState(
                        modifier = Modifier.fillMaxSize().testTag(ChatListTestTags.EMPTY_STATE)
                    )
                }

                else -> {
                    ChatListContent(
                        matches = state.matchedUsers,
                        onChatClick = onChatClick,
                        modifier = Modifier.fillMaxSize().testTag(ChatListTestTags.CHAT_LIST)
                    )
                }
            }
        }
    }
}

@Composable
internal fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurfaceVariant
            )

            TextButton(
                onClick = onRetry,
                modifier = Modifier.testTag(ChatListTestTags.RETRY_BUTTON)
            ) {
                Text(text = stringResource(R.string.chat_list_retry))
            }
        }
    }
}

@Composable
internal fun ChatListHeader(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = DesignKitTheme.spacing.xl,
                bottom = DesignKitTheme.spacing.md
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.chat_list_title),
            style = DesignKitTheme.typography.headlineMedium,
            color = DesignKitTheme.color.onBackground,
            modifier = Modifier.testTag(ChatListTestTags.HEADER_TITLE)
        )
    }
}

@Composable
internal fun ChatListContent(
    matches: List<Match>,
    onChatClick: (Uuid) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(
            items = matches,
            key = { it.id }
        ) { match ->
            Column(modifier = Modifier.animateItem().testTag("${ChatListTestTags.CHAT_ITEM_PREFIX}_${match.id}")) {
                ChatListItem(
                    match = match,
                    onClick = { onChatClick(match.id) }
                )

                DesignKitDivider(
                    modifier = Modifier.padding(
                        start = DesignKitTheme.spacing.screenHorizontal +
                                AVATAR_SIZE +
                                DesignKitTheme.spacing.sm
                    )
                )
            }
        }
    }
}

@Composable
private fun ChatListItem(
    match: Match,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = DesignKitTheme.spacing.screenHorizontal,
                vertical = DesignKitTheme.spacing.sm
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChatAvatar(
            name = match.profile.name,
            photoUrl = match.profile.photoUrl
        )

        Spacer(Modifier.width(DesignKitTheme.spacing.sm))

        Column(modifier = Modifier.weight(1f)) {
            ChatItemTopRow(match = match)
            Spacer(Modifier.height(DesignKitTheme.spacing.xxs))
            ChatItemBottomRow(match = match)
        }
    }
}

@Composable
private fun ChatItemTopRow(
    match: Match,
    modifier: Modifier = Modifier
) {
    val hasUnread = (match.unreadCount ?: 0) > 0

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = match.profile.name,
            style = DesignKitTheme.typography.titleSmall,
            color = DesignKitTheme.color.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )

        match.lastMessage?.let { message ->
            Spacer(Modifier.width(DesignKitTheme.spacing.xs))

            Text(
                text = formatMessageTime(
                    message.createdAt,
                    stringResource(R.string.chat_list_yesterday)
                ),
                style = DesignKitTheme.typography.labelSmall,
                color = if (hasUnread) {
                    DesignKitTheme.color.primary
                } else {
                    DesignKitTheme.color.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun ChatItemBottomRow(
    match: Match,
    modifier: Modifier = Modifier
) {
    val unread = match.unreadCount ?: 0

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = match.lastMessage?.content
                ?: stringResource(R.string.chat_list_no_messages),
            style = DesignKitTheme.typography.bodyMedium,
            color = DesignKitTheme.color.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )

        if (unread > 0) {
            Spacer(Modifier.width(DesignKitTheme.spacing.xs))
            UnreadBadge(count = unread)
        }
    }
}

@Composable
private fun ChatAvatar(
    name: String,
    photoUrl: String,
    modifier: Modifier = Modifier
) {
    DesignKitAvatar(
        photoUrl = photoUrl,
        name = name,
        modifier = modifier.size(AVATAR_SIZE)
    )
}

@Composable
private fun UnreadBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    val text = if (count > 99) "99+" else count.toString()

    Box(
        modifier = modifier
            .height(UNREAD_BADGE_MIN_SIZE)
            .defaultMinSize(minWidth = UNREAD_BADGE_MIN_SIZE)
            .background(
                color = DesignKitTheme.color.primary,
                shape = RoundedCornerShape(DesignKitTheme.radius.pill)
            )
            .padding(horizontal = DesignKitTheme.spacing.xxs),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = DesignKitTheme.typography.labelSmall,
            color = DesignKitTheme.color.onPrimary
        )
    }
}

@Composable
internal fun ChatListEmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = null,
                modifier = Modifier.size(EMPTY_ICON_SIZE),
                tint = DesignKitTheme.color.onSurfaceVariant
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.md))

            Text(
                text = stringResource(R.string.chat_list_empty_title),
                style = DesignKitTheme.typography.titleLarge,
                color = DesignKitTheme.color.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xs))

            Text(
                text = stringResource(R.string.chat_list_empty_subtitle),
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private val timeFormatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
private val dateFormatter = java.text.SimpleDateFormat("dd.MM", java.util.Locale.getDefault())

private fun formatMessageTime(instant: Instant, yesterday: String): String {
    val messageMs = instant.toEpochMilliseconds()
    val nowMs = System.currentTimeMillis()
    val diffHours = (nowMs - messageMs) / 3_600_000

    return when {
        diffHours < 24 -> timeFormatter.format(java.util.Date(messageMs))
        diffHours < 48 -> yesterday
        else -> dateFormatter.format(java.util.Date(messageMs))
    }
}
