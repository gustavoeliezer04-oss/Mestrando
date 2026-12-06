package com.mestrando.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mestrando.app.data.Campaign
import com.mestrando.app.data.CampaignMap
import com.mestrando.app.data.SessionEntry
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.sin

private val VEPanel = Color(0xFF1B222C)
private val VEGold = Color(0xFFD6AD62)
private val VEText = Color(0xFFE9DFC9)
private val VEMuted = Color(0xFF9AA5B3)

private data class VEPoint(val x: Float, val y: Float)
private data class VEElement(val id: Long, val tool: String, val points: List<VEPoint>, val data: String = "")
private data class VEPin(val entryId: Long, val x: Float, val y: Float)
private data class VEPage(val elements: List<VEElement> = emptyList(), val pins: List<VEPin> = emptyList())
private data class VEState(val pages: Map<String, VEPage>, val legacyMaps: String)

private fun veKey(id: Long?) = id?.toString() ?: "continent"

private fun veDecode(raw: String?): VEState {
    val root = runCatching { JSONObject(raw ?: "{}") }.getOrDefault(JSONObject())
    val pagesJson = root.optJSONObject("vectorMaps") ?: JSONObject()
    val pages = mutableMapOf<String, VEPage>()
    val keys = pagesJson.keys()
    while (keys.hasNext()) {
        val key = keys.next()
        val item = pagesJson.optJSONObject(key) ?: continue
        val elementsJson = item.optJSONArray("elements") ?: JSONArray()
        val pinsJson = item.optJSONArray("pins") ?: JSONArray()
        val elements = (0 until elementsJson.length()).mapNotNull { i ->
            val obj = elementsJson.optJSONObject(i) ?: return@mapNotNull null
            val pts = obj.optJSONArray("points") ?: JSONArray()
            val points = (0 until pts.length()).mapNotNull { j ->
                val p = pts.optJSONObject(j) ?: return@mapNotNull null
                VEPoint(p.optDouble("x").toFloat().coerceIn(0f,1f), p.optDouble("y").toFloat().coerceIn(0f,1f))
            }
            if (points.isEmpty()) null else VEElement(obj.optLong("id",i.toLong()+1),obj.optString("tool","brush"),points,obj.optString("data",""))
        }
        val pins = (0 until pinsJson.length()).mapNotNull { i ->
            val p = pinsJson.optJSONObject(i) ?: return@mapNotNull null
            val id = p.optLong("entryId",-1)
            if (id <= 0) null else VEPin(id,p.optDouble("x",.5).toFloat().coerceIn(0f,1f),p.optDouble("y",.5).toFloat().coerceIn(0f,1f))
        }
        pages[key] = VEPage(elements,pins)
    }
    return VEState(pages,root.optJSONObject("maps")?.toString() ?: "{}")
}

private fun veEncode(state: VEState): String {
    val pages = JSONObject()
    state.pages.forEach { (key,page) ->
        val elements = JSONArray()
        page.elements.forEach { e ->
            val points = JSONArray()
            e.points.forEach { points.put(JSONObject().put("x",it.x).put("y",it.y)) }
            elements.put(JSONObject().put("id",e.id).put("tool",e.tool).put("points",points).put("data",e.data))
        }
        val pins = JSONArray()
        page.pins.forEach { pins.put(JSONObject().put("entryId",it.entryId).put("x",it.x).put("y",it.y)) }
        pages.put(key,JSONObject().put("elements",elements).put("pins",pins))
    }
    return JSONObject().put("version",1)
        .put("maps",runCatching { JSONObject(state.legacyMaps) }.getOrDefault(JSONObject()))
        .put("vectorMaps",pages).toString()
}

private fun veContains(point: VEPoint, polygon: List<VEPoint>): Boolean {
    if (polygon.size < 3) return false
    var inside = false
    var j = polygon.lastIndex
    for (i in polygon.indices) {
        val a = polygon[i]
        val b = polygon[j]
        val crosses = (a.y > point.y) != (b.y > point.y) &&
            point.x < (b.x - a.x) * (point.y - a.y) / ((b.y - a.y).let { if (it == 0f) 0.0001f else it }) + a.x
        if (crosses) inside = !inside
        j = i
    }
    return inside
}


