package com.example.layer.design.v6

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.example.layer.design.icons.LayerIcon
import com.example.layer.design.icons.LayerIconName
import com.example.layer.design.v4.*
import kotlin.math.*

/** Original LAYER glass-like surface. No fake background blur of the GL map. */
@Composable
fun Layer6Orb(asset: Layer4Asset, label: String, modifier: Modifier = Modifier,
    large: Boolean = false, animate: Boolean = false, onClick: () -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < .5f
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = layer4ReducedMotion()
    val size = if(large) 76.dp else 60.dp
    val zoom by animateFloatAsState(if(pressed) .88f else 1f,
        if(reduced) snap() else spring(dampingRatio=.65f,stiffness=520f),label="orbPress")
    val colors = if(dark) listOf(Color(0xEF35455F),Color(0xDE141A27),Color(0xF7253044))
        else listOf(Color(0xF9FFFFFF),Color(0xE1E6F5FF),Color(0xF5FFFFFF))
    Box(modifier.size(size).graphicsLayer { scaleX=zoom;scaleY=zoom }
        .shadow(12.dp,CircleShape).clip(CircleShape)
        .background(Brush.linearGradient(colors))
        .border(1.dp,Brush.linearGradient(listOf(Color.White.copy(alpha=.65f),
            Color(0x448CAFFF),Color.White.copy(alpha=.10f))),CircleShape)
        .clickable(interactionSource=interaction,indication=null,role=Role.Button,onClickLabel=label,onClick=onClick)
        .semantics { contentDescription=label },contentAlignment=Alignment.Center) {
        Layer4Object(asset,size=if(large) 57.dp else 43.dp,description=null,
            playback=if(animate || pressed) Layer4Playback.LOOP else Layer4Playback.IDLE)
    }
}

@Composable
fun Layer6MapControls(onFriends:()->Unit,onChat:()->Unit,onLibrary:()->Unit,onDrop:()->Unit,
    onDropPositioned:(Offset)->Unit,onLibraryPositioned:(Offset)->Unit,
    modifier:Modifier=Modifier, expanded:Boolean=false, onExpandedChange:(Boolean)->Unit) {
    val reduced=layer4ReducedMotion()
    BackHandler(expanded) { onExpandedChange(false) }
    Box(modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal=16.dp,vertical=14.dp)) {
        Column(Modifier.align(Alignment.BottomStart),horizontalAlignment=Alignment.Start,
            verticalArrangement=Arrangement.spacedBy(9.dp)) {
            AnimatedVisibility(expanded,
                enter=if(reduced) androidx.compose.animation.EnterTransition.None else
                    expandVertically(spring(dampingRatio=.78f,stiffness=340f),expandFrom=Alignment.Bottom)+fadeIn(tween(120)),
                exit=if(reduced) androidx.compose.animation.ExitTransition.None else
                    shrinkVertically(tween(190),shrinkTowards=Alignment.Bottom)+fadeOut(tween(110))) {
                Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Layer6Orb(Layer4Asset.COLLECTION,"コレクション",
                        Modifier.onGloballyPositioned { onLibraryPositioned(it.boundsInRoot().center) }) {
                        onExpandedChange(false);onLibrary()
                    }
                    Layer6Orb(Layer4Asset.CHAT,"トーク") { onExpandedChange(false);onChat() }
                    Layer6Orb(Layer4Asset.FRIENDS,"友達") { onExpandedChange(false);onFriends() }
                }
            }
            Layer6Orb(Layer4Asset.MAP,if(expanded) "メニューを閉じる" else "メニューを開く",animate=expanded) {
                onExpandedChange(!expanded)
            }
        }
        Layer6Orb(Layer4Asset.DROP,"アイテムを置く",Modifier.align(Alignment.BottomEnd)
            .onGloballyPositioned { onDropPositioned(it.boundsInRoot().center) },large=true,animate=true) {
            onExpandedChange(false);onDrop()
        }
    }
}

@Composable
fun Layer6MapBack(onClick:()->Unit,modifier:Modifier=Modifier) {
    val dark=MaterialTheme.colorScheme.background.luminance()<.5f
    Box(modifier.windowInsetsPadding(WindowInsets.navigationBars).padding(14.dp).size(56.dp)
        .shadow(10.dp,CircleShape).clip(CircleShape)
        .background(Brush.linearGradient(if(dark) listOf(Color(0xF036465F),Color(0xF0151B29))
            else listOf(Color.White,Color(0xE5DCEAFF))))
        .clickable(role=Role.Button,onClickLabel="地図へ戻る",onClick=onClick),
        contentAlignment=Alignment.Center) {
        LayerIcon(LayerIconName.Map,"地図へ戻る",size=30.dp,tint=MaterialTheme.colorScheme.onSurface)
    }
}

/** The original geometric LAYER mark, redrawn at the source 512-unit coordinates.
 * Animated layers, continuous vectors, no raster upsampling. */
