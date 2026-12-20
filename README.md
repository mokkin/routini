# Routini

Android-App für Routinen eines Schulkinds: Das Kind hakt seine Aufgaben mit Piktogrammen
selbstständig ab. Die erste Routine „Schultag“ stammt aus `Checkliste_Aufstehen_Schulzeit.odt`
(17 Aufgaben, Montag bis Freitag).

- **Routinen je Wochentag:** Die App wählt automatisch die Routine für heute. Gibt es mehrere,
  kann man oben umschalten (z. B. in den Ferien). Jede Routine hat eigene Häkchen.
- **Name der Person:** über das Zahnrad oben rechts. Angezeigt als „Guten Morgen, Lena!“
  und „Fertig, Lena!“. Leer = kein Name.
- Häkchen und Routinenwahl werden beim ersten Öffnen an einem neuen Tag automatisch
  zurückgesetzt; der Name bleibt. Zusätzlich gibt es „Neu starten“ (mit Rückfrage, nur aktive Routine).
- komplett offline: keine Berechtigungen (auch kein Internet), kein Tracking, keine Werbung, keine Cloud-Sicherung
- helles und dunkles Design, nur Hochformat, Bildschirm bleibt an, solange die App offen ist

## Voraussetzungen

- JDK 17 oder neuer (getestet mit JDK 21)
- Android SDK mit Plattform **API 37.2** (`platforms;android-37.2`) und `platform-tools` (für `adb`).
  Android Studio installiert das automatisch; ohne Android Studio:

  ```bash
  sdkmanager "platforms;android-37.2" "build-tools;37.0.0" "platform-tools"
  ```

- Pfad zum SDK über die Umgebungsvariable `ANDROID_HOME` oder in `local.properties`:

  ```properties
  sdk.dir=/pfad/zum/Android/Sdk
  ```

## Bauen und testen

Kleine, optimierte APK (ca. 1,7 MB) – empfohlen zum Installieren:

```bash
./gradlew assembleRelease
```

→ `app/build/outputs/apk/release/app-release.apk`

Die Release-APK ist mit dem Debug-Schlüssel signiert, damit sie ohne weitere Einrichtung
installierbar ist. Für eine Veröffentlichung (z. B. Play Store) in `app/build.gradle.kts`
einen eigenen Schlüssel eintragen.

Debug-APK (ca. 14 MB, nicht verkleinert, für die Entwicklung):

```bash
./gradlew assembleDebug
```

Unit-Tests:

```bash
./gradlew testDebugUnitTest
```

## Installation per adb

1. Auf dem Gerät die Entwickleroptionen und **USB-Debugging** aktivieren, Gerät per USB verbinden.
2. Prüfen, ob das Gerät erkannt wird:

   ```bash
   adb devices
   ```

3. Installieren (bzw. aktualisieren, `-r` behält die gespeicherten Häkchen und den Namen):

   ```bash
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```

Hinweis: Debug- und Release-APK sind mit demselben Schlüssel signiert und können sich
gegenseitig aktualisieren.

## Routinen und Aufgaben ändern

Alles steht in **einer** Datei: `app/src/main/java/de/routini/data/Routines.kt`.

### Aufgabe

```kotlin
Task("zaehne_putzen", R.string.task_zaehne_putzen, listOf(R.drawable.ic_task_zaehne_putzen)),
```

| Teil | Bedeutung |
|------|-----------|
| `"zaehne_putzen"` | ID, unter der das Häkchen gespeichert wird (nur `a–z`, `0–9`, `_`; eindeutig in der Routine) |
| `R.string.…` | Text aus `app/src/main/res/values/strings.xml` |
| `listOf(R.drawable.…)` | ein oder mehrere Bilder aus `app/src/main/res/drawable-nodpi/` |

- **Reihenfolge ändern:** Zeilen verschieben.
- **Text ändern:** nur den Eintrag in `strings.xml` anpassen.
- **Aufgabe hinzufügen:**
  1. Bild als `app/src/main/res/drawable-nodpi/ic_task_<name>.png` ablegen
     (nur Kleinbuchstaben, Ziffern und `_`; am besten quadratisch, schwarz auf weiß/transparent).
  2. Text in `strings.xml` eintragen: `<string name="task_<name>">…</string>`.
  3. `Task(…)` in der Aufgabenliste ergänzen. Mehrere Bilder: `listOf(R.drawable.a, R.drawable.b)`.
- **Aufgabe entfernen:** Zeile löschen (Text/Bild dürfen liegen bleiben).

### Routine

```kotlin
Routine(
    id = "schultag",
    title = R.string.routine_schultag,          // Name im Umschalter
    days = setOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY),
    doneText = R.string.done_text_schultag,     // Satz auf dem Abschluss-Bildschirm
    tasks = schoolDayTasks,
),
```

**Neue Routine** (z. B. Wochenende):

1. Texte in `strings.xml`: `routine_wochenende` („Wochenende“) und `done_text_wochenende`.
2. In `Routines.kt` eine Aufgabenliste `weekendTasks` anlegen (Aufgaben dürfen dieselben
   Bilder und Texte wie andere Routinen nutzen).
3. Eintrag zur Liste `routines` hinzufügen:

   ```kotlin
   Routine("wochenende", R.string.routine_wochenende, setOf(SATURDAY, SUNDAY),
       R.string.done_text_wochenende, weekendTasks),
   ```

Regeln für die automatische Wahl: Es gilt die **erste** Routine in der Liste, die den heutigen
Wochentag enthält; passt keine, die erste Routine der Liste. Sobald es zwei oder mehr Routinen
gibt, erscheint oben der Umschalter. Eine von Hand gewählte Routine gilt bis zum nächsten Tag.

Der Test `RoutinesTest` prüft beim Bauen, ob IDs eindeutig und gültig sind und jede Aufgabe ein
Bild hat. Ändert sich die Schultag-Liste, muss `Schultag-Routine entspricht der Checkliste`
angepasst werden.

## Projektaufbau

```
app/src/main/java/de/routini/
├── MainActivity.kt              einzige Activity (Bildschirm an, Edge-to-Edge)
├── data/Routines.kt             Routinen und Aufgaben
├── data/RoutineStore.kt         Speicherung mit Jetpack DataStore
├── domain/RoutineLogic.kt       Abhaken, Fortschritt, Tageswechsel, Routinenwahl, Name (reine Logik)
└── ui/                          ViewModel, Liste, Zeile, Abschluss-Bildschirm, Theme (+ Compose-Previews)
app/src/test/java/de/routini/    Unit-Tests für Logik, ViewModel, Routinen-Definition und DataStore
```

Technik: Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL mit Version Catalog
(`gradle/libs.versions.toml`), minSdk 26, compileSdk/targetSdk 37.
