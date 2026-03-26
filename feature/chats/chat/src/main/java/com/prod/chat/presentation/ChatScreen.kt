package com.prod.chat.presentation

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.chat.R
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.badges.DesignKitBadge
import com.prod.designkit.components.effects.ChatLoadingSkeleton
import com.prod.designkit.components.buttons.DesignKitIconButton
import com.prod.designkit.components.feedback.DesignKitOfflineBanner
import com.prod.designkit.components.feedback.DesignKitSnackbarHost
import com.prod.designkit.components.feedback.DesignKitSnackbarStyle
import com.prod.designkit.components.feedback.DesignKitSnackbarVisuals
import com.prod.designkit.layouts.DesignKitDivider
import com.prod.domain.meetups.model.Meetup
import com.prod.domain.meetups.model.MeetupStatus
import kotlin.time.Instant
import kotlin.uuid.Uuid
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private val MAX_BUBBLE_WIDTH = 280.dp
private val SEND_BUTTON_SIZE = 40.dp
private val PROMPTS_MAX_HEIGHT = 160.dp


@Composable
fun ChatScreen(
    matchId: String,
    modifier: Modifier = Modifier,
    isNetworkAvailable: Boolean = true,
    viewModel: ChatViewModel = koinViewModel(
        parameters = { parametersOf(matchId) }
    ),
    onNavigateBack: () -> Unit = {},
    onNavigateToMeetupVerify: (matchId: String) -> Unit = {},
    onChatVisibilityChanged: (String?) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    SuppressSystemPanOnKeyboard()

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, matchId) {
        onChatVisibilityChanged(matchId)
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.onChatResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            onChatVisibilityChanged(null)
        }
    }

    var previousMessageCount by rememberSaveable {
        mutableIntStateOf(state.messages.size)
    }
    val currentMessageCount = state.messages.size

    LaunchedEffect(currentMessageCount) {
        if (currentMessageCount > previousMessageCount) {
            listState.animateScrollToItem(0)
        }
        previousMessageCount = currentMessageCount
    }

    SnackbarEffect(
        message = state.snackbar,
        snackbarHostState = snackbarHostState,
        onDismissed = viewModel::onSnackbarDismissed
    )

    Box(modifier = modifier.fillMaxSize().testTag(ChatTestTags.SCREEN)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DesignKitTheme.color.background)
                .imePadding()
        ) {
            ChatTopBar(
                partnerName = state.partnerName,
                onNavigateBack = onNavigateBack,
                onReport = viewModel::onReport,
            )

            if (!isNetworkAvailable) {
                DesignKitOfflineBanner(
                    message = stringResource(R.string.chat_no_internet_banner),
                    modifier = Modifier
                        .padding(
                            horizontal = DesignKitTheme.spacing.screenHorizontal,
                            vertical = DesignKitTheme.spacing.xs
                        )
                        .testTag(ChatTestTags.OFFLINE_BANNER)
                )
            }

            val showCashback = state.cashbackOffer != null && !state.cashbackDismissed
            AnimatedVisibility(
                visible = showCashback,
                exit = shrinkVertically() + fadeOut()
            ) {
                state.cashbackOffer?.let { offer ->
                    CashbackSystemBubble(
                        offer = offer,
                        onClaimClick = {
                            onNavigateToMeetupVerify(state.matchId)
                        },
                        onDismiss = viewModel::onDismissCashback,
                        modifier = Modifier.padding(
                            horizontal = DesignKitTheme.spacing.screenHorizontal,
                            vertical = DesignKitTheme.spacing.xs
                        )
                    )
                }
            }

            val meetup = state.activeMeetup
            if (meetup != null && meetup.status != MeetupStatus.DECLINED && meetup.status != MeetupStatus.CANCELLED) {
                MeetupBubble(
                    meetup = meetup,
                    currentUserId = state.currentUserId,
                    partnerName = state.partnerName,
                    isLoading = state.isMeetupLoading,
                    onAccept = viewModel::onAcceptMeetup,
                    onDecline = viewModel::onDeclineMeetup,
                    onCancel = viewModel::onCancelMeetup,
                    onPickDateTime = viewModel::onShowDateTimePicker,
                    onPickLocation = {},
                    modifier = Modifier.padding(
                        horizontal = DesignKitTheme.spacing.screenHorizontal,
                        vertical = DesignKitTheme.spacing.xs
                    )
                )
            }

            when {
                state.isLoading && state.messages.isEmpty() -> {
                    LoadingState(modifier = Modifier.weight(1f).testTag(ChatTestTags.LOADING_STATE))
                }

                state.error != null && state.messages.isEmpty() -> {
                    val errorText = when (state.error) {
                        ChatError.SEND_FAILED -> stringResource(R.string.chat_send_error)
                        ChatError.LOAD_FAILED -> stringResource(R.string.chat_load_error)
                        ChatError.MATCH_CLOSED -> stringResource(R.string.chat_closed)
                        null -> ""
                    }
                    ErrorState(
                        message = errorText,
                        onRetry = viewModel::onRetry,
                        modifier = Modifier.weight(1f).testTag(ChatTestTags.ERROR_STATE)
                    )
                }

                else -> {
                    if (state.messages.isEmpty() && state.promptSuggestions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag(ChatTestTags.EMPTY_STATE),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.chat_empty_title),
                                style = DesignKitTheme.typography.bodyMedium,
                                color = DesignKitTheme.color.onSurfaceVariant
                            )
                        }
                    } else {
                        MessageList(
                            messages = state.messages,
                            currentUserId = state.currentUserId,
                            listState = listState,
                            onRetryMessage = viewModel::onRetryMessage,
                            modifier = Modifier.weight(1f).testTag(ChatTestTags.MESSAGE_LIST)
                        )
                    }
                }
            }

            ChatInputBar(
                promptSuggestions = state.promptSuggestions,
                inputText = state.inputText,
                enabled = !state.isLoading,
                onInputChanged = viewModel::onInputChanged,
                onPromptClick = viewModel::onPromptSelected,
                onSend = viewModel::onSendMessage,
                modifier = Modifier.navigationBarsPadding()
            )
        }

        DesignKitSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(DesignKitTheme.spacing.md)
                .testTag(ChatTestTags.SNACKBAR)
        )
    }

    ReportBottomSheet(
        state = state.report,
        onReasonSelected = viewModel::onReasonSelected,
        onDetailsChanged = viewModel::onDetailsChanged,
        onSubmit = viewModel::onSubmitReport,
        onDismiss = viewModel::onDismissReport
    )

    if (state.showDateTimePicker) {
        MeetupDateTimePicker(
            onConfirm = { epochMillis, hour, minute ->
                viewModel.onDateTimeSelected(epochMillis, hour, minute)
            },
            onDismiss = viewModel::onDismissDateTimePicker
        )
    }
}

