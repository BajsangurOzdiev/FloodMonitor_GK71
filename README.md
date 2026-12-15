# FloodMonitor REST – Bozdiev

Spring-Boot-Anwendung zur Simulation von Hochwasser-Messstationen. Die API stellt Stationen, Messwerte, Warnungen und Statistiken über REST bereit. Clients können mit `Accept` zwischen JSON und XML wählen; ein einfacher Webclient ist unter `/` verfügbar.

## Start und Tests

Voraussetzung ist ein JDK 25. Gradle ist nicht separat nötig, der Wrapper liegt im Repository.

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun
```

Linux/macOS:

```bash
./gradlew test
./gradlew bootRun
```

Danach:

- Webclient: <http://localhost:8080/>
- Stationen-API: <http://localhost:8080/api/v1/stations>
- OpenAPI-Datei: <http://localhost:8080/openapi.yaml>

Einstellungen stehen in `src/main/resources/application.properties`. Die Beispielkonfiguration `src/main/resources/application-example.properties` enthält keine Zugangsdaten.

## Schnittstelle

| Methode | Pfad | Zweck |
|---|---|---|
| GET | `/api/v1/stations` | Stationen, optional gefiltert nach `river`, `isActive`, `warningLevel` |
| GET | `/api/v1/stations/{stationId}` | Einzelne Station |
| GET | `/api/v1/stations/{stationId}/measurements/latest` | Aktueller Messwert |
| GET | `/api/v1/stations/{stationId}/measurements` | Historie, Filter `from`, `to`, `limit`, `warningLevel` |
| GET | `/api/v1/stations/{stationId}/statistics` | Zusammenfassung für Zeitraum `from` bis `to` |
| GET | `/api/v1/alerts` | Aktuelle Warnungen, optional `warningLevel`, `river` |

Ohne `Accept` wird JSON geliefert. `Accept: application/xml` fordert XML an. Andere Formate werden mit `406 Not Acceptable` abgelehnt. Alle Fehler werden als einheitliches JSON- oder XML-Objekt beantwortet. Unbekannte Stationen/Pfade liefern 404, ungültige Filter 400. `limit` ist auf 1 bis 1000 begrenzt. Die API ist absichtlich öffentlich und nur lesend; eine Anmeldung ist nicht vorgesehen.

Beispiele für Anfragen und Antwortformate stehen in [docs/examples.md](docs/examples.md). Die Endpunkte, Parameter, Formate, Fehler und Authentifizierung sind in [src/main/resources/static/openapi.yaml](src/main/resources/static/openapi.yaml) beschrieben.

## Struktur und Verhalten

Die Anwendung ist in Model, Repository, Service, Controller und zentrale Fehlerbehandlung geteilt. Stationen und Messwerte liegen für diese Übung im Arbeitsspeicher; beim Neustart werden die Beispielstationen neu angelegt. Die regelmäßige Simulation und die serverseitige Berechnung von Warnstufen sind in [docs/simulation.md](docs/simulation.md) beschrieben. Die Schichten und das Datenmodell erklärt [docs/architecture.md](docs/architecture.md).

Der Client zeigt Stationen, aktuelle und historische Werte sowie Warnungen. Er unterstützt Filter, JSON/XML, automatische Aktualisierung und verständliche Fehleranzeigen. Bildschirmnachweise liegen in `docs/screenshots/`.

## Automatisierte Tests

Die Tests prüfen unter anderem JSON- und XML-Antworten, Stationen (bekannt/unbekannt), aktuelle Messwerte, Zeitraum- und Warnstufenfilter, ungültige Parameter, 406, Statistik und die Grenzen der Simulation. Die Simulation ist während API-Tests ausgeschaltet und Testdaten werden fest gesetzt.

```powershell
.\gradlew.bat test
```

## Abgabeunterlagen

- Architektur und Datenmodell: [docs/architecture.md](docs/architecture.md)
- Simulations- und Warnregeln: [docs/simulation.md](docs/simulation.md)
- JSON/XML-Anfragebeispiele: [docs/examples.md](docs/examples.md)
- Antworten auf die Fragestellungen aus Punkt 12: [docs/faq.md](docs/faq.md)
- Reflexion: [docs/reflection.md](docs/reflection.md)
- Konfigurationsbeispiel: `src/main/resources/application-example.properties`
- Screenshots: `docs/screenshots/`
- Build-Konfiguration und Tests: `build.gradle.kts`, `src/test/`

Die Git-Historie soll die Arbeitsschritte nachvollziehbar festhalten.

