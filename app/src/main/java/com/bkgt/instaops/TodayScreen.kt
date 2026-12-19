package com.bkgt.instaops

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen() {
    val ctx = LocalContext.current
    val settings by Repo.settings.collectAsState()
    val checks by Repo.checks.collectAsState()
    val breakEnd by Repo.breakEnd.collectAsState()
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(1000L)
            value = System.currentTimeMillis()
        }
    }

    val zone = Plan.zone(settings)
    val zNow = Instant.ofEpochMilli(now).atZone(zone)
    val today = zNow.toLocalDate()
    val order = Plan.sortedSlots(settings)
    val total = ACCOUNTS * order.size * settings.reelsPerSlot
    val done = Plan.doneReels(checks, today, settings)
    val next = Plan.nextSlot(settings, zNow)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AppCard {
                Text(
                    today.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ENGLISH)),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text("$done / $total reels posted today", color = Pal.Muted)
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done.toFloat() / total },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = Pal.Green,
                    trackColor = Pal.Bg
                )
                if (next != null) {
                    Spacer(Modifier.height(12.dp))
                    val left = Duration.between(zNow, next.second)
                    Text(
                        "Next slot ${settings.slots[next.first]} in ${Plan.fmtDuration(left)}",
                        color = Pal.Accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            AppCard {
                if (breakEnd > now) {
                    val left = Duration.ofMillis(breakEnd - now)
                    Text("Break in progress", color = Pal.Muted)
                    Text(
                        Plan.fmtDuration(left).removePrefix("00:"),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Log out, then wait. You'll get an alert when it's over.", color = Pal.Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = { Scheduler.cancelBreak(ctx) }) { Text("Cancel break") }
                } else {
                    Text("Between two accounts", color = Pal.Muted)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { Scheduler.startBreak(ctx) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Start ${settings.breakMinutes}-min break")
                    }
                }
            }
        }

        items(order, key = { it }) { slotIdx ->
            SlotCard(slotIdx, settings, checks, today)
        }
    }
}

@Composable
private fun SlotCard(slotIdx: Int, settings: Settings, checks: Map<String, Int>, today: LocalDate) {
    val rot = Plan.rotation(today.toEpochDay(), slotIdx)
    val eqs = Plan.equivalents(settings, today, slotIdx)
    val rps = settings.reelsPerSlot
    val mask = (1 shl rps) - 1
    val outBit = 4

    val slotDone = rot.all { acc ->
        val m = checks[Plan.key(today, slotIdx, acc)] ?: 0
        (m and mask) == mask && (m and (1 shl outBit)) != 0
    }

    AppCard {
        Row(verticalAlignment = Alignment.Top) {
            Column {
                Text(settings.slots[slotIdx], fontSize = 28.sp, fontWeight = FontWeight.Bold)
                if (slotDone) Text("Done ✓", color = Pal.Green, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                eqs.forEach { Text("${it.label}  ${it.text}", fontSize = 12.sp, color = Pal.Muted) }
            }
        }
        Spacer(Modifier.height(10.dp))
        rot.forEachIndexed { pos, acc ->
            val m = checks[Plan.key(today, slotIdx, acc)] ?: 0
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(26.dp).clip(CircleShape).background(Pal.Account[acc]),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${pos + 1}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    settings.accountNames[acc],
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                for (r in 0 until rps) {
                    Pill(
                        "R${r + 1}",
                        (m and (1 shl r)) != 0,
                        { Repo.toggleCheck(today, slotIdx, acc, r) },
                        modifier = Modifier.padding(start = 6.dp),
                        activeColor = Pal.Green
                    )
                }
                Pill(
                    "Out",
                    (m and (1 shl outBit)) != 0,
                    { Repo.toggleCheck(today, slotIdx, acc, outBit) },
                    modifier = Modifier.padding(start = 6.dp),
                    activeColor = Pal.Orange
                )
            }
        }
    }
}
