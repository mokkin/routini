package de.routini.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import de.routini.domain.StoredState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeParseException

interface RoutineStore {
    val state: Flow<StoredState>

    /** Liest, verändert und schreibt den Zustand atomar. */
    suspend fun update(transform: (StoredState) -> StoredState)
}

class DataStoreRoutineStore(private val dataStore: DataStore<Preferences>) : RoutineStore {

    override val state: Flow<StoredState> = dataStore.data.map { it.toState() }

    override suspend fun update(transform: (StoredState) -> StoredState) {
        dataStore.edit { prefs ->
            val new = transform(prefs.toState())
            if (new.date == null) prefs.remove(KEY_DATE) else prefs[KEY_DATE] = new.date.toString()
            prefs[KEY_DONE] = new.doneIds.flatMap { (routine, tasks) -> tasks.map { "$routine$SEP$it" } }.toSet()
            if (new.selectedRoutineId == null) prefs.remove(KEY_SELECTED) else prefs[KEY_SELECTED] = new.selectedRoutineId
            prefs[KEY_NAME] = new.personName
        }
    }

    private fun Preferences.toState() = StoredState(
        date = this[KEY_DATE]?.let { raw ->
            try {
                LocalDate.parse(raw)
            } catch (_: DateTimeParseException) {
                null
            }
        },
        doneIds = this[KEY_DONE].orEmpty()
            .mapNotNull { entry -> entry.split(SEP, limit = 2).takeIf { it.size == 2 } }
            .groupBy({ it[0] }, { it[1] })
            .mapValues { it.value.toSet() },
        selectedRoutineId = this[KEY_SELECTED],
        personName = this[KEY_NAME].orEmpty(),
    )

    private companion object {
        const val SEP = "/"
        val KEY_DATE = stringPreferencesKey("date")
        val KEY_DONE = stringSetPreferencesKey("done") // Einträge "routine/aufgabe"
        val KEY_SELECTED = stringPreferencesKey("selected_routine")
        val KEY_NAME = stringPreferencesKey("person_name")
    }
}
