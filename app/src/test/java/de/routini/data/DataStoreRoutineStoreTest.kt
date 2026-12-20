package de.routini.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import de.routini.domain.StoredState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalDate

class DataStoreRoutineStoreTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun `Zustand wird gespeichert und wieder gelesen`() = runTest {
        val file = tmp.newFolder().resolve("routini.preferences_pb")
        val store = DataStoreRoutineStore(PreferenceDataStoreFactory.create(scope = backgroundScope) { file })
        assertEquals(StoredState(), store.state.first())

        val day = LocalDate.of(2026, 12, 21)
        val full = StoredState(
            date = day,
            doneIds = mapOf("schultag" to setOf("wecker", "rollo"), "wochenende" to setOf("jacke")),
            selectedRoutineId = "wochenende",
            personName = "Lena",
        )
        store.update { full }
        assertEquals(full, store.state.first())

        store.update { it.copy(doneIds = it.doneIds - "wochenende", selectedRoutineId = null) }
        assertEquals(
            StoredState(day, mapOf("schultag" to setOf("wecker", "rollo")), null, "Lena"),
            store.state.first(),
        )
    }
}
