package com.prod.profile.presentation

import android.Manifest
import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.buttons.DesignKitIconButton
import com.prod.designkit.components.chips.DesignKitChip
import com.prod.designkit.components.layouts.DesignKitBottomSheet
import com.prod.designkit.components.layouts.DesignKitBottomSheetItem
import com.prod.designkit.components.layouts.DesignKitBottomSheetSection
import com.prod.designkit.utils.bringIntoViewOnFocus
import com.prod.domain.matches.model.Target
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.profile.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private const val STAGGER_DELAY_MS = 80L
private const val INITIAL_OFFSET_Y = 40f
private const val INITIAL_ALPHA = 0f
private const val ERROR_ANIM_DURATION = 200
private const val MIN_TAGS = 3
private const val SPINNER_SIZE = 18
private const val SPINNER_STROKE = 2

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileEditContent(
    form: EditFormData,
    isSaving: Boolean,
    validationShake: Boolean,
    onNameChanged: (String) -> Unit,
    onBioChanged: (String) -> Unit,
    onLookingForToggled: (Gender) -> Unit,
    onGoalToggled: (Target) -> Unit,
    onTagToggled: (String) -> Unit,
    onPhotoSelected: (String?) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onShakeConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val view = LocalView.current

    var showPhotoSourceSheet by rememberSaveable {
        mutableStateOf(false)
    }
    var cameraPhotoUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        onPhotoSelected(uri?.toString())
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraPhotoUri?.let(onPhotoSelected)
        }
    }

    fun createTempPhotoUri(): Uri {
        val photoDir = File(
            context.cacheDir, "camera_photos"
        ).apply { mkdirs() }
        val photoFile = File.createTempFile(
            "profile_", ".jpg", photoDir
        )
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
        if (granted) launchCamera()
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
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = DesignKitTheme.spacing.screenHorizontal
            )
    ) {
        Spacer(Modifier.height(DesignKitTheme.spacing.md))

        EditHeader(onCancel = onCancel)

        Spacer(Modifier.height(DesignKitTheme.spacing.xl))

        EditableAvatar(
            photoUri = form.photoUri,
            onChangePhoto = { showPhotoSourceSheet = true },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xxl))

        StaggeredField(index = 0) {
            ProfileSectionHeader(
                title = stringResource(R.string.profile_name_label)
            )
            Spacer(Modifier.height(DesignKitTheme.spacing.xxs))
            ProfileNameField(
                value = form.name,
                onValueChange = onNameChanged,
                label = stringResource(R.string.profile_name_label),
                placeholder = stringResource(
                    R.string.profile_name_placeholder
                ),
                modifier = Modifier.bringIntoViewOnFocus(),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        focusManager.moveFocus(FocusDirection.Next)
                    }
                )
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        StaggeredField(index = 1) {
            LookingForSection(
                selected = form.lookingFor,
                isError = form.lookingForError,
                onToggle = { gender ->
                    view.performHapticFeedback(
                        HapticFeedbackConstants.CLOCK_TICK
                    )
                    onLookingForToggled(gender)
                }
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        StaggeredField(index = 2) {
            GoalsSection(
                selected = form.goals,
                isError = form.goalsError,
                onToggle = { target ->
                    view.performHapticFeedback(
                        HapticFeedbackConstants.CLOCK_TICK
                    )
                    onGoalToggled(target)
                }
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        StaggeredField(index = 3) {
            TagsEditSection(
                availableTags = form.availableTags,
                selectedTags = form.selectedTags,
                isError = form.tagsError,
                onToggle = { tag ->
                    view.performHapticFeedback(
                        HapticFeedbackConstants.CLOCK_TICK
                    )
                    onTagToggled(tag)
                }
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.lg))

        StaggeredField(index = 4) {
            BioSection(
                value = form.bio,
                onValueChange = onBioChanged,
                focusManager = focusManager
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.xxl))

        StaggeredField(index = 5) {
            SaveButton(
                isSaving = isSaving,
                shake = validationShake,
                onSave = onSave,
                onShakeConsumed = onShakeConsumed
            )
        }

        Spacer(Modifier.height(DesignKitTheme.spacing.xxl))
    }

    PhotoSourceBottomSheet(
        visible = showPhotoSourceSheet,
        onDismiss = { showPhotoSourceSheet = false },
        onCamera = ::onCameraRequested,
        onGallery = ::onGalleryRequested
    )
}

@Composable
private fun SaveButton(
    isSaving: Boolean,
    shake: Boolean,
    onSave: () -> Unit,
    onShakeConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shakeOffset = remember { Animatable(0f) }
    val view = LocalView.current

    LaunchedEffect(shake) {
        if (!shake) return@LaunchedEffect
        view.performHapticFeedback(
            HapticFeedbackConstants.REJECT
        )
        val offsets = listOf(12f, -12f, 8f, -8f, 4f, -4f, 0f)
        offsets.forEach { target ->
            shakeOffset.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = 50)
            )
        }
        onShakeConsumed()
    }

    DesignKitButton(
        text = if (isSaving) "" else stringResource(R.string.profile_save),
        onClick = onSave,
        enabled = !isSaving,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = shakeOffset.value
            },
        icon = if (isSaving) {
            {
                CircularProgressIndicator(
                    modifier = Modifier.size(SPINNER_SIZE.dp),
                    color = DesignKitTheme.color.onSecondary,
                    strokeWidth = SPINNER_STROKE.dp
                )
            }
        } else {
            null
        }
    )
}

