package com.pulse.downloadmanager.ui.theme

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.pulse.downloadmanager.ui.components.PulseBackdrop

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is android.content.ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

@Composable
fun PulseTheme(dark: Boolean, content: @Composable () -> Unit) {
    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFF8FB0FF),
            onPrimary = Color(0xFF06173F),
            primaryContainer = Color(0xFF1D3266),
            onPrimaryContainer = Color(0xFFDCE6FF),
            secondary = Color(0xFFB7A8FF),
            secondaryContainer = Color(0xFF2B2845),
            onSecondaryContainer = Color(0xFFDAD4FF),
            tertiary = Color(0xFF8FE7F7),
            background = Color(0xFF080C16),
            onBackground = Color(0xFFEDF0F8),
            surface = Color(0xFF111726),
            onSurface = Color(0xFFEDF0F8),
            surfaceVariant = Color(0xFF1B2130),
            onSurfaceVariant = Color(0xFFB2BACB),
            surfaceContainer = Color(0xFF171E2D),
            surfaceContainerHigh = Color(0xFF212A3D),
            surfaceContainerLow = Color(0xFF101623),
            outline = Color(0xFF4A5573),
            outlineVariant = Color(0xFF2E3852)
        )
    } else {
        lightColorScheme(
            primary = PulseBlue,
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFDCE6FF),
            onPrimaryContainer = Color(0xFF0B2A6B),
            secondary = PulseViolet,
            secondaryContainer = Color(0xFFE9E2FF),
            onSecondaryContainer = Color(0xFF31235C),
            tertiary = Color(0xFF0E8FAE),
            background = Color(0xFFF2F5FD),
            onBackground = Color(0xFF141826),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF141826),
            surfaceVariant = Color(0xFFEDEFF6),
            onSurfaceVariant = Color(0xFF5A6172),
            surfaceContainer = Color(0xFFEDEFF6),
            surfaceContainerHigh = Color(0xFFE2E6F0),
            surfaceContainerLow = Color(0xFFF0F1F7),
            outline = Color(0xFFC0C7D8),
            outlineVariant = Color(0xFFD6DAE6)
        )
    }

    MaterialTheme(colorScheme = scheme) {
        val view = LocalView.current
        val activity = remember(view) { view.context.findActivity() }

        SideEffect {
            val window = activity?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }

        Surface(
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                PulseBackdrop()
                content()
            }
        }
    }
}
