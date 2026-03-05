package com.edwinkapkei.formula1.data.model.driver

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MRData(
    @SerialName("StandingsTable")
    val standingsTable: StandingsTable? = null,
    @SerialName("DriverTable")
    val driverTable: DriverTable? = null
)
