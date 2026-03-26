package com.prod.meetup_verify.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.buttons.DesignKitIconButton
import com.prod.meetup_verify.R
import com.prod.meetup_verify.shake.HandshakeState
import com.prod.meetup_verify.shake.rememberShakeHandshake
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private val PHONE_ICON_SIZE = 64.dp
private val PHONE_GAP = 16.dp
private const val WOBBLE_ANGLE_WAITING = 8f
private const val WOBBLE_ANGLE_SHAKING = 20f
private const val PHASE_CROSSFADE_MS = 400

private fun blePermissionsGranted(context: android.content.Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    } else {
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
}

@Composable
fun MeetupVerifyScreen(
    matchId: String,
    onNavigateBack: () -> Unit,
    onVerified: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MeetupVerifyViewModel = koinViewModel(
        parameters = { parametersOf(matchId) }
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permissionsGranted by remember { mutableStateOf(blePermissionsGranted(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it }
    }

    LaunchedEffect(Unit) {
        if (!permissionsGranted) {
            val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_ADVERTISE,
                    Manifest.permission.BLUETOOTH_CONNECT
                )
            } else {
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            permissionLauncher.launch(permissions)
        }
    }

    val handshake = rememberShakeHandshake(
        matchId = matchId,
        enabled = permissionsGranted
    ) { _ ->
        viewModel.onHandshakeStateChanged(HandshakeState.CONFIRMED)
    }

    LaunchedEffect(handshake.state) {
        if (handshake.state != HandshakeState.CONFIRMED) {
            viewModel.onHandshakeStateChanged(handshake.state)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag(MeetupVerifyTestTags.SCREEN)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DesignKitTheme.color.background,
                        DesignKitTheme.color.background.copy(alpha = 0.85f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(DesignKitTheme.spacing.screenHorizontal)
        ) {
            DesignKitIconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag(MeetupVerifyTestTags.BACK_BUTTON)
            )

            Spacer(Modifier.height(DesignKitTheme.spacing.xxxl))

            PhaseContent(
                phase = state.phase,
                onRetry = viewModel::onRetry,
                modifier = Modifier.weight(1f)
            )
        }

        MeetupVerifySuccessOverlay(
            visible = state.phase is VerifyPhase.Success,
            onDismiss = onVerified
        )
    }
}

@Composable
internal fun PhaseContent(
    phase: VerifyPhase,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = phase,
        modifier = modifier,
        transitionSpec = {
            fadeIn(tween(PHASE_CROSSFADE_MS)) togetherWith
                fadeOut(tween(PHASE_CROSSFADE_MS))
        },
        label = "phase_content"
    ) { current ->
        val phaseTag = when (current) {
            is VerifyPhase.WaitingToShake -> MeetupVerifyTestTags.WAITING_CONTENT
            is VerifyPhase.Shaking -> MeetupVerifyTestTags.SHAKING_CONTENT
            is VerifyPhase.Searching -> MeetupVerifyTestTags.SEARCHING_CONTENT
            is VerifyPhase.Claiming -> MeetupVerifyTestTags.CLAIMING_CONTENT
            is VerifyPhase.Failed -> MeetupVerifyTestTags.FAILED_CONTENT
            is VerifyPhase.Success -> MeetupVerifyTestTags.SUCCESS_OVERLAY
        }
        Column(
            modifier = Modifier.fillMaxSize().testTag(phaseTag),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (current) {
                is VerifyPhase.WaitingToShake -> WaitingContent()
                is VerifyPhase.Shaking -> ShakingContent()
                is VerifyPhase.Searching -> SearchingContent()
                is VerifyPhase.Claiming -> ClaimingContent()
                is VerifyPhase.Failed -> FailedContent(onRetry = onRetry)
                is VerifyPhase.Success -> Unit
            }
        }
    }
}

