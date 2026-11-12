package com.thelightphone.sdk

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.thelightphone.sdk.ui.LightBarcodeFormats
import com.thelightphone.sdk.ui.LightCodeScanner
import com.thelightphone.sdk.ui.LightScannedBarcode

/**
 * The SDK client's QR wrapper around [LightCodeScanner]. There's no camera permission to ask for
 * in the browser, and the scanner only says it can't scan, so [onScanned] is never called.
 */
@Composable
fun LightQrCodeScanner(
    onScanned: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Scan QR Code",
    formats: List<Int> = LightBarcodeFormats.QR_ONLY,
    onScannedBarcode: ((LightScannedBarcode) -> Unit)? = null,
) {
    LightCodeScanner(
        onBack = onBack,
        modifier = modifier,
        title = title,
        checkCameraPermission = { Result.success(false) },
        launchCameraPermissionRequest = {},
        formats = formats,
        onScannedBarcode = { scanned ->
            val rich = onScannedBarcode
            if (rich != null) rich(scanned) else if (scanned.format == LightBarcodeFormats.QR) onScanned(scanned.value)
        },
    )
}
