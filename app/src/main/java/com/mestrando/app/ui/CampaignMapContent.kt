package com.mestrando.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mestrando.app.data.Campaign
import com.mestrando.app.data.CampaignMap
import com.mestrando.app.data.SessionEntry
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.floor

private const val CONTINENT = "continent"
private const val WORLD_COLS = 32
private const val WORLD_ROWS = 22
private const val LOCAL_COLS = 24
private const val LOCAL_ROWS = 18

private val MapPanel = Color(0xFF1B222C)
private val MapGold = Color(0xFFD6AD62)
private val MapText = Color(0xFFE9DFC9)
private val MapMuted = Color(0xFF9AA5B3)
private val terrainColors = listOf(
    Color(0xFF4C8C83), Color(0xFFB6A16D), Color(0xFF477A4C),
    Color(0xFF85877B), Color(0xFFB89A70), Color(0xFF8B765D), Color(0xFF4B4A48)
)
private val terrainNames = listOf("Água", "Planície", "Floresta", "Montanha", "Estrada", "Construção", "Caverna")

private data class MapPin(val entryId: Long, val col: Int, val row: Int)
private data class GridMap(val tiles: List<Int>, val pins: List<MapPin>)
private data class WorldMapState(val maps: Map<String, GridMap>)

private fun mapKey(id: Long?) = id?.toString() ?: CONTINENT

private fun generatedGrid(key: String, cols: Int, rows: Int, category: String?): GridMap {
    val seed = key.hashCode()
    val tiles = ArrayList<Int>(cols * rows)
    for (y in 0 until rows) for (x in 0 until cols) {
        val n = ((x * 73856093) xor (y * 19349663) xor seed)
        val mixed = (n xor (n ushr 13)) * 1274126177
        val value = (mixed xor (mixed ushr 16)).ushr(1) % 100
        tiles += when (category) {
            "Dungeons" -> when { value < 10 -> 0; value < 22 -> 6; value < 32 -> 3; else -> 6 }
            "Cidades" -> when { x % 7 == 0 || y % 6 == 0 -> 4; value < 12 -> 2; value < 20 -> 1; else -> 5 }
            else -> when { value < 13 -> 0; value < 43 -> 1; value < 68 -> 2; value < 83 -> 3; else -> 1 }
        }
    }
    return GridMap(tiles, emptyList())
}

private fun decodeWorldMap(raw: String?): WorldMapState = runCatching {
    val root = JSONObject(raw ?: "{}")
    val source = root.optJSONObject("maps") ?: JSONObject()
    val result = mutableMapOf<String, GridMap>()
    val keys = source.keys()
    while (keys.hasNext()) {
        val key = keys.next()
        val item = source.optJSONObject(key) ?: continue
        val tileJson = item.optJSONArray("tiles") ?: JSONArray()
        val pinJson = item.optJSONArray("pins") ?: JSONArray()
        val tiles = (0 until tileJson.length()).map { tileJson.optInt(it, 1).coerceIn(0, terrainColors.lastIndex) }
        val pins = (0 until pinJson.length()).mapNotNull { i ->
            val pin = pinJson.optJSONObject(i) ?: return@mapNotNull null
            val id = pin.optLong("entryId", -1L)
            if (id <= 0L) null else MapPin(id, pin.optInt("col", 0), pin.optInt("row", 0))
        }
        result[key] = GridMap(tiles, pins)
    }
    WorldMapState(result)
}.getOrDefault(WorldMapState(emptyMap()))

private fun encodeWorldMap(state: WorldMapState): String {
    val maps = JSONObject()
    state.maps.forEach { (key, grid) ->
        val tiles = JSONArray()
        grid.tiles.forEach { tiles.put(it) }
        val pins = JSONArray()
        grid.pins.forEach { pins.put(JSONObject().put("entryId", it.entryId).put("col", it.col).put("row", it.row)) }
        maps.put(key, JSONObject().put("tiles", tiles).put("pins", pins))
    }
    return JSONObject().put("version", 1).put("maps", maps).toString()
}

