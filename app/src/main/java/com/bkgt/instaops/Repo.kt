package com.bkgt.instaops

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

object Repo {
    private lateinit var prefs: SharedPreferences
    private var ready = false

    val settings = MutableStateFlow(Settings())
    val reels = MutableStateFlow<List<Reel>>(emptyList())
    val stats = MutableStateFlow<List<StatEntry>>(emptyList())
    val checks = MutableStateFlow<Map<String, Int>>(emptyMap())
    val breakEnd = MutableStateFlow(0L)

    @Synchronized
    fun init(ctx: Context) {
        if (ready) return
        prefs = ctx.applicationContext.getSharedPreferences("instaops", Context.MODE_PRIVATE)
        settings.value = loadSettings()
        reels.value = loadReels()
        stats.value = loadStats()
        checks.value = loadChecks()
        breakEnd.value = prefs.getLong("break_end", 0L)
        ready = true
    }

    // ------------------------------------------------------------ settings

    fun updateSettings(f: (Settings) -> Settings) {
        settings.update(f)
        prefs.edit().putString("settings", settings.value.toJson().toString()).apply()
    }

    // ------------------------------------------------------------ reels

    fun addReel(title: String, notes: String, file: String = "") {
        val r = Reel(newId(), title, notes, emptySet(), System.currentTimeMillis(), file = file)
        reels.update { listOf(r) + it }
        saveReels()
    }

    fun editReel(id: String, title: String, caption: String, sound: String, notes: String) {
        reels.update { list ->
            list.map {
                if (it.id == id) it.copy(title = title, caption = caption, sound = sound, notes = notes) else it
            }
        }
        saveReels()
    }

    /** First launch: copies the bundled videos to private storage and creates their library entries. */
    @Synchronized
    fun seed(ctx: Context) {
        init(ctx)
        if (prefs.getBoolean("seeded_v1", false)) return
        try {
            val raw = ctx.assets.open("seed.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val dir = Videos.dir(ctx)
            val list = ArrayList<Reel>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val file = o.getString("file")
                ctx.assets.open("videos/$file").use { input ->
                    java.io.File(dir, file).outputStream().use { out -> input.copyTo(out) }
                }
                list.add(
                    Reel(
                        id = newId(),
                        title = o.getString("title"),
                        notes = o.optString("note", ""),
                        posted = emptySet(),
                        createdAt = System.currentTimeMillis() - i,
                        file = file,
                        caption = o.optString("caption", ""),
                        sound = o.optString("sound", ""),
                        pickAccount = o.optInt("account", -1),
                        pickSlot = o.optString("slot", ""),
                        score = o.optInt("score", 0),
                    )
                )
            }
            reels.update { list + it }
            saveReels()
            prefs.edit().putBoolean("seeded_v1", true).apply()
        } catch (e: Exception) {
            // leave unseeded: will retry on next launch
        }
    }

