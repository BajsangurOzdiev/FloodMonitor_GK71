# Simulations- und Warnregeln

`SimulationService` erzeugt beim Start je Beispielstation einen ersten Wert und danach im konfigurierbaren Intervall (`simulation.interval`, Standard 10 Sekunden) weitere Messungen. `simulation.enabled=false` schaltet den Scheduler ab, zum Beispiel für automatisierte Tests.

Jeder Folgewert baut auf der letzten Messung auf:

1. Niederschlag fällt auf 70 % des letzten Werts zurück. Mit 15 % Wahrscheinlichkeit kommt ein Regenereignis von 0 bis 30 mm/h hinzu; das Ergebnis bleibt nicht negativ.
2. Der Zielwasserstand ist `normalWaterLevel + 3 × rainfall`. Der aktuelle Pegel nähert sich dem Ziel um 20 % pro Intervall, mit höchstens ±1 cm Zufallsrauschen. Der Pegel bleibt mindestens 0.
3. Der Durchfluss lautet `120 × (waterLevel / normalWaterLevel)^1.6` und steigt damit mit dem Pegel.
4. Die Temperatur ist ein Random Walk mit maximal ±1 °C pro Intervall, begrenzt auf −10 bis 35 °C.
5. Der Akku sinkt pro Intervall um 0,3 Prozentpunkte; oberhalb 15 °C kommen 1 Prozentpunkt Solarladung hinzu. Der Wert bleibt zwischen 0 und 100 %.
6. Unter 15 % Akku ist der Status `MAINTENANCE`; bis einschließlich 2 % ist er `OFFLINE`.
7. Inaktive Stationen und Stationen, deren letzte Messung `OFFLINE` meldet, erhalten keine neuen Messungen.

## Warnstufen

Die Warnung wird auf dem Server aus den Stationsschwellen und der Messung berechnet. Ab dem kritischen Wasserstand gilt `CRITICAL`, ab dem Warnwasserstand `WARNING`, darunter `NORMAL`. Fehlt die Messung, ihr Zeitstempel oder ist sie älter als 30 Minuten, gilt `UNKNOWN`. Als zusätzliche dokumentierte Regel hebt Niederschlag ab 25 mm/h eine ansonsten normale Warnstufe auf `WARNING` an. Beim aktuellen Messwert wird die Warnstufe frisch berechnet; historische Werte behalten die Warnstufe ihres Erzeugungszeitpunkts.

## Testbarkeit

Die API-Testkonfiguration deaktiviert den Scheduler. Die Tests legen feste Stationen und Messungen an. Simulationstests prüfen Invarianten und die begrenzte Änderung zwischen zwei aufeinanderfolgenden Pegeln; sie hängen daher nicht davon ab, ob ein zufälliger Regen eintritt.
