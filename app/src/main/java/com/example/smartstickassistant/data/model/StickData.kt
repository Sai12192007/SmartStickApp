package com.example.smartstickassistant.data.model

import kotlinx.serialization.Serializable

@Serializable
data class StickData(
    val `object`: String,
    val distance: String
)
