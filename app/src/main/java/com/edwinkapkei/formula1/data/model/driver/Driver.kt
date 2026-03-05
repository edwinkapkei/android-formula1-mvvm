package com.edwinkapkei.formula1.data.model.driver

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Driver(
    @SerialName("driverId")
    val driverId: String,
    @SerialName("familyName")
    val familyName: String,
    @SerialName("givenName")
    val givenName: String
)
