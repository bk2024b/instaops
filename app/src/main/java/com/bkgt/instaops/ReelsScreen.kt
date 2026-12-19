package com.bkgt.instaops

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
private fun Thumb(file: File?) {
    val bmp by produceState<ImageBitmap?>(initialValue = null, file) {
        value = withContext(Dispatchers.IO) {
            file?.let { Videos.thumbnail(it)?.asImageBitmap() }
        }
    }
    Box(
        Modifier
            .size(width = 76.dp, height = 135.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Pal.Bg)
    ) {
        bmp?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun ReelsScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val reels by Repo.reels.collectAsState()
    val settings by Repo.settings.collectAsState()
    var hideDone by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Reel?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) { Videos.importUri(ctx, uri) }
                if (res != null) {
                    Repo.addReel(res.second, "", res.first)
                    Toast.makeText(ctx, "Video imported", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(ctx, "Import failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val shown = reels.filter { !hideDone || it.posted.size < ACCOUNTS }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    ScreenTitle("Reels library")
                    Text("${reels.size} videos", color = Pal.Muted, fontSize = 13.sp)
                }
                Text("Hide done", color = Pal.Muted, fontSize = 13.sp, modifier = Modifier.padding(end = 8.dp))
                Switch(checked = hideDone, onCheckedChange = { hideDone = it })
            }
            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.TopCenter) {
                    Text("No videos yet. Tap Import to add some.", color = Pal.Muted)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown, key = { it.id }) { r ->
                        ReelCard(r, settings, onEdit = { editing = r })
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { picker.launch("video/*") },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Import video", fontWeight = FontWeight.SemiBold) },
            containerColor = Pal.Accent,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }

    editing?.let { r ->
        var title by remember(r.id) { mutableStateOf(r.title) }
        var caption by remember(r.id) { mutableStateOf(r.caption) }
        var sound by remember(r.id) { mutableStateOf(r.sound) }
        var notes by remember(r.id) { mutableStateOf(r.notes) }
        AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = Pal.Card,
            title = { Text("Edit video") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Caption") })
                    OutlinedTextField(value = sound, onValueChange = { sound = it }, label = { Text("Sound to use") })
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    Repo.editReel(r.id, title.trim().ifBlank { r.title }, caption.trim(), sound.trim(), notes.trim())
                    editing = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ReelCard(r: Reel, settings: Settings, onEdit: () -> Unit) {
    val ctx = LocalContext.current
    val file = Videos.file(ctx, r)
    var open by remember(r.id) { mutableStateOf(false) }

    AppCard {
        Row(verticalAlignment = Alignment.Top) {
            Thumb(file)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(r.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                if (r.score > 0) {
                    Text("Score ${r.score}/10", color = Pal.Green, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                if (r.pickAccount in 0 until ACCOUNTS) {
                    Text(
                        "Suggested: ${settings.accountNames[r.pickAccount]}" +
                            (if (r.pickSlot.isNotBlank()) " at ${r.pickSlot}" else ""),
                        color = Pal.Accent, fontSize = 13.sp
                    )
                }
                if (r.notes.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        r.notes,
                        color = Pal.Muted,
                        fontSize = 12.sp,
                        maxLines = if (open) 20 else 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickableNoRipple { open = !open }
                    )
                }
            }
        }

        if (r.caption.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text("Caption", color = Pal.Muted, fontSize = 12.sp)
            Text(r.caption, fontSize = 14.sp)
        }
        if (r.sound.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text("Sound: ${r.sound}", color = Pal.Muted, fontSize = 12.sp)
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { Videos.shareToInstagram(ctx, r) }) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share to Instagram")
            }
            IconButton(onClick = {
                Videos.copyText(ctx, "caption", r.caption)
                Toast.makeText(ctx, "Caption copied", Toast.LENGTH_SHORT).show()
            }) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy caption", tint = Pal.Muted) }
            IconButton(onClick = {
                val ok = Videos.saveToGallery(ctx, r)
                Toast.makeText(
                    ctx,
                    if (ok) "Saved in Movies/InstaOps" else "Could not save (Android 10+ needed)",
                    Toast.LENGTH_SHORT
                ).show()
            }) { Icon(Icons.Default.Save, contentDescription = "Save to gallery", tint = Pal.Muted) }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Pal.Muted)
            }
            IconButton(onClick = {
                file?.delete()
                Repo.deleteReel(r.id)
            }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Pal.Muted) }
        }

        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (acc in 0 until ACCOUNTS) {
                Pill(
                    settings.accountNames[acc],
                    acc in r.posted,
                    { Repo.togglePosted(r.id, acc) },
                    activeColor = Pal.Account[acc]
                )
            }
        }
        if (r.posted.size == ACCOUNTS) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Posted on all 3 accounts: vary it (crop, text, sound) to avoid looking like spam.",
                color = Pal.Orange,
                fontSize = 12.sp
            )
        }
    }
}