private fun veHash(x: Int, y: Int, seed: Int): Float {
    var n = x * 374761393 + y * 668265263 + seed * 1442695041
    n = (n xor (n ushr 13)) * 1274126177
    n = n xor (n ushr 16)
    return (n and 0x7fffffff).toFloat() / Int.MAX_VALUE.toFloat()
}

private fun veValueNoise(x: Float, y: Float, seed: Int): Float {
    val ix = floor(x).toInt()
    val iy = floor(y).toInt()
    val fx = x - ix
    val fy = y - iy
    val sx = fx * fx * (3f - 2f * fx)
    val sy = fy * fy * (3f - 2f * fy)
    val a = veHash(ix, iy, seed)
    val b = veHash(ix + 1, iy, seed)
    val c = veHash(ix, iy + 1, seed)
    val d = veHash(ix + 1, iy + 1, seed)
    val top = a + (b - a) * sx
    val bottom = c + (d - c) * sx
    return top + (bottom - top) * sy
}

private fun veElevation(x: Float, y: Float, seed: Int): Float {
    val broad = veValueNoise(x * 3.2f, y * 3.2f, seed)
    val medium = veValueNoise(x * 7.5f, y * 7.5f, seed + 31)
    val fine = veValueNoise(x * 17f, y * 17f, seed + 79)
    val ridgeLine = 0.46f + 0.14f * sin(x * 5.2f + seed * 0.001f)
    val ridge = exp(-abs(y - ridgeLine) * 17f)
    return (0.12f + broad * 0.27f + medium * 0.20f + fine * 0.09f + ridge * 0.38f)
        .coerceIn(0f, 1f)
}

private fun veReliefColor(height: Float, shade: Float): Color {
    val base = when {
        height < 0.25f -> Color(0xFF426B45)
        height < 0.38f -> Color(0xFF64834B)
        height < 0.50f -> Color(0xFF8C9858)
        height < 0.62f -> Color(0xFFB4A16B)
        height < 0.74f -> Color(0xFF89877A)
        height < 0.86f -> Color(0xFFAAA99F)
        else -> Color(0xFFE2E0D5)
    }
    return Color(
        (base.red * shade).coerceIn(0f, 1f),
        (base.green * shade).coerceIn(0f, 1f),
        (base.blue * shade).coerceIn(0f, 1f),
        1f
    )
}

private fun veDistance(p: VEPoint, e: VEElement): Float {
    val a=e.points.first()
    if(e.points.size==1) return hypot(p.x-a.x,p.y-a.y)
    val b=e.points.last()
    if (e.tool == "land" && veContains(p, e.points)) return 0f
    if(e.tool in listOf("room","block","water","park","mountain") &&
        p.x in min(a.x,b.x)..maxOf(a.x,b.x) && p.y in min(a.y,b.y)..maxOf(a.y,b.y)) return 0f
    return e.points.zipWithNext().minOfOrNull { (u,v) ->
        val dx=v.x-u.x; val dy=v.y-u.y; val l=dx*dx+dy*dy
        val t=if(l==0f) 0f else (((p.x-u.x)*dx+(p.y-u.y)*dy)/l).coerceIn(0f,1f)
        hypot(p.x-u.x-t*dx,p.y-u.y-t*dy)
    } ?: 1f
}

