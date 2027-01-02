package br.com.xlinx.habblaud

import androidx.compose.runtime.*
import java.awt.FileDialog
import java.awt.Frame
import br.com.xlinx.habblaud.resources.Res
import br.com.xlinx.habblaud.resources.attach_files
import org.jetbrains.compose.resources.stringResource

private class BackEntry(var enabled: Boolean, var onBack: () -> Unit)
private val backStack = mutableListOf<BackEntry>()
@Composable actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    val entry = remember { BackEntry(enabled, onBack) }
    SideEffect { entry.enabled = enabled; entry.onBack = onBack }
    DisposableEffect(entry) { backStack += entry; onDispose { backStack -= entry } }
}
/** Chamada pelo host ao soltar Esc; true se algum handler consumiu. */
fun dispatchDesktopBack(): Boolean = backStack.lastOrNull { it.enabled }?.let { it.onBack(); true } ?: false
@Composable actual fun PlatformShortcut(shortcut: KeyShortcut, enabled: Boolean, action: () -> Unit) = RegisterShortcut(shortcut, enabled, action)
actual fun platformSendsOnEnter(): Boolean = true
actual fun platformImeSends(): Boolean = false
actual fun platformTextImeOptions(): androidx.compose.ui.text.input.PlatformImeOptions? = null
@Composable actual fun SelectionCopyHook() {}
@Composable actual fun rememberAttachmentPicker(onResult: (List<String>) -> Unit): () -> Unit {
    val callback by rememberUpdatedState(onResult)
    val title = stringResource(Res.string.attach_files)
    return {
        val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD)
        try {
            dialog.isMultipleMode = true
            dialog.isVisible = true
            callback(dialog.files.map { it.toPath().toUri().toString() })
        } finally { dialog.dispose() }
    }
}
@Composable actual fun animationsEnabled(): Boolean = LocalDesktopWindow.current?.isWindowFocused != false
@Composable actual fun appVersion(): String = System.getProperty("zaplaud.version").orEmpty()
