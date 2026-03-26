package com.prod.auth.login.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.prod.auth.login.R
import com.prod.data.remote.UserError
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.feedback.DesignKitSnackbarHost
import com.prod.designkit.components.feedback.DesignKitSnackbarStyle
import com.prod.designkit.components.feedback.DesignKitSnackbarVisuals
import com.prod.designkit.tokens.ComponentDefaults
import com.prod.designkit.utils.bringIntoViewOnFocus
import org.koin.androidx.compose.koinViewModel

private const val ERROR_ANIM_DURATION = 200

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onLogin: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnLogin by rememberUpdatedState(onLogin)
    val snackbarHostState = remember { SnackbarHostState() }

    val credentialsError = stringResource(R.string.login_error_credentials)
    val networkError = stringResource(R.string.login_error_network)
    val serverError = stringResource(R.string.login_error_server)
    val unknownError = stringResource(R.string.login_error_unknown)

    LaunchedEffect(state.isLoggedIn, state.onboardingComplete) {
        if (state.isLoggedIn) {
            currentOnLogin(state.onboardingComplete)
        }
    }

    LaunchedEffect(state.generalError) {
        val error = state.generalError ?: return@LaunchedEffect
        val message = when (error) {
            UserError.InvalidCredentials -> credentialsError
            UserError.Network -> networkError
            UserError.ServerError -> serverError
            UserError.Conflict, UserError.Unknown -> unknownError
        }
        snackbarHostState.showSnackbar(
            DesignKitSnackbarVisuals(
                message = message,
                style = DesignKitSnackbarStyle.ERROR
            )
        )
        viewModel.onErrorDismissed()
    }

    LoginContent(
        state = state,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLogin = viewModel::login,
        onNavigateToRegister = onNavigateToRegister,
        snackbarHostState = snackbarHostState,
        modifier = modifier.testTag(LoginTestTags.SCREEN)
    )
}

@Composable
internal fun LoginContent(
    state: LoginState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DesignKitTheme.color.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = DesignKitTheme.spacing.screenHorizontal)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = DesignKitTheme.spacing.xxxl)
            ) {
                LoginHeader()

                Spacer(Modifier.height(DesignKitTheme.spacing.xxl))

                LoginForm(
                    state = state,
                    onEmailChanged = onEmailChanged,
                    onPasswordChanged = onPasswordChanged,
                    onPasswordDone = {
                        keyboardController?.hide()
                        onLogin()
                    },
                    enabled = !state.isLoading
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = DesignKitTheme.spacing.xl,
                        bottom = DesignKitTheme.spacing.screenVertical
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RegisterPrompt(onNavigateToRegister = onNavigateToRegister)

                Spacer(Modifier.height(DesignKitTheme.spacing.xs))

                DesignKitButton(
                    text = stringResource(R.string.login_button),
                    onClick = {
                        keyboardController?.hide()
                        onLogin()
                    },
                    enabled = !state.isLoading,
                    loading = state.isLoading,
                    modifier = Modifier.testTag(LoginTestTags.LOGIN_BUTTON)
                )
            }
        }

        DesignKitSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(DesignKitTheme.spacing.md)
                .testTag(LoginTestTags.SNACKBAR)
        )
    }
}

@Composable
private fun LoginHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.login_title),
            style = DesignKitTheme.typography.headlineLarge,
            color = DesignKitTheme.color.onBackground,
            modifier = Modifier.testTag(LoginTestTags.TITLE)
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        Text(
            text = stringResource(R.string.login_subtitle),
            style = DesignKitTheme.typography.bodyMedium,
            color = DesignKitTheme.color.onSurfaceVariant,
            modifier = Modifier.testTag(LoginTestTags.SUBTITLE)
        )
    }
}

@Composable
private fun LoginForm(
    state: LoginState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onPasswordDone: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.md
        )
    ) {
        LoginTextField(
            value = state.email,
            onValueChange = onEmailChanged,
            label = stringResource(R.string.login_email_label),
            placeholder = stringResource(R.string.login_email_placeholder),
            isError = state.emailError,
            errorText = stringResource(R.string.login_email_error),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.testTag(LoginTestTags.EMAIL_FIELD)
        )

        LoginPasswordField(
            value = state.password,
            onValueChange = onPasswordChanged,
            isError = state.passwordError,
            errorText = stringResource(R.string.login_password_error),
            label = stringResource(R.string.login_password_label),
            placeholder = stringResource(R.string.login_password_placeholder),
            enabled = enabled,
            onDone = onPasswordDone,
            modifier = Modifier.testTag(LoginTestTags.PASSWORD_FIELD)
        )
    }
}

