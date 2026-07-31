package com.edwinkapkei.formula1.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.edwinkapkei.formula1.data.local.entity.constructor.toDomain
import com.edwinkapkei.formula1.data.local.entity.constructor.toEntity
import com.edwinkapkei.formula1.data.model.constructor.Constructor
import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConstructorDaoTest {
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

    private fun sampleStanding(constructorId: String, position: String) =
        ConstructorStanding(
            constructor = Constructor(constructorId = constructorId, name = "Team"),
            points = "10",
            position = position,
            positionText = position,
        )

    @Test
    fun replaceForSeason_removes_a_constructor_who_no_longer_appears() = runTest {
        val dao = db.constructorDao()
        dao.replaceForSeason(
            "2025",
            listOf(sampleStanding("red_bull", "1"), sampleStanding("rb", "2")).map {
                it.toEntity("2025")
            },
        )

        dao.replaceForSeason(
            "2025",
            listOf(sampleStanding("red_bull", "1")).map { it.toEntity("2025") },
        )

        val stored = dao.getForSeason("2025")
        assertThat(stored.map { it.constructorId }).containsExactly("red_bull")
    }

    @Test
    fun getForSeason_roundtrips_through_entity_mapping() = runTest {
        val dao = db.constructorDao()
        val standing = sampleStanding("mclaren", "1")
        dao.replaceForSeason("2025", listOf(standing.toEntity("2025")))

        val stored = dao.getForSeason("2025").map { it.toDomain() }

        assertThat(stored).containsExactly(standing)
    }
}
