package com.prod.designkit.utils

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val KEYBOARD_SETTLE_DELAY = 300L

fun Modifier.bringIntoViewOnFocus(): Modifier = composed {
    val requester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()

    this
        .bringIntoViewRequester(requester)
        .onFocusEvent { state ->
            if (state.hasFocus) {
                scope.launch {
                    delay(KEYBOARD_SETTLE_DELAY)
                    requester.bringIntoView()
                }
            }
        }
}
