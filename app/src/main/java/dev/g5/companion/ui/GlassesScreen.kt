package dev.g5.companion.ui

import android.content.Intent
import android.provider.Settings
import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.g5.companion.BtAudio
import dev.g5.companion.Glasses
import dev.g5.companion.MediaSync
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LOW_BATTERY = 20

@Composable
fun GlassesScreen(modifier: Modifier) {
    val ctx = LocalContext.current
    val s by Glasses.state.collectAsStateWithLifecycle()
    val sync by MediaSync.progress.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var audioStillUp by remember { mutableStateOf(false) }

    // A finished sync shows up as "Last sync" on the card; announce it once and clear it.
    LaunchedEffect(sync.running, sync.stage) {
        if (!sync.running && sync.stage == "Done") {
            val n = sync.done // read before the reset below clears it
            MediaSync.resetProgress()
            snackbar.showSnackbar(if (n > 0) "Synced $n ${plural(n, "file")} to your phone" else "Already up to date")
        }
    }

    Column(modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                DeviceCard(s, sync.running, onDisconnect = {
                    Glasses.disconnect()
                    // Apps can't drop another device's A2DP link (system-only API since Android 13).
                    if (BtAudio.glassesAudioConnected(ctx)) audioStillUp = true
                })
                if (!s.connected) Pairing(s)
                else Button(
                    onClick = { MediaSync.start(ctx) },
                    enabled = !sync.running,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Filled.Sync, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sync all media")
                }
                SyncStatus(sync, onRetry = { MediaSync.start(ctx) })
            }
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
        }
        if (s.connected) CaptureBar(s, onPhoto = {
            scope.launch {
                val ok = Glasses.photo()
                snackbar.showSnackbar(if (ok) "Photo taken. It downloads on the next sync." else "Couldn't reach the glasses. Try again.")
            }
        })
    }

    if (audioStillUp) {
        AlertDialog(
            onDismissRequest = { audioStillUp = false },
            title = { Text("Glasses audio is still connected") },
            text = { Text("Android only lets you end the audio connection from Bluetooth settings. Tap the gear next to your glasses there, then tap Disconnect.") },
            confirmButton = {
                TextButton(onClick = {
                    audioStillUp = false
                    ctx.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                }) { Text("Open Bluetooth settings") }
            },
            dismissButton = { TextButton(onClick = { audioStillUp = false }) { Text("Not now") } },
        )
    }
}

@Composable
private fun DeviceCard(s: Glasses.State, syncing: Boolean, onDisconnect: () -> Unit) {
    // Connected, connecting or auto-reconnecting offers Disconnect; only a fully idle link offers Connect.
    val canDisconnect = s.connected || s.connecting || (s.mac != null && s.autoReconnect)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.name ?: "No glasses paired", style = MaterialTheme.typography.titleLarge)
                    Text(
                        when {
                            s.connected -> "Connected"
                            s.connecting -> "Connecting…"
                            s.mac != null && s.autoReconnect -> "Disconnected · reconnecting automatically"
                            s.mac != null -> "Disconnected"
                            else -> "Scan to pair your DPVR G5"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (s.connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                if (canDisconnect) TextButton(onClick = onDisconnect) { Text("Disconnect") }
            }

            if (s.connected) {
                Row(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    val low = (s.battery ?: 100) < LOW_BATTERY && !s.charging
                    Stat(
                        value = s.battery?.let { "$it%" } ?: "–",
                        label = if (s.charging) "Battery · charging" else "Battery",
                        valueColor = if (low) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    )
                    Stat(value = s.mediaCount?.toString() ?: "–", label = "New on glasses")
                    Stat(value = lastSyncLabel(syncing), label = "Since last sync")
                }
            } else if (!canDisconnect) s.mac?.let { mac ->
                Button(onClick = { Glasses.connect(mac, s.name) }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(48.dp)) {
                    Text("Connect")
                }
            }
            s.message?.let { ErrorLine(it, Modifier.padding(top = 12.dp)) }
        }
    }
}

