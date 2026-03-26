package com.prod.designkit.tokens

import android.hardware.SensorManager
import androidx.compose.ui.unit.dp

object ComponentDefaults {
    object Divider {
        val thickness = 0.5.dp
        const val alpha = 0.3f
    }

    object Avatar {
        val size = 64.dp
        val none = 0.dp
    }

    object BottomSheet {
        const val scrimAlpha = 0.4f
        val sectionItemSpacing = 0.dp
        val dragHandleWidth = 40.dp
        val dragHandleHeight = 4.dp
        val dragHandleRadius = 2.dp
        val dragHandleAlpha = 0.4f
    }

    object DatePicker {
        val inputBorderWidth = 1.dp
        val gridSpacing = 2.dp
        val dayCellPadding = 2.dp
    }

    object TextField {
        val maxSuggestionsHeight = 160.dp
        val inputBorderWidth = 1.dp
        val suggestionDividerAlpha = 0.35f
    }

    object Dropdown {
        val maxMenuHeight = 240.dp
        val fieldBorderWidth = 1.dp
        val iconRotationExpanded = 180f
        val iconRotationCollapsed = 0f
    }

    object Snackbar {
        val iconSize = 20.dp
        val closeIconSize = 18.dp
        val borderWidth = 1.dp
        const val backgroundAlpha = 0.95f
        const val borderAlpha = 0.6f
    }

    object Button {
        val shimmerHighlightAlpha = 0.5f
    }

    object Fab {
        val iconSizeSmall = 18.dp
        val iconSizeDefault = 24.dp
        val iconSizeLarge = 36.dp
    }

    object Shimmer {
        val highlightAlpha = 0.1f
        val highlightWidthFactor = 0.65f
        val xTravelMultiplier = 4f
        val xStartOffsetMultiplier = 2f
    }

    object Stepper {
        val stepHeight = 4.dp
        val stepSpacing = 6.dp
    }

    object SwipeCard {
        const val swipeThresholdFraction = 0.4f
        const val velocityThreshold = 1200f
        const val maxRotationDegrees = 15f
        const val swipeAnimationDuration = 250
        const val labelAppearFraction = 0.1f
        const val flyAwayMultiplier = 1.5f
        const val defaultVisibleBehindCards = 2
        const val stackScaleStep = 0.04f
        val stackOffsetY = 28.dp
    }

    object ShakeHandshake {
        const val shakeThreshold = 12f
        const val shakeDurationMs = 1500L
        const val bleScanTimeoutMs = 10_000L
        val shakeSampleIntervalUs = SensorManager.SENSOR_DELAY_GAME
    }

    object Cashback {
        const val totalDurationMs = 48 * 60 * 60 * 1000L
        const val urgentThreshold = 0.5f
        const val criticalThreshold = 0.25f
        const val tickIntervalMs = 1000L
        const val pulseMinScale = 1f
        const val pulseMaxScale = 1.08f
        val iconSize = 28.dp
        val borderWidth = 1.5.dp
    }
}
