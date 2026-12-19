package com.bkgt.instaops

import java.util.UUID

const val ACCOUNTS = 3

data class Settings(
    val accountNames: List<String> = listOf("Account 1", "Account 2", "Account 3"),
    val slots: List<String> = listOf("15:00", "21:00", "03:00"),
    val reelsPerSlot: Int = 2,
    val breakMinutes: Int = 5,
    val leadMinutes: Int = 10,
    val remindersOn: Boolean = true,
    val ratePerClick: Double = 0.0,
    val bonus1k: Double = 5.0,
    val bonus10k: Double = 10.0,
    val zone: String = "Africa/Porto-Novo",
)

data class Reel(
    val id: String,
    val title: String,
    val notes: String,
    val posted: Set<Int>,
    val createdAt: Long,
    val file: String = "",
    val caption: String = "",
    val sound: String = "",
    val pickAccount: Int = -1,
    val pickSlot: String = "",
    val score: Int = 0,
)

/** slot = -1 means "whole day". */
data class StatEntry(
    val id: String,
    val date: String,
    val account: Int,
    val followers: Int,
    val clicks: Int,
    val slot: Int,
    val ts: Long,
)

fun newId(): String = UUID.randomUUID().toString()
