package android.text

/** `android.text.TextUtils.getCapsMode` for sentence capitalization on the embedded keyboard. */
object TextUtils {
    fun getCapsMode(cs: CharSequence, off: Int, reqModes: Int): Int {
        if (reqModes and InputType.TYPE_TEXT_FLAG_CAP_SENTENCES == 0) return 0
        var i = off.coerceIn(0, cs.length)
        while (i > 0 && cs[i - 1].isWhitespace()) i--
        if (i == 0) return InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        return if (cs[i - 1] in ".!?") InputType.TYPE_TEXT_FLAG_CAP_SENTENCES else 0
    }
}
