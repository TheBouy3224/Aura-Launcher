/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.note_weaver.AUDIO_EXTENSIONS
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.movtery.noteweaver.audio.NbsPlayState
import com.movtery.noteweaver.audio.effects.MasterEffectsConfig
import com.movtery.noteweaver.controller.NbsPlayerController
import com.movtery.noteweaver.diagnostics.NoteWeaverLogger
import com.movtery.noteweaver.platform.android.AndroidNbsPlayerFactory
import com.movtery.noteweaver.platform.android.lifecycle.ActivityNbsPlayer
import com.movtery.noteweaver.provider.minecraft.MinecraftSoundProvider
import com.movtery.noteweaver.provider.minecraft.MinecraftSoundProviderConfig
import com.movtery.zalithlauncher.game.path.getGameHome
import com.movtery.zalithlauncher.note_weaver.AuraPlayMode
import com.movtery.zalithlauncher.note_weaver.MusicTrack
import com.movtery.zalithlauncher.note_weaver.NoteWeaverConfig
import com.movtery.zalithlauncher.note_weaver.scanAudioFiles
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okio.Path.Companion.toPath
import java.io.File

private object NoteWeaverAndroidLogger : NoteWeaverLogger {
    override fun info(tag: String, message: String) = Logger.info(tag, message)
    override fun warning(tag: String, message: String) = Logger.warning(tag, message)
}

sealed interface NoteWeaverOperation {
    data object None : NoteWeaverOperation
    data object Player : NoteWeaverOperation
    data object PlayerEffects : NoteWeaverOperation
    data object PlayerSongInfo : NoteWeaverOperation
}

/**
 * Aura: one player for .nbs songs (Note Weaver engine) and normal audio files (MediaPlayer).
 * The song list, play order and loop modes live here instead of the library's NBS-only coordinator.
 */
class NoteWeaverViewModel : ViewModel() {
    lateinit var player: ActivityNbsPlayer
        private set
    lateinit var controller: NbsPlayerController
        private set
    lateinit var soundProvider: MinecraftSoundProvider
        private set

    var operation by mutableStateOf<NoteWeaverOperation>(NoteWeaverOperation.None)
        private set

    var playMode by mutableStateOf(NoteWeaverConfig.loadPlayMode())
        private set
    var volume by mutableFloatStateOf(NoteWeaverConfig.loadVolume())
        private set
    var effects by mutableStateOf(NoteWeaverConfig.loadEffects())
        private set

    /** Song that is playing or paused (null = none picked yet) */
    var current by mutableStateOf<MusicTrack?>(null)
        private set

    /** Normal audio files found in the music folder */
    var audioTracks by mutableStateOf<List<MusicTrack.Audio>>(emptyList())
        private set
    var audioScanning by mutableStateOf(false)
        private set
    var audioPlaying by mutableStateOf(false)
        private set
    var audioPositionMs by mutableLongStateOf(0L)
        private set
    var audioDurationMs by mutableLongStateOf(0L)
        private set
    /** File name of an audio file that failed to open */
    var audioError by mutableStateOf<String?>(null)
        private set

    private var mediaPlayer: MediaPlayer? = null
    private var audioPrepared = false
    private var audioPlayWhenReady = false
    private var ticker: Job? = null

    /** 曲库目录 (folder name kept so songs already imported stay) */
    val libraryDirectory: File = File(PathManager.DIR_FILES_EXTERNAL, LIBRARY_DIR_NAME)

