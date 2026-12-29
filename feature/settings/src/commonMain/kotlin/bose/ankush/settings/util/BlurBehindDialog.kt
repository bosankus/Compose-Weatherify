package bose.ankush.settings.util

import androidx.compose.ui.window.DialogProperties

/** Dialog properties that blur the screen behind the dialog where the platform can (Android 12+). */
internal expect fun blurBehindDialogProperties(): DialogProperties
