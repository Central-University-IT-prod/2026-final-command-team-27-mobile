package com.prod.matching.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.effects.MatchingCardSkeleton
import com.prod.designkit.components.feedback.DesignKitSnackbarHost
import com.prod.designkit.components.feedback.DesignKitSnackbarStyle
import com.prod.designkit.components.feedback.DesignKitSnackbarVisuals
import com.prod.designkit.components.swipe.DesignKitSwipeStack
import com.prod.designkit.components.swipe.rememberSwipeStackController
import com.prod.matching.R
import org.koin.androidx.compose.koinViewModel
import kotlin.uuid.ExperimentalUuidApi

private val EMPTY_ICON_SIZE = 64.dp

@OptIn(ExperimentalUuidApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MatchingScreen(
    modifier: Modifier = Modifier,
    onOpenMatchedChat: (kotlin.uuid.Uuid) -> Unit = {},
    viewModel: MatchingViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val swipeController = rememberSwipeStackController()

    LaunchedEffect(state.pendingDismiss) {
        state.pendingDismiss?.let { direction ->
            swipeController.dismiss(direction)
            viewModel.onDismissAnimationComplete()
        }
    }

    SnackbarEffect(
        message = state.snackbar,
        snackbarHostState = snackbarHostState,
        onOpenMatchedChat = onOpenMatchedChat,
        onDismissed = viewModel::onSnackbarDismissed
    )

    Box(modifier = modifier.fillMaxSize().testTag(MatchingTestTags.SCREEN)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DesignKitTheme.color.background)
                .padding(top = DesignKitTheme.spacing.md)
        ) {
            MatchingHeader(
                streak = state.streak,
                onStreakClick = viewModel::onStreakBadgeClick,
                modifier = Modifier.padding(
                    horizontal = DesignKitTheme.spacing.screenHorizontal
                )
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.sm))

            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::onRefresh,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when {
                    state.isLoading -> {
                        MatchingLoadingState(
                            modifier = Modifier.fillMaxSize().testTag(MatchingTestTags.LOADING_STATE)
                        )
                    }
                    state.isError -> {
                        MatchingErrorState(
                            onRetry = viewModel::onRetry,
                            modifier = Modifier.fillMaxSize().testTag(MatchingTestTags.ERROR_STATE)
                        )
                    }
                    state.isEmpty -> {
                        MatchingEmptyState(
                            modifier = Modifier.fillMaxSize().testTag(MatchingTestTags.EMPTY_STATE)
                        )
                    }
                    else -> {
                        DesignKitSwipeStack(
                            items = state.candidates,
                            key = { it.profile.id },
                            onSwiped = viewModel::onSwiped,
                            controller = swipeController,
                            onEmpty = viewModel::onAllSwiped,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    horizontal = DesignKitTheme.spacing.screenHorizontal
                                )
                                .padding(bottom = DesignKitTheme.spacing.sm)
                        ) { candidate, swipeProgress ->
                            MatchingCard(
                                candidate = candidate,
                                swipeProgress = swipeProgress,
                                onReport = {
                                    viewModel.onReport(candidate.profile.id)
                                },
                                onLearnMore = {
                                    viewModel.onLearnMore(candidate)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(DesignKitTheme.spacing.sm))
        }

        DesignKitSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(DesignKitTheme.spacing.md)
                .testTag(MatchingTestTags.SNACKBAR)
        )

        StreakCelebration(
            visible = state.streak.showCelebration,
            streakCount = state.streak.count,
            onDismiss = viewModel::onStreakCelebrationDismissed
        )
    }

    ReportBottomSheet(
        state = state.report,
        onReasonSelected = viewModel::onReasonSelected,
        onDetailsChanged = viewModel::onDetailsChanged,
        onSubmit = viewModel::onSubmitReport,
        onDismiss = viewModel::onDismissReport
    )

    ProfileDetailBottomSheet(
        state = state.profileDetail,
        onLike = viewModel::onDetailLike,
        onDislike = viewModel::onDetailDislike,
        onReport = viewModel::onDetailReport,
        onDismiss = viewModel::onDismissProfileDetail
    )

    StreakInfoBottomSheet(
        streak = state.streak,
        onDismiss = viewModel::onStreakInfoDismissed
    )
}

