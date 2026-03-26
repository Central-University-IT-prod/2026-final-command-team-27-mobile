package com.prod.designkit.components.swipe

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Stable
class SwipeStackController {
    private val _dismissFlow = MutableSharedFlow<SwipeDirection>(
        extraBufferCapacity = 1
    )
    internal val dismissFlow = _dismissFlow.asSharedFlow()

    fun dismiss(direction: SwipeDirection) {
        _dismissFlow.tryEmit(direction)
    }
}

@Composable
fun rememberSwipeStackController(): SwipeStackController {
    return remember { SwipeStackController() }
}
