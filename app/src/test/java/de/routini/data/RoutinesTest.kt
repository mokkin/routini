package de.routini.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Prüft die Definition in Routines.kt – schlägt fehl, wenn beim Bearbeiten etwas schiefgeht. */
class RoutinesTest {

    private val idPattern = Regex("[a-z0-9_]+")

    @Test
    fun `mindestens eine Routine, IDs eindeutig und gueltig`() {
        assertTrue(routines.isNotEmpty())
        assertEquals(routines.size, routines.map { it.id }.toSet().size)
        routines.forEach { assertTrue("Ungültige Routinen-ID ${it.id}", idPattern.matches(it.id)) }
    }

    @Test
    fun `jede Routine hat Aufgaben mit eindeutigen, gueltigen IDs und Bildern`() {
        routines.forEach { r ->
            assertTrue("${r.id} hat keine Aufgaben", r.tasks.isNotEmpty())
            assertEquals("Doppelte Aufgaben-ID in ${r.id}", r.tasks.size, r.tasks.map { it.id }.toSet().size)
            r.tasks.forEach { t ->
                assertTrue("Ungültige Aufgaben-ID ${t.id}", idPattern.matches(t.id))
                assertTrue("${t.id} hat kein Bild", t.images.isNotEmpty())
            }
        }
    }

    @Test
    fun `Schultag-Routine entspricht der Checkliste`() {
        val school = routines.single { it.id == "schultag" }
        assertEquals(17, school.tasks.size)
        assertEquals("wecker", school.tasks.first().id)
        assertEquals("jacke", school.tasks.last().id)
        assertEquals(2, school.tasks.single { it.id == "haende_gesicht_waschen" }.images.size)
    }
}
