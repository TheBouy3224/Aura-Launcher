package com.movtery.zalithlauncher.game.download.addon

import androidx.compose.runtime.mutableStateMapOf
import com.movtery.zalithlauncher.path.PathManager
import java.io.File

/**
 * Aura: remembers which project/file was installed where, so download buttons can show
 * "✓ ลงแล้ว" only after a successful install, and still after the app restarts.
 * A record counts only while the installed file/folder still exists in the given game dir.
 */
object AuraInstallRecord {
    private val store = File(PathManager.DIR_FILES_PRIVATE, "aura_installed.txt")
    private val map = mutableStateMapOf<String, Set<String>>()

    init {
        runCatching {
            if (store.isFile) store.readLines().forEach { line ->
                val (key, path) = line.split('\t', limit = 2).takeIf { it.size == 2 } ?: return@forEach
                map[key] = (map[key] ?: emptySet()) + path
            }
        }
    }

    @Synchronized
    fun record(key: String, paths: List<File>) {
        if (paths.isEmpty()) return
        map[key] = (map[key] ?: emptySet()) + paths.map { it.absolutePath }
        runCatching {
            store.parentFile?.mkdirs()
            store.writeText(map.entries.joinToString("") { (k, ps) -> ps.joinToString("") { "$k\t$it\n" } })
        }
    }

    /** true if [key] has an installed file that still exists inside [gameDir] */
    fun isInstalled(key: String, gameDir: File?): Boolean {
        if (gameDir == null) return false
        val prefix = gameDir.absolutePath + File.separator
        return map[key].orEmpty().any { it.startsWith(prefix) && File(it).exists() }
    }
}
