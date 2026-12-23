package com.pulse.downloadmanager.ui.youtube

import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.pulse.downloadmanager.R
import dagger.hilt.android.AndroidEntryPoint

/** Minimal WebView used only to sign in to YouTube so its cookies can be exported for yt-dlp. */
@AndroidEntryPoint
class YoutubeLoginActivity : ComponentActivity() {

    private val viewModel: YoutubeLoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LaunchedEffect(viewModel) {
                viewModel.events.collect { event ->
                    when (event) {
                        is YoutubeLoginEvent.CookiesExported -> {
                            val message = if (event.count > 0) {
                                getString(
                                    R.string.cookies_saved_count,
                                    event.count
                                )
                            } else {
                                getString(R.string.cookies_none)
                            }

                            Toast.makeText(
                                this@YoutubeLoginActivity,
                                message,
                                Toast.LENGTH_LONG
                            ).show()

                            finish()
                        }

                        is YoutubeLoginEvent.ExportFailed -> {
                            Toast.makeText(
                                this@YoutubeLoginActivity,
                                event.message,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }

            MaterialTheme {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "YouTube",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(Modifier.weight(1f))

                        Button(
                            onClick = {
                                viewModel.exportCookiesFromWebView()
                            }
                        ) {
                            Text(stringResource(R.string.done))
                        }
                    }

                    AndroidView(
                        factory = { context ->
                            WebView(context).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true

                                CookieManager.getInstance()
                                    .setAcceptCookie(true)

                                CookieManager.getInstance()
                                    .setAcceptThirdPartyCookies(
                                        this,
                                        true
                                    )

                                webViewClient = WebViewClient()
                                loadUrl("https://www.youtube.com")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}