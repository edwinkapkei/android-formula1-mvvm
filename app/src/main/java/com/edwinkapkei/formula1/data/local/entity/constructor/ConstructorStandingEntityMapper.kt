package com.edwinkapkei.formula1.data.local.entity.constructor

import com.edwinkapkei.formula1.data.model.constructor.Constructor
import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding

fun ConstructorStanding.toEntity(season: String): ConstructorStandingEntity {
    return ConstructorStandingEntity(
        season = season,
        constructorId = constructor.constructorId,
        name = constructor.name,
        points = points,
        position = position,
        positionText = positionText,
    )
}

fun ConstructorStandingEntity.toDomain(): ConstructorStanding {
    return ConstructorStanding(
        constructor =
            Constructor(
                constructorId = constructorId,
                name = name,
            ),
        points = points,
        position = position,
        positionText = positionText,
    )
}
