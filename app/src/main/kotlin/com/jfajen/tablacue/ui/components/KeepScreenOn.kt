package com.jfajen.tablacue.ui.components

import android.app.Activity
import android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext

/**
 * Keeps the screen on while this composable is in the composition.
 * Use in performance mode to prevent screen timeout during a solo.
 */
@Composable
fun KeepScreenOn() {
    val context = LocalContext.current
    val window = (context as? Activity)?.window

    DisposableEffect(Unit) {
        window?.addFlags(FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(FLAG_KEEP_SCREEN_ON)
        }
    }
}
