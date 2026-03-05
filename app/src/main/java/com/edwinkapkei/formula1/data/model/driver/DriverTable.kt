package com.edwinkapkei.formula1.data.model.driver

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DriverTable(
    @SerialName("season")
    val season: String,
    @SerialName("Drivers")
    val drivers: List<Driver>
)
