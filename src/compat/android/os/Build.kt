package android.os

/** `android.os.Build`: what a tool reads to describe the device. The browser is no Android build. */
object Build {
    const val DISPLAY: String = "light-web"
    const val MODEL: String = "browser"
    const val MANUFACTURER: String = "light-web"

    object VERSION {
        const val RELEASE: String = "none (browser)"
        const val SDK_INT: Int = 0
    }
}
