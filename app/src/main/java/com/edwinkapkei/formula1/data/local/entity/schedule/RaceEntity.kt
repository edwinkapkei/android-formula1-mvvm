package com.edwinkapkei.formula1.data.local.entity.schedule

import androidx.room.Embedded
import androidx.room.Entity

@Entity(tableName = "races", primaryKeys = ["season", "round"])
data class RaceEntity(
    val season: String,
    val round: String,
    val raceName: String,
    val date: String,
    val time: String?,
    val url: String,
    @Embedded(prefix = "circuit_")
    val circuit: CircuitEmbedded,
    @Embedded(prefix = "fp1_")
    val firstPractice: SessionEmbedded?,
    @Embedded(prefix = "fp2_")
    val secondPractice: SessionEmbedded?,
    @Embedded(prefix = "fp3_")
    val thirdPractice: SessionEmbedded?,
    @Embedded(prefix = "quali_")
    val qualifying: SessionEmbedded?,
    @Embedded(prefix = "sprint_")
    val sprint: SessionEmbedded?
)

data class CircuitEmbedded(
    val circuitId: String,
    val circuitName: String,
    val url: String,
    @Embedded(prefix = "location_")
    val location: LocationEmbedded
)

data class LocationEmbedded(
    val country: String,
    val lat: String,
    val locality: String,
    val long: String
)

data class SessionEmbedded(
    val date: String,
    val time: String
)