@Composable
private fun SnackbarEffect(
    message: SnackbarMessage?,
    snackbarHostState: SnackbarHostState,
    onOpenMatchedChat: (kotlin.uuid.Uuid) -> Unit,
    onDismissed: () -> Unit
) {
    val successText = stringResource(R.string.report_success)
    val errorText = stringResource(R.string.report_error)
    val matchText = stringResource(R.string.match_success)
    val openChatText = stringResource(R.string.match_open_chat)
    val likeRestrictedText = stringResource(R.string.matching_like_restricted)

    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect

        val visuals = when (message) {
            SnackbarMessage.LikeRestricted -> DesignKitSnackbarVisuals(
                message = likeRestrictedText,
                style = DesignKitSnackbarStyle.ERROR
            )
            SnackbarMessage.ReportSuccess -> DesignKitSnackbarVisuals(
                message = successText,
                style = DesignKitSnackbarStyle.SUCCESS
            )
            SnackbarMessage.ReportError -> DesignKitSnackbarVisuals(
                message = errorText,
                style = DesignKitSnackbarStyle.ERROR
            )
            is SnackbarMessage.MatchSuccess -> DesignKitSnackbarVisuals(
                message = matchText,
                actionLabel = openChatText,
                style = DesignKitSnackbarStyle.SUCCESS
            )
        }

        val result = snackbarHostState.showSnackbar(visuals)

        if (message is SnackbarMessage.MatchSuccess &&
            result == SnackbarResult.ActionPerformed
        ) {
            onOpenMatchedChat(message.matchId)
        }

        onDismissed()
    }
}

@Composable
private fun MatchingHeader(
    streak: StreakState,
    onStreakClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(Modifier.weight(1f))

            Text(
                text = stringResource(R.string.matching_title),
                modifier = Modifier.testTag(MatchingTestTags.TITLE),
                style = DesignKitTheme.typography.headlineMedium,
                color = DesignKitTheme.color.onBackground
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (streak.count > 0) {
                    StreakBadge(
                        streak = streak,
                        onClick = onStreakClick
                    )
                }
            }
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.xxs))

        Text(
            text = stringResource(R.string.matching_subtitle),
            modifier = Modifier.testTag(MatchingTestTags.SUBTITLE),
            style = DesignKitTheme.typography.bodyMedium,
            color = DesignKitTheme.color.onSurfaceVariant
        )
    }
}

@Composable
internal fun MatchingLoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(horizontal = DesignKitTheme.spacing.screenHorizontal)
            .padding(bottom = DesignKitTheme.spacing.sm)
    ) {
        MatchingCardSkeleton(modifier = Modifier.fillMaxSize())
    }
}

@Composable
internal fun MatchingErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(
                horizontal = DesignKitTheme.spacing.screenHorizontal
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.WifiOff,
                contentDescription = null,
                modifier = Modifier.size(EMPTY_ICON_SIZE),
                tint = DesignKitTheme.color.onSurfaceVariant
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.md))

            Text(
                text = stringResource(R.string.matching_error_title),
                style = DesignKitTheme.typography.titleLarge,
                color = DesignKitTheme.color.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xs))

            Text(
                text = stringResource(R.string.matching_error_subtitle),
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.lg))

            DesignKitButton(
                text = stringResource(R.string.matching_retry),
                onClick = onRetry,
                modifier = Modifier.testTag(MatchingTestTags.RETRY_BUTTON)
            )
        }
    }
}

@Composable
internal fun MatchingEmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.SearchOff,
                contentDescription = null,
                modifier = Modifier.size(EMPTY_ICON_SIZE),
                tint = DesignKitTheme.color.onSurfaceVariant
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.md))

            Text(
                text = stringResource(R.string.matching_empty_title),
                style = DesignKitTheme.typography.titleLarge,
                color = DesignKitTheme.color.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xs))

            Text(
                text = stringResource(R.string.matching_empty_subtitle),
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
