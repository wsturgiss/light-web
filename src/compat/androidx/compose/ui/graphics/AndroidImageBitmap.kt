package androidx.compose.ui.graphics

import android.graphics.Bitmap

/** Android's `Bitmap.asImageBitmap()`. */
fun Bitmap.asImageBitmap(): ImageBitmap = image

/** Android's `ImageBitmap.asAndroidBitmap()`. */
fun ImageBitmap.asAndroidBitmap(): Bitmap = Bitmap(this)
