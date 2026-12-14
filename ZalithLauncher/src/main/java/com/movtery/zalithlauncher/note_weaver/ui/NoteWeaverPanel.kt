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

package com.movtery.zalithlauncher.note_weaver.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.text.font.FontWeight
import com.movtery.zalithlauncher.ui.theme.auraTint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.note_weaver.AuraPlayMode
import com.movtery.zalithlauncher.note_weaver.MusicTrack
import com.movtery.noteweaver.controller.NbsPlayerError
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.AppAlertDialog
import com.movtery.zalithlauncher.ui.components.fadeEdge
import com.movtery.zalithlauncher.ui.components.lazyScrollWithBar
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.viewmodel.NoteWeaverOperation
import com.movtery.zalithlauncher.viewmodel.NoteWeaverViewModel
import kotlin.math.roundToInt

@Composable
fun NoteWeaverPanel(viewModel: NoteWeaverViewModel) {
    val operation = viewModel.operation
    BackHandler(
        enabled = operation != NoteWeaverOperation.None,
        onBack = viewModel::handleBack,
    )

    var showHelp by remember { mutableStateOf(false) }
    if (showHelp) {
        AppAlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text(text = stringResource(R.string.generic_help)) },
            text = {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fadeEdge(state = scrollState)
                        .verticalScrollWithBar(state = scrollState),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = stringResource(R.string.note_weaver_help_text1))
                    Text(text = stringResource(R.string.note_weaver_help_text2))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = stringResource(R.string.note_weaver_help_text3))
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHelp = false }
                ) {
                    Text(text = stringResource(R.string.generic_got_it))
                }
            }
        )
    }

    AnimatedVisibility(
        visible = operation != NoteWeaverOperation.None,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // 背景层
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = { viewModel.handleBack() }
                    )
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.92f),
                shape = MaterialTheme.shapes.extraLarge,
                color = cardColor(false),
                contentColor = onCardColor(),
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // 左侧分区
                        NoteWeaverLibrary(
                            modifier = Modifier
                                .width(300.dp)
                                .fillMaxHeight(),
                            viewModel = viewModel,
                            showHelp = { showHelp = true },
                        )

                        VerticalDivider()

                        // 右侧分区
                        NoteWeaverWorkspace(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            viewModel = viewModel,
                        )
                    }

                    // 关闭 (Aura: info button beside it once a song is picked)
                    val panelState by viewModel.controller.state.collectAsStateWithLifecycle()
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(all = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (viewModel.current is MusicTrack.Nbs && panelState.selectedSong != null) {
                            IconButton(
                                onClick = viewModel::openSongInfo,
                                colors = IconButtonDefaults.iconButtonColors(containerColor = NwTile)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_info_outlined),
                                    contentDescription = stringResource(R.string.note_weaver_song_info),
                                )
                            }
                        }
                        IconButton(
                            onClick = viewModel::closePlayer,
                            colors = IconButtonDefaults.iconButtonColors(containerColor = NwTile)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = stringResource(R.string.generic_close),
                            )
                        }
                    }

                    // 效果器子对话框
                    InternalFakeDialog(
                        visible = operation == NoteWeaverOperation.PlayerEffects,
                        width = 0.7f,
                        onDismissRequest = viewModel::showPlayer
                    ) {
                        NoteWeaverEffects(
                            modifier = Modifier.fillMaxSize(),
                            viewModel = viewModel,
                        )
                    }

                    // 歌曲信息子对话框
                    InternalFakeDialog(
                        visible = operation == NoteWeaverOperation.PlayerSongInfo,
                        width = 0.62f,
                        onDismissRequest = viewModel::showPlayer
                    ) {
                        NoteWeaverSongInfo(
                            modifier = Modifier.fillMaxSize(),
                            viewModel = viewModel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InternalFakeDialog(
    visible: Boolean,
    width: Float,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(width)
                    .fillMaxHeight(0.88f)
                    // 防止穿透点击
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = {}
                    ),
                shape = MaterialTheme.shapes.extraLarge,
                color = cardColor(false),
                contentColor = onCardColor(),
                shadowElevation = 4.dp,
                content = content,
            )
        }
    }
}

