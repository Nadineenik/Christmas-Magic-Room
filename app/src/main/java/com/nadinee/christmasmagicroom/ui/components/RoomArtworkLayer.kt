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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.nadinee.christmasmagicroom.model.LightingMode
import com.nadinee.christmasmagicroom.model.SceneLayoutConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun RoomArtworkLayer(
    config: SceneLayoutConfig,
    isLandscape: Boolean,
    lightingMode: LightingMode,
    illumination: Float,
    beatIntensity: Float,
    isPlaying: Boolean,
    customPhotoVersion: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var loadedBitmap by remember(config.drawableName, config.imageUrl, customPhotoVersion) {
        mutableStateOf<ImageBitmap?>(null)
    }

    LaunchedEffect(config.drawableName, config.imageUrl, customPhotoVersion) {
        loadedBitmap = withContext(Dispatchers.IO) {
            val customFile = File(context.filesDir, config.customFileName)
            if (customFile.exists()) {
                decodeSampledFile(customFile.absolutePath, maxDim = 2048)?.asImageBitmap()
            } else {
                val resId = context.resources.getIdentifier(
                    config.drawableName,
                    "drawable",
                    context.packageName
                )
                if (resId != 0) {
                    BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()
                } else {
                    (loadRemoteBitmap(config.imageUrl) ?: loadRemoteBitmap(config.fallbackImageUrl))
                        ?.asImageBitmap()
                }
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
                config = config,
                isLandscape = isLandscape,
                scale = effectiveScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun decodeSampledFile(path: String, maxDim: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    var sampleSize = 1
    while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
        sampleSize *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return BitmapFactory.decodeFile(path, opts)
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
    config: SceneLayoutConfig,
    isLandscape: Boolean,
    scale: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val s = scale.coerceIn(0.25f, 1.2f)

        // Warm Nordic wood walls
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF281914),
                    Color(0xFF3E261C),
                    Color(0xFF231510)
                )
            )
        )

        // Wooden floorboards
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF352017), Color(0xFF1A0F0B)),
                startY = h * 0.65f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.65f),
            size = Size(w, h * 0.35f)
        )

        // Cozy patterned rug
        drawOval(
            color = Color(0xFF6B2222).copy(alpha = 0.85f * s),
            topLeft = Offset(w * 0.14f, h * 0.67f),
            size = Size(w * 0.72f, h * 0.25f)
        )
        drawOval(
            color = Color(0xFFD2A45A).copy(alpha = 0.28f * s),
            topLeft = Offset(w * 0.18f, h * 0.69f),
            size = Size(w * 0.64f, h * 0.21f),
            style = Stroke(width = 3f)
        )

        // Winter evening window aligned to config.windowSnowBox
        val winX = config.windowSnowBox.left * w
        val winY = config.windowSnowBox.top * h
        val winW = config.windowSnowBox.width * w
        val winH = config.windowSnowBox.height * h

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0E213C), Color(0xFF21466E)),
                startY = winY,
                endY = winY + winH
            ),
            topLeft = Offset(winX, winY),
            size = Size(winW, winH),
            cornerRadius = CornerRadius(14f, 14f)
        )

        // Snowy hills & pines inside window
        drawOval(
            color = Color(0xFFDDE8F4).copy(alpha = 0.9f),
            topLeft = Offset(winX + winW * 0.04f, winY + winH * 0.78f),
            size = Size(winW * 0.92f, winH * 0.24f)
        )
        val outerPine = Path().apply {
            moveTo(winX + winW * 0.22f, winY + winH * 0.48f)
            lineTo(winX + winW * 0.34f, winY + winH * 0.84f)
            lineTo(winX + winW * 0.10f, winY + winH * 0.84f)
            close()
        }
        drawPath(outerPine, color = Color(0xFF1A3A3A))
        val outerPine2 = Path().apply {
            moveTo(winX + winW * 0.76f, winY + winH * 0.44f)
            lineTo(winX + winW * 0.90f, winY + winH * 0.84f)
            lineTo(winX + winW * 0.62f, winY + winH * 0.84f)
            close()
        }
        drawPath(outerPine2, color = Color(0xFF163234))

        // Window wooden frame & crossbars
        drawRoundRect(
            color = Color(0xFF3E261B),
            topLeft = Offset(winX, winY),
            size = Size(winW, winH),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = 10f)
        )
        drawRect(
            color = Color(0xFF3E261B),
            topLeft = Offset(winX + winW * 0.485f, winY),
            size = Size(winW * 0.03f, winH)
        )
        drawRect(
            color = Color(0xFF3E261B),
            topLeft = Offset(winX, winY + winH * 0.485f),
            size = Size(winW, winH * 0.03f)
        )

        // Armchair + plaid throw + side table
        val chairX = if (isLandscape) w * 0.31f else w * 0.24f
        val chairY = h * 0.56f
        val chairW = if (isLandscape) w * 0.19f else w * 0.24f
        val chairH = h * 0.18f
        drawRoundRect(
            color = Color(0xFF642921),
            topLeft = Offset(chairX, chairY),
            size = Size(chairW, chairH),
            cornerRadius = CornerRadius(22f, 22f)
        )
        drawRoundRect(
            color = Color(0xFF8C362B),
            topLeft = Offset(chairX + chairW * 0.12f, chairY + chairH * 0.42f),
            size = Size(chairW * 0.76f, chairH * 0.50f),
            cornerRadius = CornerRadius(16f, 16f)
        )

        // Decorated Christmas tree on the left
        val treeCenterX = if (isLandscape) w * 0.135f else w * 0.10f
        val treeTopY = h * 0.13f
        val treeBaseY = h * 0.73f
        val treeHalfW = if (isLandscape) w * 0.145f else w * 0.22f

        drawRect(
            color = Color(0xFF472C1E),
            topLeft = Offset(treeCenterX - w * 0.02f, treeBaseY - h * 0.03f),
            size = Size(w * 0.04f, h * 0.07f)
        )
        for (tier in 0..2) {
            val tierTop = treeTopY + tier * (treeBaseY - treeTopY) * 0.24f
            val tierBottom = treeTopY + (tier + 1.35f) * (treeBaseY - treeTopY) * 0.26f
            val tierHalf = treeHalfW * (0.45f + tier * 0.28f)
            val path = Path().apply {
                moveTo(treeCenterX, tierTop)
                lineTo(treeCenterX + tierHalf, tierBottom)
                lineTo(treeCenterX - tierHalf, tierBottom)
                close()
            }
            drawPath(path, color = if (tier % 2 == 0) Color(0xFF174A2C) else Color(0xFF133E24))
        }
        // Star topper
        drawCircle(
            color = Color(0xFFFFD873),
            radius = w * 0.018f,
            center = Offset(treeCenterX, treeTopY)
        )
        // Ornaments
        val ornamentOffsets = listOf(
            Offset(-0.22f, 0.28f) to Color(0xFFD93F3F),
            Offset(0.20f, 0.36f) to Color(0xFFF3C65F),
            Offset(-0.38f, 0.52f) to Color(0xFFF3C65F),
            Offset(0.32f, 0.58f) to Color(0xFFD93F3F),
            Offset(-0.46f, 0.74f) to Color(0xFFD93F3F),
            Offset(0.45f, 0.78f) to Color(0xFFF3C65F)
        )
        ornamentOffsets.forEach { (rel, color) ->
            drawCircle(
                color = color,
                radius = w * 0.011f,
                center = Offset(
                    treeCenterX + rel.x * treeHalfW,
                    treeTopY + rel.y * (treeBaseY - treeTopY)
                )
            )
        }
        // Wrapped gifts under tree
        drawRoundRect(
            color = Color(0xFF9F2828),
            topLeft = Offset(treeCenterX - treeHalfW * 0.55f, treeBaseY),
            size = Size(w * 0.07f, h * 0.055f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFF28583B),
            topLeft = Offset(treeCenterX + treeHalfW * 0.05f, treeBaseY + h * 0.01f),
            size = Size(w * 0.065f, h * 0.05f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Stone fireplace & mantel
        val fpLeft = if (isLandscape) w * 0.73f else w * 0.75f
        val fpWidth = w - fpLeft
        drawRoundRect(
            color = Color(0xFF493025),
            topLeft = Offset(fpLeft, h * 0.33f),
            size = Size(fpWidth, h * 0.45f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = Color(0xFF5D3D2E),
            topLeft = Offset(fpLeft - w * 0.015f, h * 0.32f),
            size = Size(fpWidth + w * 0.015f, h * 0.045f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Stockings
        drawRoundRect(
            color = Color(0xFF9E2B2B),
            topLeft = Offset(fpLeft + fpWidth * 0.16f, h * 0.37f),
            size = Size(fpWidth * 0.15f, h * 0.095f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = Color(0xFF2B6042),
            topLeft = Offset(fpLeft + fpWidth * 0.42f, h * 0.37f),
            size = Size(fpWidth * 0.15f, h * 0.095f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Hearth opening & fire
        drawRoundRect(
            color = Color(0xFF1A0D09),
            topLeft = Offset(fpLeft + fpWidth * 0.16f, h * 0.49f),
            size = Size(fpWidth * 0.68f, h * 0.27f),
            cornerRadius = CornerRadius(24f, 24f)
        )
        val fireCenterX = fpLeft + fpWidth * 0.50f
        val fireBaseY = h * 0.74f
        val flamePath = Path().apply {
            moveTo(fireCenterX, h * 0.54f)
            cubicTo(
                fireCenterX + fpWidth * 0.24f, h * 0.62f,
                fireCenterX + fpWidth * 0.20f, fireBaseY,
                fireCenterX, fireBaseY
            )
            cubicTo(
                fireCenterX - fpWidth * 0.20f, fireBaseY,
                fireCenterX - fpWidth * 0.24f, h * 0.62f,
                fireCenterX, h * 0.54f
            )
            close()
        }
        drawPath(flamePath, color = Color(0xFFFF8C32).copy(alpha = 0.9f))

        // Mosya the cat curled near the warm hearth inside mosyaHotspotBox
        val mCenterX = (config.mosyaHotspotBox.left + config.mosyaHotspotBox.width * 0.5f) * w
        val mCenterY = (config.mosyaHotspotBox.top + config.mosyaHotspotBox.height * 0.55f) * h
        val catW = (config.mosyaHotspotBox.width * w).coerceAtLeast(60f) * 0.75f
        val catH = (config.mosyaHotspotBox.height * h).coerceAtLeast(45f) * 0.52f

        // Cat tail
        drawArc(
            color = Color(0xFF7B706B),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(mCenterX - catW * 0.2f, mCenterY - catH * 0.1f),
            size = Size(catW * 0.8f, catH * 0.85f),
            style = Stroke(width = catH * 0.18f, cap = StrokeCap.Round)
        )
        // Cat body
        drawOval(
            color = Color(0xFF8C817C),
            topLeft = Offset(mCenterX - catW * 0.45f, mCenterY - catH * 0.35f),
            size = Size(catW * 0.85f, catH * 0.72f)
        )
        // White chest patch
        drawOval(
            color = Color(0xFFE7DFD7),
            topLeft = Offset(mCenterX - catW * 0.35f, mCenterY - catH * 0.16f),
            size = Size(catW * 0.28f, catH * 0.42f)
        )
        // Cat head & ears
        val headCenter = Offset(mCenterX - catW * 0.24f, mCenterY - catH * 0.38f)
        val headR = minOf(catW, catH) * 0.34f
        val leftEar = Path().apply {
            moveTo(headCenter.x - headR * 0.85f, headCenter.y - headR * 0.3f)
            lineTo(headCenter.x - headR * 0.95f, headCenter.y - headR * 1.45f)
            lineTo(headCenter.x - headR * 0.15f, headCenter.y - headR * 0.85f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(headCenter.x + headR * 0.85f, headCenter.y - headR * 0.3f)
            lineTo(headCenter.x + headR * 0.95f, headCenter.y - headR * 1.45f)
            lineTo(headCenter.x + headR * 0.15f, headCenter.y - headR * 0.85f)
            close()
        }
        drawPath(leftEar, color = Color(0xFF7B706B))
        drawPath(rightEar, color = Color(0xFF7B706B))
        drawCircle(color = Color(0xFF968B86), radius = headR, center = headCenter)
        drawCircle(
            color = Color(0xFFF3C65F),
            radius = headR * 0.16f,
            center = Offset(headCenter.x - headR * 0.34f, headCenter.y - headR * 0.08f)
        )
        drawCircle(
            color = Color(0xFFF3C65F),
            radius = headR * 0.16f,
            center = Offset(headCenter.x + headR * 0.34f, headCenter.y - headR * 0.08f)
        )
    }
}