    fun attach(activity: ComponentActivity) {
        // stop normal audio when the game goes to the background, like the NBS engine does
        activity.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) = pauseAudio()
        })
        if (::player.isInitialized) {
            player.rebind(activity)
            return
        }
        val bank = AndroidNbsPlayerFactory.createSampleBank(
            diskCacheDirectory = File(PathManager.DIR_CACHE, PCM_CACHE_DIR_NAME).absolutePath.toPath(),
            logger = NoteWeaverAndroidLogger
        )
        player = ActivityNbsPlayer.create(
            owner = activity,
            sampleBank = bank,
            logger = NoteWeaverAndroidLogger
        )
        soundProvider = MinecraftSoundProvider(
            initialConfig = MinecraftSoundProviderConfig(
                gameHome = File(getGameHome()).absolutePath.toPath()
            ),
            logger = NoteWeaverAndroidLogger
        )
        controller = NbsPlayerController(
            player = player,
            soundProvider = soundProvider,
            libraryDirectory = libraryDirectory.absolutePath.toPath(),
            parentScope = viewModelScope
        )
        controller.setLoopEnabled(false)
        controller.setVolume(volume)
        controller.setEffects(effects)

        viewModelScope.launch {
            controller.state.collect { state ->
                volume = state.volume
                effects = state.effects
            }
        }
        // an .nbs song reached its end on its own
        viewModelScope.launch {
            var lastEnd = controller.playback.value.naturalEndSequence
            controller.playback.collect { playback ->
                if (playback.naturalEndSequence != lastEnd) {
                    lastEnd = playback.naturalEndSequence
                    if (playback.naturalEnded && current is MusicTrack.Nbs) onTrackEnded()
                }
            }
        }
    }

    /** .nbs and audio songs together, sorted by file name */
    fun tracks(): List<MusicTrack> = mergeTracks(controller.state.value.library.map { MusicTrack.Nbs(it) })

    fun mergeTracks(nbs: List<MusicTrack.Nbs>): List<MusicTrack> = (nbs + audioTracks).sortedBy { it.sortName }

    /** True while the current song is playing (either engine) */
    fun isPlaying(nbsState: NbsPlayState): Boolean = when (current) {
        is MusicTrack.Audio -> audioPlaying
        else -> nbsState == NbsPlayState.PLAYING
    }

    fun openPlayer() {
        if (operation != NoteWeaverOperation.None) return
        operation = NoteWeaverOperation.Player
        refreshLibrary()
    }

    fun closePlayer() {
        operation = NoteWeaverOperation.None
    }

    /** 打开效果器 */
    fun openEffects() {
        operation = NoteWeaverOperation.PlayerEffects
    }

    /** 打开歌曲信息对话框 (.nbs only) */
    fun openSongInfo() {
        if (current is MusicTrack.Nbs && controller.state.value.selectedSong != null) {
            operation = NoteWeaverOperation.PlayerSongInfo
        }
    }

    /** 打开播放器 */
    fun showPlayer() {
        operation = NoteWeaverOperation.Player
    }

    fun handleBack(): Boolean {
        if (operation == NoteWeaverOperation.None) return false
        operation = if (operation == NoteWeaverOperation.Player) {
            NoteWeaverOperation.None
        } else {
            NoteWeaverOperation.Player
        }
        return true
    }

    /** 切换到文件管理器打开曲库目录 */
    /** Copy songs picked in the phone's own file picker into the music folder, then refresh. */
    fun importFiles(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        val app = context.applicationContext
        viewModelScope.launch {
            val (added, skipped) = withContext(Dispatchers.IO) {
                libraryDirectory.mkdirs()
                var added = 0
                var skipped = 0
                for (uri in uris) {
                    val name = displayName(app, uri)
                    val ext = name?.substringAfterLast('.', "")?.lowercase()
                    if (name == null || (ext !in AUDIO_EXTENSIONS && ext != "nbs")) { skipped++; continue }
                    try {
                        val target = freeFile(name)
                        app.contentResolver.openInputStream(uri)?.use { input ->
                            target.outputStream().use { input.copyTo(it) }
                        } ?: error("no stream")
                        added++
                    } catch (e: Exception) {
                        Logger.warning(TAG, "Cannot import $name: ${e.message}")
                        skipped++
                    }
                }
                added to skipped
            }
            Toast.makeText(app, app.getString(R.string.note_weaver_imported_count, added, skipped), Toast.LENGTH_SHORT).show()
            if (added > 0) refreshLibrary()
        }
    }

    private fun displayName(context: Context, uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }

    /** Never overwrite a song already in the folder: "a.mp3" -> "a (2).mp3" */
    private fun freeFile(name: String): File {
        var file = File(libraryDirectory, name)
        var n = 2
        while (file.exists()) {
            file = File(libraryDirectory, "${name.substringBeforeLast('.')} ($n).${name.substringAfterLast('.')}")
            n++
        }
        return file
    }

    /**
     * 刷新曲库；同时按当前游戏目录更新音源 provider 配置。
     * 游戏路径的持久化加载晚于 VMActivity 的 attach，provider 不能在 attach 时固化路径。
     */
    fun refreshLibrary() {
        soundProvider.updateConfig(MinecraftSoundProviderConfig(gameHome = File(getGameHome()).absolutePath.toPath()))
        controller.refreshLibrary()
        if (audioScanning) return
        audioScanning = true
        viewModelScope.launch {
            audioTracks = withContext(Dispatchers.IO) { runCatching { scanAudioFiles(libraryDirectory) }.getOrDefault(emptyList()) }
            audioScanning = false
        }
    }

    fun clearError() {
        controller.clearError()
        audioError = null
    }

    /** 播放/暂停；未选曲时从曲库第一首开始 */
    fun playPause() {
        when (val track = current) {
            null -> tracks().firstOrNull()?.let(::selectTrack)
            is MusicTrack.Nbs -> when (controller.playback.value.playState) {
                NbsPlayState.PLAYING -> controller.pause()
                NbsPlayState.PAUSED -> controller.play()
                else -> controller.replay()
            }
            is MusicTrack.Audio -> {
                val mp = mediaPlayer
                when {
                    mp == null -> startAudio(track)
                    !audioPrepared -> audioPlayWhenReady = !audioPlayWhenReady
                    audioPlaying -> pauseAudio()
                    else -> resumeAudio()
                }
            }
        }
    }

    /** 选择并播放歌曲 */
    fun selectTrack(track: MusicTrack) {
        releaseAudio()
        audioError = null
        current = track
        when (track) {
            is MusicTrack.Nbs -> controller.selectSong(track.entry, false) { loaded ->
                viewModelScope.launch {
                    if (loaded && current == track) controller.play()
                }
            }
            is MusicTrack.Audio -> {
                controller.pause()
                startAudio(track)
            }
        }
    }

    /** 切换并播放上一首 */
    fun previousSong() = step(-1)

    /** 切换并播放下一首 */
    fun nextSong() = step(1)

    /** 轮切播放模式：วนทั้งรายการ → วนเพลงเดียว → สุ่ม */
    fun cyclePlaybackMode() {
        val modes = AuraPlayMode.entries
        playMode = modes[(playMode.ordinal + 1) % modes.size]
        NoteWeaverConfig.savePlayMode(playMode)
    }

    /** Seek inside the current song: ticks for .nbs, milliseconds for audio */
    fun seek(value: Int) {
        when (current) {
            is MusicTrack.Nbs -> controller.seekTick(value)
            is MusicTrack.Audio -> if (audioPrepared) {
                mediaPlayer?.seekTo(value)
                audioPositionMs = value.toLong()
            }
            null -> Unit
        }
    }

    /** @see NbsPlayerController.setVolume */
    fun updateVolume(value: Float) {
        volume = value.coerceIn(0f, 1f)
        controller.setVolume(volume)
        mediaPlayer?.setVolume(volume, volume)
    }

    /** 保存当前设定的音量 */
    fun saveVolume() = NoteWeaverConfig.saveVolume(volume)

    /** @see NbsPlayerController.setEffects (.nbs songs only) */
    fun updateEffects(config: MasterEffectsConfig) {
        effects = config
        controller.setEffects(config)
    }

    /** 保存当前设定的效果器 */
    fun saveEffects() = NoteWeaverConfig.saveEffects(effects)

    private fun onTrackEnded() {
        if (playMode == AuraPlayMode.REPEAT_ONE) replayCurrent() else step(1)
    }

    private fun step(direction: Int) {
        val list = tracks()
        if (list.isEmpty()) return
        val now = current
        val index = list.indexOfFirst { it.key == now?.key }
        val target = if (playMode == AuraPlayMode.SHUFFLE && list.size > 1) {
            list.filter { it.key != now?.key }.random()
        } else if (index < 0) {
            if (direction > 0) list.first() else list.last()
        } else {
            list[(index + direction).mod(list.size)]
        }
        if (target.key == now?.key) replayCurrent() else selectTrack(target)
    }

    private fun replayCurrent() {
        when (val track = current) {
            is MusicTrack.Nbs -> controller.replay()
            is MusicTrack.Audio -> {
                val mp = mediaPlayer
                if (mp == null || !audioPrepared) {
                    startAudio(track)
                } else {
                    mp.seekTo(0)
                    audioPositionMs = 0L
                    resumeAudio()
                }
            }
            null -> Unit
        }
    }

    private fun startAudio(track: MusicTrack.Audio) {
        releaseAudio()
        audioDurationMs = track.durationMs
        audioPlayWhenReady = true
        val mp = MediaPlayer()
        mediaPlayer = mp
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(track.file.absolutePath)
            mp.setVolume(volume, volume)
            mp.setOnPreparedListener {
                if (mediaPlayer !== it) return@setOnPreparedListener
                audioPrepared = true
                if (it.duration > 0) audioDurationMs = it.duration.toLong()
                if (audioPlayWhenReady) resumeAudio()
            }
            mp.setOnCompletionListener {
                if (mediaPlayer !== it) return@setOnCompletionListener
                audioPlaying = false
                audioPositionMs = audioDurationMs
                onTrackEnded()
            }
            mp.setOnErrorListener { player, _, _ ->
                if (mediaPlayer === player) {
                    audioError = track.file.name
                    releaseAudio()
                }
                true
            }
            mp.prepareAsync()
        } catch (e: Exception) {
            Logger.warning(TAG, "Cannot open ${track.file.name}: ${e.message}")
            audioError = track.file.name
            releaseAudio()
        }
    }

    private fun resumeAudio() {
        val mp = mediaPlayer ?: return
        if (!audioPrepared) return
        mp.start()
        audioPlaying = true
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive && audioPlaying) {
                mediaPlayer?.let { audioPositionMs = it.currentPosition.toLong() }
                delay(200)
            }
        }
    }

    private fun pauseAudio() {
        audioPlayWhenReady = false
        val mp = mediaPlayer ?: return
        if (audioPrepared && audioPlaying) {
            mp.pause()
            audioPositionMs = mp.currentPosition.toLong()
        }
        audioPlaying = false
    }

    private fun releaseAudio() {
        ticker?.cancel()
        ticker = null
        mediaPlayer?.let { runCatching { it.reset(); it.release() } }
        mediaPlayer = null
        audioPrepared = false
        audioPlaying = false
        audioPositionMs = 0L
    }

    override fun onCleared() {
        releaseAudio()
        if (::controller.isInitialized) controller.dispose()
        if (::player.isInitialized) player.release()
    }

    private companion object {
        const val TAG = "AuraMusic"
        const val LIBRARY_DIR_NAME = "nbs_music"
        const val PCM_CACHE_DIR_NAME = "note_weaver_pcm"
    }
}
