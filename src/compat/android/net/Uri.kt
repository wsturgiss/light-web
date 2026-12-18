package android.net

/** Minimal `android.net.Uri` stand-in for building resource URIs in the SDK. */
class Uri private constructor(private val value: String) {
    override fun toString(): String = value
    override fun equals(other: Any?) = other is Uri && other.value == value
    override fun hashCode() = value.hashCode()

    class Builder {
        private var scheme: String = ""
        private var authority: String = ""
        private val pathSegments = mutableListOf<String>()

        fun scheme(scheme: String): Builder = apply { this.scheme = scheme }
        fun authority(authority: String): Builder = apply { this.authority = authority }
        fun appendPath(newSegment: String): Builder = apply { pathSegments += newSegment }

        fun build(): Uri {
            val path = if (pathSegments.isEmpty()) "" else "/" + pathSegments.joinToString("/")
            val auth = if (authority.isEmpty()) "" else "//$authority"
            return Uri("$scheme:$auth$path")
        }
    }

    companion object {
        fun parse(uriString: String): Uri = Uri(uriString)
    }
}
