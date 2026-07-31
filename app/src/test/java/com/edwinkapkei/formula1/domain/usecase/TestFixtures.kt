package com.edwinkapkei.formula1.domain.usecase

import com.edwinkapkei.formula1.data.model.constructor.Constructor
import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.edwinkapkei.formula1.data.model.constructor.ConstructorsResponse
import com.edwinkapkei.formula1.data.model.constructor.MRData as ConstructorMRData
import com.edwinkapkei.formula1.data.model.constructor.StandingsLists as ConstructorStandingsLists
import com.edwinkapkei.formula1.data.model.constructor.StandingsTable as ConstructorStandingsTable
import com.edwinkapkei.formula1.data.model.driver.Driver
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.data.model.driver.DriversResponse
import com.edwinkapkei.formula1.data.model.driver.MRData as DriverMRData
import com.edwinkapkei.formula1.data.model.driver.StandingsLists as DriverStandingsLists
import com.edwinkapkei.formula1.data.model.driver.StandingsTable as DriverStandingsTable
import com.edwinkapkei.formula1.data.model.schedule.Circuit
import com.edwinkapkei.formula1.data.model.schedule.Location
import com.edwinkapkei.formula1.data.model.schedule.MRData as ScheduleMRData
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.data.model.schedule.RaceTable
import com.edwinkapkei.formula1.data.model.schedule.ScheduleResponse

fun sampleRace(season: String = "2025", round: String = "1") =
    Race(
        circuit =
            Circuit(
                circuitId = "albert_park",
                circuitName = "Albert Park Grand Prix Circuit",
                location =
                    Location(
                        lat = "-37.8497",
                        long = "144.968",
                        locality = "Melbourne",
                        country = "Australia",
                    ),
                url = "https://example.com/circuit",
            ),
        date = "2025-03-16",
        raceName = "Australian Grand Prix",
        round = round,
        season = season,
        time = "05:00:00Z",
        url = "https://example.com/race",
    )

fun sampleScheduleResponse(races: List<Race>) =
    ScheduleResponse(
        mRData =
            ScheduleMRData(
                limit = "30",
                offset = "0",
                raceTable = RaceTable(races = races, season = "2025"),
                series = "f1",
                total = races.size.toString(),
                url = "https://example.com",
                xmlns = "",
            )
    )

fun sampleDriverStanding(driverId: String = "verstappen") =
    DriverStanding(
        driver = Driver(driverId = driverId, familyName = "Verstappen", givenName = "Max"),
        points = "100",
        position = "1",
        positionText = "1",
    )

fun sampleDriversResponse(standings: List<DriverStanding>) =
    DriversResponse(
        mRData =
            DriverMRData(
                standingsTable =
                    DriverStandingsTable(
                        season = "2025",
                        standingsLists =
                            listOf(
                                DriverStandingsLists(
                                    driverStandings = standings,
                                    round = "1",
                                    season = "2025",
                                )
                            ),
                    ),
                driverTable = null,
            )
    )

fun sampleConstructorStanding(constructorId: String = "red_bull") =
    ConstructorStanding(
        constructor = Constructor(constructorId = constructorId, name = "Red Bull"),
        points = "150",
        position = "1",
        positionText = "1",
    )

fun sampleConstructorsResponse(standings: List<ConstructorStanding>) =
    ConstructorsResponse(
        mRData =
            ConstructorMRData(
                standingsTable =
                    ConstructorStandingsTable(
                        season = "2025",
                        standingsLists =
                            listOf(
                                ConstructorStandingsLists(
                                    constructorStandings = standings,
                                    round = "1",
                                    season = "2025",
                                )
                            ),
                    )
            )
    )
