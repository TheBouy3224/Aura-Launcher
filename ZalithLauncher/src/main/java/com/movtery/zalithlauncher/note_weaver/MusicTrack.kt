package com.movtery.zalithlauncher.note_weaver

import android.media.MediaMetadataRetriever
import com.movtery.noteweaver.controller.NbsLibraryEntry
import java.io.File

/** Aura: one song in the player list, either a note block song (.nbs) or a normal audio file. */
sealed interface MusicTrack {
    val key: String
    val sortName: String

    data class Nbs(val entry: NbsLibraryEntry) : MusicTrack {
        override val key = entry.file.toString()
        override val sortName = entry.file.name.lowercase()
    }

    data class Audio(
        val file: File,
        val title: String,
        val artist: String?,
        val durationMs: Long,
    ) : MusicTrack {
        override val key = file.absolutePath
        override val sortName = file.name.lowercase()
        val extension: String get() = file.extension.uppercase()
    }
}

/** Aura: what happens when a song ends. */
enum class AuraPlayMode { LOOP_ALL, REPEAT_ONE, SHUFFLE }

/** Audio formats Android's MediaPlayer can open. */
val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "ogg", "oga", "opus", "wav", "flac")

/** Reads every audio file in [dir] (not .nbs) with its title, artist and length. */
fun scanAudioFiles(dir: File): List<MusicTrack.Audio> {
    val files = dir.listFiles { f -> f.isFile && f.extension.lowercase() in AUDIO_EXTENSIONS } ?: return emptyList()
    return files.map { file ->
        var title: String? = null
        var artist: String? = null
        var duration = 0L
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.absolutePath)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            // unreadable tags: fall back to the file name
        } finally {
            runCatching { retriever.release() }
        }
        MusicTrack.Audio(
            file = file,
            title = title?.takeIf { it.isNotBlank() } ?: file.nameWithoutExtension,
            artist = artist?.takeIf { it.isNotBlank() },
            durationMs = duration,
        )
    }
}
