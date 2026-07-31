package com.edwinkapkei.formula1.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.edwinkapkei.formula1.data.local.entity.schedule.toDomain
import com.edwinkapkei.formula1.data.local.entity.schedule.toEntity
import com.edwinkapkei.formula1.data.model.schedule.Circuit
import com.edwinkapkei.formula1.data.model.schedule.Location
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScheduleDaoTest {
    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        db =
            Room.inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    AppDatabase::class.java,
                )
                .allowMainThreadQueries()
                .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    private fun sampleRace(season: String = "2025", round: String = "1") =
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

    @Test
    fun replaceForSeason_removes_rows_no_longer_present() = runTest {
        val dao = db.scheduleDao()
        dao.replaceForSeason(
            "2025",
            listOf(sampleRace(round = "1"), sampleRace(round = "2")).map { it.toEntity() },
        )

        dao.replaceForSeason("2025", listOf(sampleRace(round = "1")).map { it.toEntity() })

        val stored = dao.getForSeason("2025")
        assertThat(stored.map { it.round }).containsExactly("1")
    }

    @Test
    fun getForSeason_roundtrips_through_entity_mapping() = runTest {
        val dao = db.scheduleDao()
        val race = sampleRace(round = "3")
        dao.replaceForSeason("2025", listOf(race.toEntity()))

        val stored = dao.getForSeason("2025").map { it.toDomain() }

        assertThat(stored).containsExactly(race)
    }

    @Test
    fun getForSeason_only_returns_rows_for_that_season() = runTest {
        val dao = db.scheduleDao()
        dao.replaceForSeason("2024", listOf(sampleRace(season = "2024", round = "1").toEntity()))
        dao.replaceForSeason("2025", listOf(sampleRace(season = "2025", round = "1").toEntity()))

        val stored = dao.getForSeason("2025")

        assertThat(stored.map { it.season }).containsExactly("2025")
    }
}
