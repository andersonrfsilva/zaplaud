package br.com.xlinx.habblaud

import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.pm.PackageInfoCompat
@Composable actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = BackHandler(enabled, onBack)
@Composable actual fun PlatformShortcut(shortcut: KeyShortcut, enabled: Boolean, action: () -> Unit) { }
actual fun platformSendsOnEnter(): Boolean = false
actual fun platformImeSends(): Boolean = false
actual fun platformTextImeOptions(): androidx.compose.ui.text.input.PlatformImeOptions? = null
@Composable actual fun SelectionCopyHook() {}
@Composable actual fun rememberAttachmentPicker(onResult: (List<String>) -> Unit): () -> Unit {
    val callback by rememberUpdatedState(onResult)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { urls -> callback(urls.map { it.toString() }) }
    return { picker.launch(arrayOf("*/*")) }
}
@Composable actual fun animationsEnabled(): Boolean {
    val resolver = LocalContext.current.contentResolver
    var enabled by remember { mutableStateOf(Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { enabled = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f }
        }
        resolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return enabled
}
@Composable actual fun appVersion(): String {
    val context = LocalContext.current
    return remember(context) {
        val info = try {
            context.packageManager.getPackageInfo(context.packageName, 0)
        } catch (_: PackageManager.NameNotFoundException) {
            return@remember ""
        }
        val name = info.versionName ?: return@remember ""
        "$name (${PackageInfoCompat.getLongVersionCode(info)})"
    }
}
