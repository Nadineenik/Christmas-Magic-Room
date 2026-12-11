package com.nadinee.christmasmagicroom.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.nadinee.christmasmagicroom.model.LightingMode
import com.nadinee.christmasmagicroom.model.SceneLayoutConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun RoomArtworkLayer(
    config: SceneLayoutConfig,
    lightingMode: LightingMode,
    illumination: Float,
    beatIntensity: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var loadedBitmap by remember(config.drawableName, config.imageUrl) {
        mutableStateOf<ImageBitmap?>(null)
    }

    LaunchedEffect(config.drawableName, config.imageUrl) {
        loadedBitmap = withContext(Dispatchers.IO) {
            val resId = context.resources.getIdentifier(
                config.drawableName,
                "drawable",
                context.packageName
            )
            if (resId != 0) {
                BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()
            } else {
                loadRemoteBitmap(config.imageUrl)?.asImageBitmap()
            }
        }
    }

    val targetBrightness = if (lightingMode == LightingMode.FESTIVE) 1.08f else 0.86f
    val musicalBoost = if (isPlaying) beatIntensity * 0.12f else 0f
    val effectiveScale = (0.24f + (targetBrightness - 0.24f) * illumination + musicalBoost).coerceIn(0.2f, 1.25f)

    val colorMatrix = remember(effectiveScale) {
        ColorMatrix().apply {
            setToScale(effectiveScale, effectiveScale, effectiveScale * 0.96f, 1f)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF140D0A))) {
        val bitmap = loadedBitmap
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Уютная рождественская комната с кошкой Мосей",
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(colorMatrix),
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CozyIllustratedRoomFallback(
                scale = effectiveScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun loadRemoteBitmap(urlString: String): Bitmap? {
    return runCatching {
        val connection = URL(urlString).openConnection() as HttpURLConnection
        connection.connectTimeout = 7000
        connection.readTimeout = 7000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
        connection.connect()
        val contentType = connection.contentType ?: ""
        if (connection.responseCode in 200..299 && contentType.startsWith("image")) {
            connection.inputStream.use { BitmapFactory.decodeStream(it) }
        } else {
            null
        }
    }.getOrNull()
}

@Composable
private fun CozyIllustratedRoomFallback(
    scale: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = scale.coerceIn(0.25f, 1.2f)

        // Warm Nordic wood cabin wall & floor
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF2B1C16).copy(alpha = 1f),
                    Color(0xFF1E130F),
                    Color(0xFF150D0A)
                )
            )
        )

        // Floor carpet
        drawRoundRect(
            color = Color(0xFF5D2621).copy(alpha = 0.7f * s),
            topLeft = Offset(w * 0.14f, h * 0.66f),
            size = Size(w * 0.76f, h * 0.28f),
            cornerRadius = CornerRadius(32f, 32f)
        )

        // Winter night window
        val winX = w * 0.30f
        val winY = h * 0.12f
        val winW = w * 0.40f
        val winH = h * 0.44f
        drawRoundRect(
            color = Color(0xFF20354A),
            topLeft = Offset(winX, winY),
            size = Size(winW, winH),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = Color(0xFF3E271E),
            topLeft = Offset(winX + winW * 0.485f, winY),
            size = Size(winW * 0.03f, winH)
        )
        drawRoundRect(
            color = Color(0xFF3E271E),
            topLeft = Offset(winX, winY + winH * 0.485f),
            size = Size(winW, winH * 0.03f)
        )

        // Christmas Tree silhouette on the left
        val treePath = Path().apply {
            moveTo(w * 0.14f, h * 0.14f)
            lineTo(w * 0.26f, h * 0.72f)
            lineTo(w * 0.02f, h * 0.72f)
            close()
        }
        drawPath(treePath, color = Color(0xFF133622))

        // Fireplace on the right
        drawRoundRect(
            color = Color(0xFF3C251C),
            topLeft = Offset(w * 0.74f, h * 0.34f),
            size = Size(w * 0.24f, h * 0.44f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawRoundRect(
            color = Color(0xFF1A0D09),
            topLeft = Offset(w * 0.78f, h * 0.50f),
            size = Size(w * 0.16f, h * 0.26f),
            cornerRadius = CornerRadius(24f, 24f)
        )

        // Cozy Mosya silhouette on the rug before the fireplace
        drawOval(
            color = Color(0xFF5D534D),
            topLeft = Offset(w * 0.58f, h * 0.68f),
            size = Size(w * 0.14f, h * 0.09f)
        )
        drawCircle(
            color = Color(0xFF726760),
            radius = w * 0.032f,
            center = Offset(w * 0.62f, h * 0.67f)
        )
    }
}
