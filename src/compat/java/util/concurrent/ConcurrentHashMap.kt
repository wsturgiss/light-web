package java.util.concurrent

/**
 * `java.util.concurrent.ConcurrentHashMap`. The page is single-threaded, so it's a plain hash map
 * underneath; a class rather than an alias so it can carry Java's [newKeySet].
 */
class ConcurrentHashMap<K, V> private constructor(private val map: HashMap<K, V>) : MutableMap<K, V> by map {
    constructor() : this(HashMap())
    constructor(initialCapacity: Int) : this(HashMap(initialCapacity))
    constructor(m: Map<out K, V>) : this(HashMap(m))

    fun putIfAbsent(key: K, value: V): V? = map[key] ?: run { map[key] = value; null }

    /** [remapping] of [key] and its value (null if unmapped); a null result removes it. */
    fun compute(key: K, remapping: (K, V?) -> V?): V? {
        val new = remapping(key, map[key])
        if (new == null) map.remove(key) else map[key] = new
        return new
    }

    /** As [compute], only when [key] is mapped. */
    fun computeIfPresent(key: K, remapping: (K, V & Any) -> V?): V? {
        val old = map[key] ?: return null
        return compute(key) { k, _ -> remapping(k, old) }
    }

    /** [value] if [key] is unmapped, else [remapping] of the old value and [value]; null removes it. */
    fun merge(key: K, value: V & Any, remapping: (V & Any, V & Any) -> V?): V? {
        val old = map[key]
        val new = if (old == null) value else remapping(old, value)
        if (new == null) map.remove(key) else map[key] = new
        return new
    }

    override fun toString() = map.toString()
    override fun equals(other: Any?) = map == other
    override fun hashCode() = map.hashCode()

    companion object {
        fun <K> newKeySet(): MutableSet<K> = HashSet()
    }
}
