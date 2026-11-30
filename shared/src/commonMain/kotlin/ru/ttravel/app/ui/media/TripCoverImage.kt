package ru.ttravel.app.ui.media

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.readRawBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
expect fun rememberGalleryImagePicker(
    onImagePicked: (ByteArray) -> Unit
): () -> Unit

expect fun decodeImageBitmap(bytes: ByteArray): ImageBitmap?

object TripCoverCache {
    private val cache = mutableMapOf<String, ImageBitmap>()

    fun get(url: String): ImageBitmap? = cache[url]

    fun put(url: String, bitmap: ImageBitmap) {
        if (cache.size > 40) {
            cache.clear()
        }
        cache[url] = bitmap
    }
}

private val coverHttpClient by lazy { HttpClient() }

/**
 * Отображает обложку поездки (из локально выбранных байтов или по URL из Supabase Storage)
 * с мягким затемнением для читаемости белого текста поверх фото.
 */
@Composable
fun TripCoverBackground(
    coverUrl: String?,
    localPreviewBytes: ByteArray? = null,
    modifier: Modifier = Modifier
) {
    val previewBitmap = remember(localPreviewBytes) {
        localPreviewBytes?.let { decodeImageBitmap(it) }
    }

    var remoteBitmap by remember(coverUrl) {
        mutableStateOf(coverUrl?.let { TripCoverCache.get(it) })
    }

    LaunchedEffect(coverUrl) {
        if (coverUrl.isNullOrBlank()) {
            remoteBitmap = null
            return@LaunchedEffect
        }
        val cached = TripCoverCache.get(coverUrl)
        if (cached != null) {
            remoteBitmap = cached
            return@LaunchedEffect
        }
        runCatching {
            val bytes = coverHttpClient.get(coverUrl).readRawBytes()
            val bmp = withContext(Dispatchers.Default) { decodeImageBitmap(bytes) }
            if (bmp != null) {
                TripCoverCache.put(coverUrl, bmp)
                remoteBitmap = bmp
            }
        }
    }

    val activeBitmap = previewBitmap ?: remoteBitmap
    if (activeBitmap != null) {
        Box(modifier = modifier) {
            Image(
                bitmap = activeBitmap,
                contentDescription = "Обложка поездки",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.22f),
                                Color.Black.copy(alpha = 0.56f)
                            )
                        )
                    )
            )
        }
    }
}
