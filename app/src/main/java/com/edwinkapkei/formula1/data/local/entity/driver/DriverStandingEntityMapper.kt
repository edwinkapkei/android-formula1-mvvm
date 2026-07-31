package com.edwinkapkei.formula1.data.local.entity.driver

import com.edwinkapkei.formula1.data.model.driver.Driver
import com.edwinkapkei.formula1.data.model.driver.DriverStanding

fun DriverStanding.toEntity(season: String): DriverStandingEntity {
    return DriverStandingEntity(
        season = season,
        driverId = driver.driverId,
        familyName = driver.familyName,
        givenName = driver.givenName,
        points = points,
        position = position,
        positionText = positionText,
    )
}

fun DriverStandingEntity.toDomain(): DriverStanding {
    return DriverStanding(
        driver =
            Driver(
                driverId = driverId,
                familyName = familyName,
                givenName = givenName,
            ),
        points = points,
        position = position,
        positionText = positionText,
    )
}
