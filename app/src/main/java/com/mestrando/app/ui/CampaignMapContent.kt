package com.mestrando.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import com.mestrando.app.data.Campaign
import com.mestrando.app.data.CampaignMap
import com.mestrando.app.data.SessionEntry

private val MapInk = Color(0xFF11151B)
private val MapPanel = Color(0xFF1B222C)
private val MapGold = Color(0xFFD6AD62)
private val MapText = Color(0xFFE9DFC9)
private val MapMuted = Color(0xFF9AA5B3)

private data class CampaignMapMarker(val entryId: Long, val x: Float, val y: Float)

private fun decodeMarkers(raw: String?): List<CampaignMapMarker> = runCatching {
    val array = JSONArray(raw ?: "[]")
    (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        val id = item.optLong("entryId", -1L)
        if (id <= 0L) null else CampaignMapMarker(id,
            item.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f),
            item.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f))
    }
}.getOrDefault(emptyList())

private fun encodeMarkers(markers: List<CampaignMapMarker>): String {
    val array = JSONArray()
    markers.forEach { array.put(JSONObject().put("entryId", it.entryId).put("x", it.x).put("y", it.y)) }
    return array.toString()
}

@Composable
fun CampaignMapContent(campaign: Campaign, entries: List<SessionEntry>, vm: MestrandoViewModel) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val map by vm.campaignMap(campaign.id).collectAsState(initial = null)
    val markers = remember(map?.markersJson) { decodeMarkers(map?.markersJson) }
    var selecting by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<Long?>(null) }
    var selectedMarker by remember { mutableStateOf<Long?>(null) }
    var mapSize by remember { mutableStateOf(IntSize.Zero) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val directory = File(context.filesDir, "campaign_maps").apply { mkdirs() }
                val target = File(directory, "campaign_${campaign.id}_${System.currentTimeMillis()}.img")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Não foi possível ler a imagem selecionada.")
                map?.imageUri?.let { previous ->
                    Uri.parse(previous).path?.let { oldPath -> File(oldPath).takeIf { it.parentFile == directory }?.delete() }
                }
                vm.saveCampaignMap(CampaignMap(campaign.id, Uri.fromFile(target).toString(), map?.markersJson ?: "[]"))
            }
        }
    }

    val bitmap by produceState<Bitmap?>(null, map?.imageUri) {
        value = withContext(Dispatchers.IO) {
            val rawUri = map?.imageUri ?: return@withContext null
            runCatching {
                val uri = Uri.parse(rawUri)
                val resolver = context.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (bounds.outWidth / sample > 2048 || bounds.outHeight / sample > 2048) sample *= 2
                resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                }
            }.getOrNull()
        }
    }

    val available = entries.filter { it.category in listOf("NPCs", "Cidades", "Dungeons") }
    val byId = entries.associateBy { it.id }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Mapa da campanha", color = MapText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Escolha uma imagem do aparelho. Selecione um elemento e toque no mapa para posicioná-lo; arraste os marcadores para ajustá-los.", color = MapMuted, style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MapGold)) {
                Icon(Icons.Default.Image, null)
                Spacer(Modifier.width(6.dp))
                Text(if (map?.imageUri == null) "Escolher mapa" else "Trocar imagem")
            }
            if (map?.imageUri != null) TextButton(onClick = {
                map?.imageUri?.let { previous ->
                    Uri.parse(previous).path?.let { oldPath -> File(oldPath).delete() }
                }
                vm.saveCampaignMap(CampaignMap(campaign.id, null, map?.markersJson ?: "[]"))
            }) { Text("Remover imagem", color = MapMuted) }
        }

        BoxWithConstraints(
            Modifier.fillMaxWidth()
                .then(if (bitmap != null && bitmap!!.height > 0) Modifier.aspectRatio(bitmap!!.width.toFloat() / bitmap!!.height.toFloat()) else Modifier.height(340.dp))
                .clip(RoundedCornerShape(14.dp)).background(Color(0xFF252B32))
                .border(1.dp, MapGold.copy(alpha = .45f), RoundedCornerShape(14.dp))
                .onSizeChanged { mapSize = it }
                .pointerInput(selectedEntry, markers, mapSize) {
                    detectTapGestures { point ->
                        val id = selectedEntry
                        if (id != null && mapSize.width > 0 && mapSize.height > 0) {
                            val updated = markers.filterNot { it.entryId == id } + CampaignMapMarker(id,
                                (point.x / mapSize.width).coerceIn(0f, 1f),
                                (point.y / mapSize.height).coerceIn(0f, 1f))
                            vm.saveCampaignMap(CampaignMap(campaign.id, map?.imageUri, encodeMarkers(updated)))
                            selectedEntry = null
                        }
                    }
                }
        ) {
            if (bitmap != null) {
                Image(bitmap!!.asImageBitmap(), "Mapa da campanha", Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            } else {
                Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Seu mapa aparecerá aqui", color = MapText, fontWeight = FontWeight.SemiBold)
                    Text("Importe uma imagem para começar.", color = MapMuted, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
                }
            }
            markers.forEach { marker ->
                val entry = byId[marker.entryId] ?: return@forEach
                var dragOffset by remember(marker.entryId) { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
                val color = when (entry.category) {
                    "Cidades" -> Color(0xFF64B5F6)
                    "Dungeons" -> Color(0xFFE57373)
                    else -> Color(0xFF81C784)
                }
                Box(
                    Modifier.offset(
                        x = maxWidth * marker.x - 15.dp + with(density) { dragOffset.x.toDp() },
                        y = maxHeight * marker.y - 15.dp + with(density) { dragOffset.y.toDp() }
                    )
                        .size(30.dp).zIndex(2f).shadow(4.dp, CircleShape).clip(CircleShape)
                        .background(color).border(2.dp, Color.White, CircleShape)
                        .pointerInput(marker.entryId) { detectTapGestures { selectedMarker = marker.entryId } }
                        .pointerInput(marker.entryId, mapSize) {
                            detectDragGestures(
                                onDragEnd = {
                                    if (mapSize.width > 0 && mapSize.height > 0) {
                                        val updated = markers.map {
                                            if (it.entryId == marker.entryId) it.copy(
                                                x = (marker.x + dragOffset.x / mapSize.width).coerceIn(0f, 1f),
                                                y = (marker.y + dragOffset.y / mapSize.height).coerceIn(0f, 1f)
                                            ) else it
                                        }
                                        vm.saveCampaignMap(CampaignMap(campaign.id, map?.imageUri, encodeMarkers(updated)))
                                    }
                                    dragOffset = androidx.compose.ui.geometry.Offset.Zero
                                }
                            ) { change, drag ->
                                change.consume()
                                dragOffset += drag
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(when (entry.category) { "Cidades" -> "C"; "Dungeons" -> "D"; else -> "N" },
                        color = MapInk, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }

        if (selectedEntry != null) {
            Text("Toque no mapa para posicionar: " + (byId[selectedEntry]?.title ?: "elemento"), color = MapGold, style = MaterialTheme.typography.bodySmall)
        }
        Button(onClick = { selecting = true }, enabled = map?.imageUri != null && available.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MapGold, contentColor = MapInk)) {
            Icon(Icons.Default.AddLocationAlt, null)
            Spacer(Modifier.width(8.dp))
            Text("Adicionar elemento ao mapa")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LegendDot(Color(0xFF64B5F6), "Cidade")
            LegendDot(Color(0xFF81C784), "NPC")
            LegendDot(Color(0xFFE57373), "Dungeon")
        }
        Text("\${markers.size} marcador(es) · \${available.size} elemento(s) disponíveis", color = MapMuted, style = MaterialTheme.typography.labelSmall)
        if (available.isEmpty()) Text("Cadastre primeiro uma cidade, um NPC ou uma dungeon nas categorias do Mundo da campanha.", color = MapMuted, style = MaterialTheme.typography.bodySmall)
    }

    if (selecting) AlertDialog(
        onDismissRequest = { selecting = false },
        title = { Text("Adicionar ao mapa") },
        text = {
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                available.forEach { entry ->
                    TextButton(onClick = { selectedEntry = entry.id; selecting = false }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(entry.title, color = MapText, fontWeight = FontWeight.SemiBold)
                            Text(entry.category, color = MapMuted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { selecting = false }) { Text("Fechar") } },
        containerColor = MapPanel, titleContentColor = MapText
    )

    selectedMarker?.let { id ->
        val entry = byId[id]
        AlertDialog(
            onDismissRequest = { selectedMarker = null },
            title = { Text(entry?.title ?: "Elemento") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(entry?.category ?: "", color = MapGold)
                Text(entry?.description?.ifBlank { "Sem descrição cadastrada." } ?: "Este elemento não está mais cadastrado.", color = MapMuted)
                Text("Arraste o marcador para ajustar a posição.", color = MapMuted, style = MaterialTheme.typography.bodySmall)
            } },
            confirmButton = { TextButton(onClick = {
                vm.saveCampaignMap(CampaignMap(campaign.id, map?.imageUri, encodeMarkers(markers.filterNot { it.entryId == id })))
                selectedMarker = null
            }) { Icon(Icons.Default.Delete, null); Spacer(Modifier.width(4.dp)); Text("Retirar marcador") } },
            dismissButton = { TextButton(onClick = { selectedMarker = null }) { Text("Fechar") } },
            containerColor = MapPanel, titleContentColor = MapText
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, color = MapMuted, style = MaterialTheme.typography.labelSmall)
    }
}