@Composable
private fun NoteWeaverLibrary(
    viewModel: NoteWeaverViewModel,
    showHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.controller.state.collectAsStateWithLifecycle()
    val nbsLibrary = state.library
    val audioTracks = viewModel.audioTracks
    val library = remember(nbsLibrary, audioTracks) { viewModel.mergeTracks(nbsLibrary.map { MusicTrack.Nbs(it) }) }
    val refreshing = state.isRefreshing || viewModel.audioScanning
    val currentKey = viewModel.current?.key
    val loadingFile = state.loadingFile
    val context = LocalContext.current
    // Aura: open the phone's own file picker (Downloads etc.), pick many songs at once
    val pickSongs = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        viewModel.importFiles(context, uris)
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.note_weaver_player_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    modifier = Modifier.alpha(0.6f),
                    text = "Aura Music", // 固定名称
                    style = MaterialTheme.typography.labelMedium
                )
            }

            IconButton(
                onClick = showHelp,
                colors = IconButtonDefaults.iconButtonColors(containerColor = NwTile)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_help_outlined),
                    contentDescription = stringResource(R.string.generic_help),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when {
                library.isEmpty() && refreshing -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.movtery.zalithlauncher.ui.components.AuraSpinner(modifier = Modifier.size(28.dp))
                        Text(
                            text = stringResource(R.string.note_weaver_scanning_songs),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                library.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).alpha(0.7f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(32.dp),
                            painter = painterResource(R.drawable.ic_music_note),
                            contentDescription = null
                        )
                        Text(
                            text = stringResource(R.string.note_weaver_no_songs),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = stringResource(R.string.note_weaver_import_hint),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                else -> {
                    val listState = rememberLazyListState()
                    LazyColumn(
                        modifier = Modifier
                            .fadeEdge(listState)
                            .lazyScrollWithBar(listState)
                            .fillMaxSize(),
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        items(library, key = { it.key }) { track ->
                            SongLibraryItem(
                                track = track,
                                selected = currentKey == track.key,
                                loading = track is MusicTrack.Nbs && loadingFile == track.entry.file,
                                onClick = { viewModel.selectTrack(track) }
                            )
                        }
                    }
                }
            }
        }

        // Aura: one row of three buttons so the song list gets the space
        Row(
            modifier = Modifier
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NwTileButton(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_folder_filled,
                text = stringResource(R.string.note_weaver_import_short),
                onClick = { pickSongs.launch(arrayOf("audio/*", "application/octet-stream")) }
            )
            NwTileButton(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_refresh,
                text = stringResource(R.string.note_weaver_refresh_short),
                enabled = !refreshing,
                loading = refreshing,
                onClick = viewModel::refreshLibrary
            )
            NwTileButton(
                // longest label ("เอฟเฟกต์") gets a little more width
                modifier = Modifier.weight(1.25f),
                iconRes = R.drawable.ic_filter_alt_outlined,
                text = stringResource(R.string.note_weaver_effects),
                onClick = viewModel::openEffects
            )
        }
    }
}

/** Aura: dark rounded tile, icon beside label */
private val NwTile = Color(0xFF24242B)

