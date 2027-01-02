package br.com.xlinx.habblaud.data

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.util.prefs.Preferences

private object DesktopDirsCache {
    @Volatile var lastOverride: String? = "\u0000"
    @Volatile var cachedDataDir: Path? = null
    @Volatile var cachedCacheDir: Path? = null
    private val posix700 = PosixFilePermissions.fromString("rwx------")

    fun ensure(cache: Boolean): Path {
        val override = System.getProperty("zaplaud.dataDir")
        if (override == lastOverride) {
            val hit = if (cache) cachedCacheDir else cachedDataDir
            if (hit != null && Files.isDirectory(hit)) return hit
        }
        synchronized(this) {
            val currentOverride = System.getProperty("zaplaud.dataDir")
            if (currentOverride != lastOverride) {
                cachedDataDir = null
                cachedCacheDir = null
                lastOverride = currentOverride
            }
            val existing = if (cache) cachedCacheDir else cachedDataDir
            if (existing != null && Files.isDirectory(existing)) return existing
            val home = System.getProperty("user.home")
            val path = when {
                currentOverride != null -> Path.of(currentOverride, if (cache) "cache" else "data")
                System.getProperty("os.name").startsWith("Mac") -> Path.of(home, "Library", if (cache) "Caches" else "Application Support", "zaplaud-kotlin")
                else -> Path.of(System.getenv(if (cache) "XDG_CACHE_HOME" else "XDG_DATA_HOME")?.takeIf { it.isNotEmpty() }
                    ?: if (cache) "$home/.cache" else "$home/.local/share", "zaplaud-kotlin")
            }
            if (path.fileSystem.supportedFileAttributeViews().contains("posix")) {
                Files.createDirectories(path, PosixFilePermissions.asFileAttribute(posix700))
                Files.setPosixFilePermissions(path, posix700)
            } else Files.createDirectories(path)
            if (cache) cachedCacheDir = path else cachedDataDir = path
            return path
        }
    }
}

internal val dataDir: Path get() = DesktopDirsCache.ensure(false)
internal val cacheDir: Path get() = DesktopDirsCache.ensure(true)
internal val settingsNode: Preferences get() = Preferences.userRoot().node(System.getProperty("zaplaud.prefsNode") ?: "br/com/xlinx/zaplaud-kotlin")

fun desktopInstanceLockPath(): Path = dataDir.resolve("instance.lock")
