package com.mestrando.app.ui
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
private const val N=64
private const val COUNT=N*N
private val mats=listOf("Água profunda","Água","Areia","Grama","Floresta","Rocha","Neve","Deserto")
private val cols=listOf(Color(0xFF174B70),Color(0xFF347E9B),Color(0xFFD8C17D),Color(0xFF719653),Color(0xFF356B43),Color(0xFF85877E),Color(0xFFE7E9E3),Color(0xFFC59A55))
private val gold=Color(0xFFD6AD62)
private data class PixelMap(val h:List<Int>,val m:List<Int>,val seed:Int){
 fun json():String{val a=JSONArray();val b=JSONArray();h.forEach{a.put(it)};m.forEach{b.put(it)};return JSONObject().put("size",N).put("seed",seed).put("h",a).put("m",b).toString()}
}
private fun hash(x:Int,y:Int,s:Int):Float{var n=x*374761393+y*668265263+s*1442695041;n=(n xor(n ushr 13))*1274126177;n=n xor(n ushr 16);return(n and 0x7fffffff).toFloat()/Int.MAX_VALUE}
private fun noise(x:Float,y:Float,s:Int):Float{val ix=floor(x).toInt();val iy=floor(y).toInt();val fx=x-ix;val fy=y-iy;val sx=fx*fx*(3-2*fx);val sy=fy*fy*(3-2*fy);val a=hash(ix,iy,s);val b=hash(ix+1,iy,s);val c=hash(ix,iy+1,s);val d=hash(ix+1,iy+1,s);return(a+(b-a)*sx)*(1-sy)+(c+(d-c)*sx)*sy}
private fun generate(s:Int):PixelMap{val h=MutableList(COUNT){0};val m=MutableList(COUNT){3};for(y in 0 until N)for(x in 0 until N){val nx=x.toFloat()/N;val ny=y.toFloat()/N;val v=noise(nx*4,ny*4,s)*.5f+noise(nx*10,ny*10,s+37)*.3f+noise(nx*22,ny*22,s+91)*.2f;val z=(v*255).toInt();val i=y*N+x;h[i]=z;m[i]=when{z<35->0;z<58->1;z<78->2;z>220->6;z>185->5;z>145->4;else->3}};return PixelMap(h,m,s)}
private fun decode(raw:String?):PixelMap?=runCatching{val j=JSONObject(raw?:return null);if(j.optInt("size")!=N)return null;val a=j.getJSONArray("h");val b=j.getJSONArray("m");if(a.length()!=COUNT||b.length()!=COUNT)return null;PixelMap((0 until COUNT).map{a.optInt(it).coerceIn(0,255)},(0 until COUNT).map{b.optInt(it).coerceIn(0,7)},j.optInt("seed",1))}.getOrNull()
private fun inside(x:Float,y:Float,p:List<Pair<Float,Float>>):Boolean{if(p.size<3)return true;var v=false;var j=p.lastIndex;for(i in p.indices){val a=p[i];val b=p[j];if((a.second>y)!=(b.second>y)&&x<(b.first-a.first)*(y-a.second)/((b.second-a.second).let{if(it==0f).0001f else it})+a.first)v=!v;j=i};return v}
@Composable fun FullscreenTerrainEditor(initialData:String?,polygon:List<Pair<Float,Float>>,onClose:()->Unit,onSave:(String)->Unit){
 var map by remember(initialData){mutableStateOf(decode(initialData)?:generate(20261206))}
 var tool by remember{mutableStateOf("paint")};var mat by remember{mutableIntStateOf(3)};var radius by remember{mutableIntStateOf(2)};var undo by remember{mutableStateOf(listOf<PixelMap>())}
 fun edit(px:Float,py:Float){val cx=(px*N).toInt().coerceIn(0,N-1);val cy=(py*N).toInt().coerceIn(0,N-1);val h=map.h.toMutableList();val m=map.m.toMutableList();for(y in max(0,cy-radius)..min(N-1,cy+radius))for(x in max(0,cx-radius)..min(N-1,cx+radius)){val d=kotlin.math.sqrt(((x-cx)*(x-cx)+(y-cy)*(y-cy)).toFloat());if(d>radius+.3f||!inside((x+.5f)/N,(y+.5f)/N,polygon))continue;val i=y*N+x;when(tool){"paint"->m[i]=mat;"erase"->m[i]=1;"raise"->h[i]=(h[i]+7).coerceAtMost(255);"lower"->h[i]=(h[i]-7).coerceAtLeast(0);"smooth"->{var sum=0;for(oy in -1..1)for(ox in -1..1)sum+=map.h[(y+oy).coerceIn(0,N-1)*N+(x+ox).coerceIn(0,N-1)];h[i]=(h[i]*.45f+sum/9f*.55f).toInt()}}};map=PixelMap(h,m,map.seed)}
 Dialog(onDismissRequest=onClose,properties=DialogProperties(usePlatformDefaultWidth=false)){Surface(Modifier.fillMaxSize(),color=Color(0xFF10151D)){Column(Modifier.fillMaxSize().padding(8.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick=onClose){Text("← Voltar",color=gold)};Column(Modifier.weight(1f)){Text("Editor de terreno",color=Color(0xFFE9DFC9));Text("Grade de pixels · 64 × 64",color=Color(0xFF9AA5B3),fontSize=11.sp)};TextButton(onClick={undo=(undo+map).takeLast(15);map=generate(map.seed*1664525+1013904223)}){Text("Gerar",color=gold)};TextButton(onClick={if(undo.isNotEmpty()){map=undo.last();undo=undo.dropLast(1)}},enabled=undo.isNotEmpty()){Text("Desfazer",color=gold)}}
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(3.dp)){listOf("paint" to "Pintar","raise" to "Elevar","lower" to "Abaixar","smooth" to "Suavizar","erase" to "Apagar").forEach{(id,label)->FilterChip(selected=tool==id,onClick={tool=id},label={Text(label,fontSize=10.sp)})}}
 if(tool=="paint"||tool=="erase")Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(3.dp)){mats.forEachIndexed{i,s->FilterChip(selected=mat==i&&tool=="paint",onClick={mat=i;tool="paint"},label={Text(s,fontSize=9.sp)})}}
 Row(verticalAlignment=Alignment.CenterVertically){Text("Pincel",color=Color.White);Slider(value=radius.toFloat(),onValueChange={radius=it.toInt()},valueRange=1f..7f,modifier=Modifier.weight(1f));Text("$radius",color=gold)}
 BoxWithConstraints(Modifier.fillMaxWidth().weight(1f),contentAlignment=Alignment.Center){val side=minOf(maxWidth,maxHeight);Canvas(Modifier.size(side).border(1.dp,gold).pointerInput(tool,mat,radius,polygon){detectDragGestures(onDragStart={o->undo=(undo+map).takeLast(15);edit(o.x/size.width,o.y/size.height)},onDrag={c,_->c.consume();edit(c.position.x/size.width,c.position.y/size.height)})}){val cw=size.width/N;val ch=size.height/N;for(y in 0 until N)for(x in 0 until N){if(!inside((x+.5f)/N,(y+.5f)/N,polygon))continue;val i=y*N+x;val z=map.h[i];val l=if(x>0)map.h[i-1] else z;val r=if(x<N-1)map.h[i+1] else z;val u=if(y>0)map.h[i-N] else z;val d=if(y<N-1)map.h[i+N] else z;val f=(1f+(l-r)/430f+(u-d)/520f+(hash(x,y,map.seed)-.5f)*.08f).coerceIn(.65f,1.2f);val c=cols[map.m[i]];drawRect(Color((c.red*f).coerceIn(0f,1f),(c.green*f).coerceIn(0f,1f),(c.blue*f).coerceIn(0f,1f)),Offset(x*cw,y*ch),Size(cw+.4f,ch+.4f))};for(i in 0..N step 4){drawLine(Color.Black.copy(alpha=.1f),Offset(i*cw,0f),Offset(i*cw,size.height),.6f);drawLine(Color.Black.copy(alpha=.1f),Offset(0f,i*ch),Offset(size.width,i*ch),.6f)};if(polygon.size>=3){val pts=polygon.map{Offset(it.first*size.width,it.second*size.height)};val path=androidx.compose.ui.graphics.Path().apply{moveTo(pts.first().x,pts.first().y);pts.drop(1).forEach{lineTo(it.x,it.y)};close()};drawPath(path,Color(0xFFE6D4A1),style=Stroke(2f))}}}
 Text("Cada célula guarda seu material e sua altura. Arraste para editar o próprio terreno.",color=Color(0xFF9AA5B3),fontSize=11.sp)
 Button(onClick={onSave(map.json());onClose()},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=gold,contentColor=Color(0xFF211D18))){Text("Salvar terreno")}
 }}}
}