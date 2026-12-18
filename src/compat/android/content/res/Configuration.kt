package android.content.res

/**
 * What `LocalConfiguration` carries on Android, as far as tools read it: the screen in dp. Public
 * fields, as Android's, and a copy constructor.
 */
class Configuration(
    var screenWidthDp: Int,
    var screenHeightDp: Int,
) {
    constructor(o: Configuration) : this(o.screenWidthDp, o.screenHeightDp)
}
