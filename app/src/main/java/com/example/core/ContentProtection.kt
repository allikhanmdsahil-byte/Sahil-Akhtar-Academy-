package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import java.security.MessageDigest

tailrec fun Context?.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

/**
 * Enables Android FLAG_SECURE while this screen is active to block standard screenshots,
 * screen recording, casting/mirroring, and app-switcher previews on sensitive paid content.
 */
@Composable
fun ProtectedContentEffect(enabled: Boolean = true) {
    val context = LocalContext.current
    DisposableEffect(enabled, context) {
        val window = context.findHostActivity()?.window
        if (enabled && window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (enabled && window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }
}

/**
 * Renders a subtle repeating diagonal student watermark over paid course content/videos.
 */
@Composable
fun StudentWatermarkOverlay(
    watermarkText: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.08f)
) {
    val textMeasurer = rememberTextMeasurer()
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val label = watermarkText.ifBlank { "SAHIL AKHTAR ACADEMY" }
            val result = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
            )
            val stepX = (result.size.width + 110).coerceAtLeast(220)
            val stepY = 130
            rotate(-24f) {
                var y = -size.height * 0.4f
                while (y < size.height * 1.4f) {
                    var x = -size.width * 0.4f
                    while (x < size.width * 1.4f) {
                        drawText(
                            textLayoutResult = result,
                            topLeft = androidx.compose.ui.geometry.Offset(x, y)
                        )
                        x += stepX
                    }
                    y += stepY
                }
            }
        }
    }
}

fun sha256Hex(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}

fun normalizeTransactionId(raw: String): String =
    raw.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")

fun maskEmail(email: String): String {
    val parts = email.split("@")
    if (parts.size != 2) return email
    val name = parts[0]
    val visible = name.take(2)
    return "$visible***@${parts[1]}"
}
