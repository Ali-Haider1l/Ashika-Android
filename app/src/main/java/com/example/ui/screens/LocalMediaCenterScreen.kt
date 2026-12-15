package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.MimeTypes
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.data.backup.EncryptedBackupCodec
import com.example.data.backup.PlaylistBackupDocument
import com.example.data.local.AshikaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.model.LocalMediaKind
import com.example.media.PlaybackTuning
import java.io.ByteArrayOutputStream
import java.io.InputStream
import androidx.media3.exoplayer.ExoPlayer
import org.json.JSONArray
import org.json.JSONObject

private const val MAX_BACKUP_BYTES = 64 * 1024 * 1024

private fun readBoundedBackup(input: InputStream): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    var total = 0
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        total += count
        require(total <= MAX_BACKUP_BYTES) { "Backup file exceeds the 64 MB safety limit." }
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}

private data class LocalMediaEntry(
    val uri: String,
    val name: String,
    val mimeType: String,
    val kind: LocalMediaKind
)

@OptIn(UnstableApi::class)
@Composable
fun LocalMediaCenterScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val localView = LocalView.current
    val currentLocalView by rememberUpdatedState(localView)
    val player = remember(context) { ExoPlayer.Builder(context).setLoadControl(PlaybackTuning.createLoadControl()).build() }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                currentLocalView.keepScreenOn = isPlaying
            }
        }
        player.addListener(listener)
        currentLocalView.keepScreenOn = player.isPlaying
        onDispose {
            player.removeListener(listener)
            currentLocalView.keepScreenOn = false
            player.release()
        }
    }
    val entries = remember { mutableStateListOf<LocalMediaEntry>() }
    var subtitleUri by remember { mutableStateOf<Uri?>(null) }
    var subtitleName by remember { mutableStateOf("") }
    var subtitleMimeType by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Choose files or folders from your device. Ashika only accesses items you select.") }
    var backupPassword by remember { mutableStateOf("") }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    fun persistEntries() {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(JSONObject().apply {
                put("uri", entry.uri)
                put("name", entry.name)
                put("mime", entry.mimeType)
            })
        }
        context.getSharedPreferences("ashika_local_media", 0)
            .edit().putString("entries", array.toString()).apply()
    }

    fun importUris(uris: List<Uri>) {
        var added = 0
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val mime = context.contentResolver.getType(uri).orEmpty()
            val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                ?: uri.lastPathSegment ?: "Local media"
            val kind = LocalMediaKind.fromMimeType(mime)
            if (kind != LocalMediaKind.OTHER && entries.none { it.uri == uri.toString() }) {
                entries.add(LocalMediaEntry(uri.toString(), name, mime, kind))
                added++
            }
        }
        persistEntries()
        message = if (added > 0) "$added file(s) added to your local library." else "No new supported media files were selected."
    }

    LaunchedEffect(Unit) {
        val saved = context.getSharedPreferences("ashika_local_media", 0).getString("entries", null)
        if (!saved.isNullOrBlank()) {
            runCatching {
                val array = JSONArray(saved)
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val uri = item.getString("uri")
                    val mime = item.optString("mime")
                    val kind = LocalMediaKind.fromMimeType(mime)
                    if (kind != LocalMediaKind.OTHER) {
                        entries.add(LocalMediaEntry(uri, item.optString("name", "Local media"), mime, kind))
                    }
                }
            }.onFailure { message = "Some saved library entries could not be restored. Re-select those files." }
        }
    }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) importUris(uris)
    }
    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) importUris(uris)
    }
    val backupExportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    require(backupPassword.length >= 8) { "Use a backup password with at least 8 characters." }
                    val dao = AshikaDatabase.getInstance(context).ashikaDao()
                    val snapshot = withContext(Dispatchers.IO) {
                        dao.getChannelsSnapshot() to dao.getPlaylistsSnapshot()
                    }
                    val encrypted = withContext(Dispatchers.IO) {
                        EncryptedBackupCodec.encrypt(
                            PlaylistBackupDocument.encode(snapshot.first, snapshot.second),
                            backupPassword
                        )
                    }
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(encrypted) }
                            ?: error("Could not write the selected backup file.")
                    }
                    "Encrypted backup saved: ${snapshot.first.size} channels and ${snapshot.second.size} playlists."
                }.onSuccess { message = it }
                    .onFailure { message = "Backup failed: ${it.localizedMessage ?: "unknown error"}" }
            }
        }
    }

    val backupImportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    require(backupPassword.length >= 8) { "Enter the backup password (at least 8 characters)." }
                    val encrypted = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use { readBoundedBackup(it) }
                            ?: error("Could not read the selected backup file.")
                    }
                    val backup = withContext(Dispatchers.IO) {
                        PlaylistBackupDocument.decode(EncryptedBackupCodec.decrypt(encrypted, backupPassword))
                    }
                    val dao = AshikaDatabase.getInstance(context).ashikaDao()
                    withContext(Dispatchers.IO) {
                        if (backup.channels.isNotEmpty()) dao.upsertChannels(backup.channels)
                        backup.playlists.forEach { dao.upsertPlaylist(it) }
                    }
                    "Restored ${backup.channels.size} channels and ${backup.playlists.size} playlists. Existing entries were merged, not deleted."
                }.onSuccess { message = it }
                    .onFailure { message = "Restore failed: ${it.localizedMessage ?: "wrong password or invalid backup"}" }
            }
        }
    }

    val subtitlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            subtitleUri = uri
            subtitleName = uri.lastPathSegment ?: "Subtitle file"
            subtitleMimeType = context.contentResolver.getType(uri).orEmpty()
            message = "Subtitle selected: $subtitleName. It will be attached to the next video you play."
        }
    }

    fun play(entry: LocalMediaEntry) {
        val base = MediaItem.Builder()
            .setUri(Uri.parse(entry.uri))
            .setMediaMetadata(MediaMetadata.Builder().setTitle(entry.name).build())
        val subtitle = subtitleUri
        val item = if (entry.kind == LocalMediaKind.VIDEO && subtitle != null) {
            val mime = if (subtitleMimeType.equals("text/vtt", true) || subtitleName.endsWith(".vtt", true)) MimeTypes.TEXT_VTT else MimeTypes.APPLICATION_SUBRIP
            val configuration = MediaItem.SubtitleConfiguration.Builder(subtitle)
                .setMimeType(mime)
                .setLanguage("und")
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
            base.setSubtitleConfigurations(listOf(configuration)).build()
        } else base.build()
        player.setMediaItem(item)
        if (entry.kind == LocalMediaKind.VIDEO && subtitle != null) {
            subtitleUri = null
            subtitleName = ""
            subtitleMimeType = ""
        }
        player.prepare()
        player.playWhenReady = true
        message = "Playing " + entry.name
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Local Movies, Music & Gallery", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Browse personal media selected through Android's file picker. Files remain on your device; Ashika does not upload them.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { mediaPicker.launch(arrayOf("video/*", "audio/*")) }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.FolderOpen, null)
                Spacer(Modifier.width(6.dp))
                Text("Add Movies / Music")
            }
            FilledTonalButton(onClick = { galleryPicker.launch(arrayOf("image/*")) }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Image, null)
                Spacer(Modifier.width(6.dp))
                Text("Add Photos")
            }
        }
        OutlinedButton(
            onClick = { subtitlePicker.launch(arrayOf("text/vtt", "application/x-subrip", "text/plain")) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.Subtitles, null)
            Spacer(Modifier.width(8.dp))
            Text(if (subtitleName.isBlank()) "Choose subtitle file (.srt / .vtt)" else "Subtitle: $subtitleName")
        }
        OutlinedTextField(
            value = backupPassword,
            onValueChange = { backupPassword = it },
            label = { Text("Backup password (8+ characters)") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { backupExportPicker.launch("ashika-encrypted-backup.ashikabackup") },
                enabled = backupPassword.length >= 8,
                modifier = Modifier.weight(1f)
            ) { Text("Encrypted Backup") }
            OutlinedButton(
                onClick = { backupImportPicker.launch(arrayOf("*/*")) },
                enabled = backupPassword.length >= 8,
                modifier = Modifier.weight(1f)
            ) { Text("Restore Backup") }
        }
        Text(
            "Backup contains your saved channels, playlist URLs and stream request headers. It is encrypted with your password. Restore merges entries; it does not erase current data. Keep the password safe—there is no password recovery.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ashika Player", style = MaterialTheme.typography.titleMedium)
                AndroidView(
                    factory = { viewContext ->
                        PlayerView(viewContext).apply {
                            this.player = player
                            useController = true
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                    },
                    update = { it.player = player },
                    modifier = Modifier.fillMaxWidth().height(210.dp)
                )
                Text("Select a video or audio track below to play it in Ashika.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        val movies = entries.filter { it.kind == LocalMediaKind.VIDEO }
        val music = entries.filter { it.kind == LocalMediaKind.AUDIO }
        val photos = entries.filter { it.kind == LocalMediaKind.IMAGE }
        MediaSection("Movies & Series", movies, Icons.Rounded.VideoLibrary, ::play) {
            Text("No videos added yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        MediaSection("Radio & Music", music, Icons.Rounded.AudioFile, ::play) {
            Text("No audio files added yet. Internet radio streams can be played from your authorized M3U playlist.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("Photo Gallery (" + photos.size + ")", style = MaterialTheme.typography.titleMedium)
        if (photos.isEmpty()) {
            Text("No photos added yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            photos.forEach { photo ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { message = photo.name }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(model = Uri.parse(photo.uri), contentDescription = photo.name, modifier = Modifier.size(68.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(photo.name, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (entries.isNotEmpty()) {
            OutlinedButton(onClick = {
                entries.clear()
                persistEntries()
                message = "Local library list cleared. Original files were not deleted."
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Clear library list")
            }
        }
    }
}

@Composable
private fun MediaSection(
    title: String,
    entries: List<LocalMediaEntry>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onPlay: (LocalMediaEntry) -> Unit,
    emptyContent: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(title + " (" + entries.size + ")", style = MaterialTheme.typography.titleMedium)
        }
        if (entries.isEmpty()) emptyContent()
        entries.forEach { entry ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth().clickable { onPlay(entry) }
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(entry.name, style = MaterialTheme.typography.bodyMedium)
                        Text(entry.mimeType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Play", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
