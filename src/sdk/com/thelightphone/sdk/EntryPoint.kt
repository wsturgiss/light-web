package com.thelightphone.sdk

import com.thelightphone.sdk.shared.LightServerData
import com.thelightphone.toolmanager.ClientToolManifest
import kotlinx.coroutines.flow.StateFlow

// The SDK's annotations and entry point, as the Android SDK declares them (less @Keep). On
// Android, KSP finds them and generates a registry; here the build does (generateToolRegistry).

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class EntryPoint

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class InitialScreen

interface LightEntryPoint {
    suspend fun onToolCreate(serverData: StateFlow<LightServerData?>): Unit = Unit

    suspend fun onPushNotification(data: ByteArray): Unit = Unit

    /** What LightOS's Tool Manager shows of the tool's files. Not read on the web yet. */
    fun getToolManagerManifest(): ClientToolManifest? = null

    /** Called after the Tool Manager changed the tool's shared files. */
    suspend fun onToolManagerDataUpdate(): Unit = Unit

    val enablePushNotifications: Boolean
        get() = false

    val enableRecentsScreenshots: Boolean
        get() = false
}
