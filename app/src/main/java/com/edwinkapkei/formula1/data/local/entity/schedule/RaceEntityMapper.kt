package com.edwinkapkei.formula1.data.local.entity.schedule

import com.edwinkapkei.formula1.data.model.schedule.Circuit
import com.edwinkapkei.formula1.data.model.schedule.FirstPractice
import com.edwinkapkei.formula1.data.model.schedule.Location
import com.edwinkapkei.formula1.data.model.schedule.Qualifying
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.data.model.schedule.SecondPractice
import com.edwinkapkei.formula1.data.model.schedule.Sprint
import com.edwinkapkei.formula1.data.model.schedule.ThirdPractice

fun Race.toEntity(): RaceEntity {
    return RaceEntity(
        season = season,
        round = round,
        raceName = raceName,
        date = date,
        time = time,
        url = url,
        circuit =
            CircuitEmbedded(
                circuitId = circuit.circuitId,
                circuitName = circuit.circuitName,
                url = circuit.url,
                location =
                    LocationEmbedded(
                        country = circuit.location.country,
                        lat = circuit.location.lat,
                        locality = circuit.location.locality,
                        long = circuit.location.long,
                    ),
            ),
        firstPractice = firstPractice?.let { SessionEmbedded(it.date, it.time) },
        secondPractice = secondPractice?.let { SessionEmbedded(it.date, it.time) },
        thirdPractice = thirdPractice?.let { SessionEmbedded(it.date, it.time) },
        qualifying = qualifying?.let { SessionEmbedded(it.date, it.time) },
        sprint = sprint?.let { SessionEmbedded(it.date, it.time) },
    )
}

fun RaceEntity.toDomain(): Race {
    return Race(
        circuit =
            Circuit(
                circuitId = circuit.circuitId,
                circuitName = circuit.circuitName,
                location =
                    Location(
                        country = circuit.location.country,
                        lat = circuit.location.lat,
                        locality = circuit.location.locality,
                        long = circuit.location.long,
                    ),
                url = circuit.url,
            ),
        date = date,
        firstPractice = firstPractice?.let { FirstPractice(it.date, it.time) },
        qualifying = qualifying?.let { Qualifying(it.date, it.time) },
        raceName = raceName,
        round = round,
        season = season,
        secondPractice = secondPractice?.let { SecondPractice(it.date, it.time) },
        sprint = sprint?.let { Sprint(it.date, it.time) },
        thirdPractice = thirdPractice?.let { ThirdPractice(it.date, it.time) },
        time = time,
        url = url,
    )
}
