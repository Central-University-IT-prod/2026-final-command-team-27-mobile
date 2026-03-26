package com.prod.form.presentation

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.image.DesignKitAvatar
import com.prod.designkit.components.layouts.DesignKitBottomSheet
import com.prod.designkit.components.layouts.DesignKitBottomSheetItem
import com.prod.designkit.components.layouts.DesignKitBottomSheetSection
import com.prod.designkit.tokens.ComponentDefaults
import com.prod.designkit.utils.bringIntoViewOnFocus
import com.prod.form.R
import java.io.File

private val AVATAR_SIZE = 140.dp
private val AVATAR_BORDER_WIDTH = 3.dp
private val CAMERA_BADGE_SIZE = 36.dp
private val CAMERA_BADGE_OFFSET = 4.dp

@Composable
internal fun FormPersonalContent(
    state: PersonalState,
    onNameChanged: (String) -> Unit,
    onPhotoSelected: (String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var showPhotoSourceSheet by rememberSaveable { mutableStateOf(false) }
    var cameraPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { onPhotoSelected(it.toString()) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraPhotoUri?.let(onPhotoSelected)
        }
    }

    fun createTempPhotoUri(): Uri {
        val photoDir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
        val photoFile = File.createTempFile("selfie_", ".jpg", photoDir)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    fun launchCamera() {
        val uri = createTempPhotoUri()
        cameraPhotoUri = uri.toString()
        cameraLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        }
    }

    fun onCameraRequested() {
        showPhotoSourceSheet = false
        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    fun onGalleryRequested() {
        showPhotoSourceSheet = false
        photoPickerLauncher.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DesignKitTheme.color.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = DesignKitTheme.spacing.screenHorizontal)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = DesignKitTheme.spacing.xxxl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FormHeader(
                title = stringResource(R.string.form_title),
                subtitle = stringResource(R.string.form_subtitle)
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xxl))

            FormPhotoSelector(
                photoUri = state.photoUri,
                isError = state.photoError,
                onPickPhoto = { showPhotoSourceSheet = true }
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xxl))

            FormTextField(
                value = state.name,
                onValueChange = onNameChanged,
                label = stringResource(R.string.form_name_label),
                placeholder = stringResource(R.string.form_name_placeholder),
                isError = state.nameError,
                errorText = stringResource(R.string.form_name_error),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                )
            )
        }

        FormBottomBar(
            onNext = {
                keyboardController?.hide()
                onNext()
            }
        )
    }

    PhotoSourceBottomSheet(
        visible = showPhotoSourceSheet,
        onDismiss = { showPhotoSourceSheet = false },
        onCamera = ::onCameraRequested,
        onGallery = ::onGalleryRequested
    )
}

@Composable
private fun PhotoSourceBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    DesignKitBottomSheet(
        visible = visible,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.form_photo_source_title),
        modifier = modifier
    ) {
        DesignKitBottomSheetSection {
            DesignKitBottomSheetItem(
                title = stringResource(R.string.form_photo_source_camera),
                leading = {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        tint = DesignKitTheme.color.onSurface,
                        modifier = Modifier.size(DesignKitTheme.iconSize.md)
                    )
                },
                modifier = Modifier.clickable(onClick = onCamera)
            )

            DesignKitBottomSheetItem(
                title = stringResource(R.string.form_photo_source_gallery),
                leading = {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = DesignKitTheme.color.onSurface,
                        modifier = Modifier.size(DesignKitTheme.iconSize.md)
                    )
                },
                modifier = Modifier.clickable(onClick = onGallery)
            )
        }
    }
}

@Composable
private fun FormPhotoSelector(
    photoUri: String?,
    isError: Boolean,
    onPickPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = DesignKitTheme.color

    val borderColor by animateColorAsState(
        targetValue = if (isError) colorScheme.error
        else colorScheme.secondary.copy(alpha = 0.3f),
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "photoBorder"
    )

    val badgeColor by animateColorAsState(
        targetValue = if (isError) colorScheme.error else colorScheme.secondary,
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "badgeColor"
    )

    Column(
        modifier = modifier.clickable(onClick = onPickPhoto),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(AVATAR_SIZE)
                    .clip(CircleShape)
                    .border(AVATAR_BORDER_WIDTH, borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                DesignKitAvatar(
                    photoUrl = photoUri,
                    modifier = Modifier.size(AVATAR_SIZE)
                )
            }

            Box(
                modifier = Modifier
                    .offset(
                        x = -CAMERA_BADGE_OFFSET,
                        y = -CAMERA_BADGE_OFFSET
                    )
                    .size(CAMERA_BADGE_SIZE)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = stringResource(R.string.form_photo_add),
                    tint = colorScheme.onSecondary,
                    modifier = Modifier.size(DesignKitTheme.iconSize.xs)
                )
            }
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        val labelColor by animateColorAsState(
            targetValue = if (isError) colorScheme.error else colorScheme.secondary,
            animationSpec = tween(DesignKitTheme.duration.SHORT),
            label = "photoLabel"
        )

        Text(
            text = stringResource(R.string.form_photo_add),
            style = DesignKitTheme.typography.labelMedium,
            color = labelColor
        )
    }
}

@Composable
internal fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isError: Boolean,
    errorText: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val colorScheme = DesignKitTheme.color
    val shape = RoundedCornerShape(DesignKitTheme.radius.md)

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isFocused -> colorScheme.secondary
            else -> colorScheme.outline
        },
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "borderColor"
    )

    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            isFocused -> colorScheme.secondary
            else -> colorScheme.onSurfaceVariant
        },
        animationSpec = tween(DesignKitTheme.duration.SHORT),
        label = "labelColor"
    )

    Column(modifier = modifier.bringIntoViewOnFocus()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = DesignKitTheme.typography.bodyMedium.copy(
                color = colorScheme.onSurface
            ),
            keyboardOptions = keyboardOptions,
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
                    Text(
                        text = label,
                        style = DesignKitTheme.typography.labelMedium,
                        color = labelColor
                    )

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
