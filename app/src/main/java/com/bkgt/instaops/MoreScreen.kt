package com.bkgt.instaops

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.ZoneId

@Composable
fun MoreScreen() {
    val ctx = LocalContext.current
    val s by Repo.settings.collectAsState()

    var names by remember(s) { mutableStateOf(s.accountNames) }
    var slots by remember(s) { mutableStateOf(s.slots) }
    var rps by remember(s) { mutableIntStateOf(s.reelsPerSlot) }
    var brk by remember(s) { mutableIntStateOf(s.breakMinutes) }
    var lead by remember(s) { mutableIntStateOf(s.leadMinutes) }
    var remOn by remember(s) { mutableStateOf(s.remindersOn) }
    var zone by remember(s) { mutableStateOf(s.zone) }
    var rate by remember(s) { mutableStateOf(if (s.ratePerClick == 0.0) "" else s.ratePerClick.toString()) }
    var b1 by remember(s) { mutableStateOf(s.bonus1k.toString()) }
    var b2 by remember(s) { mutableStateOf(s.bonus10k.toString()) }

    var captions by remember { mutableStateOf<List<String>>(emptyList()) }
    var withTags by remember { mutableStateOf(true) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenTitle("More")

        // ---------------------------------------------------------- captions
        AppCard {
            Text("Caption generator (English)", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Text(
                "Makes 3 different captions: use one per account so posts are never identical.",
                color = Pal.Muted, fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Add hashtags", modifier = Modifier.weight(1f))
                Switch(checked = withTags, onCheckedChange = { withTags = it })
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { captions = Captions.generate(ACCOUNTS, withTags) }, modifier = Modifier.fillMaxWidth()) {
                Text("Generate 3 captions")
            }
            captions.forEachIndexed { i, text ->
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(s.accountNames[i], color = Pal.Account[i], fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(text, fontSize = 14.sp)
                    }
                    IconButton(onClick = {
                        val cm = ctx.getSystemService(ClipboardManager::class.java)
                        cm.setPrimaryClip(ClipData.newPlainText("caption", text))
                        Toast.makeText(ctx, "Copied", Toast.LENGTH_SHORT).show()
                    }) { Icon(Icons.Default.ContentCopy, contentDescription = "Copy") }
                }
            }
        }

        // ---------------------------------------------------------- settings
        AppCard {
            Text("Accounts", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            for (i in 0 until ACCOUNTS) {
                OutlinedTextField(
                    value = names[i],
                    onValueChange = { v -> names = names.toMutableList().also { it[i] = v } },
                    label = { Text("Account ${i + 1}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        }

        AppCard {
            Text("Posting slots (24h, ${s.zone})", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            for (i in slots.indices) {
                OutlinedTextField(
                    value = slots[i],
                    onValueChange = { v -> slots = slots.toMutableList().also { it[i] = v } },
                    label = { Text("Slot ${i + 1} (HH:mm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
            OutlinedTextField(
                value = zone,
                onValueChange = { zone = it },
                label = { Text("Time zone") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            Spacer(Modifier.height(4.dp))
            Stepper("Reels per slot, per account", rps, 1, 3) { rps = it }
            Stepper("Break between accounts (min)", brk, 1, 30) { brk = it }
        }

        AppCard {
            Text("Reminders", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Alert before each slot", modifier = Modifier.weight(1f))
                Switch(checked = remOn, onCheckedChange = { remOn = it })
            }
            Stepper("Minutes before", lead, 0, 60) { lead = it }
        }

        AppCard {
            Text("Earnings (estimate)", fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            OutlinedTextField(
                value = rate, onValueChange = { rate = it },
                label = { Text("Price per click (USD)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            OutlinedTextField(
                value = b1, onValueChange = { b1 = it },
                label = { Text("Bonus at 1,000 followers (USD)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            OutlinedTextField(
                value = b2, onValueChange = { b2 = it },
                label = { Text("Bonus at 10,000 followers (USD)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }

        Button(
            modifier = Modifier.fillMaxWidth().height(52.dp),
            onClick = {
                val normSlots = slots.map { Plan.normTime(it) }
                if (normSlots.any { it == null }) {
                    Toast.makeText(ctx, "Slots must look like 15:00 or 03:00", Toast.LENGTH_LONG).show()
                    return@Button
                }
                val zoneOk = try {
                    ZoneId.of(zone.trim()); true
                } catch (e: Exception) {
                    false
                }
                if (!zoneOk) {
                    Toast.makeText(ctx, "Unknown time zone (example: Africa/Porto-Novo)", Toast.LENGTH_LONG).show()
                    return@Button
                }
                Repo.updateSettings {
                    it.copy(
                        accountNames = names.map { n -> n.trim().ifBlank { "Account" } },
                        slots = normSlots.filterNotNull(),
                        reelsPerSlot = rps,
                        breakMinutes = brk,
                        leadMinutes = lead,
                        remindersOn = remOn,
                        zone = zone.trim(),
                        ratePerClick = rate.replace(',', '.').toDoubleOrNull() ?: 0.0,
                        bonus1k = b1.replace(',', '.').toDoubleOrNull() ?: 0.0,
                        bonus10k = b2.replace(',', '.').toDoubleOrNull() ?: 0.0,
                    )
                }
                Scheduler.scheduleNext(ctx)
                Toast.makeText(ctx, "Saved", Toast.LENGTH_SHORT).show()
            }
        ) { Text("Save settings", fontWeight = FontWeight.SemiBold) }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val csv = buildString {
                    append("date,account,followers,clicks,slot\n")
                    Repo.stats.value.forEach { e ->
                        append(e.date).append(',')
                            .append(s.accountNames.getOrElse(e.account) { "?" }.replace(',', ' ')).append(',')
                            .append(if (e.followers >= 0) e.followers.toString() else "").append(',')
                            .append(e.clicks).append(',')
                            .append(if (e.slot >= 0) s.slots.getOrElse(e.slot) { "?" } else "day").append('\n')
                    }
                }
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Insta Ops stats")
                    putExtra(Intent.EXTRA_TEXT, csv)
                }
                ctx.startActivity(Intent.createChooser(send, "Share stats"))
            }
        ) { Text("Share stats as CSV") }

        Spacer(Modifier.height(24.dp))
    }
}
