package com.edwinkapkei.formula1.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.edwinkapkei.formula1.data.local.entity.driver.toDomain
import com.edwinkapkei.formula1.data.local.entity.driver.toEntity
import com.edwinkapkei.formula1.data.model.driver.Driver
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DriverDaoTest {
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

    private fun sampleStanding(driverId: String, position: String) =
        DriverStanding(
            driver = Driver(driverId = driverId, familyName = "Family", givenName = "Given"),
            points = "10",
            position = position,
            positionText = position,
        )

    @Test
    fun replaceForSeason_removes_a_driver_who_no_longer_appears() = runTest {
        val dao = db.driverDao()
        dao.replaceForSeason(
            "2025",
            listOf(sampleStanding("verstappen", "1"), sampleStanding("perez", "2")).map {
                it.toEntity("2025")
            },
        )

        dao.replaceForSeason(
            "2025",
            listOf(sampleStanding("verstappen", "1")).map { it.toEntity("2025") },
        )

        val stored = dao.getForSeason("2025")
        assertThat(stored.map { it.driverId }).containsExactly("verstappen")
    }

    @Test
    fun getForSeason_is_ordered_by_position() = runTest {
        val dao = db.driverDao()
        dao.replaceForSeason(
            "2025",
            listOf(sampleStanding("norris", "2"), sampleStanding("verstappen", "1")).map {
                it.toEntity("2025")
            },
        )

        val stored = dao.getForSeason("2025").map { it.toDomain() }

        assertThat(stored.map { it.driver.driverId })
            .containsExactly("verstappen", "norris")
            .inOrder()
    }
}
