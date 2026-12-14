package com.movtery.zalithlauncher.ui.screens.content.download.addon.elements

import com.movtery.zalithlauncher.utils.auraTr
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformVersion
import com.movtery.zalithlauncher.game.download.addon.recognizedPlatformLoaders
import com.movtery.zalithlauncher.game.version.installed.Version

/** Aura: author names seen on search cards, so the detail page can show them (Modrinth project data has none). */
val auraAuthorCache = HashMap<String, String>()

/**
 * Aura: why a mod cannot be used in [game], or null when it can (or we cannot tell).
 * Only the mod loader is checked: shaders, resource packs and worlds never call this.
 * @param modLoaders loader names the mod declares (e.g. "Fabric", "NeoForge")
 */
fun auraModLoaderProblem(platform: Platform, modLoaders: List<String>, game: Version?): String? {
    if (game == null) return null
    val needed = modLoaders.filter { it.isNotBlank() && !it.equals("Any", ignoreCase = true) }
    if (needed.isEmpty()) return null
    val info = game.getVersionInfo() ?: return null
    val have = recognizedPlatformLoaders(platform, info.loaderInfos.map { it.loader.displayName })
    if (have.any { h -> needed.any { it.equals(h, ignoreCase = true) } }) return null
    return auraTr("ต้องใช้เกมที่ลง ${needed.take(3).joinToString(" / ")}", "Needs a game with ${needed.take(3).joinToString(" / ")} installed")
}

/** Aura: same as [auraModLoaderProblem] for one downloadable file, plus its Minecraft version. */
fun auraModVersionProblem(version: PlatformVersion, game: Version?): String? {
    if (game == null) return null
    auraModLoaderProblem(version.platform(), version.platformLoaders().map { it.getDisplayName() }, game)?.let { return it }
    val mc = game.getVersionInfo()?.minecraftVersion ?: return null
    val supported = version.platformGameVersion()
    if (supported.isNotEmpty() && mc !in supported) return auraTr("ไฟล์นี้ใช้กับเกม ${supported.last()} ไม่ใช่ $mc", "This file is for game ${supported.last()}, not $mc")
    return null
}
