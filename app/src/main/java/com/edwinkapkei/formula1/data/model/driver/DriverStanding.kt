package com.edwinkapkei.formula1.data.model.driver

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DriverStanding(
    @SerialName("Driver")
    val driver: Driver,
    @SerialName("points")
    val points: String,
    @SerialName("position")
    val position: String,
    @SerialName("positionText")
    val positionText: String
)
