package com.edwinkapkei.formula1.data.local.entity.constructor

import androidx.room.Entity

@Entity(tableName = "constructor_standings", primaryKeys = ["season", "constructorId"])
data class ConstructorStandingEntity(
    val season: String,
    val constructorId: String,
    val name: String,
    val points: String,
    val position: String,
    val positionText: String,
)
