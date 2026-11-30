package com.example.iosmusic

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MuseApp() } }
}
data class Song(val uri: Uri, val title: String, val artist: String = "Local audio")

@Composable fun MuseApp() {
 val context= LocalContext.current
 val player= remember { ExoPlayer.Builder(context).build() }
 var songs by remember { mutableStateOf(listOf<Song>()) }
 var current by remember { mutableIntStateOf(0) }
 var isPlaying by remember { mutableStateOf(false) }
 var favorites by remember { mutableStateOf(setOf<Int>()) }
 var showFav by remember { mutableStateOf(false) }
 var pos by remember { mutableLongStateOf(0L) }
 var dur by remember { mutableLongStateOf(0L) }
 val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()){ uris ->
  if(uris.isNotEmpty()){ uris.forEach { try { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch(_:Exception){} }; songs=uris.map { Song(it, it.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Unknown song") }; current=0; player.setMediaItems(songs.map{MediaItem.fromUri(it.uri)}); player.prepare(); player.play(); isPlaying=true }
 }
 DisposableEffect(Unit){ onDispose{player.release()} }
 LaunchedEffect(player){ while(true){pos=player.currentPosition.coerceAtLeast(0);dur=player.duration.coerceAtLeast(0);isPlaying=player.isPlaying;delay(500)} }
 val dark=Color(0xFF080808)
 MaterialTheme(colorScheme=darkColorScheme(background=dark,surface=Color(0xFF191919),primary=Color.White)) {
  Column(Modifier.fillMaxSize().background(dark).padding(horizontal=20.dp)) {
   Row(Modifier.fillMaxWidth().padding(top=12.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){ Text("MUSE",color=Color.Gray,letterSpacing=4.sp,fontSize=12.sp); IconButton(onClick={picker.launch(arrayOf("audio/*"))}){Icon(Icons.Default.Add,color=Color.White,contentDescription="Add music")}}
   Text("Now Playing",fontSize=26.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=12.dp)); Text("Your music, your mood.",color=Color.Gray,fontSize=13.sp)
   Box(Modifier.fillMaxWidth().weight(0.43f).padding(vertical=18.dp).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF9B83FF),Color(0xFF44317B),Color(0xFF161616)))),contentAlignment=Alignment.Center){ Text(if(songs.isEmpty()) "♫" else "♪",fontSize=100.sp,color=Color.White) }
   val active=songs.getOrNull(current)
   Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()){Column(Modifier.weight(1f)){Text(active?.title ?: "Choose your music",fontSize=21.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis);Text(active?.artist ?: "Add audio files from your phone",color=Color.Gray)};IconButton(onClick={if(active!=null){favorites=if(current in favorites)favorites-current else favorites+current}}){Icon(if(current in favorites)Icons.Default.Favorite else Icons.Default.FavoriteBorder,tint=Color(0xFFFF6488),contentDescription="Favorite")}}
  Slider(value=if(dur>0)pos.toFloat().coerceIn(0f,dur.toFloat()) else 0f,onValueChange={player.seekTo(it.toLong())},valueRange=0f..(dur.toFloat().coerceAtLeast(1f)),colors=SliderDefaults.colors(thumbColor=Color.White,activeTrackColor=Color.White,inactiveTrackColor=Color.DarkGray))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(clock(pos),fontSize=12.sp,color=Color.Gray);Text(clock(dur),fontSize=12.sp,color=Color.Gray)}
  Row(Modifier.fillMaxWidth().padding(vertical=12.dp),horizontalArrangement=Arrangement.SpaceEvenly,verticalAlignment=Alignment.CenterVertically){IconButton(onClick={if(songs.isNotEmpty()){player.seekToPreviousMediaItem();current=(current-1).coerceAtLeast(0)}}){Icon(Icons.Default.SkipPrevious,null,tint=Color.White,modifier=Modifier.size(35.dp))};FilledIconButton(onClick={if(songs.isNotEmpty()){if(player.isPlaying)player.pause() else player.play();isPlaying=player.isPlaying}},shape=CircleShape,colors=IconButtonDefaults.filledIconButtonColors(containerColor=Color.White,contentColor=Color.Black),modifier=Modifier.size(66.dp)){Icon(if(isPlaying)Icons.Default.Pause else Icons.Default.PlayArrow,null,modifier=Modifier.size(35.dp))};IconButton(onClick={if(songs.isNotEmpty()){player.seekToNextMediaItem();current=(current+1).coerceAtMost(songs.lastIndex)}}){Icon(Icons.Default.SkipNext,null,tint=Color.White,modifier=Modifier.size(35.dp))}}
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){TextButton(onClick={showFav=false}){Text("Library",color=if(!showFav)Color.White else Color.Gray)};TextButton(onClick={showFav=true}){Text("Favorites",color=if(showFav)Color.White else Color.Gray)};TextButton(onClick={picker.launch(arrayOf("audio/*"))}){Text("＋ Add songs",color=Color.White)}}
  LazyColumn(Modifier.weight(0.57f).fillMaxWidth(),contentPadding=PaddingValues(bottom=20.dp)){itemsIndexed(songs.filterIndexed{index,_->!showFav||index in favorites}){_,song->val i=songs.indexOf(song);Row(Modifier.fillMaxWidth().padding(vertical=5.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF191919)).clickable{current=i;player.seekTo(i,0);player.play();isPlaying=true}.padding(10.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(46.dp).clip(RoundedCornerShape(9.dp)).background(Brush.linearGradient(listOf(Color(0xFFCA7C9D),Color(0xFF3D2147)))),contentAlignment=Alignment.Center){Text("♫",fontSize=22.sp)};Column(Modifier.weight(1f).padding(start=10.dp)){Text(song.title,maxLines=1,overflow=TextOverflow.Ellipsis,fontWeight=FontWeight.Medium);Text(song.artist,fontSize=12.sp,color=Color.Gray)};IconButton(onClick={favorites=if(i in favorites)favorites-i else favorites+i}){Icon(if(i in favorites)Icons.Default.Favorite else Icons.Default.FavoriteBorder,tint=Color(0xFFFF6488),contentDescription="Favorite")}}} }
  }
 }
}
fun clock(ms:Long):String {val s=(ms/1000).toInt();return "${s/60}:${(s%60).toString().padStart(2,'0')}"}