@Composable
fun CampaignMapContent(campaign: Campaign, entries: List<SessionEntry>, vm: MestrandoViewModel) {
    val saved by vm.campaignMap(campaign.id).collectAsState(initial = null)
    var world by remember(campaign.id, saved?.markersJson) { mutableStateOf(decodeWorldMap(saved?.markersJson)) }
    var activeLocationId by remember(campaign.id) { mutableStateOf<Long?>(null) }
    var pendingEntryId by remember { mutableStateOf<Long?>(null) }
    var showPicker by remember { mutableStateOf(false) }
    var selectedPin by remember { mutableStateOf<MapPin?>(null) }
    var brush by remember { mutableIntStateOf(1) }

    val entryById = remember(entries) { entries.associateBy { it.id } }
    val locations = remember(entries) { entries.filter { it.category == "Cidades" || it.category == "Dungeons" } }
    val npcs = remember(entries) { entries.filter { it.category == "NPCs" } }
    val continent = activeLocationId == null
    val activeLocation = activeLocationId?.let { entryById[it] }
    val key = mapKey(activeLocationId)
    val cols = if (continent) WORLD_COLS else LOCAL_COLS
    val rows = if (continent) WORLD_ROWS else LOCAL_ROWS
    val grid = remember(world, key, cols, rows, activeLocation?.category) {
        world.maps[key]?.takeIf { it.tiles.size == cols * rows }
            ?: generatedGrid(key, cols, rows, activeLocation?.category).let { generated ->
                generated.copy(pins = world.maps[key]?.pins.orEmpty())
            }
    }

    fun save(next: WorldMapState) {
        world = next
        vm.saveCampaignMap(CampaignMap(campaign.id, null, encodeWorldMap(next)))
    }
    fun saveGrid(next: GridMap) = save(WorldMapState(world.maps + (key to next)))

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Mapa da campanha", color = MapText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            if (!continent) {
                OutlinedButton(onClick = { activeLocationId = null; pendingEntryId = null },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MapGold)) { Text("← Continente") }
                Spacer(Modifier.width(8.dp))
            }
            Column {
                Text(if (continent) "Continente" else activeLocation?.title ?: "Local", color = MapGold, fontWeight = FontWeight.Bold)
                Text(if (continent) "Visão geral do mundo" else if (activeLocation?.category == "Cidades") "Mapa urbano" else "Mapa de dungeon",
                    color = MapMuted, style = MaterialTheme.typography.labelSmall)
            }
        }
        Text(
            if (continent) "Pinte o terreno e posicione cidades e dungeons. Selecione um local abaixo para abrir seu mapa."
            else "Pinte este mapa e adicione os NPCs que pertencem a este local.",
            color = MapMuted, style = MaterialTheme.typography.bodySmall
        )

        Box(Modifier.fillMaxWidth().aspectRatio(1.48f).clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF252B32)).border(1.dp, MapGold.copy(alpha = .5f), RoundedCornerShape(12.dp))) {
            Canvas(Modifier.fillMaxSize().pointerInput(grid, pendingEntryId, brush, key) {
                detectTapGestures { point ->
                    val cellW = size.width / cols
                    val cellH = size.height / rows
                    val col = floor(point.x / cellW).toInt().coerceIn(0, cols - 1)
                    val row = floor(point.y / cellH).toInt().coerceIn(0, rows - 1)
                    val selected = pendingEntryId
                    if (selected != null) {
                        saveGrid(grid.copy(pins = grid.pins.filterNot { it.entryId == selected } + MapPin(selected, col, row)))
                        pendingEntryId = null
                    } else {
                        val updated = grid.tiles.toMutableList()
                        updated[row * cols + col] = brush
                        saveGrid(grid.copy(tiles = updated))
                    }
                }
            }) {
                val cellW = size.width / cols
                val cellH = size.height / rows
                for (row in 0 until rows) for (col in 0 until cols) {
                    val tile = grid.tiles.getOrElse(row * cols + col) { 1 }
                    drawRect(terrainColors[tile], Offset(col * cellW, row * cellH),
                        androidx.compose.ui.geometry.Size(cellW + .5f, cellH + .5f))
                }
                val line = Color(0xFF1B211E).copy(alpha = .34f)
                for (col in 0..cols) drawLine(line, Offset(col * cellW, 0f), Offset(col * cellW, size.height), 1f)
                for (row in 0..rows) drawLine(line, Offset(0f, row * cellH), Offset(size.width, row * cellH), 1f)
                grid.pins.forEach { pin ->
                    val entry = entryById[pin.entryId] ?: return@forEach
                    val color = when (entry.category) {
                        "Cidades" -> Color(0xFF5AA9E6)
                        "Dungeons" -> Color(0xFFE06B62)
                        else -> Color(0xFF7EC77B)
                    }
                    val center = Offset((pin.col + .5f) * cellW, (pin.row + .5f) * cellH)
                    drawCircle(Color(0xFF171A1E), cellW * .43f, center + Offset(1.5f, 1.5f))
                    drawCircle(color, cellW * .38f, center)
                    drawCircle(Color.White.copy(alpha = .9f), cellW * .38f, center, style = Stroke(1.5f))
                }
            }
        }
        if (pendingEntryId != null) {
            Text("Toque em uma célula para posicionar: " + (entryById[pendingEntryId]?.title ?: "elemento"),
                color = MapGold, style = MaterialTheme.typography.bodySmall)
        }

        Text("Terreno", color = MapText, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            terrainNames.forEachIndexed { index, name ->
                FilterChip(selected = brush == index, onClick = { brush = index; pendingEntryId = null },
                    label = { Text(name, fontSize = 11.sp) })
            }
        }

        if (continent) {
            Text("Cidades e dungeons", color = MapText, fontWeight = FontWeight.SemiBold)
            if (locations.isEmpty()) Text("Cadastre cidades e dungeons no Mundo da campanha para adicioná-las aqui.",
                color = MapMuted, style = MaterialTheme.typography.bodySmall)
            locations.forEach { location ->
                val placed = grid.pins.any { it.entryId == location.id }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(MapPanel)
                    .clickable { activeLocationId = location.id; pendingEntryId = null }
                    .padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(location.title, color = MapText, fontWeight = FontWeight.SemiBold)
                        Text(location.category + if (placed) " · no mapa" else " · ainda não posicionada",
                            color = MapMuted, style = MaterialTheme.typography.labelSmall)
                    }
                    Text("Abrir →", color = MapGold, style = MaterialTheme.typography.labelSmall)
                }
            }
            OutlinedButton(onClick = { showPicker = true }, enabled = locations.isNotEmpty(), modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MapGold)) { Text("Posicionar cidade ou dungeon") }
        } else {
            Text("NPCs deste local", color = MapText, fontWeight = FontWeight.SemiBold)
            val placedIds = grid.pins.map { it.entryId }.toSet()
            val localNpcs = npcs.filter { it.id in placedIds }
            if (localNpcs.isEmpty()) Text("Nenhum NPC posicionado neste local ainda.", color = MapMuted, style = MaterialTheme.typography.bodySmall)
            localNpcs.forEach { npc ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(npc.title, color = MapText, modifier = Modifier.weight(1f))
                    TextButton(onClick = { selectedPin = grid.pins.firstOrNull { it.entryId == npc.id } }) { Text("Detalhes") }
                }
            }
            OutlinedButton(onClick = { showPicker = true }, enabled = npcs.isNotEmpty(), modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MapGold)) { Text("Adicionar NPC a este mapa") }
        }
    }

    if (showPicker) {
        val candidates = if (continent) locations else npcs
        AlertDialog(onDismissRequest = { showPicker = false },
            title = { Text(if (continent) "Escolher cidade ou dungeon" else "Escolher NPC") },
            text = {
                Column(Modifier.heightIn(max = 340.dp)) {
                    if (candidates.isEmpty()) Text("Nenhum elemento cadastrado.", color = MapMuted)
                    candidates.forEach { entry ->
                        TextButton(onClick = { pendingEntryId = entry.id; showPicker = false }, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(entry.title, color = MapText, fontWeight = FontWeight.SemiBold)
                                Text(entry.category, color = MapMuted, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPicker = false }) { Text("Fechar") } },
            containerColor = MapPanel, titleContentColor = MapText)
    }

    selectedPin?.let { pin ->
        val entry = entryById[pin.entryId]
        AlertDialog(onDismissRequest = { selectedPin = null },
            title = { Text(entry?.title ?: "Elemento") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(entry?.category ?: "", color = MapGold)
                Text(entry?.description?.ifBlank { "Sem descrição cadastrada." } ?: "Cadastro não encontrado.", color = MapMuted)
            } },
            confirmButton = { TextButton(onClick = {
                saveGrid(grid.copy(pins = grid.pins.filterNot { it.entryId == pin.entryId }))
                selectedPin = null
            }) { Text("Retirar do mapa") } },
            dismissButton = { TextButton(onClick = { selectedPin = null }) { Text("Fechar") } },
            containerColor = MapPanel, titleContentColor = MapText)
    }
}
