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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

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
    Color(0xFF397D83), Color(0xFFC5AA78), Color(0xFF477A4C),
    Color(0xFF85877B), Color(0xFFB89A70), Color(0xFF92785D), Color(0xFF4B4A48)
)
private val terrainNames = listOf("Água", "Planície", "Floresta", "Montanha", "Estrada", "Construção", "Caverna")

private data class MapPin(val entryId: Long, val col: Int, val row: Int)
private data class GridMap(val tiles: List<Int>, val pins: List<MapPin>)
private data class WorldMapState(val maps: Map<String, GridMap>)

private fun mapKey(id: Long?) = id?.toString() ?: CONTINENT

// Geração determinística por regiões: evita o ruído célula-a-célula do primeiro protótipo.
private fun generatedGrid(key: String, cols: Int, rows: Int, category: String?): GridMap {
    val seed = abs(key.hashCode() % 997)
    val tiles = ArrayList<Int>(cols * rows)
    for (y in 0 until rows) for (x in 0 until cols) {
        val nx = x.toFloat() / cols
        val ny = y.toFloat() / rows
        val wave = sin((nx * 8.5 + seed * .013)).toFloat()
        val value = when (category) {
            "Dungeons" -> {
                val roomA = x in 2..7 && y in 2..6
                val roomB = x in 10..15 && y in 3..8
                val roomC = x in 17..22 && y in 2..6
                val roomD = x in 5..11 && y in 11..15
                val roomE = x in 15..21 && y in 11..15
                val corridor = (y == 4 && x in 7..11) || (y == 5 && x in 15..18) ||
                    (x == 8 && y in 6..12) || (x == 18 && y in 6..12) ||
                    (y == 13 && x in 10..16)
                if (roomA || roomB || roomC || roomD || roomE || corridor) 5 else 6
            }
            "Cidades" -> {
                val road = x % 6 == 0 || y % 5 == 0
                val park = (x in 2..4 && y in 2..3) || (x in 14..16 && y in 11..13)
                when { road -> 4; park -> 2; else -> 5 }
            }
            else -> {
                val coast = 2.0 + wave * 2.0
                val land = x > coast && x < cols - 2 && y > 1 + sin(nx * 10 + seed).toFloat() * 1.4 &&
                    y < rows - 1 + sin(nx * 7 + seed * .1).toFloat()
                val riverX = (cols * (.49 + .10 * sin(ny * 5 + seed * .01))).toInt()
                val river = land && abs(x - riverX) <= 0
                val mountainLine = abs(y - (rows * (.28 + .18 * nx + .05 * sin(nx * 12 + seed))).toInt()) <= 1 &&
                    x in 7 until cols - 5
                val forestA = (x - cols * .24).let { it * it } + (y - rows * .28).let { it * it } < 34
                val forestB = (x - cols * .73).let { it * it } + (y - rows * .72).let { it * it } < 29
                when {
                    !land || river -> 0
                    mountainLine -> 3
                    forestA || forestB -> 2
                    else -> 1
                }
            }
        }
        tiles += value
    }
    return GridMap(tiles, emptyList())
}

// Suaviza mapas antigos do protótipo: preserva a maioria do terreno vizinho e elimina o ruído isolado.
private fun smoothLegacyTerrain(source: List<Int>, cols: Int, rows: Int): List<Int> {
    if (source.size != cols * rows) return source
    return List(source.size) { index ->
        val x = index % cols
        val y = index / cols
        val counts = IntArray(terrainColors.size)
        for (dy in -1..1) for (dx in -1..1) {
            val xx = (x + dx).coerceIn(0, cols - 1)
            val yy = (y + dy).coerceIn(0, rows - 1)
            counts[source[yy * cols + xx].coerceIn(0, terrainColors.lastIndex)]++
        }
        counts.indices.maxByOrNull { counts[it] } ?: source[index]
    }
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
    return JSONObject().put("version", 2).put("maps", maps).toString()
}

