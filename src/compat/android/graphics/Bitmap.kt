package android.graphics

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.io.OutputStream
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface

/** A decoded image. On the web it's already the Compose bitmap; see `asImageBitmap`. */
class Bitmap internal constructor(internal val image: ImageBitmap) {
    val width: Int get() = image.width
    val height: Int get() = image.height

    /** Accepted and ignored: Skia keeps its own pixel format. */
    enum class Config { ALPHA_8, RGB_565, ARGB_4444, ARGB_8888, RGBA_F16, HARDWARE }

    enum class CompressFormat { JPEG, PNG, WEBP, WEBP_LOSSY, WEBP_LOSSLESS }

    /** Encodes with Skia, as Android does; false if the encoder gives nothing. */
    fun compress(format: CompressFormat, quality: Int, stream: OutputStream): Boolean {
        val skiaFormat = when (format) {
            CompressFormat.JPEG -> EncodedImageFormat.JPEG
            CompressFormat.PNG -> EncodedImageFormat.PNG
            else -> EncodedImageFormat.WEBP
        }
        val data = Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(skiaFormat, quality.coerceIn(0, 100))
            ?: return false
        stream.write(data.bytes)
        return true
    }

    companion object {
        /** [src] drawn at [dstWidth] × [dstHeight]; [filter] is always on (Skia's linear sampling). */
        fun createScaledBitmap(src: Bitmap, dstWidth: Int, dstHeight: Int, @Suppress("UNUSED_PARAMETER") filter: Boolean): Bitmap {
            require(dstWidth > 0 && dstHeight > 0) { "width and height must be > 0" }
            val surface = Surface.makeRasterN32Premul(dstWidth, dstHeight)
            surface.canvas.drawImageRect(
                Image.makeFromBitmap(src.image.asSkiaBitmap()),
                Rect.makeWH(dstWidth.toFloat(), dstHeight.toFloat()),
            )
            return Bitmap(surface.makeImageSnapshot().toComposeImageBitmap())
        }
    }
}
