# FloodMonitor

Dieses Projekt setzt eine Hochwasserüberwachung als REST-Anwendung um. Es verwaltet Messstationen und Messwerte, berechnet Warnstufen und stellt die Daten im Webclient sowie als JSON oder XML bereit.

## Starten

Voraussetzung ist JDK 25. In IntelliJ das Projekt öffnen, Gradle synchronisieren und `FloodMonitorApplication` starten.

Im Windows-Terminal im Projektordner:

```powershell
.\gradlew.bat bootRun
```

Unter Linux/macOS:

```bash
./gradlew bootRun
```

Die Anwendung läuft standardmäßig auf Port 8080:

- Webclient: `http://localhost:8080/`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

Wenn Port 8080 belegt ist, unter Windows mit `.\gradlew.bat bootRun --args='--server.port=8081'` starten. Danach die Adresse mit Port 8081 öffnen.

## Prüfen und bauen

Windows:

```powershell
.\gradlew.bat test
.\gradlew.bat build
```

Linux/macOS:

```bash
./gradlew test
./gradlew build
```

Die Tests laufen mit `test`; `build` erstellt zusätzlich das ausführbare JAR. Die Konfiguration steht in `src/main/resources/application.properties`. Messstationen und Messwerte werden im Arbeitsspeicher gehalten und beim Neustart neu angelegt.
