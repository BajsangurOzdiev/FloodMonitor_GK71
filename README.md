# FloodMonitor REST – Bozdiev

Spring-Boot-Anwendung zur Simulation von Hochwasser-Messstationen. Die API stellt Stationen, Messwerte, Warnungen und Statistiken über REST bereit. Clients können mit `Accept` zwischen JSON und XML wählen; ein einfacher Webclient ist unter `/` verfügbar.

## Voraussetzungen

- JDK 25 (im Terminal mit `java -version` kontrollierbar)
- IntelliJ IDEA oder ein anderes Java-IDE (optional)
- Gradle muss nicht separat installiert werden: Das Projekt enthält den Gradle Wrapper.
- Für den ersten Build wird eine Internetverbindung benötigt, damit Gradle die Projektabhängigkeiten laden kann.

## Starten

### In IntelliJ IDEA

1. Den Projektordner mit `build.gradle.kts` öffnen und warten, bis Gradle synchronisiert hat.
2. Als Project SDK ein JDK 25 auswählen.
3. Die Klasse `src/main/java/com/tgm/bozdiev/FloodMonitorApplication.java` öffnen.
4. Auf das grüne Startsymbol neben der `main`-Methode klicken oder die Klasse über **Run** starten.
5. Im Browser eine der unten aufgeführten lokalen URLs öffnen.

### Im Terminal

PowerShell unter Windows:

```powershell
.\gradlew.bat bootRun
```

Linux/macOS:

```bash
./gradlew bootRun
```

Der Server verwendet standardmäßig Port `8080`. Während der Server läuft, das Terminal geöffnet lassen. Zum Beenden im Terminal `Ctrl+C` drücken.

Falls Port 8080 bereits belegt ist, kann die Anwendung testweise auf Port 8081 gestartet werden:

```powershell
.\gradlew.bat bootRun --args='--server.port=8081'
```

```bash
./gradlew bootRun --args='--server.port=8081'
```

In IntelliJ dafür in **Run → Edit Configurations… → Program arguments** `--server.port=8081` eintragen. Danach muss in den folgenden URLs `8080` durch `8081` ersetzt werden.

### Lokale Seiten und Endpunkte

Bei Standardport 8080:

- Webclient: <http://localhost:8080/>
- Swagger UI (API interaktiv ansehen und ausprobieren): <http://localhost:8080/swagger-ui/index.html>
- OpenAPI-Beschreibung: <http://localhost:8080/openapi.yaml>
- Stationen-API: <http://localhost:8080/api/v1/stations>
- Warnungen-API: <http://localhost:8080/api/v1/alerts>

In Swagger UI einen Endpunkt aufklappen, **Try it out** wählen und auf **Execute** klicken. Die Antwort erscheint unter **Responses**. `localhost` ist nur auf dem Rechner erreichbar, auf dem die Anwendung läuft.

### Konfiguration

Die lokale Konfiguration befindet sich in `src/main/resources/application.properties`. Standardmäßig startet die Anwendung auf Port 8080, erstellt vier Beispielstationen und simuliert alle 10 Sekunden eine neue Messung pro aktiver Station. Die Beispielkonfiguration `src/main/resources/application-example.properties` zeigt die wichtigsten Einstellungen.

| Einstellung | Standardwert | Bedeutung |
|---|---:|---|
| `server.port` | `8080` | HTTP-Port des Servers |
| `simulation.enabled` | `true` | Schaltet die Messwertsimulation ein oder aus |
| `simulation.interval` | `10000` | Simulationsintervall in Millisekunden |
| `app.init-data` | `true` | Legt beim Start Beispielstationen an |

## Build und Tests

Die folgenden Befehle im Projektordner ausführen.

PowerShell unter Windows:

```powershell
.\gradlew.bat test       # Tests ausführen
.\gradlew.bat build      # kompilieren, testen und ausführbares JAR bauen
.\gradlew.bat clean      # generierte Build-Dateien löschen
.\gradlew.bat bootRun    # Anwendung starten
```

Linux/macOS:

```bash
./gradlew test       # Tests ausführen
./gradlew build      # kompilieren, testen und ausführbares JAR bauen
./gradlew clean      # generierte Build-Dateien löschen
./gradlew bootRun    # Anwendung starten
```

Der HTML-Testbericht liegt nach `test` oder `build` unter `build/reports/tests/test/index.html`. Das ausführbare JAR wird mit `build` unter `build/libs/` erstellt und kann so gestartet werden:

```powershell
java -jar build/libs/floodmonitor-bozdiev-0.0.1-SNAPSHOT.jar
```

## API schnell testen

PowerShell unter Windows (mit `curl.exe`, damit der native curl-Aufruf verwendet wird):

```powershell
curl.exe http://localhost:8080/api/v1/stations
curl.exe -H "Accept: application/xml" http://localhost:8080/api/v1/stations
curl.exe http://localhost:8080/api/v1/alerts
```

Linux/macOS:

```bash
curl http://localhost:8080/api/v1/stations
curl -H "Accept: application/xml" http://localhost:8080/api/v1/stations
curl http://localhost:8080/api/v1/alerts
```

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