    fun togglePosted(id: String, acc: Int) {
        reels.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(posted = if (acc in it.posted) it.posted - acc else it.posted + acc)
                } else it
            }
        }
        saveReels()
    }

    fun deleteReel(id: String) {
        reels.update { l -> l.filter { it.id != id } }
        saveReels()
    }

    // ------------------------------------------------------------ stats

    fun addStat(date: String, account: Int, followers: Int, clicks: Int, slot: Int) {
        val e = StatEntry(newId(), date, account, followers, clicks, slot, System.currentTimeMillis())
        stats.update { it + e }
        saveStats()
    }

    fun deleteStat(id: String) {
        stats.update { l -> l.filter { it.id != id } }
        saveStats()
    }

    // ------------------------------------------------------------ checklist

    fun toggleCheck(date: LocalDate, slot: Int, acc: Int, bit: Int) {
        val k = Plan.key(date, slot, acc)
        checks.update { m ->
            val cur = m[k] ?: 0
            m + (k to (cur xor (1 shl bit)))
        }
        val o = JSONObject()
        checks.value.forEach { (k2, v) -> o.put(k2, v) }
        prefs.edit().putString("checks", o.toString()).apply()
    }

    fun setBreakEnd(v: Long) {
        breakEnd.value = v
        prefs.edit().putLong("break_end", v).apply()
    }

    // ------------------------------------------------------------ persistence

    private fun saveReels() {
        val arr = JSONArray()
        reels.value.forEach { r ->
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("title", r.title)
                    .put("notes", r.notes)
                    .put("posted", JSONArray(r.posted.toList()))
                    .put("createdAt", r.createdAt)
                    .put("file", r.file)
                    .put("caption", r.caption)
                    .put("sound", r.sound)
                    .put("pickAccount", r.pickAccount)
                    .put("pickSlot", r.pickSlot)
                    .put("score", r.score)
            )
        }
        prefs.edit().putString("reels", arr.toString()).apply()
    }

    private fun saveStats() {
        val arr = JSONArray()
        stats.value.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("date", e.date)
                    .put("account", e.account)
                    .put("followers", e.followers)
                    .put("clicks", e.clicks)
                    .put("slot", e.slot)
                    .put("ts", e.ts)
            )
        }
        prefs.edit().putString("stats", arr.toString()).apply()
    }

    private fun Settings.toJson(): JSONObject = JSONObject()
        .put("names", JSONArray(accountNames))
        .put("slots", JSONArray(slots))
        .put("rps", reelsPerSlot)
        .put("brk", breakMinutes)
        .put("lead", leadMinutes)
        .put("rem", remindersOn)
        .put("rate", ratePerClick)
        .put("b1", bonus1k)
        .put("b2", bonus10k)
        .put("zone", zone)

    private fun JSONArray.strings(): List<String> = List(length()) { getString(it) }
    private fun JSONArray.ints(): List<Int> = List(length()) { getInt(it) }

    private fun loadSettings(): Settings {
        val raw = prefs.getString("settings", null) ?: return Settings()
        return try {
            val o = JSONObject(raw)
            val d = Settings()
            val names = o.optJSONArray("names")?.strings() ?: d.accountNames
            val slots = o.optJSONArray("slots")?.strings() ?: d.slots
            Settings(
                accountNames = if (names.size == ACCOUNTS) names else d.accountNames,
                slots = if (slots.isNotEmpty()) slots else d.slots,
                reelsPerSlot = o.optInt("rps", d.reelsPerSlot).coerceIn(1, 3),
                breakMinutes = o.optInt("brk", d.breakMinutes).coerceIn(1, 30),
                leadMinutes = o.optInt("lead", d.leadMinutes).coerceIn(0, 60),
                remindersOn = o.optBoolean("rem", d.remindersOn),
                ratePerClick = o.optDouble("rate", d.ratePerClick),
                bonus1k = o.optDouble("b1", d.bonus1k),
                bonus10k = o.optDouble("b2", d.bonus10k),
                zone = o.optString("zone", d.zone),
            )
        } catch (e: Exception) {
            Settings()
        }
    }

    private fun loadReels(): List<Reel> {
        val raw = prefs.getString("reels", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Reel(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    notes = o.optString("notes", ""),
                    posted = o.optJSONArray("posted")?.ints()?.toSet() ?: emptySet(),
                    createdAt = o.optLong("createdAt", 0L),
                    file = o.optString("file", ""),
                    caption = o.optString("caption", ""),
                    sound = o.optString("sound", ""),
                    pickAccount = o.optInt("pickAccount", -1),
                    pickSlot = o.optString("pickSlot", ""),
                    score = o.optInt("score", 0),
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun loadStats(): List<StatEntry> {
        val raw = prefs.getString("stats", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                StatEntry(
                    id = o.getString("id"),
                    date = o.getString("date"),
                    account = o.getInt("account"),
                    followers = o.optInt("followers", -1),
                    clicks = o.optInt("clicks", 0),
                    slot = o.optInt("slot", -1),
                    ts = o.optLong("ts", 0L),
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun loadChecks(): Map<String, Int> {
        val raw = prefs.getString("checks", null) ?: return emptyMap()
        return try {
            val o = JSONObject(raw)
            val cutoff = LocalDate.now().minusDays(60).toString()
            val out = HashMap<String, Int>()
            o.keys().forEach { k ->
                if (k.substringBefore('|') >= cutoff) out[k] = o.getInt(k)
            }
            out
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
