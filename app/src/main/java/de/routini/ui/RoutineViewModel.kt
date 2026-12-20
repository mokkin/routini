package de.routini.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import de.routini.data.Routine
import de.routini.data.RoutineStore
import de.routini.data.routines
import de.routini.domain.Progress
import de.routini.domain.RoutineLogic
import de.routini.domain.StoredState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RoutineUiState(
    val loaded: Boolean = false,
    val routines: List<Routine> = emptyList(),
    val routine: Routine? = null,
    val doneIds: Set<String> = emptySet(),
    val progress: Progress = Progress(0, 0),
    val personName: String = "",
    val showCelebration: Boolean = false,
)

class RoutineViewModel(
    private val store: RoutineStore,
    private val allRoutines: List<Routine>,
    private val today: () -> LocalDate,
) : ViewModel() {

    init {
        require(allRoutines.isNotEmpty()) { "Mindestens eine Routine nötig" }
    }

    /** „Zur Liste“ auf dem Abschluss-Bildschirm gedrückt (nicht gespeichert). */
    private val celebrationDismissed = MutableStateFlow(false)

    val uiState: StateFlow<RoutineUiState> =
        combine(store.state, celebrationDismissed) { stored, dismissed ->
            val day = today()
            // Häkchen von gestern werden nie angezeigt, auch nicht für einen Augenblick.
            val current = RoutineLogic.resetIfNewDay(stored, day)
            val routine = RoutineLogic.activeRoutine(current, allRoutines, day)
            val done = current.doneIds[routine.id].orEmpty()
            val progress = RoutineLogic.progress(done, routine)
            RoutineUiState(
                loaded = true,
                routines = allRoutines,
                routine = routine,
                doneIds = done,
                progress = progress,
                personName = current.personName,
                showCelebration = progress.allDone && !dismissed,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RoutineUiState())

    /** Beim Öffnen bzw. Zurückkehren in die App: an einem neuen Tag alles zurücksetzen. */
    fun onAppStarted() = edit { RoutineLogic.resetIfNewDay(it, today()) }

    fun toggle(taskId: String) {
        celebrationDismissed.value = false
        edit { RoutineLogic.toggle(it, activeRoutineId(it), taskId, today()) }
    }

    fun selectRoutine(routineId: String) {
        celebrationDismissed.value = false
        edit { RoutineLogic.selectRoutine(it, routineId, today()) }
    }

    fun restart() {
        celebrationDismissed.value = false
        edit { RoutineLogic.restart(it, activeRoutineId(it), today()) }
    }

    fun setPersonName(name: String) = edit { RoutineLogic.setName(it, name) }

    fun dismissCelebration() {
        celebrationDismissed.value = true
    }

    // Die aktive Routine wird aus dem gespeicherten Zustand bestimmt, nicht aus dem
    // (evtl. älteren) UI-Zustand – so wirkt Abhaken immer auf die Routine von heute.
    private fun activeRoutineId(state: StoredState): String =
        RoutineLogic.activeRoutine(state, allRoutines, today()).id

    private fun edit(transform: (StoredState) -> StoredState) {
        viewModelScope.launch { store.update(transform) }
    }

    companion object {
        fun factory(
            store: RoutineStore,
            allRoutines: List<Routine> = routines,
            today: () -> LocalDate = { LocalDate.now() },
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { RoutineViewModel(store, allRoutines, today) }
        }
    }
}
