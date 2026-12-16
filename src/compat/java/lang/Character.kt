package java.lang

/** `java.lang.Character.offsetByCodePoints` for surrogate-pair-safe cursor stepping. */
object Character {
    fun offsetByCodePoints(seq: CharSequence, index: Int, codePointOffset: Int): Int {
        var i = index
        if (codePointOffset >= 0) {
            var remaining = codePointOffset
            while (remaining > 0 && i < seq.length) {
                i += if (seq[i].isHighSurrogate() && i + 1 < seq.length && seq[i + 1].isLowSurrogate()) 2 else 1
                remaining--
            }
        } else {
            var remaining = -codePointOffset
            while (remaining > 0 && i > 0) {
                i -= if (seq[i - 1].isLowSurrogate() && i - 2 >= 0 && seq[i - 2].isHighSurrogate()) 2 else 1
                remaining--
            }
        }
        return i
    }
}