@Composable
private fun BioSection(
    value: String,
    onValueChange: (String) -> Unit,
    focusManager: androidx.compose.ui.focus.FocusManager,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            ProfileSectionHeader(
                title = stringResource(R.string.profile_bio_label),
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "${value.length}/$MAX_BIO_LENGTH",
                style = DesignKitTheme.typography.labelSmall,
                color = if (value.length >= MAX_BIO_LENGTH) {
                    DesignKitTheme.color.error
                } else {
                    DesignKitTheme.color.onSurfaceVariant
                },
                textAlign = TextAlign.End,
                modifier = Modifier.padding(
                    bottom = DesignKitTheme.spacing.xs
                )
            )
        }

        ProfileBioField(
            value = value,
            onValueChange = onValueChange,
            label = stringResource(R.string.profile_bio_label),
            placeholder = stringResource(
                R.string.profile_bio_placeholder
            ),
            modifier = Modifier.bringIntoViewOnFocus(),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            )
        )
    }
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
        title = stringResource(R.string.profile_photo_source_title),
        modifier = modifier
    ) {
        DesignKitBottomSheetSection {
            DesignKitBottomSheetItem(
                title = stringResource(
                    R.string.profile_photo_source_camera
                ),
                leading = {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        tint = DesignKitTheme.color.onSurface,
                        modifier = Modifier.size(
                            DesignKitTheme.iconSize.md
                        )
                    )
                },
                modifier = Modifier.clickable(onClick = onCamera)
            )

            DesignKitBottomSheetItem(
                title = stringResource(
                    R.string.profile_photo_source_gallery
                ),
                leading = {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        tint = DesignKitTheme.color.onSurface,
                        modifier = Modifier.size(
                            DesignKitTheme.iconSize.md
                        )
                    )
                },
                modifier = Modifier.clickable(onClick = onGallery)
            )
        }
    }
}

