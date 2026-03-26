package com.prod.profile.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.effects.ProfileSkeleton
import com.prod.profile.R
import org.koin.androidx.compose.koinViewModel

private const val TRANSITION_DURATION_MS = 400
private const val SCALE_FACTOR = 0.96f
private const val SPRING_DAMPING = 0.9f
private const val SPRING_STIFFNESS = 300f

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onOpenDebugPanel: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.loggedOut) {
        if (state.loggedOut) onLogout()
    }

    val loadErrorText = stringResource(R.string.profile_load_error)
    val saveErrorText = stringResource(R.string.profile_save_error)
    val logoutErrorText = stringResource(R.string.profile_logout_error)
    val tagsErrorText = stringResource(R.string.profile_tags_load_error)

    LaunchedEffect(state.error) {
        val message = when (state.error) {
            ProfileError.LOAD_FAILED -> loadErrorText
            ProfileError.SAVE_FAILED -> saveErrorText
            ProfileError.LOGOUT_FAILED -> logoutErrorText
            ProfileError.TAGS_LOAD_FAILED -> tagsErrorText
            null -> return@LaunchedEffect
        }
        snackbarHostState.showSnackbar(message)
        viewModel.onDismissError()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DesignKitTheme.color.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.testTag(ProfileTestTags.SCREEN)
    ) { innerPadding ->
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
            if (state.isLoading && state.profile == null) {
                Box(modifier = Modifier.testTag(ProfileTestTags.LOADING)) {
                    ProfileSkeleton()
                }
                return@Box
            }

            val profile = state.profile ?: return@Box

            AnimatedContent(
                targetState = state.isEditing,
                transitionSpec = {
                    val enter = fadeIn(
                        animationSpec = tween(
                            durationMillis = TRANSITION_DURATION_MS
                        )
                    ) + scaleIn(
                        animationSpec = spring(
                            dampingRatio = SPRING_DAMPING,
                            stiffness = SPRING_STIFFNESS
                        ),
                        initialScale = SCALE_FACTOR
                    )

                    val exit = fadeOut(
                        animationSpec = tween(
                            durationMillis = TRANSITION_DURATION_MS / 2
                        )
                    ) + scaleOut(
                        animationSpec = tween(
                            durationMillis = TRANSITION_DURATION_MS / 2
                        ),
                        targetScale = SCALE_FACTOR
                    )

                    enter.togetherWith(exit)
                        .using(SizeTransform(clip = false))
                },
                label = "profileMode"
            ) { isEditing ->
                if (isEditing) {
                    Box(modifier = Modifier.testTag(ProfileTestTags.EDIT_CONTENT)) {
                        ProfileEditContent(
                            form = state.editForm,
                            isSaving = state.isSaving,
                            validationShake = state.validationShake,
                            onNameChanged = viewModel::onNameChanged,
                            onBioChanged = viewModel::onBioChanged,
                            onLookingForToggled = viewModel::onLookingForToggled,
                            onGoalToggled = viewModel::onGoalToggled,
                            onTagToggled = viewModel::onTagToggled,
                            onPhotoSelected = viewModel::onPhotoSelected,
                            onSave = viewModel::onSaveClick,
                            onCancel = viewModel::onCancelEdit,
                            onShakeConsumed = viewModel::onValidationShakeConsumed
                        )
                    }
                } else {
                    Box(modifier = Modifier.testTag(ProfileTestTags.VIEW_CONTENT)) {
                        ProfileViewContent(
                            profile = profile,
                            onEditClick = viewModel::onEditClick,
                            onLogoutClick = viewModel::onLogoutClick,
                            onOpenDebugPanel = onOpenDebugPanel
                        )
                    }
                }
            }
        }
    }

    DiscardChangesDialog(
        visible = state.showDiscardDialog,
        onConfirm = viewModel::onConfirmDiscard,
        onDismiss = viewModel::onDismissDiscardDialog
    )

    LogoutConfirmDialog(
        visible = state.showLogoutDialog,
        onConfirm = viewModel::onConfirmLogout,
        onDismiss = viewModel::onDismissLogoutDialog
    )
}

@Composable
internal fun LogoutConfirmDialog(
    visible: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.profile_logout_title),
                style = DesignKitTheme.typography.titleMedium
            )
        },
        text = {
            Text(
                text = stringResource(R.string.profile_logout_body),
                style = DesignKitTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag(ProfileTestTags.LOGOUT_CONFIRM),
                onClick = onConfirm
            ) {
                Text(
                    text = stringResource(R.string.profile_logout_confirm),
                    color = DesignKitTheme.color.error
                )
            }
        },
        dismissButton = {
            TextButton(
                modifier = Modifier.testTag(ProfileTestTags.LOGOUT_CANCEL),
                onClick = onDismiss
            ) {
                Text(
                    text = stringResource(R.string.profile_logout_cancel),
                    color = DesignKitTheme.color.onSurface
                )
            }
        },
        containerColor = DesignKitTheme.color.surface,
        titleContentColor = DesignKitTheme.color.onSurface,
        textContentColor = DesignKitTheme.color.onSurfaceVariant
    )
}

@Composable
internal fun DiscardChangesDialog(
    visible: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.profile_discard_title),
                style = DesignKitTheme.typography.titleMedium
            )
        },
        text = {
            Text(
                text = stringResource(R.string.profile_discard_body),
                style = DesignKitTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag(ProfileTestTags.DISCARD_CONFIRM),
                onClick = onConfirm
            ) {
                Text(
                    text = stringResource(R.string.profile_discard_confirm),
                    color = DesignKitTheme.color.error
                )
            }
        },
        dismissButton = {
            TextButton(
                modifier = Modifier.testTag(ProfileTestTags.DISCARD_CANCEL),
                onClick = onDismiss
            ) {
                Text(
                    text = stringResource(R.string.profile_discard_cancel),
                    color = DesignKitTheme.color.onSurface
                )
            }
        },
        containerColor = DesignKitTheme.color.surface,
        titleContentColor = DesignKitTheme.color.onSurface,
        textContentColor = DesignKitTheme.color.onSurfaceVariant
    )
}
