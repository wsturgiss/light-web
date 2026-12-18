package com.sublunar.amp.data

// light-web's version of light-amp's LatinLetters (excluded in build.gradle.kts, toolExcludes).
// Upstream spells lyrics out with Android's ICU transliterator; the browser has none, so no
// lyrics are offered in Latin letters.

/** Lyrics in another script, spelled out in Latin letters: never offered in the browser. */
object LatinLetters {
    fun needed(lines: List<LyricLine>): Boolean = false

    fun of(lines: List<LyricLine>): List<LyricLine> = lines
}
