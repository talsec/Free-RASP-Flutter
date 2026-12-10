package app.talsec.rasp.flutter

import android.content.Context
import android.content.pm.PackageInfo
import android.os.Build
import app.talsec.rasp.security.api.ExternalIdResult
import app.talsec.rasp.security.api.MalwareScanScope
import app.talsec.rasp.security.api.PackedDataResult
import app.talsec.rasp.security.api.ReasonMode
import app.talsec.rasp.security.api.ScopeType
import app.talsec.rasp.security.api.SuspiciousAppDetectionConfig
import app.talsec.rasp.security.api.SuspiciousAppInfo
import io.flutter.plugin.common.MethodChannel
import org.json.JSONArray
import org.json.JSONObject
import app.talsec.rasp.security.api.ThreatListener.CallState

/**
 * Executes the provided block of code and catches any exceptions thrown by it, returning the
 * exception as an error result through the [result] parameter. This function is intended to be used
 * when executing asynchronous code that is initiated by a Flutter method call and that must return
 * a result to Flutter.
 *
 * @param result The Flutter [MethodChannel.Result] object to return the result to.
 */
internal inline fun runResultCatching(result: MethodChannel.Result, block: () -> Unit) {
    return try {
        block.invoke()
    } catch (err: Throwable) {
        result.error(err::class.java.name, err.message, null)
    }
}

/**
 * Converts a [SuspiciousAppInfo] to the map that the Dart `SuspiciousAppInfo.fromMap` reads.
 */
internal fun SuspiciousAppInfo.toFlutterMap(context: Context): Map<String, Any?> {
    return mapOf(
        "packageInfo" to packageInfo.toFlutterMap(context),
        "reasons" to reasons.toList(),
        "permissions" to permissions?.toList(),
    )
}

/**
 * Converts a [PackageInfo] to the map that the Dart `PackageInfo.fromMap` reads.
 */
private fun PackageInfo.toFlutterMap(context: Context): Map<String, Any?> {
    return mapOf(
        "packageName" to packageName,
        "appName" to applicationInfo?.let {
            context.packageManager.getApplicationLabel(it).toString()
        },
        "version" to getVersionString(),
        "installerStore" to Utils.getInstallerPackageName(context, packageName),
    )
}

/**
 * Retrieves the version string of the package.
 *
 * For devices running on Android P (API 28) and above, this method returns the `longVersionCode`.
 * For older versions, it returns the `versionCode` (deprecated).
 *
 * @return A string representation of the version code.
 */
internal fun PackageInfo.getVersionString(): String {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        return longVersionCode.toString()
    }
    @Suppress("DEPRECATION")
    return versionCode.toString()
}

/**
 * Resolves the result of a storeExternalId operation and sends it back to the Flutter side.
 * If the [ExternalIdResult] is [ExternalIdResult.Success], it sends the result using success.
 * If the [ExternalIdResult] is [ExternalIdResult.Error], it sends the result using error.
 *
 * @param result The [MethodChannel.Result] handler to send the result/error to.
 */
internal fun ExternalIdResult.resolve(result: MethodChannel.Result) {
    when (this) {
        is ExternalIdResult.Success -> result.success(null)
        is ExternalIdResult.Error -> result.error("external-id-failure", this.errorMsg, null)
    }
}

/**
 * Resolves the result of a decryptPackedData operation and sends it back to the Flutter side.
 * If the [PackedDataResult] is [PackedDataResult.Success], it sends the decrypted bytes using success.
 * If the [PackedDataResult] is [PackedDataResult.Error], it sends the result using error.
 *
 * @param result The [MethodChannel.Result] handler to send the result/error to.
 */
internal fun PackedDataResult.resolve(result: MethodChannel.Result) {
    when (this) {
        is PackedDataResult.Success -> result.success(this.data)
        is PackedDataResult.Error -> result.error("packed-data-failure", this.errorMsg, null)
    }
}

internal fun JSONObject.toScanScope(): MalwareScanScope {
    val scopeType = ScopeType.valueOf(getString("scopeType"))
    val trustedInstallSources = optJSONArray("trustedInstallSources")
        ?.let { processArray<String>(it).asList() }
    return MalwareScanScope(scopeType, trustedInstallSources)
}

internal fun JSONObject.toSuspiciousAppDetectionConfig(): SuspiciousAppDetectionConfig {
    val packageNames = optJSONArray("packageNames")
        ?.let { processArray<String>(it).toMutableSet() }
    val hashes = optJSONArray("hashes")
        ?.let { processArray<String>(it).toMutableSet() }
    val requestedPermissions = optJSONArray("requestedPermissions")
        ?.let { processArray<Array<String>>(it).mapTo(mutableSetOf()) { it.toMutableSet() } }
    val grantedPermissions = optJSONArray("grantedPermissions")
        ?.let { processArray<Array<String>>(it).mapTo(mutableSetOf()) { it.toMutableSet() } }
    val scanScope = getJSONObject("scanScope").toScanScope()
    val reasonMode = ReasonMode.valueOf(getString("reasonMode"))
    return SuspiciousAppDetectionConfig(
        packageNames,
        hashes,
        requestedPermissions,
        grantedPermissions,
        scanScope,
        reasonMode,
    )
}

/**
 * Converts a [CallState] to the name of the Dart `CallState` value.
 */
internal fun CallState.toFlutterName(): String {
    return when (this) {
        CallState.STARTED -> "started"
        CallState.ONGOING -> "ongoing"
        CallState.STOPPED -> "stopped"
    }
}
