package com.example.shalatku

import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
object Tracker

@Serializable
object Tasbih

@Serializable
object LogRoute   // direname supaya tidak bentrok dengan android.util.Log

@Serializable
data class PrayerDetail(val name: String)