@Composable
private fun LoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isError: Boolean,
    errorText: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingLabel: @Composable (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val colorScheme = DesignKitTheme.color
    val shape = RoundedCornerShape(DesignKitTheme.radius.md)

    val contentAlpha = if (enabled) 1f else 0.38f

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isFocused && enabled -> colorScheme.secondary
            else -> colorScheme.outline
        },
        animationSpec = tween(DesignKitTheme.duration.SHORT),
    )

    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isFocused && enabled -> colorScheme.secondary
            else -> colorScheme.onSurfaceVariant
        },
        animationSpec = tween(DesignKitTheme.duration.SHORT)
    )

    Column(
        modifier = modifier
            .graphicsLayer { alpha = contentAlpha }
            .bringIntoViewOnFocus()
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = DesignKitTheme.typography.bodyMedium.copy(
                color = colorScheme.onSurface
            ),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(colorScheme.secondary),
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .border(
                    ComponentDefaults.TextField.inputBorderWidth,
                    borderColor,
                    shape
                ),
            decorationBox = { innerTextField ->
                Column(
                    modifier = Modifier
                        .background(colorScheme.surfaceVariant)
                        .padding(
                            horizontal = DesignKitTheme.spacing.sm,
                            vertical = DesignKitTheme.spacing.sm
                        ),
                    verticalArrangement = Arrangement.spacedBy(
                        DesignKitTheme.spacing.xxs
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = DesignKitTheme.typography.labelMedium,
                            color = labelColor
                        )

                        trailingLabel?.invoke()
                    }

                    Box {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = DesignKitTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        innerTextField()
                    }
                }
            }
        )

        AnimatedVisibility(
            visible = isError,
            enter = fadeIn(tween(ERROR_ANIM_DURATION)) +
                    expandVertically(tween(ERROR_ANIM_DURATION)),
            exit = fadeOut(tween(ERROR_ANIM_DURATION)) +
                    shrinkVertically(tween(ERROR_ANIM_DURATION))
        ) {
            Text(
                text = errorText,
                style = DesignKitTheme.typography.labelMedium,
                color = colorScheme.error,
                modifier = Modifier.padding(
                    top = DesignKitTheme.spacing.sm
                )
            )
        }
    }
}

@Composable
private fun LoginPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    errorText: String,
    label: String,
    placeholder: String,
    enabled: Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var passwordVisible by remember { mutableStateOf(false) }

    LoginTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        isError = isError,
        errorText = errorText,
        enabled = enabled,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone() }
        ),
        trailingLabel = {
            AnimatedVisibility(
                visible = value.isNotEmpty(),
                enter = fadeIn(tween(ERROR_ANIM_DURATION)),
                exit = fadeOut(tween(ERROR_ANIM_DURATION))
            ) {
                Icon(
                    imageVector = if (passwordVisible) {
                        Icons.Outlined.VisibilityOff
                    } else {
                        Icons.Outlined.Visibility
                    },
                    contentDescription = stringResource(
                        if (passwordVisible) {
                            R.string.login_password_hide
                        } else {
                            R.string.login_password_show
                        }
                    ),
                    tint = DesignKitTheme.color.onSurfaceVariant,
                    modifier = Modifier
                        .size(DesignKitTheme.iconSize.sm)
                        .clickable(
                            interactionSource = remember {
                                MutableInteractionSource()
                            },
                            indication = null
                        ) {
                            passwordVisible = !passwordVisible
                        }
                )
            }
        },
        modifier = modifier
    )
}

@Composable
private fun RegisterPrompt(
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.login_no_account),
            style = DesignKitTheme.typography.bodySmall,
            color = DesignKitTheme.color.onSurfaceVariant
        )

        TextButton(
            onClick = onNavigateToRegister,
            modifier = Modifier.testTag(LoginTestTags.REGISTER_LINK)
        ) {
            Text(
                text = stringResource(R.string.login_register),
                style = DesignKitTheme.typography.labelMedium,
                color = DesignKitTheme.color.primary
            )
        }
    }
}