@Composable
private fun NwTileButton(
    iconRes: Int,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(NwTile)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
    ) {
        if (loading) {
            com.movtery.zalithlauncher.ui.components.AuraSpinner(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Icon(modifier = Modifier.size(18.dp), painter = painterResource(iconRes), contentDescription = null)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SongLibraryItem(
    track: MusicTrack,
    selected: Boolean,
    loading: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) auraTint(0xFF2A0F16) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) MaterialTheme.colorScheme.primary else NwTile),
                contentAlignment = Alignment.Center
            ) {
                if (loading) {
                    com.movtery.zalithlauncher.ui.components.AuraSpinner(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(if (selected) R.drawable.ic_play_arrow_filled else R.drawable.ic_music_note),
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trackTitle(track),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    modifier = Modifier.alpha(0.7f),
                    text = trackSubtitle(track),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = when (track) {
                    is MusicTrack.Nbs -> noteWeaverLibraryDuration(track.entry.song)
                    is MusicTrack.Audio -> formatNbsTime(track.durationMs / 1000.0)
                },
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun NoteWeaverWorkspace(
    viewModel: NoteWeaverViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.controller.state.collectAsStateWithLifecycle()
    val track = viewModel.current
    val audio = track as? MusicTrack.Audio
    // .nbs details only while an .nbs song is the current one
    val song = if (track is MusicTrack.Nbs) state.selectedSong else null
    val selectedFile = state.selectedFile
    val timeline = if (track is MusicTrack.Nbs) state.timeline else null
    val error = state.error
    val hasLibrary = state.library.isNotEmpty() || viewModel.audioTracks.isNotEmpty()
    val playback by viewModel.controller.playback.collectAsStateWithLifecycle()
    val playing = viewModel.isPlaying(playback.playState)

//    val resources = LocalResources.current
//    val coverBitmap = remember(resources) { decodePixelArt(resources, R.drawable.img_note_block) }

    ConstraintLayout(
        modifier = modifier.padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        val (info, controls, errorRef) = createRefs()

        // 音符下落效果层
        NoteWeaverFallStage(
            modifier = Modifier.fillMaxSize(),
            timeline = timeline,
            playback = playback,
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(info) {
                    top.linkTo(parent.top, margin = 12.dp)
                    bottom.linkTo(controls.top, margin = 12.dp)
                    start.linkTo(parent.start, margin = 12.dp)
                    end.linkTo(parent.end, margin = 12.dp)
                    height = Dimension.fillToConstraints
                },
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(minOf(maxHeight, 200.dp)),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
//                Box(
//                    modifier = Modifier
//                        .fillMaxHeight()
//                        .aspectRatio(1f)
//                ) {
//                    Canvas(modifier = Modifier.fillMaxSize()) {
//                        val coverScale = max(size.width / coverBitmap.width, size.height / coverBitmap.height)
//                        val coverWidth = coverBitmap.width * coverScale
//                        val coverHeight = coverBitmap.height * coverScale
//                        translate((size.width - coverWidth) / 2f, (size.height - coverHeight) / 2f) {
//                            scale(coverScale, coverScale, pivot = Offset.Zero) {
//                                drawImage(
//                                    image = coverBitmap,
//                                    filterQuality = FilterQuality.None
//                                )
//                            }
//                        }
//                    }
//                }

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    // 歌曲名称
                    BasicText(
                        modifier = Modifier
//                            .padding(start = 4.dp)
                            .fillMaxWidth(),
                        text = song?.let { noteWeaverSongTitle(it, selectedFile) } ?: audio?.title ?: stringResource(R.string.note_weaver_no_song_selected),
                        style = MaterialTheme.typography.titleMedium.merge(
                            color = LocalContentColor.current,
                            lineHeight = (24.0 + 4.0).sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 16.sp,
                            maxFontSize = 40.sp,
                            stepSize = 1.sp
                        )
                    )

                    Row(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(
                                enabled = song != null,
                                onClick = viewModel::openSongInfo
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 作者
                        Text(
                            modifier = Modifier.padding(all = 4.dp).alpha(0.8f),
                            text = song?.let { noteWeaverAuthor(it) } ?: audio?.let { trackSubtitle(it) } ?: stringResource(R.string.note_weaver_select_song_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (song != null) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_right_rounded),
                                contentDescription = null,
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.constrainAs(controls) {
                bottom.linkTo(parent.bottom, margin = 12.dp)
                start.linkTo(parent.start, margin = 12.dp)
                end.linkTo(parent.end, margin = 12.dp)
            },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (audio != null) {
                PlaybackProgress(
                    total = viewModel.audioDurationMs.toInt(),
                    position = viewModel.audioPositionMs.toInt(),
                    enabled = viewModel.audioDurationMs > 0,
                    isPlaying = playing,
                    resetKey = audio.key,
                    format = { formatNbsTime(it / 1000.0) },
                    onSeek = viewModel::seek
                )
            } else {
                PlaybackProgress(
                    total = song?.lengthTicks ?: 0,
                    position = playback.currentTick,
                    enabled = song != null,
                    isPlaying = playing,
                    resetKey = selectedFile?.toString(),
                    format = { tick -> song?.let { nbsTickTime(it, tick) } ?: "00:00:00" },
                    onSeek = viewModel::seek
                )
            }

            PlaybackControls(
                viewModel = viewModel,
                playing = playing,
                hasSong = track != null,
                hasLibrary = hasLibrary
            )
        }

        val audioError = viewModel.audioError
        if (error != null || audioError != null) {
            ErrorBanner(
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(errorRef) {
                        top.linkTo(anchor = parent.top, margin = 12.dp)
                    },
                error = error,
                audioFile = audioError,
                onDismiss = viewModel::clearError
            )
        }
    }
}

@Composable
private fun ErrorBanner(
    error: NbsPlayerError?,
    audioFile: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fileName: String
    val reason: String
    when (error) {
        null -> {
            fileName = audioFile.orEmpty()
            reason = ""
        }
        is NbsPlayerError.ParseFailed -> {
            fileName = error.fileName
            reason = error.reason
        }
        is NbsPlayerError.RefreshFailed -> {
            fileName = error.directory.name
            reason = error.reason
        }
        is NbsPlayerError.LoadFailed -> {
            fileName = error.fileName
            reason = error.reason
        }
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = null
                )
            }

            Column(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.note_weaver_load_failed, fileName),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (reason.isNotBlank()) {
                    Text(
                        text = reason,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaybackProgress(
    total: Int,
    position: Int,
    enabled: Boolean,
    isPlaying: Boolean,
    resetKey: String?,
    format: (Int) -> String,
    onSeek: (Int) -> Unit
) {
    // 拖动预览
    var dragTick by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(resetKey) { dragTick = null }

    // 总长度 (.nbs: tick, audio: ms)
    val totalTicks = total.coerceAtLeast(0)
    // 当前已播放（拖动预览）
    val currentTick = (dragTick ?: position).coerceIn(0, totalTicks)
    val enabled = enabled && totalTicks > 0

    Column {
        WavyMusicSlider(
            modifier = Modifier.fillMaxWidth(),
            value = currentTick.toFloat(),
            onValueChange = { dragTick = it.roundToInt().coerceIn(0, totalTicks) },
            onValueChangeFinished = {
                dragTick?.let(onSeek)
                dragTick = null
            },
            enabled = enabled,
            valueRange = 0f..totalTicks.coerceAtLeast(1).toFloat(),
            isPlaying = isPlaying,
            waveAmplitudeWhenPlaying = 2.dp,
            waveLength = 40.dp,
        )

        Row(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = if (enabled) format(currentTick) else "00:00:00",
                style = MaterialTheme.typography.labelMedium
            )

            Spacer(Modifier.weight(1f))

            Text(
                text = if (enabled) format(totalTicks) else "00:00:00",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun PlaybackControls(
    viewModel: NoteWeaverViewModel,
    playing: Boolean,
    hasSong: Boolean,
    hasLibrary: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    ) {
        val mode = viewModel.playMode
        val modeLabel = stringResource(
            when (mode) {
                AuraPlayMode.LOOP_ALL -> R.string.note_weaver_mode_loop_all
                AuraPlayMode.REPEAT_ONE -> R.string.note_weaver_mode_repeat_one
                AuraPlayMode.SHUFFLE -> R.string.note_weaver_mode_shuffle
            }
        )
        // Aura: mode name shown under the icon
        Column(
            modifier = Modifier
                .widthIn(min = 72.dp)
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = viewModel::cyclePlaybackMode)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(
                    when (mode) {
                        AuraPlayMode.LOOP_ALL -> R.drawable.ic_repeat
                        AuraPlayMode.REPEAT_ONE -> R.drawable.ic_repeat_one
                        AuraPlayMode.SHUFFLE -> R.drawable.ic_shuffle
                    }
                ),
                contentDescription = null
            )
            Text(text = modeLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
        }

        IconButton(
            onClick = viewModel::previousSong,
            enabled = hasLibrary
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_skip_previous_filled),
                contentDescription = stringResource(R.string.note_weaver_previous)
            )
        }

        FilledIconButton(
            modifier = Modifier.size(64.dp),
            onClick = viewModel::playPause,
            enabled = hasSong || hasLibrary
        ) {
            Icon(
                painter = painterResource(
                    if (playing) R.drawable.ic_pause_filled
                    else R.drawable.ic_play_arrow_filled
                ),
                contentDescription = stringResource(
                    if (playing) R.string.note_weaver_pause
                    else R.string.note_weaver_play
                )
            )
        }

        IconButton(
            onClick = viewModel::nextSong,
            enabled = hasLibrary
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_skip_next_filled),
                contentDescription = stringResource(R.string.note_weaver_next)
            )
        }

        // 主音量
        VolumeControl(viewModel)
    }
}

@Composable
private fun VolumeControl(viewModel: NoteWeaverViewModel) {
    var expanded by remember { mutableStateOf(false) }
    fun dismiss() {
        viewModel.saveVolume()
        expanded = false
    }

    Box {
        IconButton(onClick = { expanded = !expanded }) {
            Icon(
                painter = painterResource(R.drawable.ic_volume_down),
                contentDescription = stringResource(R.string.note_weaver_master_volume)
            )
        }
        if (expanded) {
            Popup(
                alignment = Alignment.BottomCenter,
                offset = IntOffset(0, -12),
                onDismissRequest = ::dismiss,
                properties = PopupProperties(focusable = true)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp
                ) {
                    VerticalSlider(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        title = stringResource(R.string.note_weaver_master_volume),
                        value = viewModel.volume,
                        valueRange = 0f..1f,
                        valueText = "${(viewModel.volume * 100).roundToInt()}%",
                        enabled = true,
                        onValueChange = viewModel::updateVolume,
                        onValueChangeFinished = viewModel::saveVolume
                    )
                }
            }
        }
    }
}

@Composable
private fun trackTitle(track: MusicTrack): String = when (track) {
    is MusicTrack.Nbs -> noteWeaverSongTitle(track.entry.song, track.entry.file)
    is MusicTrack.Audio -> track.title
}

@Composable
private fun trackSubtitle(track: MusicTrack): String = when (track) {
    is MusicTrack.Nbs -> noteWeaverAuthor(track.entry.song)
    is MusicTrack.Audio -> track.artist ?: stringResource(R.string.note_weaver_audio_file, track.extension)
}