@Composable
private fun WaitingContent() {
    ShakeIllustration(wobbleAngle = WOBBLE_ANGLE_WAITING, speed = 1000)

    Spacer(Modifier.height(DesignKitTheme.spacing.xxxl))

    Text(
        text = stringResource(R.string.meetup_waiting_title),
        style = DesignKitTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = DesignKitTheme.color.onBackground,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(DesignKitTheme.spacing.xs))

    Text(
        text = stringResource(R.string.meetup_waiting_subtitle),
        style = DesignKitTheme.typography.bodyMedium,
        color = DesignKitTheme.color.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(
            horizontal = DesignKitTheme.spacing.xl
        )
    )
}

@Composable
private fun ShakingContent() {
    ShakeIllustration(wobbleAngle = WOBBLE_ANGLE_SHAKING, speed = 400)

    Spacer(Modifier.height(DesignKitTheme.spacing.xxxl))

    Text(
        text = stringResource(R.string.meetup_shaking_title),
        style = DesignKitTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = DesignKitTheme.color.primary,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(DesignKitTheme.spacing.xs))

    Text(
        text = stringResource(R.string.meetup_shaking_subtitle),
        style = DesignKitTheme.typography.bodyMedium,
        color = DesignKitTheme.color.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun SearchingContent() {
    CircularProgressIndicator(
        color = DesignKitTheme.color.primary,
        modifier = Modifier.size(PHONE_ICON_SIZE)
    )

    Spacer(Modifier.height(DesignKitTheme.spacing.xxxl))

    Text(
        text = stringResource(R.string.meetup_searching_title),
        style = DesignKitTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = DesignKitTheme.color.onBackground,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(DesignKitTheme.spacing.xs))

    Text(
        text = stringResource(R.string.meetup_searching_subtitle),
        style = DesignKitTheme.typography.bodyMedium,
        color = DesignKitTheme.color.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun ClaimingContent() {
    CircularProgressIndicator(
        color = DesignKitTheme.color.primary,
        modifier = Modifier.size(PHONE_ICON_SIZE)
    )

    Spacer(Modifier.height(DesignKitTheme.spacing.xxxl))

    Text(
        text = stringResource(R.string.meetup_claiming_title),
        style = DesignKitTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = DesignKitTheme.color.primary,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(DesignKitTheme.spacing.xs))

    Text(
        text = stringResource(R.string.meetup_claiming_subtitle),
        style = DesignKitTheme.typography.bodyMedium,
        color = DesignKitTheme.color.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun FailedContent(onRetry: () -> Unit) {
    Text(
        text = stringResource(R.string.meetup_failed_title),
        style = DesignKitTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = DesignKitTheme.color.error,
        textAlign = TextAlign.Center
    )

    Spacer(Modifier.height(DesignKitTheme.spacing.xs))

    Text(
        text = stringResource(R.string.meetup_failed_subtitle),
        style = DesignKitTheme.typography.bodyMedium,
        color = DesignKitTheme.color.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(
            horizontal = DesignKitTheme.spacing.xl
        )
    )

    Spacer(Modifier.height(DesignKitTheme.spacing.xl))

    DesignKitButton(
        text = stringResource(R.string.meetup_retry),
        onClick = onRetry,
        modifier = Modifier.fillMaxWidth(0.6f).testTag(MeetupVerifyTestTags.RETRY_BUTTON)
    )
}

@Composable
private fun ShakeIllustration(
    wobbleAngle: Float,
    speed: Int,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shake_wobble")

    val rotation by transition.animateFloat(
        initialValue = -wobbleAngle,
        targetValue = wobbleAngle,
        animationSpec = infiniteRepeatable(
            animation = tween(speed, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phone_rotation"
    )

    val horizontalBounce by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(speed, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phone_bounce"
    )

    val phoneColor = DesignKitTheme.color.primary

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PHONE_GAP),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.PhoneAndroid,
            contentDescription = null,
            tint = phoneColor,
            modifier = Modifier
                .size(PHONE_ICON_SIZE)
                .rotate(rotation)
                .offset(x = horizontalBounce.dp)
        )

        Icon(
            imageVector = Icons.Filled.PhoneAndroid,
            contentDescription = null,
            tint = phoneColor.copy(alpha = 0.7f),
            modifier = Modifier
                .size(PHONE_ICON_SIZE)
                .rotate(-rotation)
                .offset(x = (-horizontalBounce).dp)
        )
    }
}
