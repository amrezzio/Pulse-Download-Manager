package com.pulse.downloadmanager.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import java.util.UUID

data class SharedTextEvent(
    val id: String,
    val text: String
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    companion object {
        const val ACTION_OPEN_SHARED_TEXT =
            "com.pulse.downloadmanager.action.OPEN_SHARED_TEXT"

        const val EXTRA_SHARED_TEXT =
            "com.pulse.downloadmanager.extra.SHARED_TEXT"
    }

    private var sharedTextEvent by mutableStateOf<SharedTextEvent?>(null)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(PulseLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        requestNotificationPermission()

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            PulseRoot(
                sharedTextEvent = sharedTextEvent
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action != ACTION_OPEN_SHARED_TEXT) return

        val text = intent
            .getStringExtra(EXTRA_SHARED_TEXT)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: return

        sharedTextEvent = SharedTextEvent(
            id = UUID.randomUUID().toString(),
            text = text
        )
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < 29) {
            val storageGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED

            if (!storageGranted) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    8
                )
            }
        }

        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    7
                )
            }
        }
    }
}

object PulseLocale {

    fun wrap(context: Context): Context {
        val lang = Prefs.language(context)

        if (lang.isBlank()) return context

        val locale = Locale.forLanguageTag(lang)
        val config = Configuration(context.resources.configuration)

        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }
}