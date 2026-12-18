package com.thelightphone.sdk.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// The SDK's code scanner, as v0.2.2 declares it. On the phone it's the camera with ML Kit; the
// browser has neither, so the SDK's file is excluded and the scanner says so.

/** ML Kit's `Barcode.FORMAT_*` values, which the SDK's constants are. */
object LightBarcodeFormats {
    const val CODE_128 = 1
    const val CODE_39 = 2
    const val CODE_93 = 4
    const val CODABAR = 8
    const val DATA_MATRIX = 16
    const val EAN_13 = 32
    const val EAN_8 = 64
    const val ITF = 128
    const val QR = 256
    const val UPC_A = 512
    const val UPC_E = 1024
    const val PDF417 = 2048
    const val AZTEC = 4096

    /** QR only — the default for the QR-specific client wrapper. */
    val QR_ONLY: List<Int> = listOf(QR)

    /** The symbologies a code-wallet/ticketing flow scans. */
    val COMMON: List<Int> = listOf(
        QR, AZTEC, PDF417, DATA_MATRIX, CODE_128, CODE_39, CODE_93,
        CODABAR, EAN_13, EAN_8, UPC_A, UPC_E, ITF,
    )
}

data class LightScannedBarcode(
    val value: String,
    val format: Int,
    val rawBytes: ByteArray? = null,
) {
    // ByteArray in a data class: compare by content.
    override fun equals(other: Any?): Boolean =
        other is LightScannedBarcode &&
            value == other.value &&
            format == other.format &&
            rawBytes.contentEquals(other.rawBytes)

    override fun hashCode(): Int =
        31 * (31 * value.hashCode() + format) + rawBytes.contentHashCode()
}

/** Says scanning isn't available and offers the way back. [onScannedBarcode] is never called. */
@Composable
fun LightCodeScanner(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String,
    checkCameraPermission: suspend () -> Result<Boolean>,
    launchCameraPermissionRequest: suspend () -> Unit,
    formats: List<Int>,
    onScannedBarcode: (LightScannedBarcode) -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        LightTopBar(
            leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = onBack),
            center = LightTopBarCenter.Text(title),
        )
        LightText(
            "Scanning a code needs the phone's camera, which isn't available in the browser.",
            LightTextVariant.Paragraph,
            modifier = Modifier.padding(16.dp),
        )
    }
}
