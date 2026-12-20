# Adress-Score Wien (Wiener Plätze)

JavaFX-Desktopanwendung, die die Umgebung einer Wiener Haltestelle (Umkreis 500 m) für ein Profil bewertet: Grün, Kultur & Lernen, Öffi und Spielen, Score 0–100.

## Starten

Voraussetzung: irgendein JDK ab Version 17, damit Gradle startet. JDK 25 und JavaFX 27 lädt Gradle beim ersten Start automatisch herunter.

```
./gradlew run        (macOS / Linux)
gradlew.bat run      (Windows)
```

Tests:

```
./gradlew test
```

Der erste Start dauert länger, weil Gradle, JDK und Bibliotheken geladen werden.

## Daten

Die benötigten Dateien liegen im Ordner `data/` (Datenstand 07.12.2026, Übersicht in `data/QUELLEN.md`).

Quelle: Stadt Wien – data.wien.gv.at und Wiener Linien. Lizenz: CC BY 4.0 (https://creativecommons.org/licenses/by/4.0/deed.de).

Die Anwendung ist kein offizielles Angebot der Stadt Wien.

## Sprache

Alle Texte der Oberfläche stehen in `src/main/resources/at/ac/hcw/i18n/messages_de.properties`. Eine weitere Sprache wird später als eigene Datei ergänzt (z. B. `messages_en.properties`).

## Schriften

Source Serif 4 und IBM Plex Sans, beide unter der SIL Open Font License 1.1 (Lizenztexte in `src/main/resources/fonts/`).
