package com.nuvio.app.core.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.isAndroidTv

/**
 * Tracks whether focus currently sits inside the floating top navigation bar so [RootTabHost]
 * can avoid calling `clearFocus()` when switching tabs directly via Left/Right D-pad movement.
 */
internal object TopBarFocus {
    var hasFocus: Boolean = false
}

/**
 * Declarative native Compose focus indicator for Android TV and keyboard navigation.
 *
 * Uses Compose's built-in `onFocusChanged` and `LocalInputModeManager` with zero custom
 * `dispatchKeyEvent` interception or re-entrant `onEnter`/`onExit` focus requests.
 */
internal fun Modifier.nuvioFocusBorder(
    shape: Shape = RoundedCornerShape(12.dp),
    borderWidth: Dp = 3.dp,
): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val inputModeManager = LocalInputModeManager.current
    val tokens = MaterialTheme.nuvio
    val showRing = isFocused && (isAndroidTv || inputModeManager.inputMode == InputMode.Keyboard)

    this
        .onFocusChanged { focusState ->
            isFocused = focusState.isFocused
        }
        .then(
            if (showRing) {
                Modifier
                    .border(
                        width = borderWidth + 2.dp,
                        color = Color(0xFF090A10),
                        shape = shape,
                    )
                    .border(
                        width = borderWidth,
                        color = tokens.colors.focusRing,
                        shape = shape,
                    )
            } else {
                Modifier
            },
        )
}

/**
 * Convenience helper for checking whether focus highlights/auto-focus should engage for
 * remote/keyboard users without locking touch users out.
 */
@Composable
internal fun rememberIsTvOrKeyboardInput(): Boolean {
    val inputModeManager = LocalInputModeManager.current
    return isAndroidTv || inputModeManager.inputMode == InputMode.Keyboard
}
