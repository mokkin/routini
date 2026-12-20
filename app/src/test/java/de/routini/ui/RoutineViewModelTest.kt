package de.routini.ui

import de.routini.data.Routine
import de.routini.data.RoutineStore
import de.routini.data.Task
import de.routini.domain.StoredState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.LocalDate

private class FakeStore(initial: StoredState = StoredState()) : RoutineStore {
    val flow = MutableStateFlow(initial)
    override val state: Flow<StoredState> = flow
    override suspend fun update(transform: (StoredState) -> StoredState) = flow.update(transform)
}

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineViewModelTest {

    private val monday = LocalDate.of(2026, 12, 21)
    private var today = monday
    private val school = Routine("schule", 1, setOf(MONDAY), 2, listOf(Task("a", 1, listOf(1)), Task("b", 2, listOf(2))))
    private val weekend = Routine("wochenende", 3, setOf(SATURDAY, SUNDAY), 4, listOf(Task("x", 3, listOf(3))))

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.vm(store: FakeStore, routines: List<Routine> = listOf(school, weekend)): RoutineViewModel {
        val vm = RoutineViewModel(store, routines) { today }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        return vm
    }

    @Test
    fun `abhaken aktualisiert Fortschritt und Speicher`() = runTest {
        val store = FakeStore(StoredState(monday))
        val vm = vm(store)

        vm.toggle("a")
        assertEquals(1, vm.uiState.value.progress.done)
        assertEquals(2, vm.uiState.value.progress.total)
        assertEquals(mapOf("schule" to setOf("a")), store.flow.value.doneIds)

        vm.toggle("a")
        assertEquals(0, vm.uiState.value.progress.done)
    }

    @Test
    fun `alle erledigt zeigt Abschluss, Zur Liste blendet ihn aus`() = runTest {
        val vm = vm(FakeStore(StoredState(monday)))

        vm.toggle("a")
        assertFalse(vm.uiState.value.showCelebration)
        vm.toggle("b")
        assertTrue(vm.uiState.value.showCelebration)
        assertEquals(2, vm.uiState.value.routine?.doneText)

        vm.dismissCelebration()
        assertFalse(vm.uiState.value.showCelebration)

        vm.toggle("b")
        vm.toggle("b")
        assertTrue(vm.uiState.value.showCelebration)
    }

    @Test
    fun `beim Start an neuem Tag wird zurueckgesetzt, Name bleibt`() = runTest {
        val store = FakeStore(StoredState(monday, mapOf("schule" to setOf("a", "b")), "wochenende", "Lena"))
        today = monday.plusDays(1) // Dienstag: keine passende Routine → erste
        val vm = vm(store)

        // Schon vor onAppStarted werden alte Häkchen nicht angezeigt.
        assertEquals(0, vm.uiState.value.progress.done)
        assertEquals(school, vm.uiState.value.routine)

        vm.onAppStarted()
        assertEquals(StoredState(today, personName = "Lena"), store.flow.value)
        assertEquals("Lena", vm.uiState.value.personName)
    }

    @Test
    fun `beim Start am selben Tag bleibt alles erhalten`() = runTest {
        val initial = StoredState(monday, mapOf("schule" to setOf("a")))
        val store = FakeStore(initial)
        vm(store).onAppStarted()
        assertEquals(initial, store.flow.value)
    }

    @Test
    fun `App bleibt ueber Mitternacht offen - naechstes Abhaken startet frischen Tag`() = runTest {
        val store = FakeStore(StoredState(monday, mapOf("schule" to setOf("a", "b"))))
        val vm = vm(store)
        assertTrue(vm.uiState.value.showCelebration)

        today = monday.plusDays(1)
        vm.toggle("a")
        assertEquals(StoredState(today, mapOf("schule" to setOf("a"))), store.flow.value)
        assertEquals(1, vm.uiState.value.progress.done)
    }

    @Test
    fun `Routine wird nach Wochentag gewaehlt`() = runTest {
        today = LocalDate.of(2026, 12, 26) // Samstag
        val vm = vm(FakeStore())
        assertEquals(weekend, vm.uiState.value.routine)
        assertEquals(listOf(school, weekend), vm.uiState.value.routines)
    }

    @Test
    fun `umschalten zeigt andere Routine mit eigenen Haekchen`() = runTest {
        val store = FakeStore(StoredState(monday))
        val vm = vm(store)
        vm.toggle("a")

        vm.selectRoutine("wochenende")
        assertEquals(weekend, vm.uiState.value.routine)
        assertEquals(0, vm.uiState.value.progress.done)
        vm.toggle("x")
        assertTrue(vm.uiState.value.showCelebration)
        assertEquals(mapOf("schule" to setOf("a"), "wochenende" to setOf("x")), store.flow.value.doneIds)

        vm.selectRoutine("schule")
        assertEquals(1, vm.uiState.value.progress.done)
    }

    @Test
    fun `neu starten entfernt nur Haekchen der aktiven Routine`() = runTest {
        val store = FakeStore(StoredState(monday, mapOf("schule" to setOf("a", "b"), "wochenende" to setOf("x"))))
        val vm = vm(store)

        vm.restart()
        assertEquals(mapOf("wochenende" to setOf("x")), store.flow.value.doneIds)
        assertEquals(0, vm.uiState.value.progress.done)
        assertFalse(vm.uiState.value.showCelebration)
    }

    @Test
    fun `Name wird gespeichert und angezeigt`() = runTest {
        val store = FakeStore(StoredState(monday))
        val vm = vm(store)
        vm.setPersonName("  Lena ")
        assertEquals("Lena", store.flow.value.personName)
        assertEquals("Lena", vm.uiState.value.personName)
    }
}
