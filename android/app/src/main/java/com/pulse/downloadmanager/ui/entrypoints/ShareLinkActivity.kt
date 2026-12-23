package com.pulse.downloadmanager.ui.entrypoints

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.pulse.downloadmanager.ui.MainActivity

class ShareLinkActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent.action == Intent.ACTION_SEND &&
            intent.type == "text/plain"
        ) {
            val sharedText = intent
                .getStringExtra(Intent.EXTRA_TEXT)
                ?.trim()

            if (!sharedText.isNullOrEmpty()) {
                val mainIntent = Intent(
                    this,
                    MainActivity::class.java
                ).apply {
                    action = MainActivity.ACTION_OPEN_SHARED_TEXT

                    putExtra(
                        MainActivity.EXTRA_SHARED_TEXT,
                        sharedText
                    )

                    flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                }

                startActivity(mainIntent)
            }
        }

        finish()
    }
}