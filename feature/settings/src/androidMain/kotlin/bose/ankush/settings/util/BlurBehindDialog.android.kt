package bose.ankush.settings.util

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties

// Ignored below Android 12, and while the system has window blurs off (battery saver, some devices).
// The default dim stays on, so the dialog reads the same without the blur.
internal actual fun blurBehindDialogProperties(): DialogProperties =
    DialogProperties(blurBehindRadius = 16.dp)
