# Architektur und Datenmodell

## Schichten

- **Model:** `Station`, `Location`, `Measurement`, `Alert`, `Statistics` und Listenhüllen für XML; `WarningLevel` und `StationStatus` sind Enums.
- **Repository:** `StationRepository` und `MeasurementRepository` halten die Daten nebenläufig nutzbar im Speicher. Eine Datenbank ist für diese Übung nicht erforderlich.
- **Service:** `FloodMonitorService` filtert Daten, validiert Zeiträume und berechnet Statistiken; `WarningService` berechnet Warnstufen; `SimulationService` erzeugt Messungen.
- **Controller:** `StationController`, `MeasurementController` und `AlertController` bilden HTTP-Anfragen auf Services ab. Die Geschäftslogik liegt nicht in den Controllern.
- **Exception Handling:** `GlobalExceptionHandler` übersetzt fachliche und HTTP-Fehler in eine einheitliche `ErrorResponse` ohne Stacktrace-Ausgabe an Clients.
- **Client:** `src/main/resources/static/index.html` lädt die REST-Daten und stellt sie tabellarisch dar.

## Datenmodell

Eine Station enthält `id`, `name`, `river`, `location` (Breiten- und Längengrad), Normal-, Warn- und kritischen Wasserstand sowie `isActive`. Eine Messung enthält `stationId`, einen `Instant`-Zeitstempel, Wasserstand (cm), Durchfluss (m³/s), Niederschlag (mm/h), Temperatur (°C), Akku (%) sowie `StationStatus` und `WarningLevel`.

`WarningLevel` enthält `NORMAL`, `WARNING`, `CRITICAL`, `UNKNOWN`; `StationStatus` enthält `ONLINE`, `MAINTENANCE`, `OFFLINE`. Die Listenhüllen liefern für XML eindeutige Wurzelelemente wie `<stations>` und `<measurements>`.

## HTTP und Fehlerfälle

Die Basis ist `/api/v1`. Alle Endpunkte sind lesende GET-Operationen. `Accept` wählt JSON oder XML; ohne passenden Medientyp antwortet die API mit 406. Zeitstempel müssen ISO-8601/UTC sein, `from` darf nicht nach `to` liegen, Warnstufen müssen einem Enum-Wert entsprechen und `limit` liegt im Bereich 1–1000 (Standard 100). Unbekannte IDs liefern 404; syntaktisch ungültige Parameter 400. Die Fehlerantwort nennt Zeitpunkt, Status, Fehler, Meldung und Request-Pfad.

Es gibt keine Authentifizierung, weil die API nur simulierte, öffentliche Beispieldaten anbietet. Die API bietet in diesem Aufgabenstand keine Schreiboperationen.
