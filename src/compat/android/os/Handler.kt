package android.os

import lightweb.compat.JvmRunnable

/** `android.os.Looper`. The page's one thread is the main looper, and the browser runs its loop. */
class Looper private constructor() {
    companion object {
        private val main = Looper()
        fun getMainLooper(): Looper = main
        fun myLooper(): Looper = main

        /** Returns at once: the browser's event loop is already running, and nothing can nest one. */
        fun loop() {}
    }
}

/** `android.os.Handler`: [post] runs the task on the page's thread, after what's running now. */
class Handler(val looper: Looper = Looper.getMainLooper()) {
    fun post(r: JvmRunnable): Boolean = postDelayed(r, 0)

    fun postDelayed(r: JvmRunnable, delayMillis: Long): Boolean {
        setTimeout({ r.run() }, delayMillis.coerceAtLeast(0).toInt())
        return true
    }
}

private fun setTimeout(block: () -> Unit, ms: Int): Unit = js("{ setTimeout(block, ms); }")
