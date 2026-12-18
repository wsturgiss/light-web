package com.thelightphone.toolmanager

// LightOS's Tool Manager client library (com.thelightphone.toolmanager, 0.0.17), as far as tools
// declare their manifest with it: the types a LightEntryPoint returns from
// getToolManagerManifest, and LightFileProvider's SHARED_DIR. The library itself is published only
// as an Android binary; these follow its public API. Nothing in light-web reads the manifest yet.

sealed class DataViewSpec {
    abstract val label: String
    abstract val path: String
    abstract val headerText: String?
    abstract fun withPathPrefix(prefix: String): DataViewSpec
}

sealed class LeafViewSpec : DataViewSpec()

/** A folder the Tool Manager lists, and lets the user download from and upload to. */
data class FileBrowserSpec(
    override val label: String,
    override val path: String,
    override val headerText: String? = null,
) : LeafViewSpec() {
    override fun withPathPrefix(prefix: String) = FileBrowserSpec(label, joinPath(prefix, path), headerText)
}

/** A page with one upload button, whose files land in [path]. */
data class UploadSpec(
    override val label: String,
    override val path: String,
    override val headerText: String? = null,
    val buttonText: String? = null,
) : LeafViewSpec() {
    override fun withPathPrefix(prefix: String) = UploadSpec(label, joinPath(prefix, path), headerText, buttonText)
}

sealed class ClientTreeNode {
    abstract val spec: DataViewSpec
}

data class ClientLeafNode(
    override val spec: LeafViewSpec,
    /** Subpath, relative to the provider's root, this leaf's paths resolve against; spec.path when blank. */
    val basePath: String = "",
    val readOnly: Boolean = false,
    val showHiddenFiles: Boolean = false,
    val canBeBackedUp: Boolean = false,
) : ClientTreeNode()

data class ClientToolManifest(
    val title: String,
    val roots: List<ClientTreeNode>,
)

/** The provider LightOS reads a tool's shared files through: `filesDir/shared`. */
class LightFileProvider {
    companion object {
        const val SHARED_DIR = "shared"
    }
}

private fun joinPath(prefix: String, path: String): String = when {
    prefix.isEmpty() -> path
    path.isEmpty() -> prefix
    else -> prefix.trimEnd('/') + "/" + path.trimStart('/')
}
