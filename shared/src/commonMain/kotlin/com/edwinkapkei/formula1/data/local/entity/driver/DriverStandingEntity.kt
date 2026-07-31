package com.edwinkapkei.formula1.data.local.entity.driver

import androidx.room.Entity

@Entity(tableName = "driver_standings", primaryKeys = ["season", "driverId"])
data class DriverStandingEntity(
    val season: String,
    val driverId: String,
    val familyName: String,
    val givenName: String,
    val points: String,
    val position: String,
    val positionText: String,
)
