package io.ktor.utils.io.jvm.javaio

import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.InternalAPI
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.Job
import kotlinx.io.readByteArray

/**
 * Ktor's `ByteReadChannel.toInputStream()`, JVM-only, where it blocks the thread for each read. A
 * page can't block, so this takes what the channel already holds; light-web's engine
 * (src/compat/io/ktor/client/engine/okhttp) hands over a response's body whole, so that's all of it.
 * A channel still being filled throws.
 */
@OptIn(InternalAPI::class)
fun ByteReadChannel.toInputStream(@Suppress("UNUSED_PARAMETER") parent: Job? = null): InputStream {
    val bytes = readBuffer.readByteArray()
    if (!isClosedForRead) throw IOException("Can't wait for more of a stream in the browser")
    return ByteArrayInputStream(bytes)
}
