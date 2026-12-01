package com.example.shalatku

import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
data class PrayerDetail(val name: String)