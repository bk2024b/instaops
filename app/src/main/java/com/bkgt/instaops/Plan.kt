package com.bkgt.instaops

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class Equivalent(val label: String, val text: String)

object Plan {
    private val inFmt = DateTimeFormatter.ofPattern("H:mm")
    private val outFmt = DateTimeFormatter.ofPattern("HH:mm")

    fun zone(s: Settings): ZoneId =
        try {
            ZoneId.of(s.zone.trim())
        } catch (e: Exception) {
            ZoneId.systemDefault()
        }

    fun parseTime(t: String): LocalTime =
        try {
            LocalTime.parse(t.trim(), inFmt)
        } catch (e: Exception) {
            LocalTime.of(15, 0)
        }

    /** Returns "HH:mm" or null when the text is not a valid time. */
    fun normTime(t: String): String? =
        try {
            LocalTime.parse(t.trim(), inFmt).format(outFmt)
        } catch (e: Exception) {
            null
        }

    fun key(date: LocalDate, slot: Int, acc: Int): String = "$date|$slot|$acc"

    /** Slot indices ordered by time of day. */
    fun sortedSlots(s: Settings): List<Int> = s.slots.indices.sortedBy { parseTime(s.slots[it]) }

    /** Account order for a slot: rotates every day and every slot. */
    fun rotation(epochDay: Long, slotIdx: Int): List<Int> {
        val off = ((epochDay + slotIdx) % ACCOUNTS).toInt()
        return List(ACCOUNTS) { (it + off) % ACCOUNTS }
    }

    fun equivalents(s: Settings, date: LocalDate, slotIdx: Int): List<Equivalent> {
        val z = zone(s)
        val at = ZonedDateTime.of(date, parseTime(s.slots[slotIdx]), z)
        val targets = listOf(
            "New York / Toronto" to "America/New_York",
            "Los Angeles" to "America/Los_Angeles",
            "London" to "Europe/London",
        )
        return targets.map { (label, id) ->
            val t = at.withZoneSameInstant(ZoneId.of(id))
            val diff = ChronoUnit.DAYS.between(date, t.toLocalDate())
            val suffix = when {
                diff < 0 -> " (prev day)"
                diff > 0 -> " (next day)"
                else -> ""
            }
            Equivalent(label, outFmt.format(t) + suffix)
        }
    }

    fun nextSlot(s: Settings, now: ZonedDateTime): Pair<Int, ZonedDateTime>? {
        var best: Pair<Int, ZonedDateTime>? = null
        for (d in 0..1) {
            for (i in s.slots.indices) {
                val t = ZonedDateTime.of(
                    now.toLocalDate().plusDays(d.toLong()), parseTime(s.slots[i]), now.zone
                )
                if (t.isAfter(now) && (best == null || t.isBefore(best.second))) best = i to t
            }
        }
        return best
    }

    /** Next reminder = slot time minus lead minutes. Returns (epochMs, slotIdx, slotTime). */
    fun nextReminder(s: Settings, nowMs: Long): Triple<Long, Int, ZonedDateTime>? {
        val z = zone(s)
        val now = Instant.ofEpochMilli(nowMs).atZone(z)
        var best: Triple<Long, Int, ZonedDateTime>? = null
        for (d in 0..2) {
            for (i in s.slots.indices) {
                val slotTime = ZonedDateTime.of(
                    now.toLocalDate().plusDays(d.toLong()), parseTime(s.slots[i]), z
                )
                val at = slotTime.minusMinutes(s.leadMinutes.toLong()).toInstant().toEpochMilli()
                if (at > nowMs && (best == null || at < best.first)) best = Triple(at, i, slotTime)
            }
        }
        return best
    }

    fun doneReels(checks: Map<String, Int>, date: LocalDate, s: Settings): Int {
        val mask = (1 shl s.reelsPerSlot) - 1
        var n = 0
        for (i in s.slots.indices) {
            for (a in 0 until ACCOUNTS) {
                n += Integer.bitCount((checks[key(date, i, a)] ?: 0) and mask)
            }
        }
        return n
    }

    fun fmtDuration(d: Duration): String {
        val total = d.seconds.coerceAtLeast(0L)
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return String.format("%02d:%02d:%02d", h, m, s)
    }
}