@Composable
internal fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        ChatLoadingSkeleton()
    }
}

@Composable
internal fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = DesignKitTheme.typography.bodyMedium,
                color = DesignKitTheme.color.onSurfaceVariant
            )

            TextButton(onClick = onRetry) {
                Text(text = stringResource(R.string.chat_retry))
            }
        }
    }
}

@Composable
private fun SuppressSystemPanOnKeyboard() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val window = (context as? ComponentActivity)?.window
            ?: return@DisposableEffect onDispose {}
        val originalMode = window.attributes.softInputMode
        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
        )
        onDispose { window.setSoftInputMode(originalMode) }
    }
}

@Composable
private fun ChatTopBar(
    partnerName: String,
    onNavigateBack: () -> Unit,
    onReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().statusBarsPadding().testTag(ChatTestTags.TOP_BAR)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = DesignKitTheme.spacing.xs,
                    vertical = DesignKitTheme.spacing.xs
                )
        ) {
            DesignKitIconButton(
                onClick = onNavigateBack,
                modifier = Modifier.align(Alignment.CenterStart).testTag(ChatTestTags.BACK_BUTTON)
            )

            Text(
                text = partnerName,
                style = DesignKitTheme.typography.titleSmall,
                color = DesignKitTheme.color.onBackground,
                modifier = Modifier.align(Alignment.Center).testTag(ChatTestTags.PARTNER_NAME)
            )

            TopBarOverflowMenu(
                onReport = onReport,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }

        DesignKitDivider()
    }
}

