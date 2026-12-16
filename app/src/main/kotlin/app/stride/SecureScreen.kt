package app.stride

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

private var holders=0

/** Blocks screenshots while any private screen is showing. Screens overlap during navigation, so only the last one out clears it. */
@Composable internal fun SecureScreen() {
    val context=LocalContext.current
    DisposableEffect(Unit) {
        val window=generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<android.app.Activity>().firstOrNull()?.window
        val flag=android.view.WindowManager.LayoutParams.FLAG_SECURE
        holders++
        window?.addFlags(flag)
        onDispose { if(--holders==0) window?.clearFlags(flag) }
    }
}
