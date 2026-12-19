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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private data class Computed(
    val followers: Int?,
    val delta: Int,
    val clicks: Int,
    val bestSlot: Int?,
)

private fun compute(entries: List<StatEntry>, acc: Int, periodDays: Int, today: LocalDate): Computed {
    val all = entries.filter { it.account == acc }
    val from = if (periodDays > 0) today.minusDays(periodDays.toLong() - 1) else LocalDate.MIN
    val inPeriod = all.filter { LocalDate.parse(it.date) >= from }
    val withF = all.filter { it.followers >= 0 }
        .sortedWith(compareBy<StatEntry>({ it.date }, { it.ts }))
    val latest = withF.lastOrNull()?.followers
    val firstInPeriod = withF.firstOrNull { LocalDate.parse(it.date) >= from }?.followers
    val delta = if (latest != null && firstInPeriod != null) latest - firstInPeriod else 0
    val clicks = inPeriod.sumOf { it.clicks }
    val best = inPeriod.filter { it.slot >= 0 }
        .groupBy { it.slot }
        .mapValues { e -> e.value.sumOf { it.clicks } }
        .maxByOrNull { it.value }
        ?.takeIf { it.value > 0 }
        ?.key
    return Computed(latest, delta, clicks, best)
}

private fun money(v: Double): String = String.format("$%.2f", v)

@Composable
fun StatsScreen() {
    val entries by Repo.stats.collectAsState()
    val settings by Repo.settings.collectAsState()
    var period by remember { mutableIntStateOf(7) }
    var showAdd by remember { mutableStateOf(false) }
    val today = LocalDate.now(Plan.zone(settings))

    val computed = (0 until ACCOUNTS).map { compute(entries, it, period, today) }
    val clicksTotal = computed.sumOf { it.clicks }
    val clickEarn = clicksTotal * settings.ratePerClick
    val bonuses = computed.sumOf { c ->
        val f = c.followers ?: 0
        (if (f >= 1000) settings.bonus1k else 0.0) + (if (f >= 10000) settings.bonus10k else 0.0)
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { ScreenTitle("Stats") }

            item {
                AppCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("7 days", period == 7, { period = 7 })
                        Pill("30 days", period == 30, { period = 30 })
                        Pill("All", period == 0, { period = 0 })
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("$clicksTotal link clicks", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Clicks: ${money(clickEarn)}   ·   Milestone bonuses: ${money(bonuses)}", color = Pal.Muted, fontSize = 13.sp)
                    Text(
                        "Estimated total: ${money(clickEarn + bonuses)}",
                        color = Pal.Green,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (settings.ratePerClick == 0.0) {
                        Text("Set your price per click in More > Settings.", color = Pal.Orange, fontSize = 12.sp)
                    }
                }
            }

            items(ACCOUNTS) { acc ->
                val c = computed[acc]
                val f = c.followers
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.clip(CircleShape).background(Pal.Account[acc]).padding(6.dp))
                        Spacer(Modifier.padding(start = 8.dp))
                        Text(settings.accountNames[acc], fontWeight = FontWeight.SemiBold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                        Text(
                            if (f != null) String.format("%,d", f) else "—",
                            fontWeight = FontWeight.Bold, fontSize = 20.sp
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    val d = c.delta
                    Text(
                        "Followers ${if (d >= 0) "+" else ""}$d  ·  ${c.clicks} clicks" +
                            (c.bestSlot?.let { "  ·  best slot ${settings.slots.getOrElse(it) { "?" }}" } ?: ""),
                        color = Pal.Muted, fontSize = 13.sp
                    )
                    if (f != null) {
                        val target = if (f < 1000) 1000 else 10000
                        val bonus = if (f < 1000) settings.bonus1k else settings.bonus10k
                        Spacer(Modifier.height(10.dp))
                        if (f >= 10000) {
                            Text("All milestones reached 🎉", color = Pal.Green, fontSize = 13.sp)
                        } else {
                            LinearProgressIndicator(
                                progress = { (f.toFloat() / target).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                color = Pal.Account[acc],
                                trackColor = Pal.Bg
                            )
                            Text(
                                "${target - f} followers to ${String.format("%,d", target)} (bonus ${money(bonus)})",
                                color = Pal.Muted, fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item { Text("Recent entries", color = Pal.Muted, fontSize = 13.sp) }

            val recent = entries.sortedWith(compareByDescending<StatEntry> { it.date }.thenByDescending { it.ts }).take(15)
            if (recent.isEmpty()) {
                item { Text("Nothing logged yet. Tap Log stats after each session.", color = Pal.Muted) }
            }
            items(recent.size) { i ->
                val e = recent[i]
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${e.date} · ${settings.accountNames[e.account.coerceIn(0, ACCOUNTS - 1)]}", fontWeight = FontWeight.Medium)
                            Text(
                                (if (e.followers >= 0) "${e.followers} followers · " else "") +
                                    "${e.clicks} clicks · " +
                                    (if (e.slot >= 0) "slot ${settings.slots.getOrElse(e.slot) { "?" }}" else "whole day"),
                                color = Pal.Muted, fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { Repo.deleteStat(e.id) }) {
                            Icon(Icons.Default.Close, contentDescription = "Delete", tint = Pal.Muted)
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAdd = true },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Log stats", fontWeight = FontWeight.SemiBold) },
            containerColor = Pal.Accent,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }

    if (showAdd) {
        var acc by remember { mutableIntStateOf(0) }
        var followers by remember { mutableStateOf("") }
        var clicks by remember { mutableStateOf("") }
        var slot by remember { mutableIntStateOf(-1) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = Pal.Card,
            title = { Text("Log stats") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (a in 0 until ACCOUNTS) {
                            Pill(settings.accountNames[a], acc == a, { acc = a }, activeColor = Pal.Account[a])
                        }
                    }
                    OutlinedTextField(
                        value = followers,
                        onValueChange = { followers = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Followers (optional)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = clicks,
                        onValueChange = { clicks = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Link clicks") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Pill("Day", slot == -1, { slot = -1 })
                        Plan.sortedSlots(settings).forEach { i ->
                            Pill(settings.slots[i], slot == i, { slot = i })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    Repo.addStat(
                        today.toString(), acc,
                        followers.toIntOrNull() ?: -1,
                        clicks.toIntOrNull() ?: 0,
                        slot
                    )
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