@Composable
private fun RowScope.Stat(value: String, label: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** "Never", "Just now", "5 min", "3 h", "2 days": short enough for a third of the card. Re-read after a sync and each minute. */
@Composable
private fun lastSyncLabel(syncing: Boolean): String {
    val ctx = LocalContext.current
    val now by produceState(System.currentTimeMillis()) {
        while (true) { delay(60_000); value = System.currentTimeMillis() }
    }
    val at = remember(syncing, now) { MediaSync.lastSyncAt(ctx) } ?: return "Never"
    return sinceLabel(now - at)
}

@Composable
private fun Pairing(s: Glasses.State) {
    val ctx = LocalContext.current
    var scanned by remember { mutableStateOf(false) }
    val scan = { scanned = true; Glasses.startScan(ctx) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when {
            s.scanning -> {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Looking for glasses… Turn them on and keep them near your phone.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    TextButton(onClick = { Glasses.stopScan(ctx) }) { Text("Stop") }
                }
            }
            s.mac != null -> TextButton(onClick = scan) { Text("Pair different glasses") }
            else -> {
                Text(
                    "Turn on your glasses and keep them near your phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = scan, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Filled.BluetoothSearching, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Scan for glasses")
                }
            }
        }
        if (scanned && !s.scanning && s.found.isEmpty()) {
            Text(
                "No glasses found. Make sure they're charged and switched on, then scan again.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        s.found.forEach { d ->
            ListItem(
                headlineContent = { Text(d.name) },
                supportingContent = { Text(signalLabel(d.rssi)) },
                trailingContent = { Text("Connect", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable(onClickLabel = "Connect to ${d.name}") {
                    Glasses.stopScan(ctx)
                    Glasses.connect(d.mac, d.name)
                },
            )
        }
    }
}

internal fun sinceLabel(ms: Long): String {
    val min = ms / DateUtils.MINUTE_IN_MILLIS
    return when {
        min < 1 -> "Just now"
        min < 60 -> "$min min"
        min < 24 * 60 -> "${min / 60} h"
        else -> (min / (24 * 60)).let { "$it ${plural(it.toInt(), "day")}" }
    }
}

private fun signalLabel(rssi: Int) = when {
    rssi == 0 -> "Paired with this phone" // bonded devices are listed without a scan reading
    rssi >= -60 -> "Strong signal"
    rssi >= -75 -> "Good signal"
    else -> "Weak signal · move closer"
}

@Composable
private fun SyncStatus(sync: MediaSync.Progress, onRetry: () -> Unit) {
    if (sync.running) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${sync.stage}${if (sync.total > 0) " · ${sync.done}/${sync.total}" else ""}${if (sync.bytes >= 1_048_576) " · ${sync.bytes / 1_048_576} MB" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                )
                TextButton(onClick = { MediaSync.cancel() }) { Text("Cancel") }
            }
            if (sync.total > 0) LinearProgressIndicator(progress = { sync.done / sync.total.toFloat() }, Modifier.fillMaxWidth())
            else LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        return
    }
    if (sync.stage != "Failed") return

    var showFiles by remember { mutableStateOf(false) }
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 8.dp)) {
            Row(Modifier.padding(end = 8.dp)) {
                Icon(Icons.Filled.ErrorOutline, null, Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Sync didn't finish", style = MaterialTheme.typography.titleSmall)
                    Text(
                        sync.error ?: "Try again.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    if (showFiles) {
                        sync.failedNames.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                val n = sync.failedNames.size
                if (n > 0) {
                    TextButton(onClick = { showFiles = !showFiles }) {
                        Text(if (showFiles) "Hide files" else "Show $n ${plural(n, "file")}")
                    }
                    Spacer(Modifier.weight(1f))
                }
                TextButton(onClick = { MediaSync.resetProgress() }) { Text("Dismiss") }
                TextButton(onClick = onRetry) { Text("Retry") }
            }
        }
    }
}

/** Capture sits at the bottom, in thumb reach. Recording turns the button red with a running timer. */
@Composable
private fun CaptureBar(s: Glasses.State, onPhoto: () -> Unit) {
    val scope = rememberCoroutineScope()
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CaptureButton(Icons.Filled.PhotoCamera, "Photo", recording = false, onClick = onPhoto)
            CaptureButton(Icons.Filled.Videocam, "Video", s.recordingVideo) {
                scope.launch { if (s.recordingVideo) Glasses.stopVideo() else Glasses.startVideo() }
            }
            CaptureButton(Icons.Filled.Mic, "Audio", s.recordingAudio) {
                scope.launch { if (s.recordingAudio) Glasses.stopAudio() else Glasses.startAudio() }
            }
        }
    }
}

@Composable
private fun RowScope.CaptureButton(icon: ImageVector, label: String, recording: Boolean, onClick: () -> Unit) {
    var secs by remember { mutableIntStateOf(0) }
    LaunchedEffect(recording) {
        secs = 0
        while (recording) { delay(1_000); secs++ }
    }
    val elapsed = "%d:%02d".format(secs / 60, secs % 60)
    val mod = Modifier.weight(1f).height(64.dp)
    val pad = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
    val content: @Composable RowScope.() -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(if (recording) Icons.Filled.Stop else icon, null, Modifier.size(20.dp))
            Text(if (recording) elapsed else label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
    if (recording) {
        Button(
            onClick = onClick,
            modifier = mod.semantics { contentDescription = "Stop ${label.lowercase()} recording, $elapsed" },
            contentPadding = pad,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
            content = content,
        )
    } else {
        FilledTonalButton(onClick = onClick, modifier = mod, contentPadding = pad, content = content)
    }
}

@Composable
private fun ErrorLine(msg: String, modifier: Modifier = Modifier) {
    Row(modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        Icon(Icons.Filled.ErrorOutline, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
        Spacer(Modifier.width(8.dp))
        Text(msg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
    }
}

private fun plural(n: Int, word: String) = if (n == 1) word else "${word}s"
