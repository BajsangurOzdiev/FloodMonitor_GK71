# Anfragebeispiele

Alle Beispiele gehen von `http://localhost:8080` aus.

## Stationen als JSON (Standard)

```bash
curl http://localhost:8080/api/v1/stations
```

## Stationen als XML

```bash
curl -H "Accept: application/xml" http://localhost:8080/api/v1/stations
```

## Filter und Messhistorie

```bash
curl "http://localhost:8080/api/v1/stations?river=Donau&isActive=true"
curl "http://localhost:8080/api/v1/stations/ST-001/measurements?from=2026-05-01T08:00:00Z&to=2026-05-01T12:00:00Z&limit=100&warningLevel=WARNING"
curl "http://localhost:8080/api/v1/stations/ST-001/measurements/latest"
curl "http://localhost:8080/api/v1/alerts?river=Donau&warningLevel=CRITICAL"
curl "http://localhost:8080/api/v1/stations/ST-001/statistics"
```

## Nicht unterstütztes Format

```bash
curl -i -H "Accept: text/csv" http://localhost:8080/api/v1/stations
```

Die Antwort hat Status `406 Not Acceptable` und eine Fehlerantwort mit `status`, `error`, `message`, `timestamp` und `path`.

## Beispiel einer Messung

JSON und XML enthalten dieselben fachlichen Angaben. Zeitstempel werden als ISO-8601 ausgegeben.

```json
{
  "stationId": "ST-001",
  "timestamp": "2026-05-01T10:15:00Z",
  "waterLevel": 318.4,
  "flowRate": 742.6,
  "rainfall": 12.7,
  "temperature": 14.3,
  "batteryLevel": 87.0,
  "status": "ONLINE",
  "warningLevel": "NORMAL"
}
```

```xml
<measurement>
  <stationId>ST-001</stationId>
  <timestamp>2026-05-01T10:15:00Z</timestamp>
  <waterLevel>318.4</waterLevel>
  <flowRate>742.6</flowRate>
  <rainfall>12.7</rainfall>
  <temperature>14.3</temperature>
  <batteryLevel>87.0</batteryLevel>
  <status>ONLINE</status>
  <warningLevel>NORMAL</warningLevel>
</measurement>
```