@Composable
private fun EditHeader(
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth()) {
        DesignKitIconButton(
            onClick = onCancel,
            contentDescription = stringResource(
                R.string.profile_cancel
            ),
            containerColor = DesignKitTheme.color.surfaceVariant,
            contentColor = DesignKitTheme.color.onSurface,
            modifier = Modifier.align(Alignment.CenterStart)
        )

        Text(
            text = stringResource(R.string.profile_edit),
            style = DesignKitTheme.typography.headlineMedium,
            color = DesignKitTheme.color.onBackground,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LookingForSection(
    selected: Set<Gender>,
    isError: Boolean,
    onToggle: (Gender) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xs
        )
    ) {
        ProfileSectionHeader(
            title = stringResource(R.string.profile_looking_for_label)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.sm
            ),
            verticalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.xs
            )
        ) {
            Gender.entries.forEach { gender ->
                DesignKitChip(
                    text = gender.toLabel(),
                    selected = gender in selected,
                    isError = isError && gender !in selected,
                    onClick = { onToggle(gender) },
                    animateShape = false
                )
            }
        }

        AnimatedErrorText(
            visible = isError,
            text = stringResource(R.string.profile_looking_for_error)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalsSection(
    selected: Set<Target>,
    isError: Boolean,
    onToggle: (Target) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xs
        )
    ) {
        ProfileSectionHeader(
            title = stringResource(R.string.profile_goal_label)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.sm
            ),
            verticalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.xs
            )
        ) {
            Target.entries.forEach { target ->
                DesignKitChip(
                    text = target.toLabel(),
                    selected = target in selected,
                    isError = isError && target !in selected,
                    onClick = { onToggle(target) },
                    animateShape = false
                )
            }
        }

        AnimatedErrorText(
            visible = isError,
            text = stringResource(R.string.profile_goals_error)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagsEditSection(
    availableTags: List<LifestyleTag>,
    selectedTags: Set<String>,
    isError: Boolean,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.xs
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            ProfileSectionHeader(
                title = stringResource(R.string.profile_section_tags),
                modifier = Modifier.weight(1f)
            )

            TagsCounter(
                selected = selectedTags.size,
                minimum = MIN_TAGS,
                isError = isError
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.sm
            ),
            verticalArrangement = Arrangement.spacedBy(
                DesignKitTheme.spacing.xs
            )
        ) {
            availableTags.forEach { tag ->
                val chipText = if (tag.emoji.isNotBlank()) {
                    "${tag.emoji} ${tag.label}"
                } else {
                    tag.label
                }
                DesignKitChip(
                    text = chipText,
                    selected = tag.tag in selectedTags,
                    isError = isError && tag.tag !in selectedTags,
                    onClick = { onToggle(tag.tag) }
                )
            }
        }

        AnimatedErrorText(
            visible = isError,
            text = stringResource(R.string.profile_tags_error)
        )
    }
}

@Composable
private fun TagsCounter(
    selected: Int,
    minimum: Int,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    val color = when {
        isError -> DesignKitTheme.color.error
        selected >= minimum -> DesignKitTheme.color.primary
        else -> DesignKitTheme.color.onSurfaceVariant
    }

    Text(
        text = stringResource(
            R.string.profile_tags_counter,
            selected,
            minimum
        ),
        style = DesignKitTheme.typography.labelSmall,
        color = color,
        modifier = modifier.padding(
            bottom = DesignKitTheme.spacing.xs
        )
    )
}

@Composable
private fun AnimatedErrorText(
    visible: Boolean,
    text: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(
            tween(ERROR_ANIM_DURATION)
        ) + fadeIn(
            tween(ERROR_ANIM_DURATION)
        ),
        exit = shrinkVertically(
            tween(ERROR_ANIM_DURATION)
        ) + fadeOut(
            tween(ERROR_ANIM_DURATION)
        ),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = DesignKitTheme.typography.labelMedium,
            color = DesignKitTheme.color.error
        )
    }
}

@Composable
private fun Gender.toLabel(): String = when (this) {
    Gender.MALE -> stringResource(R.string.profile_gender_male)
    Gender.FEMALE -> stringResource(R.string.profile_gender_female)
}

@Composable
private fun Target.toLabel(): String = when (this) {
    Target.RELATIONSHIPS ->
        stringResource(R.string.profile_goal_relationships)
    Target.FRIENDSHIP ->
        stringResource(R.string.profile_goal_friendship)
}

@Composable
private fun StaggeredField(
    index: Int,
    content: @Composable () -> Unit
) {
    val offsetY = remember { Animatable(INITIAL_OFFSET_Y) }
    val alpha = remember { Animatable(INITIAL_ALPHA) }

    LaunchedEffect(Unit) {
        delay(STAGGER_DELAY_MS * index)
        launch {
            offsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    Column(
        modifier = Modifier.graphicsLayer {
            translationY = offsetY.value
            this.alpha = alpha.value
        }
    ) {
        content()
    }
}
