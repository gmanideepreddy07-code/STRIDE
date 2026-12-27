package app.stride

import android.app.Activity
import android.content.ContextWrapper
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import java.util.WeakHashMap

private val windowHolders=WeakHashMap<Window,Int>()

/** Blocks screenshots while any private screen is showing. Screens overlap during navigation, so only the last one out clears it. */
@Composable internal fun SecureScreen() {
    val context=LocalContext.current
    DisposableEffect(context) {
        val window=generateSequence(context) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull()?.window
        val flag=WindowManager.LayoutParams.FLAG_SECURE
        if(window!=null) {
            windowHolders[window]=(windowHolders[window] ?: 0)+1
            window.addFlags(flag)
        }
        onDispose {
            if(window!=null) {
                val remaining=((windowHolders[window] ?: 1)-1).coerceAtLeast(0)
                if(remaining==0) {
                    windowHolders.remove(window)
                    window.clearFlags(flag)
                } else windowHolders[window]=remaining
            }
        }
    }
}
