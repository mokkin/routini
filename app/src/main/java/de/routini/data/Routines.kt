package de.routini.data

import androidx.annotation.StringRes
import de.routini.R
import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY

/**
 * Eine Aufgabe.
 *
 * @param id     stabiler Schlüssel (nur a–z, 0–9, _), eindeutig innerhalb der Routine.
 * @param text   Text aus res/values/strings.xml
 * @param images ein oder mehrere Piktogramme (R.drawable.…) aus res/drawable-nodpi
 */
data class Task(
    val id: String,
    @param:StringRes val text: Int,
    val images: List<Int>,
)

/**
 * Eine Routine, z. B. „Schultag“.
 *
 * @param id       stabiler Schlüssel (nur a–z, 0–9, _), eindeutig.
 * @param title    Name der Routine (strings.xml), erscheint im Umschalter.
 * @param days     Wochentage, an denen die Routine automatisch gewählt wird.
 * @param doneText Satz auf dem Abschluss-Bildschirm.
 * @param tasks    Aufgaben in Anzeigereihenfolge.
 */
data class Routine(
    val id: String,
    @param:StringRes val title: Int,
    val days: Set<DayOfWeek>,
    @param:StringRes val doneText: Int,
    val tasks: List<Task>,
)

private val schoolDayTasks: List<Task> = listOf(
    Task("wecker", R.string.task_wecker, listOf(R.drawable.ic_task_wecker)),
    Task("rollo", R.string.task_rollo, listOf(R.drawable.ic_task_rollo)),
    Task("kleidung", R.string.task_kleidung, listOf(R.drawable.ic_task_kleidung)),
    Task("klo", R.string.task_klo, listOf(R.drawable.ic_task_klo)),
    Task("gesicht_waschen", R.string.task_gesicht_waschen, listOf(R.drawable.ic_task_gesicht_waschen)),
    Task("haende_waschen", R.string.task_haende_waschen, listOf(R.drawable.ic_task_haende_waschen)),
    Task("koerper_waschen", R.string.task_koerper_waschen, listOf(R.drawable.ic_task_koerper_waschen)),
    Task("tisch_decken", R.string.task_tisch_decken, listOf(R.drawable.ic_task_tisch_decken)),
    Task("essen_auf_tisch", R.string.task_essen_auf_tisch, listOf(R.drawable.ic_task_essen_auf_tisch)),
    Task("fruehstuecken", R.string.task_fruehstuecken, listOf(R.drawable.ic_task_fruehstuecken)),
    Task("brotdose", R.string.task_brotdose, listOf(R.drawable.ic_task_brotdose)),
    Task("wasserflasche", R.string.task_wasserflasche, listOf(R.drawable.ic_task_wasserflasche)),
    Task("angebotsplan", R.string.task_angebotsplan, listOf(R.drawable.ic_task_angebotsplan)),
    Task("zaehne_putzen", R.string.task_zaehne_putzen, listOf(R.drawable.ic_task_zaehne_putzen)),
    Task(
        "haende_gesicht_waschen",
        R.string.task_haende_gesicht_waschen,
        listOf(R.drawable.ic_task_haende_waschen, R.drawable.ic_task_gesicht_waschen),
    ),
    Task("schuhe", R.string.task_schuhe, listOf(R.drawable.ic_task_schuhe)),
    Task("jacke", R.string.task_jacke, listOf(R.drawable.ic_task_jacke)),
)

/**
 * Alle Routinen. Die App wählt automatisch die erste Routine, deren [Routine.days] den heutigen
 * Wochentag enthält; gibt es keine, die erste Routine der Liste. Ab zwei Routinen erscheint oben
 * ein Umschalter (z. B. für Ferien).
 *
 * Neue Routine: weiteren Eintrag anlegen, z. B.
 * Routine("wochenende", R.string.routine_wochenende, setOf(SATURDAY, SUNDAY), R.string.done_text_wochenende, listOf(…))
 */
val routines: List<Routine> = listOf(
    Routine(
        id = "schultag",
        title = R.string.routine_schultag,
        days = setOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY),
        doneText = R.string.done_text_schultag,
        tasks = schoolDayTasks,
    ),
)
