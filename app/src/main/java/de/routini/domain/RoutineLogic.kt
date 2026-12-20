package de.routini.domain

import de.routini.data.Routine
import java.time.LocalDate

/**
 * Gespeicherter Zustand.
 *
 * @param date              Tag, für den Häkchen und Routinenwahl gelten
 * @param doneIds           erledigte Aufgaben je Routine (Routinen-ID → Aufgaben-IDs)
 * @param selectedRoutineId von Hand gewählte Routine für [date]; null = automatisch nach Wochentag
 * @param personName        Name der Person (bleibt über Tageswechsel erhalten)
 */
data class StoredState(
    val date: LocalDate? = null,
    val doneIds: Map<String, Set<String>> = emptyMap(),
    val selectedRoutineId: String? = null,
    val personName: String = "",
)

data class Progress(val done: Int, val total: Int) {
    val fraction: Float get() = if (total == 0) 0f else done.toFloat() / total
    val allDone: Boolean get() = total > 0 && done == total
}

/** Reine Logik ohne Android-Abhängigkeiten – vollständig per Unit-Test prüfbar. */
object RoutineLogic {

    const val MAX_NAME_LENGTH = 30

    /** Neuer Tag (oder noch nie gespeichert) → Häkchen und Routinenwahl zurücksetzen, Name bleibt. */
    fun resetIfNewDay(state: StoredState, today: LocalDate): StoredState =
        if (state.date == today) {
            state
        } else {
            state.copy(date = today, doneIds = emptyMap(), selectedRoutineId = null)
        }

    /** Routine für einen Tag nach Wochentag; ohne Treffer die erste Routine. */
    fun routineFor(date: LocalDate, routines: List<Routine>): Routine =
        routines.firstOrNull { date.dayOfWeek in it.days } ?: routines.first()

    /** Aktive Routine: von Hand gewählt (falls heute gewählt und noch vorhanden), sonst nach Wochentag. */
    fun activeRoutine(state: StoredState, routines: List<Routine>, today: LocalDate): Routine {
        val current = resetIfNewDay(state, today)
        return current.selectedRoutineId?.let { id -> routines.firstOrNull { it.id == id } }
            ?: routineFor(today, routines)
    }

    fun selectRoutine(state: StoredState, routineId: String, today: LocalDate): StoredState =
        resetIfNewDay(state, today).copy(selectedRoutineId = routineId)

    /** Hakt ab bzw. wieder auf. Ist inzwischen ein neuer Tag, wird vorher zurückgesetzt. */
    fun toggle(state: StoredState, routineId: String, taskId: String, today: LocalDate): StoredState {
        val current = resetIfNewDay(state, today)
        val ids = current.doneIds[routineId].orEmpty()
        val newIds = if (taskId in ids) ids - taskId else ids + taskId
        return current.copy(doneIds = current.doneIds + (routineId to newIds))
    }

    /** „Neu starten“: Häkchen der angegebenen Routine entfernen; Wahl und Name bleiben. */
    fun restart(state: StoredState, routineId: String, today: LocalDate): StoredState {
        val current = resetIfNewDay(state, today)
        return current.copy(doneIds = current.doneIds - routineId)
    }

    fun setName(state: StoredState, name: String): StoredState =
        state.copy(personName = cleanName(name))

    fun cleanName(name: String): String =
        name.replace(Regex("\\s+"), " ").trim().take(MAX_NAME_LENGTH)

    /** Zählt nur IDs, die es in der Routine gibt (alte IDs nach Änderungen zählen nicht). */
    fun progress(doneIds: Set<String>, routine: Routine): Progress =
        Progress(done = routine.tasks.count { it.id in doneIds }, total = routine.tasks.size)
}
