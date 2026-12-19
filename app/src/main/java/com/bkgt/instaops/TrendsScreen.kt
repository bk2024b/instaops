package com.bkgt.instaops

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TrendsScreen() {
    val ctx = LocalContext.current

    fun copy(text: String) {
        Videos.copyText(ctx, "trend", text)
        Toast.makeText(ctx, "Copied", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle("Trends (US)")
            Text(
                "Snapshot from ${TrendsData.AS_OF}. Trends last about 2-3 weeks: in Instagram's audio picker, " +
                    "look for the small up-arrow next to a sound to confirm it is still rising.",
                color = Pal.Muted, fontSize = 13.sp
            )
        }

        item { SectionLabel("Sounds to search") }
        items(TrendsData.sounds) { t ->
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t.title, fontWeight = FontWeight.SemiBold)
                        Text(t.detail, color = Pal.Muted, fontSize = 13.sp)
                    }
                    IconButton(onClick = { copy(t.copy) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy search text", tint = Pal.Muted)
                    }
                }
            }
        }

        item { SectionLabel("Formats going around") }
        items(TrendsData.formats) { t ->
            AppCard {
                Text(t.title, fontWeight = FontWeight.SemiBold)
                Text(t.detail, color = Pal.Muted, fontSize = 13.sp)
            }
        }

        item { SectionLabel("Dates to plan around (US, UK, Canada)") }
        items(TrendsData.moments) { t ->
            AppCard {
                Text(t.title, fontWeight = FontWeight.SemiBold)
                Text(t.detail, color = Pal.Muted, fontSize = 13.sp)
            }
        }

        item { SectionLabel("Captions") }
        item {
            AppCard {
                Text(TrendsData.captionFormats.title, fontWeight = FontWeight.SemiBold)
                Text(TrendsData.captionFormats.detail, color = Pal.Muted, fontSize = 13.sp)
            }
        }
        items(TrendsData.captions) { c ->
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(c, modifier = Modifier.weight(1f), fontSize = 14.sp)
                    IconButton(onClick = { copy(c) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy caption", tint = Pal.Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp)
    )
}