@Composable
fun CampaignMapContent(campaign: Campaign, entries: List<SessionEntry>, vm: MestrandoViewModel) {
    val saved by vm.campaignMap(campaign.id).collectAsState(initial=null)
    var state by remember(campaign.id,saved?.markersJson) { mutableStateOf(veDecode(saved?.markersJson)) }
    var locationId by remember(campaign.id) { mutableStateOf<Long?>(null) }
    var continentId by remember(campaign.id) { mutableStateOf<Long?>(null) }
    var tool by remember { mutableStateOf("select") }
    var selected by remember { mutableStateOf<Long?>(null) }
    var draft by remember { mutableStateOf<VEElement?>(null) }
    var polygonDraft by remember { mutableStateOf<List<VEPoint>>(emptyList()) }
    var picker by remember { mutableStateOf(false) }
    var terrainEditor by remember { mutableStateOf(false) }
    var undo by remember { mutableStateOf<List<VEState>>(emptyList()) }
    var nextId by remember { mutableLongStateOf(1L) }
    val byId=remember(entries){entries.associateBy{it.id}}
    val locations=remember(entries){entries.filter{it.category=="Cidades"||it.category=="Dungeons"}}
    val npcs=remember(entries){entries.filter{it.category=="NPCs"}}
    val worldMap = locationId == null && continentId == null
    val editingContinent = locationId == null && continentId != null
    val active=locationId?.let{byId[it]}
    val dungeon=active?.category=="Dungeons"
    val key = when { locationId != null -> veKey(locationId); continentId != null -> "continent:$continentId"; else -> "continent" }
    val page=state.pages[key] ?: VEPage()
    val selectedContinent = continentId?.let { id -> state.pages["continent"]?.elements?.firstOrNull { it.id == id && it.tool == "land" } }
    val terrainElement = page.elements.lastOrNull { it.tool == "tilemap" }
    val terrainPolygon = remember(selectedContinent) {
        selectedContinent?.points?.let { pts ->
            val minX=pts.minOf { it.x }; val maxX=pts.maxOf { it.x }; val minY=pts.minOf { it.y }; val maxY=pts.maxOf { it.y }
            val sx=(maxX-minX).coerceAtLeast(.001f); val sy=(maxY-minY).coerceAtLeast(.001f)
            pts.map { (0.06f+(it.x-minX)/sx*.88f) to (0.06f+(it.y-minY)/sy*.88f) }
        } ?: emptyList()
    }

    fun save(next: VEState, recordUndo: Boolean=true) {
        if(recordUndo) undo=(undo+state).takeLast(20)
        state=next
        vm.saveCampaignMap(CampaignMap(campaign.id,null,veEncode(next)))
    }
    fun savePage(next: VEPage)=save(state.copy(pages=state.pages+(key to next)))
    fun normalized(p: Offset,w:Float,h:Float)=VEPoint((p.x/w).coerceIn(0f,1f),(p.y/h).coerceIn(0f,1f))

    val tools=when {
        dungeon -> listOf("select" to "Mover","room" to "Sala","corridor" to "Corredor","door" to "Porta","brush" to "Pincel","erase" to "Apagar")
        worldMap -> listOf("select" to "Selecionar","land" to "Continente","erase" to "Apagar")
        editingContinent -> listOf("select" to "Selecionar","forest" to "Floresta","mountain" to "Montanha","water" to "Lago","road" to "Estrada","river" to "Rio","erase" to "Apagar")
        else -> listOf("select" to "Mover","block" to "Quarteirão","road" to "Rua","park" to "Praça","brush" to "Pincel","erase" to "Apagar")
    }

    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("Editor de mapas",color=VEText,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium)
        Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            if (locationId != null) OutlinedButton(onClick={locationId=null;selected=null;tool="select"},
                colors=ButtonDefaults.outlinedButtonColors(contentColor=VEGold)){Text("← Continente")}
            else if (continentId != null) OutlinedButton(onClick={continentId=null;selected=null;tool="select"},
                colors=ButtonDefaults.outlinedButtonColors(contentColor=VEGold)){Text("← Oceano")}
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(when { worldMap -> "Oceano"; editingContinent -> selectedContinent?.let { "Continente" } ?: "Continente"; else -> active?.title ?: "Local" },color=VEGold,fontWeight=FontWeight.Bold)
                Text(when { worldMap -> "Mapa global"; editingContinent -> "Edição de terreno"; dungeon -> "Planta da dungeon"; else -> "Mapa urbano" },color=VEMuted,style=MaterialTheme.typography.labelSmall)
            }
            TextButton(onClick={if(undo.isNotEmpty()){val prev=undo.last();undo=undo.dropLast(1);save(prev,false)}},enabled=undo.isNotEmpty()){Text("Desfazer")}
        }
        Text(when {
            worldMap -> "Desenhe o contorno dos continentes tocando no mapa. Selecione um para entrar."
            editingContinent -> "Edite o terreno deste continente e posicione cidades ou dungeons."
            dungeon -> "Arraste para desenhar salas e corredores. Adicione portas para conectar os ambientes."
            else -> "Desenhe quarteirões, ruas e praças. Os NPCs podem ser posicionados nos locais importantes."
        }, color=VEMuted,style=MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){
            tools.forEach{(id,label)->FilterChip(selected=tool==id,onClick={tool=id;selected=null;polygonDraft=emptyList()},label={Text(label,fontSize=11.sp)})}
        }
        if (editingContinent) {
            Button(
                onClick = { terrainEditor = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VEGold, contentColor = Color(0xFF211D18))
            ) { Text(if (terrainElement == null) "Abrir editor de terreno" else "Editar terreno em tela cheia") }
            val hasRelief = page.elements.any { it.tool == "relief" }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val terrain = page.elements.filterNot { it.tool == "relief" } +
                            VEElement(nextId++, "relief", listOf(VEPoint(0.5f, 0.5f)))
                        savePage(page.copy(elements = terrain))
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = VEGold, contentColor = Color(0xFF211D18))
                ) { Text(if (hasRelief) "Regenerar relevo" else "Gerar relevo natural") }
                OutlinedButton(
                    onClick = { savePage(page.copy(elements = page.elements.filterNot { it.tool == "relief" })) },
                    enabled = hasRelief,
                    modifier = Modifier.weight(1f)
                ) { Text("Limpar") }
            }
            Text(
                "O relevo cria vales, planaltos e cadeias montanhosas automaticamente. Gere novamente para obter outra formação.",
                color = VEMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }
        if (worldMap && tool == "land") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { polygonDraft = emptyList() }, modifier = Modifier.weight(1f)) { Text("Cancelar contorno") }
                Button(
                    onClick = {
                        if (polygonDraft.size >= 3) {
                            savePage(page.copy(elements = page.elements + VEElement(nextId++, "land", polygonDraft)))
                            polygonDraft = emptyList()
                        }
                    },
                    enabled = polygonDraft.size >= 3,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = VEGold, contentColor = Color(0xFF211D18))
                ) { Text("Concluir continente (${polygonDraft.size} pontos)") }
            }
        }
        if(selected!=null && tool=="select") Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
            Text("Elemento selecionado",color=VEGold,modifier=Modifier.weight(1f))
            TextButton(onClick={savePage(page.copy(elements=page.elements.filterNot{it.id==selected}));selected=null}){Text("Excluir")}
        }
        Canvas(Modifier.fillMaxWidth().aspectRatio(1.08f).clip(RoundedCornerShape(12.dp))
            .background(if(dungeon) Color(0xFF302B25) else if(worldMap || editingContinent) Color(0xFF174B65) else Color(0xFFBDA77E))
            .border(1.dp,VEGold.copy(alpha=.55f),RoundedCornerShape(12.dp))
            .pointerInput(tool,page,selected,key,polygonDraft){
                detectTapGestures{offset->
                    val p=normalized(offset,size.width.toFloat(),size.height.toFloat())
                    when(tool){
                        "select"->{selected=page.elements.minByOrNull{veDistance(p,it)}?.takeIf{veDistance(p,it)<.07f}?.id}
                        "erase"->{val hit=page.elements.minByOrNull{veDistance(p,it)};if(hit!=null&&veDistance(p,hit)<.07f)savePage(page.copy(elements=page.elements.filterNot{it.id==hit.id}))}
                        "door"->savePage(page.copy(elements=page.elements+VEElement(nextId++,"door",listOf(p))))
                        "land"->{polygonDraft=(polygonDraft+p).take(80)}
                    }
                }
            }
            .pointerInput(tool,page,selected,key){
                detectDragGestures(onDragStart={offset->
                    val p=normalized(offset,size.width.toFloat(),size.height.toFloat())
                    if(tool=="select"){
                        val hit=page.elements.minByOrNull{veDistance(p,it)}?.takeIf{veDistance(p,it)<.08f}
                        selected=hit?.id
                        draft=hit
                    } else if(tool!="erase"&&tool!="door"&&tool!="land") draft=VEElement(nextId++,tool,listOf(p,p))
                },onDrag={change,delta->
                    change.consume()
                    val current=draft?:return@detectDragGestures
                    val p=normalized(change.position,size.width.toFloat(),size.height.toFloat())
                    draft=if(tool=="select"){
                        val dx=delta.x/size.width;val dy=delta.y/size.height
                        current.copy(points=current.points.map{VEPoint((it.x+dx).coerceIn(0f,1f),(it.y+dy).coerceIn(0f,1f))})
                    }else if(tool=="brush") current.copy(points=(current.points+p).takeLast(250))
                    else current.copy(points=listOf(current.points.first(),p))
                },onDragEnd={
                    val result=draft
                    if(result!=null){
                        if(tool=="select")savePage(page.copy(elements=page.elements.map{if(it.id==result.id)result else it}))
                        else savePage(page.copy(elements=page.elements+result))
                    }
                    draft=null
                },onDragCancel={draft=null})
            }
        ){
            drawRect(if(dungeon) Color(0xFF302B25) else if(worldMap || editingContinent) Color(0xFF174B65) else Color(0xFFBDA77E))
            if (editingContinent && selectedContinent != null && selectedContinent.points.size >= 3) {
                val source = selectedContinent.points
                val minX = source.minOf { it.x }; val maxX = source.maxOf { it.x }
                val minY = source.minOf { it.y }; val maxY = source.maxOf { it.y }
                val spanX = (maxX - minX).coerceAtLeast(0.001f)
                val spanY = (maxY - minY).coerceAtLeast(0.001f)
                val fit = source.map {
                    Offset(
                        (0.06f + (it.x - minX) / spanX * 0.88f) * size.width,
                        (0.06f + (it.y - minY) / spanY * 0.88f) * size.height
                    )
                }
                val landPath = Path().apply {
                    moveTo(fit.first().x, fit.first().y)
                    fit.drop(1).forEach { lineTo(it.x, it.y) }
                    close()
                }
                drawPath(landPath, Color(0xFFBDAF78))
                drawPath(landPath, Color(0xFFE0CF9F), style=Stroke(3f))
                val relief = page.elements.lastOrNull { it.tool == "relief" }
                if (relief != null && terrainElement == null) {
                    val resolution = 64
                    val seed = (relief.id xor (relief.id ushr 32)).toInt()
                    clipPath(landPath) {
                        val cellWidth = size.width / resolution
                        val cellHeight = size.height / resolution
                        for (gy in 0 until resolution) {
                            for (gx in 0 until resolution) {
                                val nx = (gx + 0.5f) / resolution
                                val ny = (gy + 0.5f) / resolution
                                val height = veElevation(nx, ny, seed)
                                val west = veElevation(nx - 0.012f, ny, seed)
                                val east = veElevation(nx + 0.012f, ny, seed)
                                val north = veElevation(nx, ny - 0.012f, seed)
                                val south = veElevation(nx, ny + 0.012f, seed)
                                val shade = (0.96f + (west - east) * 1.15f + (north - south) * 0.85f)
                                    .coerceIn(0.72f, 1.18f)
                                drawRect(
                                    color = veReliefColor(height, shade),
                                    topLeft = Offset(gx * cellWidth, gy * cellHeight),
                                    size = Size(cellWidth + 0.6f, cellHeight + 0.6f)
                                )
                            }
                        }
                    }
                    drawPath(landPath, Color(0xFF314B38).copy(alpha = 0.55f), style = Stroke(1.5f))
                }
            }
            val spacing=if (dungeon) .025f else .04f
            var gx=0f
            while(gx<=size.width){drawLine(Color.Black.copy(alpha=.18f),Offset(gx,0f),Offset(gx,size.height),1f);gx+=size.width*spacing}
            var gy=0f
            while(gy<=size.height){drawLine(Color.Black.copy(alpha=.18f),Offset(0f,gy),Offset(size.width,gy),1f);gy+=size.height*spacing}
            fun render(e:VEElement){
                val pts=e.points.map{Offset(it.x*size.width,it.y*size.height)}
                val a=pts.first();val b=pts.last()
                val left=min(a.x,b.x);val top=min(a.y,b.y);val w=kotlin.math.abs(b.x-a.x).coerceAtLeast(7f);val h=kotlin.math.abs(b.y-a.y).coerceAtLeast(7f)
                when(e.tool){
                    "room"->{drawRect(Color(0xFFB9A27B),Offset(left,top),Size(w,h));drawRect(Color(0xFF554B40),Offset(left,top),Size(w,h),style=Stroke(5f));drawRect(Color(0xFFD7C7A7),Offset(left+5,top+5),Size((w-10).coerceAtLeast(1f),(h-10).coerceAtLeast(1f),),style=Stroke(1f))}
                    "block"->{drawRect(Color(0xFF78634D),Offset(left,top),Size(w,h));drawRect(Color(0xFF4F4438),Offset(left,top),Size(w,h),style=Stroke(3f))}
                    "land"->{
                        val polygon=Path().apply{
                            moveTo(pts.first().x,pts.first().y)
                            pts.drop(1).forEach{lineTo(it.x,it.y)}
                            close()
                        }
                        drawPath(polygon,Color(0xFFBDAF78))
                        drawPath(polygon,Color(0xFFE0CF9F),style=Stroke(3f))
                    }
                    "water"->drawRect(Color(0xFF397D91),Offset(left,top),Size(w,h))
                    "forest","park"->{drawRect(Color(0xFF477A4C),Offset(left,top),Size(w,h));for(i in 1..3)drawCircle(Color(0xFF315E3B),w*.12f,Offset(left+w*i/4,top+h*.5f))}
                    "mountain"->{val path=Path().apply{moveTo(left,top+h);lineTo(left+w*.5f,top);lineTo(left+w,top+h);close()};drawPath(path,Color(0xFF656967))}
                    "corridor","road","river","brush"->{
                        val path=Path().apply{moveTo(pts.first().x,pts.first().y);pts.drop(1).forEach{lineTo(it.x,it.y)}}
                        val c=when(e.tool){"corridor"->Color(0xFFB9A27B);"road"->Color(0xFFE2D2AA);"river"->Color(0xFF397D91);else->Color(0xFF8C775C)}
                        val width=when(e.tool){"corridor"->24f;"road"->16f;"river"->13f;else->7f}
                        drawPath(path,c,style=Stroke(width,cap=androidx.compose.ui.graphics.StrokeCap.Round,join=androidx.compose.ui.graphics.StrokeJoin.Round))
                        if(e.tool=="corridor")drawPath(path,Color(0xFFE5D4B1),style=Stroke(2f,cap=androidx.compose.ui.graphics.StrokeCap.Round))
                    }
                    "door"->{drawLine(Color(0xFFD9B56C),Offset(a.x-8,a.y),Offset(a.x+8,a.y),4f)}
                }
                if(selected==e.id)drawCircle(VEGold,8f,Offset(pts.map{it.x}.average().toFloat(),pts.map{it.y}.average().toFloat()),style=Stroke(2f))
            }
            page.elements.forEach{render(it)};draft?.let{render(it)}
            if (polygonDraft.isNotEmpty()) {
                val points=polygonDraft.map{Offset(it.x*size.width,it.y*size.height)}
                val outline=Path().apply{
                    moveTo(points.first().x,points.first().y)
                    points.drop(1).forEach{lineTo(it.x,it.y)}
                }
                drawPath(outline,VEGold,style=Stroke(3f))
                points.forEach{drawCircle(Color.White,5f,it);drawCircle(VEGold,7f,it,style=Stroke(2f))}
            }
            page.pins.forEach{pin->
                val entry=byId[pin.entryId]?:return@forEach
                val c=if(entry.category=="NPCs")Color(0xFF78A95D) else if(entry.category=="Cidades")Color(0xFF4B9BD8) else Color(0xFFB85C50)
                val center=Offset(pin.x*size.width,pin.y*size.height)
                drawCircle(Color(0xFF201C18),12f,center+Offset(1f,2f));drawCircle(c,10f,center);drawCircle(Color.White,2.5f,center)
            }
        }
        Text(
            if (worldMap && tool == "land") "Toque para marcar os pontos do contorno e conclua a criação."
            else if(tool=="select") "Toque para selecionar; arraste para mover. Use Excluir para apagar."
            else "Arraste o dedo sobre o mapa para desenhar.",
            color=VEMuted,style=MaterialTheme.typography.labelSmall
        )
        if (worldMap && selected != null && page.elements.any { it.id == selected && it.tool == "land" }) {
            Button(onClick = { continentId = selected; selected = null; tool = "select" },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VEGold, contentColor = Color(0xFF211D18))
            ) { Text("Entrar no continente") }
        }
        if(worldMap || editingContinent){
            Text("Locais cadastrados",color=VEText,fontWeight=FontWeight.SemiBold)
            locations.forEach{entry->Row(Modifier.fillMaxWidth().background(VEPanel,RoundedCornerShape(8.dp)).clickable{locationId=entry.id;tool="select"}.padding(11.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
                Column(Modifier.weight(1f)){Text(entry.title,color=VEText);Text(entry.category,color=VEMuted,style=MaterialTheme.typography.labelSmall)}
                Text("Abrir mapa →",color=VEGold)
            }}
            OutlinedButton(onClick={picker=true},enabled=locations.isNotEmpty(),modifier=Modifier.fillMaxWidth()){Text("Adicionar cidade ou dungeon a este continente")}
        }else{
            Text("NPCs deste local",color=VEText,fontWeight=FontWeight.SemiBold)
            val placed=page.pins.map{it.entryId}.toSet()
            npcs.filter{it.id in placed}.forEach{Text("• "+it.title,color=VEText)}
            OutlinedButton(onClick={picker=true},enabled=npcs.isNotEmpty(),modifier=Modifier.fillMaxWidth()){Text("Adicionar NPC ao mapa")}
        }
    }
    if (terrainEditor) {
        FullscreenTerrainEditor(
            initialData = terrainElement?.data,
            polygon = terrainPolygon,
            onClose = { terrainEditor = false },
            onSave = { json ->
                val updated = page.elements.filterNot { it.tool == "tilemap" || it.tool == "relief" } +
                    VEElement(nextId++, "tilemap", listOf(VEPoint(.5f, .5f)), json)
                savePage(page.copy(elements = updated))
            }
        )
    }
    if(picker){
        val choices=if(worldMap || editingContinent)locations else npcs
        AlertDialog(onDismissRequest={picker=false},title={Text(if(worldMap || editingContinent)"Escolher cidade ou dungeon" else "Escolher NPC")},
            text={Column(Modifier.heightIn(max=320.dp)){choices.forEach{entry->TextButton(onClick={
                val pin=VEPin(entry.id,.5f,.5f)
                savePage(page.copy(pins=page.pins.filterNot{it.entryId==entry.id}+pin));picker=false
            },modifier=Modifier.fillMaxWidth()){Text(entry.title,color=VEText)}}}},
            confirmButton={TextButton(onClick={picker=false}){Text("Fechar")}},containerColor=VEPanel,titleContentColor=VEText)
    }
}