@Composable
fun Layer6BrandMark(modifier:Modifier=Modifier, markSize:Dp=36.dp) {
    val reduced=layer4ReducedMotion()
    val transition=if(!reduced) rememberInfiniteTransition(label="layerLogo") else null
    val phase = if(transition!=null) {
        val value by transition.animateFloat(0f,1f,infiniteRepeatable(tween(2200,easing=FastOutSlowInEasing),
            RepeatMode.Reverse),label="layerLogoFloat")
        value
    } else .5f
    Canvas(modifier.size(markSize).semantics { contentDescription="LAYER" }) {
        scale(size.width/512f,size.height/512f,pivot=Offset.Zero) {
            val a=(phase-.5f)*16f
            val blue=Path().apply { moveTo(64f,171f+a);lineTo(320f,64f+a);lineTo(448f,149f+a);lineTo(192f,256f+a);close() }
            val cyan=Path().apply { moveTo(64f,320f-a);lineTo(320f,213f-a);lineTo(448f,298f-a);lineTo(192f,405f-a);close() }
            drawPath(cyan,Brush.linearGradient(listOf(Color(0xFF2FCDE2),Color(0xFF26B9E5)),Offset(64f,213f),Offset(448f,405f)))
            drawPath(blue,Brush.linearGradient(listOf(Color(0xFF496BFF),Color(0xFF3152F5)),Offset(64f,64f),Offset(448f,256f)))
            drawCircle(Color(0xFFFF528A),37.5f,Offset(399f,70.5f-a*.4f))
        }
    }
}

/** Use only for known fixed UI labels; dynamic names/messages stay Text. */
@Composable
fun Layer6Label(text:String,modifier:Modifier=Modifier,color:Color=Color.Unspecified,
    fontSize:TextUnit=TextUnit.Unspecified,fontStyle:FontStyle?=null,fontWeight:FontWeight?=null,
    fontFamily:FontFamily?=null,letterSpacing:TextUnit=TextUnit.Unspecified,
    textDecoration:TextDecoration?=null,textAlign:TextAlign?=null,lineHeight:TextUnit=TextUnit.Unspecified,
    overflow:TextOverflow=TextOverflow.Clip,softWrap:Boolean=true,maxLines:Int=Int.MAX_VALUE,
    minLines:Int=1,style:TextStyle=LocalTextStyle.current) {
    val context=LocalContext.current
    val density=LocalDensity.current
    val resolvedSize=if(fontSize!=TextUnit.Unspecified) fontSize else style.fontSize
    val tint=if(color!=Color.Unspecified) color else if(style.color!=Color.Unspecified) style.color else LocalContentColor.current
    val key="layer6_label_"+text.hashCode().toUInt().toString(16)
    val id=remember(context,key) { context.resources.getIdentifier(key,"drawable",context.packageName) }
    val native = @Composable {
        Text(text=text,color=color,fontSize=fontSize,fontStyle=fontStyle,fontWeight=fontWeight,
            fontFamily=fontFamily,letterSpacing=letterSpacing,textDecoration=textDecoration,textAlign=textAlign,
            lineHeight=lineHeight,overflow=overflow,softWrap=softWrap,maxLines=maxLines,minLines=minLines,style=style)
    }
    if(id==0 || density.fontScale>1.15f || resolvedSize==TextUnit.Unspecified ||
        context.resources.configuration.locales[0].language!="ja" || fontStyle!=null ||
        textDecoration!=null || minLines>1 || textAlign!=null) {
        Box(modifier) { native() }
    } else {
        val painter=painterResource(id)
        val h=with(density) { resolvedSize.toDp() }*1.18f
        val intrinsic=painter.intrinsicSize
        val w=h*(if(intrinsic.height>0 && intrinsic.width.isFinite()) intrinsic.width/intrinsic.height else 1f)
        BoxWithConstraints(modifier) {
            if(w>maxWidth || h>maxHeight) native()
            else Image(painter,text,Modifier.size(w,h),colorFilter=ColorFilter.tint(tint))
        }
    }
}

data class Layer6Pin(val id:String,val actual:Offset)
data class Layer6PlacedPin(val id:String,val actual:Offset,val visual:Offset)
/** Stable screen-space decluttering. Coordinates never change, no numeric aggregate. */
fun spreadLayer6Pins(pins:List<Layer6Pin>,width:Float,height:Float,gap:Float):List<Layer6PlacedPin> {
    if(width<=0 || height<=0 || gap<=0) return emptyList()
    val used=HashMap<Pair<Int,Int>,MutableList<Offset>>()
    fun cell(p:Offset)=floor(p.x/gap).toInt() to floor(p.y/gap).toInt()
    fun free(p:Offset):Boolean {
        val (x,y)=cell(p)
        for(dx in -1..1) for(dy in -1..1)
            if(used[(x+dx) to (y+dy)].orEmpty().any { (p-it).getDistance()<gap }) return false
        return true
    }
    return pins.sortedBy { it.id }.map { pin ->
        var point=pin.actual
        if(!free(point)) {
            val candidates=sequence {
                for(ring in 1..3) for(step in 0 until 8*ring) {
                    val angle=step*2.0*PI/(8*ring)
                    yield(pin.actual+Offset((cos(angle)*ring*gap).toFloat(),(sin(angle)*ring*gap).toFloat()))
                }
            }
            point=candidates.firstOrNull { it.x in gap/2..(width-gap/2).coerceAtLeast(gap/2) &&
                it.y in gap/2..(height-gap/2).coerceAtLeast(gap/2) && free(it) } ?: pin.actual
        }
        used.getOrPut(cell(point)) { mutableListOf() }.add(point)
        Layer6PlacedPin(pin.id,pin.actual,point)
    }
}
