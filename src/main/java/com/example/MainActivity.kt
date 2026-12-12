package com.example

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.navigation.IncomingSharePayload
import com.example.navigation.IsItChrueApp
import com.example.ui.theme.IsItChrueTheme

class MainActivity : ComponentActivity() {

    private var pendingShare by mutableStateOf<IncomingSharePayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pendingShare = extractSharePayload(intent)

        enableEdgeToEdge()
        setContent {
            IsItChrueTheme {
                IsItChrueApp(
                    incomingShare = pendingShare,
                    onConsumeIncomingShare = { pendingShare = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val incoming = extractSharePayload(intent)
        if (incoming != null) {
            pendingShare = incoming
        }
    }

    private fun extractSharePayload(intent: Intent?): IncomingSharePayload? {
        if (intent?.action != Intent.ACTION_SEND) return null
        val type = intent.type ?: return null
        val sharedText = if (type.startsWith("text/")) {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() }
        } else {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() }
        }
        val sharedImageUri: Uri? = if (type.startsWith("image/")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
        } else {
            null
        }
        if (sharedText == null && sharedImageUri == null) return null
        return IncomingSharePayload(
            text = sharedText,
            imageUri = sharedImageUri
        )
    }
}