@Composable
private fun TopBarOverflowMenu(
    onReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = null,
                tint = DesignKitTheme.color.onBackground
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.chat_report_title),
                        style = DesignKitTheme.typography.bodyMedium,
                        color = DesignKitTheme.color.error
                    )
                },
                onClick = {
                    expanded = false
                    onReport()
                }
            )
        }
    }
}


@Composable
private fun MessageList(
    messages: List<ChatMessageItem>,
    currentUserId: Uuid?,
    listState: LazyListState,
    onRetryMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val reversedMessages = remember(messages) { messages.asReversed() }
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        reverseLayout = true,
        contentPadding = PaddingValues(
            horizontal = DesignKitTheme.spacing.screenHorizontal,
            vertical = DesignKitTheme.spacing.sm
        ),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xs,
            Alignment.Bottom
        )
    ) {
        items(
            items = reversedMessages,
            key = { it.key }
        ) { message ->
            MessageBubble(
                message = message,
                isCurrentUser = message.senderId == currentUserId,
                onRetry = if (message.localId != null) {
                    { onRetryMessage(message.localId) }
                } else {
                    null
                },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessageItem,
    isCurrentUser: Boolean,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val alignment = if (isCurrentUser) Alignment.CenterEnd else Alignment.CenterStart

    val bubbleColor = if (isCurrentUser) {
        DesignKitTheme.color.primary
    } else {
        DesignKitTheme.color.surfaceVariant
    }

    val textColor = if (isCurrentUser) {
        DesignKitTheme.color.onPrimary
    } else {
        DesignKitTheme.color.onSurface
    }

    val timeColor = if (isCurrentUser) {
        DesignKitTheme.color.onPrimary.copy(alpha = 0.7f)
    } else {
        DesignKitTheme.color.onSurfaceVariant
    }

    val bubbleShape = RoundedCornerShape(
        topStart = DesignKitTheme.radius.lg,
        topEnd = DesignKitTheme.radius.lg,
        bottomStart = if (isCurrentUser) DesignKitTheme.radius.lg else DesignKitTheme.radius.xs,
        bottomEnd = if (isCurrentUser) DesignKitTheme.radius.xs else DesignKitTheme.radius.lg
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Surface(
            shape = bubbleShape,
            color = bubbleColor,
            modifier = Modifier.widthIn(max = MAX_BUBBLE_WIDTH)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = DesignKitTheme.spacing.sm,
                    vertical = DesignKitTheme.spacing.xs
                )
            ) {
                Text(
                    text = message.content,
                    style = DesignKitTheme.typography.bodyMedium,
                    color = textColor
                )

                Spacer(Modifier.height(DesignKitTheme.spacing.xxs))

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = formatTime(message.createdAt),
                        style = DesignKitTheme.typography.labelSmall,
                        color = timeColor
                    )

                }

                if (isCurrentUser && message.deliveryStatus != null) {
                    val statusText = when (message.deliveryStatus) {
                        ChatDeliveryStatus.PENDING ->
                            stringResource(R.string.chat_status_pending)
                        ChatDeliveryStatus.SENDING ->
                            stringResource(R.string.chat_status_sending)
                        ChatDeliveryStatus.RETRYING ->
                            stringResource(R.string.chat_status_retrying)
                        ChatDeliveryStatus.FAILED ->
                            stringResource(R.string.chat_status_failed)
                    }

                    Text(
                        text = statusText,
                        style = DesignKitTheme.typography.labelSmall,
                        color = timeColor,
                        modifier = Modifier.align(Alignment.End)
                    )

                    if (message.deliveryStatus == ChatDeliveryStatus.FAILED && onRetry != null) {
                        TextButton(
                            onClick = onRetry,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                text = stringResource(R.string.chat_retry),
                                style = DesignKitTheme.typography.labelSmall,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    promptSuggestions: List<String>,
    inputText: String,
    enabled: Boolean,
    onInputChanged: (String) -> Unit,
    onPromptClick: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasText = inputText.isNotBlank() && enabled

    Column(modifier = modifier.fillMaxWidth()) {
        PromptSuggestionsRow(
            prompts = promptSuggestions,
            onPromptClick = onPromptClick
        )

        DesignKitDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = DesignKitTheme.spacing.sm,
                    vertical = DesignKitTheme.spacing.xs
                ),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.xs
            )
        ) {
            ChatTextField(
                value = inputText,
                enabled = enabled,
                onValueChange = onInputChanged,
                modifier = Modifier.weight(1f).testTag(ChatTestTags.INPUT_FIELD)
            )

            SendButton(
                enabled = hasText,
                onClick = onSend,
                modifier = Modifier.testTag(ChatTestTags.SEND_BUTTON)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PromptSuggestionsRow(
    prompts: List<String>,
    onPromptClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (prompts.isEmpty()) return

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = DesignKitTheme.spacing.sm)
    ) {
        Text(
            text = stringResource(R.string.chat_prompt_suggestions_title),
            style = DesignKitTheme.typography.labelLarge,
            color = DesignKitTheme.color.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = DesignKitTheme.spacing.screenHorizontal
            )
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = PROMPTS_MAX_HEIGHT)
                .verticalScroll(scrollState)
                .padding(horizontal = DesignKitTheme.spacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs),
            verticalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.xs)
        ) {
            prompts.forEach { prompt ->
                DesignKitBadge(
                    text = prompt,
                    onClick = { onPromptClick(prompt) },
                    containerColor = DesignKitTheme.color.surface,
                    contentColor = DesignKitTheme.color.onSurface,
                    borderColor = DesignKitTheme.color.outline.copy(alpha = 0.5f)
                )
            }
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.sm))
    }
}

