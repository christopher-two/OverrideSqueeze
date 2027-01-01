package org.override.squeeze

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
import org.override.squeeze.core.navigation.IncomingImages
import org.override.squeeze.core.navigation.InitialDestination
import org.override.squeeze.core.ui.theme.OverrideSqueezeTheme
import org.override.squeeze.feature.navigation.SqueezeApp

class MainActivity : ComponentActivity() {

    private var pendingImages by mutableStateOf<IncomingImages?>(null)
    private var pendingDestination by mutableStateOf<InitialDestination?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            handleIntent(intent)
        }
        enableEdgeToEdge()
        setContent {
            OverrideSqueezeTheme {
                SqueezeApp(
                    onExit = ::finish,
                    incomingImages = pendingImages,
                    onIncomingImagesConsumed = { pendingImages = null },
                    initialDestination = pendingDestination,
                    onInitialDestinationConsumed = { pendingDestination = null },
                    onImagesDropped = { uris ->
                        if (uris.isNotEmpty()) pendingImages = IncomingImages(uris)
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        extractShortcutDestination(intent)?.let { pendingDestination = it }
        extractIncomingImages(intent)?.let { pendingImages = it }
    }

    private fun extractShortcutDestination(intent: Intent): InitialDestination? =
        when (intent.getStringExtra(EXTRA_SHORTCUT_DESTINATION)) {
            SHORTCUT_OPTIMIZE -> InitialDestination.Optimize
            SHORTCUT_RESULT -> InitialDestination.Result
            else -> null
        }

    private fun extractIncomingImages(intent: Intent): IncomingImages? {
        val declaredImage = intent.type?.startsWith("image/") == true
        val clipImage = intent.clipData?.description?.getMimeType(0)?.startsWith("image/") == true
        if (!declaredImage && !clipImage) return null

        val candidates = mutableListOf<Uri>()
        when (intent.action) {
            Intent.ACTION_SEND -> intent.streamUri()?.let(candidates::add)
            Intent.ACTION_SEND_MULTIPLE -> candidates += intent.streamUris()
            Intent.ACTION_VIEW -> intent.data?.let(candidates::add)
        }
        intent.clipData?.let { clip ->
            for (index in 0 until clip.itemCount) {
                clip.getItemAt(index).uri?.let(candidates::add)
            }
        }
        val uris = candidates
            .distinct()
            .filter { uri ->
                val scheme = uri.scheme ?: return@filter false
                (scheme == "content" || scheme == "file") &&
                    (declaredImage || contentResolver.getType(uri)?.startsWith("image/") == true)
            }
        return uris.takeIf { it.isNotEmpty() }?.let { IncomingImages(it.map(Uri::toString)) }
    }

    @Suppress("DEPRECATION")
    private fun Intent.streamUri(): Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
    } else {
        getParcelableExtra(Intent.EXTRA_STREAM)
    }

    @Suppress("DEPRECATION")
    private fun Intent.streamUris(): List<Uri> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
    } else {
        getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
    }

    private companion object {
        const val EXTRA_SHORTCUT_DESTINATION = "shortcut_destination"
        const val SHORTCUT_OPTIMIZE = "optimize"
        const val SHORTCUT_RESULT = "result"
    }
}
