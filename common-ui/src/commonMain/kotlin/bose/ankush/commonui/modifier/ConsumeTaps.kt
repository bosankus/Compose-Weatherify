package bose.ankush.commonui.modifier

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Swallows taps on empty areas so they don't reach what is underneath, such as a sheet's scrim.
 * Used instead of an empty `clickable`, which plays the system click sound since Compose 1.13
 * and is announced as a button by screen readers.
 */
fun Modifier.consumeTaps(): Modifier = pointerInput(Unit) { detectTapGestures {} }
