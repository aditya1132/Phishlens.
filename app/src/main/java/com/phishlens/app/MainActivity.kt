package com.phishlens.app

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.phishlens.app.ui.navigation.PhishLensNavHost
import com.phishlens.app.ui.theme.MyApplicationTheme
import com.phishlens.app.ui.viewmodel.PhishLensViewModel
import com.phishlens.app.ui.viewmodel.PhishLensViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: PhishLensViewModel by viewModels {
        PhishLensViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle incoming Android ACTION_SEND, ACTION_SEND_MULTIPLE, or ACTION_VIEW intents
        handleIncomingIntent(intent)

        // Handle deep link target screens
        val initialScreen = intent.getStringExtra("OPEN_SCREEN")

        setContent {
            MyApplicationTheme {
                PhishLensNavHost(viewModel = viewModel, initialScreen = initialScreen)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkDefaultBrowserStatus()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return

        when (intent.action) {
            Intent.ACTION_VIEW -> {
                val dataUri = intent.data
                if (dataUri != null) {
                    val scheme = dataUri.scheme?.lowercase()
                    val type = intent.type?.lowercase()
                    val path = dataUri.path?.lowercase()
                    if (scheme == "http" || scheme == "https") {
                        val url = dataUri.toString()
                        viewModel.handleInterceptedLink(url)
                    } else if (type == "application/vnd.android.package-archive" || path?.endsWith(".apk") == true) {
                        viewModel.handleSharedApkUri(dataUri)
                    }
                }
            }
            Intent.ACTION_SEND -> {
                val type = intent.type
                if (type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!sharedText.isNullOrBlank()) {
                        viewModel.setSharedIntakeText(sharedText)
                    }
                } else if (type == "application/vnd.android.package-archive" || type == "application/octet-stream") {
                    val apkUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                    }
                    if (apkUri != null) {
                        viewModel.handleSharedApkUri(apkUri)
                    }
                } else if (type?.startsWith("image/") == true) {
                    val imageUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                    }
                    if (imageUri != null) {
                        loadBitmapFromUri(imageUri)?.let { bitmap ->
                            viewModel.setSharedIntakeBitmap(bitmap)
                        }
                    }
                }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val type = intent.type
                if (type?.startsWith("image/") == true) {
                    val imageUris: List<Uri>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
                    }
                    imageUris?.firstOrNull()?.let { uri ->
                        loadBitmapFromUri(uri)?.let { bitmap ->
                            viewModel.setSharedIntakeBitmap(bitmap)
                        }
                    }
                }
            }
        }
    }

    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
            }
        } catch (e: Exception) {
            null
        }
    }
}
