package kotlinx.serialization.json

import java.io.InputStream
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.serializer

// kotlinx.serialization's JVM-only stream decoding, over the stream read whole as UTF-8.

@ExperimentalSerializationApi
fun <T> Json.decodeFromStream(deserializer: DeserializationStrategy<T>, stream: InputStream): T =
    decodeFromString(deserializer, stream.readBytes().decodeToString())

@ExperimentalSerializationApi
inline fun <reified T> Json.decodeFromStream(stream: InputStream): T =
    decodeFromStream(serializersModule.serializer(), stream)
