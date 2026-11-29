package com.masud.liquidaudio

import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val cyan = Color(0xFF55E6F2)
private val mint = Color(0xFF8CF5D0)
private val glass = Color(0xB51B3042)

class MainActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    private var eq: Equalizer? = null
    private var bass: BassBoost? = null
    private var space: Virtualizer? = null

    private fun outputDeviceName(): String {
        val manager = getSystemService(AUDIO_SERVICE) as AudioManager
        val outputs = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val active = outputs.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
        }
        return active?.productName?.toString()?.takeIf { it.isNotBlank() }
            ?: "No wired/Bluetooth headset detected"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AudioScreen(
                choose = ::playFile,
                toggle = { player?.let { if (it.isPlaying) it.pause() else runCatching { it.start() } } },
                band = ::setBand,
                bass = { runCatching { this.bass?.setStrength((it * 1000).toInt().toShort()) } },
                space = { runCatching { this.space?.setStrength((it * 1000).toInt().toShort()) } },
                detectedOutput = ::outputDeviceName,
                openHocoApp = {
                    runCatching {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/search?q=hoco.music&c=apps")))
                    }
                }
            )
        }
    }

    private fun playFile(uri: Uri) {
        releaseAudio()
        runCatching {
            val mp = MediaPlayer()
            player = mp
            mp.setDataSource(this, uri)
            mp.setOnPreparedListener { p ->
                runCatching {
                    eq = Equalizer(0, p.audioSessionId).apply { enabled = true }
                    bass = BassBoost(0, p.audioSessionId).apply { enabled = true }
                    space = Virtualizer(0, p.audioSessionId).apply { enabled = true }
                }
                p.start()
            }
            mp.prepareAsync()
        }.onFailure { releaseAudio() }
    }

    private fun setBand(index: Int, value: Float) {
        runCatching {
            val e = eq ?: return
            if (index < e.numberOfBands) {
                val r = e.bandLevelRange
                e.setBandLevel(index.toShort(), (r[0] + value * (r[1] - r[0])).toInt().toShort())
            }
        }
    }

    private fun releaseAudio() {
        runCatching { eq?.release() }; runCatching { bass?.release() }
        runCatching { space?.release() }; runCatching { player?.release() }
        eq = null; bass = null; space = null; player = null
    }

    override fun onDestroy() { releaseAudio(); super.onDestroy() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioScreen(
    choose: (Uri) -> Unit, toggle: () -> Unit, band: (Int, Float) -> Unit,
    bass: (Float) -> Unit, space: (Float) -> Unit,
    detectedOutput: () -> String, openHocoApp: () -> Unit
) {
    var track by remember { mutableStateOf("No track selected") }
    var playing by remember { mutableStateOf(false) }
    var preset by remember { mutableStateOf("Balanced") }
    var selectedDevice by remember { mutableStateOf("HOCO EQ32 Astute") }
    var outputName by remember { mutableStateOf(detectedOutput()) }
    var bassValue by remember { mutableFloatStateOf(.25f) }
    var spaceValue by remember { mutableFloatStateOf(.2f) }
    val values = remember { mutableStateListOf(*Array(10) { .5f }) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { track = uri.lastPathSegment ?: "Audio selected"; playing = true; choose(uri) }
    }

    val isHoco = selectedDevice == "HOCO EQ32 Astute"
    val deviceDescription = if (isHoco) "Bluetooth 6.0 • TWS earbuds" else "3.5 mm • Wired IEM"
    val profileHint = if (isHoco)
        "HOCO EQ32 profile selected. Connect your earbuds in Android Bluetooth settings, then refresh the output status."
    else
        "KZ ZSN Pro X profile selected. This wired IEM uses passive noise isolation."

    MaterialTheme(colorScheme = darkColorScheme(primary = cyan, secondary = mint, surface = glass)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF10283A), Color(0xFF07121D), Color(0xFF061019))))) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Text("LIQUID AUDIO", color = cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Studio", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text("Professional sound control", color = Color.LightGray)
                }
                item {
                    CardBox {
                        Text("DEVICE PROFILE", color = cyan, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = !isHoco, onClick = { selectedDevice = "KZ ZSN Pro X"; preset = "Balanced" }, label = { Text("KZ ZSN Pro X") })
                            FilterChip(selected = isHoco, onClick = { selectedDevice = "HOCO EQ32 Astute"; preset = "HOCO Balanced" }, label = { Text("HOCO EQ32") })
                        }
                        Text(selectedDevice, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        Text(deviceDescription, color = mint, fontSize = 12.sp)
                        Text(profileHint, color = Color.LightGray, fontSize = 12.sp)
                        Divider(color = cyan.copy(alpha = .2f))
                        Text("CONNECTED OUTPUT", color = cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(outputName, color = Color.White, fontSize = 13.sp)
                        OutlinedButton(onClick = { outputName = detectedOutput() }) {
                            Icon(Icons.Default.Refresh, null); Text(" Refresh device status")
                        }
                        if (isHoco) {
                            OutlinedButton(onClick = openHocoApp) {
                                Icon(Icons.Default.OpenInNew, null); Text(" Find HOCO app")
                            }
                        }
                    }
                }
                item {
                    CardBox {
                        Text("NOW PLAYING", color = cyan, fontWeight = FontWeight.Bold)
                        Text(track, color = Color.White, maxLines = 1)
                        Text("$selectedDevice • $deviceDescription", color = Color.LightGray, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = { picker.launch(arrayOf("audio/*")) }) { Icon(Icons.Default.FolderOpen, null); Text(" Choose audio") }
                            IconButton(onClick = { toggle(); playing = !playing }) { Icon(if (playing) Icons.Default.PauseCircle else Icons.Default.PlayCircle, null, tint = mint) }
                        }
                    }
                }
                item {
                    CardBox {
                        Text("SOUND PROFILE", color = cyan, fontWeight = FontWeight.Bold)
                        var expanded by remember { mutableStateOf(false) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(preset, color = Color.White, modifier = Modifier.weight(1f), fontSize = 20.sp)
                            TextButton(onClick = { expanded = true }) { Text("Change") }
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            val presets = if (isHoco)
                                listOf("HOCO Balanced", "HOCO Bass", "HOCO Vocal", "HOCO Soft Treble")
                            else listOf("Balanced", "Deep Bass", "Vocal Clear", "Bright")
                            presets.forEach { name ->
                                DropdownMenuItem(text = { Text(name) }, onClick = {
                                    preset = name; expanded = false
                                    val p = when (name) {
                                        "Deep Bass", "HOCO Bass" -> listOf(.78f,.72f,.64f,.54f,.49f,.48f,.52f,.55f,.58f,.60f)
                                        "Vocal Clear", "HOCO Vocal" -> listOf(.40f,.43f,.47f,.60f,.68f,.70f,.65f,.60f,.57f,.55f)
                                        "Bright" -> listOf(.42f,.44f,.47f,.50f,.52f,.56f,.62f,.68f,.72f,.75f)
                                        "HOCO Soft Treble" -> listOf(.56f,.56f,.55f,.53f,.52f,.50f,.47f,.43f,.40f,.38f)
                                        else -> List(10) { .5f }
                                    }
                                    p.forEachIndexed { i, v -> values[i] = v; band(i, v) }
                                })
                            }
                        }
                    }
                }
                item {
                    CardBox {
                        Text("10-BAND EQUALIZER", color = cyan, fontWeight = FontWeight.Bold)
                        val labels = listOf("31","62","125","250","500","1k","2k","4k","8k","16k")
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            values.forEachIndexed { i, v ->
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(labels[i], color = Color.LightGray, fontSize = 8.sp)
                                    Slider(value = v, onValueChange = { values[i] = it; band(i, it); preset = "Custom" }, modifier = Modifier.height(150.dp))
                                }
                            }
                        }
                        Text("Actual bands depend on the phone's audio driver.", color = Color.LightGray, fontSize = 10.sp)
                    }
                }
                item {
                    CardBox {
                        Text("BASS BOOST", color = cyan, fontWeight = FontWeight.Bold)
                        Slider(value = bassValue, onValueChange = { bassValue = it; bass(it) })
                        Text("VIRTUAL SURROUND", color = cyan, fontWeight = FontWeight.Bold)
                        Slider(value = spaceValue, onValueChange = { spaceValue = it; space(it) })
                    }
                }
                item {
                    CardBox {
                        Icon(Icons.Default.Info, null, tint = mint)
                        Text("TWS CONTROL NOTE", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("The HOCO EQ32 profile provides app-side EQ presets for audio played in this player. It does not directly change the earbuds' touch gestures, firmware EQ, ANC, or other proprietary settings. Use the official HOCO companion app for supported earbud controls. No real ANC is added by this app.", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, cyan.copy(.25f), RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp), color = glass, shadowElevation = 8.dp
    ) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content) }
}