@Composable
private fun ChatTextField(
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        modifier = modifier,
        textStyle = DesignKitTheme.typography.bodyMedium.copy(
            color = DesignKitTheme.color.onSurface
        ),
        cursorBrush = SolidColor(DesignKitTheme.color.primary),
        maxLines = 4,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .background(
                        color = DesignKitTheme.color.surfaceVariant,
                        shape = RoundedCornerShape(DesignKitTheme.radius.xl)
                    )
                    .padding(
                        horizontal = DesignKitTheme.spacing.md,
                        vertical = DesignKitTheme.spacing.sm
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = stringResource(R.string.chat_input_placeholder),
                        style = DesignKitTheme.typography.bodyMedium,
                        color = DesignKitTheme.color.onSurfaceVariant
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
private fun SendButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(SEND_BUTTON_SIZE),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = DesignKitTheme.color.primary,
            contentColor = DesignKitTheme.color.onPrimary,
            disabledContainerColor = DesignKitTheme.color.surfaceVariant,
            disabledContentColor = DesignKitTheme.color.onSurfaceVariant
        )
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = null,
            modifier = Modifier.size(DesignKitTheme.iconSize.sm)
        )
    }
}

@Composable
private fun SnackbarEffect(
    message: ChatSnackbarMessage?,
    snackbarHostState: SnackbarHostState,
    onDismissed: () -> Unit
) {
    val successText = stringResource(R.string.chat_report_success)
    val errorText = stringResource(R.string.chat_report_error)
    val cashbackSuccessText = stringResource(R.string.cashback_claim_success)
    val meetupErrorText = stringResource(R.string.meetup_error)

    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect

        val (text, style) = when (message) {
            ChatSnackbarMessage.ReportSuccess ->
                successText to DesignKitSnackbarStyle.SUCCESS
            ChatSnackbarMessage.ReportError ->
                errorText to DesignKitSnackbarStyle.ERROR
            ChatSnackbarMessage.CashbackSuccess ->
                cashbackSuccessText to DesignKitSnackbarStyle.SUCCESS
            ChatSnackbarMessage.MeetupError ->
                meetupErrorText to DesignKitSnackbarStyle.ERROR
        }

        snackbarHostState.showSnackbar(
            DesignKitSnackbarVisuals(
                message = text,
                style = style
            )
        )

        onDismissed()
    }
}

private fun formatTime(instant: Instant): String {
    val calendar = java.util.Calendar.getInstance().apply {
        timeInMillis = instant.toEpochMilliseconds()
    }
    return String.format(
        java.util.Locale.getDefault(),
        "%02d:%02d",
        calendar.get(java.util.Calendar.HOUR_OF_DAY),
        calendar.get(java.util.Calendar.MINUTE)
    )
}
