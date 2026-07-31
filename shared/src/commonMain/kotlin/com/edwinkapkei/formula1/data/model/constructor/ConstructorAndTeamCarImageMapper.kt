package com.edwinkapkei.formula1.data.model.constructor

internal fun List<ConstructorStanding>.toConstructorAndTeamCarImage(
    teamCarPhotos: Map<String, String>
): List<ConstructorAndTeamCarImage> {
    return map { ConstructorAndTeamCarImage(it, teamCarPhotos[it.constructor.constructorId] ?: "") }
}
