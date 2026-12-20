package de.routini.domain

import de.routini.data.Routine
import de.routini.data.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDate

class RoutineLogicTest {

    private val monday = LocalDate.of(2026, 12, 21)
    private val sunday = LocalDate.of(2026, 12, 20)
    private val saturday = LocalDate.of(2026, 12, 26)

    private fun tasks(vararg ids: String) = ids.map { Task(it, 0, listOf(0)) }
    private val school = Routine("schule", 1, setOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY), 2, tasks("a", "b", "c"))
    private val weekend = Routine("wochenende", 3, setOf(SATURDAY, SUNDAY), 4, tasks("x", "y"))
    private val all = listOf(school, weekend)

    // --- Abhaken ---

    @Test
    fun `toggle hakt ab und wieder auf`() {
        val start = StoredState(monday)
        val once = RoutineLogic.toggle(start, "schule", "a", monday)
        assertEquals(setOf("a"), once.doneIds["schule"])
        val twice = RoutineLogic.toggle(once, "schule", "a", monday)
        assertEquals(emptySet<String>(), twice.doneIds["schule"])
    }

    @Test
    fun `toggle laesst andere Aufgaben und Routinen unveraendert`() {
        val state = StoredState(monday, mapOf("schule" to setOf("a", "b"), "wochenende" to setOf("x")))
        val result = RoutineLogic.toggle(state, "schule", "c", monday)
        assertEquals(setOf("a", "b", "c"), result.doneIds["schule"])
        assertEquals(setOf("x"), result.doneIds["wochenende"])
    }

    // --- Fortschritt ---

    @Test
    fun `fortschritt zaehlt erledigte Aufgaben`() {
        val p = RoutineLogic.progress(setOf("a", "c"), school)
        assertEquals(Progress(2, 3), p)
        assertEquals(2f / 3f, p.fraction, 0.0001f)
        assertFalse(p.allDone)
    }

    @Test
    fun `alle erledigt`() {
        val p = RoutineLogic.progress(setOf("a", "b", "c"), school)
        assertTrue(p.allDone)
        assertEquals(1f, p.fraction, 0f)
    }

    @Test
    fun `fortschritt ignoriert unbekannte IDs`() {
        assertEquals(Progress(1, 3), RoutineLogic.progress(setOf("a", "geloescht", "x"), school))
    }

    @Test
    fun `leere Routine ist nie fertig`() {
        val p = RoutineLogic.progress(emptySet(), school.copy(tasks = emptyList()))
        assertEquals(0f, p.fraction, 0f)
        assertFalse(p.allDone)
    }

    // --- Tageswechsel ---

    @Test
    fun `gleicher Tag behaelt alles`() {
        val state = StoredState(monday, mapOf("schule" to setOf("a")), "wochenende", "Lena")
        assertSame(state, RoutineLogic.resetIfNewDay(state, monday))
    }

    @Test
    fun `neuer Tag setzt Haekchen und Routinenwahl zurueck, Name bleibt`() {
        val state = StoredState(sunday, mapOf("schule" to setOf("a"), "wochenende" to setOf("x")), "schule", "Lena")
        assertEquals(StoredState(monday, emptyMap(), null, "Lena"), RoutineLogic.resetIfNewDay(state, monday))
    }

    @Test
    fun `erster Start ohne Datum setzt heutiges Datum`() {
        assertEquals(StoredState(monday), RoutineLogic.resetIfNewDay(StoredState(), monday))
    }

    @Test
    fun `Uhr zurueckgestellt zaehlt ebenfalls als anderer Tag`() {
        val state = StoredState(monday, mapOf("schule" to setOf("a")))
        assertTrue(RoutineLogic.resetIfNewDay(state, sunday).doneIds.isEmpty())
    }

    @Test
    fun `toggle an neuem Tag setzt erst zurueck und hakt dann ab`() {
        val state = StoredState(sunday, mapOf("schule" to setOf("a", "b")))
        assertEquals(
            StoredState(monday, mapOf("schule" to setOf("a"))),
            RoutineLogic.toggle(state, "schule", "a", monday),
        )
    }

    // --- Neu starten ---

    @Test
    fun `neu starten leert nur die angegebene Routine`() {
        val state = StoredState(monday, mapOf("schule" to setOf("a"), "wochenende" to setOf("x")), "schule", "Lena")
        assertEquals(
            StoredState(monday, mapOf("wochenende" to setOf("x")), "schule", "Lena"),
            RoutineLogic.restart(state, "schule", monday),
        )
    }

    // --- Routinenwahl ---

    @Test
    fun `Routine nach Wochentag`() {
        assertEquals(school, RoutineLogic.routineFor(monday, all))
        assertEquals(school, RoutineLogic.routineFor(monday.with(FRIDAY), all))
        assertEquals(weekend, RoutineLogic.routineFor(saturday, all))
        assertEquals(weekend, RoutineLogic.routineFor(sunday, all))
    }

    @Test
    fun `ohne passende Routine wird die erste genommen`() {
        assertEquals(school, RoutineLogic.routineFor(sunday, listOf(school)))
    }

    @Test
    fun `von Hand gewaehlte Routine gilt fuer heute`() {
        val state = RoutineLogic.selectRoutine(StoredState(monday), "wochenende", monday)
        assertEquals(weekend, RoutineLogic.activeRoutine(state, all, monday))
    }

    @Test
    fun `von Hand gewaehlte Routine gilt am naechsten Tag nicht mehr`() {
        val state = RoutineLogic.selectRoutine(StoredState(sunday), "schule", sunday)
        assertEquals(school, RoutineLogic.activeRoutine(state, all, sunday))
        assertEquals(weekend, RoutineLogic.activeRoutine(state, all, saturday))
    }

    @Test
    fun `gewaehlte Routine, die es nicht mehr gibt, faellt auf Wochentag zurueck`() {
        val state = StoredState(monday, selectedRoutineId = "geloescht")
        assertEquals(school, RoutineLogic.activeRoutine(state, all, monday))
    }

    @Test
    fun `Routinenwahl an neuem Tag verwirft alte Haekchen`() {
        val state = StoredState(sunday, mapOf("wochenende" to setOf("x")))
        val result = RoutineLogic.selectRoutine(state, "wochenende", monday)
        assertEquals(monday, result.date)
        assertTrue(result.doneIds.isEmpty())
        assertEquals("wochenende", result.selectedRoutineId)
    }

    // --- Name ---

    @Test
    fun `Name wird bereinigt und gekuerzt`() {
        assertEquals("Lena Marie", RoutineLogic.setName(StoredState(), "  Lena \n  Marie ").personName)
        assertEquals("", RoutineLogic.setName(StoredState(personName = "Lena"), "   ").personName)
        assertEquals(RoutineLogic.MAX_NAME_LENGTH, RoutineLogic.cleanName("x".repeat(50)).length)
    }

    @Test
    fun `Name aendert Haekchen nicht`() {
        val state = StoredState(monday, mapOf("schule" to setOf("a")))
        val result = RoutineLogic.setName(state, "Lena")
        assertEquals(state.doneIds, result.doneIds)
        assertEquals(monday, result.date)
        assertNull(result.selectedRoutineId)
    }
}
