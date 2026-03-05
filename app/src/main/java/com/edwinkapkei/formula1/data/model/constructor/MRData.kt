package com.edwinkapkei.formula1.data.model.constructor

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MRData(
    @SerialName("StandingsTable")
    val standingsTable: StandingsTable
)
