# Reflexion

Die Schichtentrennung war hilfreich, weil HTTP-Validierung, Filter und Warnregeln dadurch unabhängig nachvollziehbar bleiben. Besonders bei JSON und XML müssen Listen eine passende Wurzel haben; dafür verwendet das Projekt eigene Listenmodelle. Die API-Tests schalten die zeitgesteuerte Simulation ab, damit ihre Ergebnisse reproduzierbar bleiben.

Eine bewusste Vereinfachung ist die Speicherung im Arbeitsspeicher: ein Neustart löscht die Messhistorie. Die zufällige Simulation ist realistisch genug für die Oberfläche, aber keine Vorhersage und kein Ersatz für reale Pegelsensorik. Außerdem ist die API auf GET beschränkt und hat keine Authentifizierung, weil nur öffentliche Beispieldaten gelesen werden.

Zu beachten ist auch, dass ein sehr hohes konfiguriertes Simulationsintervall oder viele aktive Stationen den Speicherbedarf über die Laufzeit erhöhen können. Für eine produktive Anwendung wären eine persistente Datenbank, Aufbewahrungsregeln, Zugriffsschutz, Monitoring und fachlich validierte Warnmodelle erforderlich.