@Composable
fun LegacyCampaignMapContent(campaign: Campaign, entries: List<SessionEntry>, vm: MestrandoViewModel) {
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
    val storedGrid = world.maps[key]
    val rawTiles = storedGrid?.takeIf { it.tiles.size == cols * rows }?.tiles
        ?: generatedGrid(key, cols, rows, activeLocation?.category).tiles
    val displayTiles = remember(rawTiles, continent) {
        if (continent) smoothLegacyTerrain(rawTiles, cols, rows) else rawTiles
    }
    val grid = remember(world, key, cols, rows, activeLocation?.category, displayTiles) {
        GridMap(displayTiles, storedGrid?.pins.orEmpty())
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
                Text(if (continent) "Mapa-múndi" else if (activeLocation?.category == "Cidades") "Mapa da cidade" else "Mapa da dungeon",
                    color = MapMuted, style = MaterialTheme.typography.labelSmall)
            }
        }
        Text(
            if (continent) "Terrenos naturais, rios e montanhas formam o continente. Posicione cidades e dungeons nos locais desejados."
            else if (activeLocation?.category == "Cidades") "Ruas, quarteirões e praças. Posicione os NPCs nos pontos importantes da cidade."
            else "Salas e corredores. Posicione os NPCs dentro da dungeon.",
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
                        val updated = displayTiles.toMutableList()
                        updated[row * cols + col] = brush
                        saveGrid(grid.copy(tiles = updated))
                    }
                }
            }) {
                val cellW = size.width / cols
                val cellH = size.height / rows
                for (row in 0 until rows) for (col in 0 until cols) {
                    val tile = grid.tiles.getOrElse(row * cols + col) { 1 }
                    val left = col * cellW
                    val top = row * cellH
                    drawRect(terrainColors[tile], Offset(left, top), Size(cellW + .6f, cellH + .6f))
                    if (continent && tile == 2 && (col + row) % 3 == 0) {
                        val cx = left + cellW * .5f
                        val cy = top + cellH * .5f
                        drawCircle(Color(0xFF315E3B), cellW * .27f, Offset(cx, cy))
                        drawCircle(Color(0xFF6E9857), cellW * .15f, Offset(cx - cellW * .08f, cy - cellH * .08f))
                    } else if (continent && tile == 3 && (col + row) % 2 == 0) {
                        val mountain = Path().apply {
                            moveTo(left + cellW * .12f, top + cellH * .88f)
                            lineTo(left + cellW * .5f, top + cellH * .12f)
                            lineTo(left + cellW * .88f, top + cellH * .88f)
                            close()
                        }
                        drawPath(mountain, Color(0xFF666B68))
                        drawLine(Color(0xFFD7D0B7), Offset(left + cellW * .5f, top + cellH * .12f),
                            Offset(left + cellW * .68f, top + cellH * .52f), cellW * .07f)
                    } else if (continent && tile == 0 && (col * 3 + row) % 4 == 0) {
                        drawLine(Color(0xFF79B7B5).copy(alpha = .55f),
                            Offset(left + cellW * .18f, top + cellH * .52f),
                            Offset(left + cellW * .82f, top + cellH * .52f), cellH * .06f)
                    } else if (!continent && activeLocation?.category == "Cidades" && tile == 5) {
                        drawRect(Color(0xFF6F5847), Offset(left + cellW * .16f, top + cellH * .16f),
                            Size(cellW * .68f, cellH * .68f))
                        drawLine(Color(0xFFC9A77B), Offset(left + cellW * .22f, top + cellH * .3f),
                            Offset(left + cellW * .78f, top + cellH * .3f), cellH * .035f)
                    } else if (!continent && activeLocation?.category == "Dungeons" && tile == 5) {
                        drawRect(Color(0xFFB39A72), Offset(left + cellW * .12f, top + cellH * .12f),
                            Size(cellW * .76f, cellH * .76f))
                    }
                }

                // Roads and corridors are continuous visual bands, not a visible spreadsheet grid.
                if (!continent && activeLocation?.category == "Cidades") {
                    val road = terrainColors[4]
                    for (x in 0..cols step 6) drawLine(road, Offset(x * cellW, 0f), Offset(x * cellW, size.height), cellW * .72f)
                    for (y in 0..rows step 5) drawLine(road, Offset(0f, y * cellH), Offset(size.width, y * cellH), cellH * .72f)
                    for (x in 0..cols step 6) for (y in 0..rows step 5) {
                        drawCircle(Color(0xFFE0C99C), cellW * .045f, Offset(x * cellW + cellW * .5f, y * cellH + cellH * .5f))
                    }
                }
                grid.pins.forEach { pin ->
                    val entry = entryById[pin.entryId] ?: return@forEach
                    val color = when (entry.category) {
                        "Cidades" -> Color(0xFF4B9BD8)
                        "Dungeons" -> Color(0xFFB85C50)
                        else -> Color(0xFF78A95D)
                    }
                    val center = Offset((pin.col + .5f) * cellW, (pin.row + .5f) * cellH)
                    drawCircle(Color(0xFF211D18), cellW * .48f, center + Offset(1.5f, 1.5f))
                    drawCircle(color, cellW * .42f, center)
                    drawCircle(Color(0xFFFFE9B7), cellW * .42f, center, style = Stroke(1.5f))
                    // Small white center gives every pin a clear focal point.
                    drawCircle(Color.White, cellW * .09f, center)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LegendDot(Color(0xFF4B9BD8), if (continent) "Cidade" else "Local")
            if (continent) LegendDot(Color(0xFFB85C50), "Dungeon") else LegendDot(Color(0xFF78A95D), "NPC")
            LegendDot(terrainColors[2], "Floresta")
            LegendDot(terrainColors[3], "Montanha")
        }

        if (pendingEntryId != null) {
            Text("Toque no mapa para posicionar: " + (entryById[pendingEntryId]?.title ?: "elemento"),
                color = MapGold, style = MaterialTheme.typography.bodySmall)
        }

        Text("Editar terreno", color = MapText, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            terrainNames.forEachIndexed { index, name ->
                FilterChip(selected = brush == index, onClick = { brush = index; pendingEntryId = null },
                    label = { Text(name, fontSize = 11.sp) })
            }
        }

        if (continent) {
            Text("Locais do continente", color = MapText, fontWeight = FontWeight.SemiBold)
            if (locations.isEmpty()) Text("Cadastre cidades e dungeons no Mundo da campanha para adicioná-las aqui.",
                color = MapMuted, style = MaterialTheme.typography.bodySmall)
            locations.forEach { location ->
                val placed = grid.pins.any { it.entryId == location.id }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(MapPanel)
                    .clickable { activeLocationId = location.id; pendingEntryId = null }
                    .padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(location.title, color = MapText, fontWeight = FontWeight.SemiBold)
                        Text((if (location.category == "Cidades") "🏙 Cidade" else "⚔ Dungeon") +
                            if (placed) " · posicionada" else " · não posicionada",
                            color = MapMuted, style = MaterialTheme.typography.labelSmall)
                    }
                    Text("Abrir mapa →", color = MapGold, style = MaterialTheme.typography.labelSmall)
                }
            }
            OutlinedButton(onClick = { showPicker = true }, enabled = locations.isNotEmpty(), modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MapGold)) { Text("Adicionar local ao continente") }
        } else {
            Text(if (activeLocation?.category == "Cidades") "Pessoas e pontos importantes" else "Habitantes da dungeon",
                color = MapText, fontWeight = FontWeight.SemiBold)
            val placedIds = grid.pins.map { it.entryId }.toSet()
            val localNpcs = npcs.filter { it.id in placedIds }
            if (localNpcs.isEmpty()) Text("Nenhum NPC posicionado neste local ainda.", color = MapMuted, style = MaterialTheme.typography.bodySmall)
            localNpcs.forEach { npc ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("●  " + npc.title, color = MapText, modifier = Modifier.weight(1f))
                    TextButton(onClick = { selectedPin = grid.pins.firstOrNull { it.entryId == npc.id } }) { Text("Ficha") }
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

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(color))
        Text(label, color = MapMuted, style = MaterialTheme.typography.labelSmall)
    }
}
