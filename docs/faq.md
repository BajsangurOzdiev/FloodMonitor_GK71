# Antworten auf die Fragestellungen aus Punkt 12

## 1. Was sind die Hauptmerkmale von JSON?

JSON ist ein textbasiertes, sprachunabhängiges Format für strukturierte Daten. Es kennt die Grundwerte String, Zahl, Boolean und `null` sowie Objekte aus Schlüssel-Wert-Paaren und geordnete Arrays. JSON ist kompakt und lässt sich von vielen Programmiersprachen lesen. Es definiert keine Kommentare oder zusätzlichen XML-artigen Attribute. Für den Austausch über offene Systeme ist UTF-8 vorgesehen. [RFC 8259, Abschnitte 1, 3 und 8.1](https://www.rfc-editor.org/rfc/rfc8259.html)

## 2. Was sind die Hauptmerkmale von XML?

XML ist eine textbasierte Auszeichnungssprache, in der benannte Elemente eine verschachtelte Baumstruktur bilden. Ein Dokument hat ein Wurzelelement und muss wohlgeformt sein, also unter anderem korrekt verschachtelte Start- und End-Tags enthalten. Elemente können Attribute haben. Namespaces erlauben die eindeutige Benennung von Elementen; DTDs oder XML-Schemas können weitere Gültigkeitsbedingungen festlegen. [W3C, XML 1.0, Abschnitte 2 und 2.1](https://www.w3.org/TR/xml/)

## 3. Wie unterscheidet die Anwendung JSON- und XML-Antworten?

Der Client sendet den gewünschten Antworttyp im HTTP-Header `Accept`, zum Beispiel `application/json` oder `application/xml`. Die Controller erlauben beide Typen mit `produces`. Spring wählt anhand der Anfrage einen passenden HTTP-Message-Converter, der das Java-Modell in JSON oder XML serialisiert. Ohne passenden Typ antwortet die API mit 406. In dieser Anwendung führt eine Anfrage ohne `Accept` zu JSON. [Spring: Request Mapping und `produces`](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html), [Spring: HTTP Message Converters](https://docs.spring.io/spring-framework/reference/web/webmvc/message-converters.html)

## 4. Was zeichnet REST aus und warum wird es häufig verwendet?

REST ist ein Architekturstil mit Einschränkungen wie Client-Server-Trennung, Zustandslosigkeit, Cachebarkeit, einheitlicher Schnittstelle und Schichtenarchitektur. Ressourcen werden über URIs identifiziert und in Repräsentationen übertragen. Diese Trennung und die standardisierte Schnittstelle erleichtern unabhängige Clients und Server, Zwischenspeicherung und Skalierung. REST passt besonders gut zum Web, weil es auf dessen verbreiteten HTTP- und URI-Mechanismen aufbaut. [Roy Fielding, Dissertation, Kapitel 5](https://roy.gbiv.com/pubs/dissertation/rest_arch_style.htm)

## 5. Was ist der Unterschied zwischen GET, POST, PUT und PATCH?

| Methode | Zweck | Sicher? | Idempotent? |
|---|---|---:|---:|
| `GET` | Eine Repräsentation abrufen | Ja | Ja |
| `POST` | Anfrageinhalt ressourcenspezifisch verarbeiten, oft eine Ressource anlegen | Nein | Nein, nicht grundsätzlich |
| `PUT` | Die Repräsentation der Zielressource vollständig ersetzen | Nein | Ja |
| `PATCH` | Eine teilweise Änderung an der Zielressource anwenden | Nein | Nicht grundsätzlich |

„Sicher“ heißt, dass die angeforderte Operation keine Änderung am Ressourcenstatus beabsichtigt. „Idempotent“ heißt, dass wiederholte identische Anfragen dieselbe beabsichtigte Wirkung wie eine einmalige Anfrage haben. `PATCH` kann mit bestimmten Änderungsformaten idempotent gestaltet werden, ist es aber nicht automatisch. [RFC 9110, Abschnitt 9](https://www.rfc-editor.org/rfc/rfc9110.html#section-9), [RFC 5789](https://www.rfc-editor.org/rfc/rfc5789.html)

## 6. Was muss ich für einen neuen Request-Pfad oder eine neue Methode ändern?

Für die HTTP-Zuordnung kommt eine passende Methode im Controller hinzu, zum Beispiel `@GetMapping` oder `@PostMapping`. Die Geschäftslogik gehört in den Service. Wenn neue oder persistente Daten gelesen beziehungsweise geschrieben werden, ist auch das Repository betroffen; für neue Request- oder Antwortdaten kommt ein Model/DTO hinzu. Danach werden Fehlerbehandlung, `openapi.yaml`, automatisierte Tests und gegebenenfalls der Webclient angepasst. Ein neuer Endpunkt sollte als Ressource und mit einer zur Semantik passenden HTTP-Methode modelliert werden. [Spring: Request Mapping](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html), [Spring: Building a RESTful Web Service](https://spring.io/guides/gs/rest-service)

## 7. Kann man OpenAPI und Swagger vergleichen?

Ja, aber die Begriffe bezeichnen heute unterschiedliche Dinge. OpenAPI ist eine standardisierte, sprachunabhängige Beschreibung von HTTP-APIs. Swagger bezeichnet eine Sammlung von Werkzeugen, die OpenAPI verwenden, zum Beispiel Swagger UI zur interaktiven Darstellung und Swagger Editor zum Bearbeiten. Die frühere Swagger Specification wurde in OpenAPI Specification umbenannt. [OpenAPI Specification](https://spec.openapis.org/oas/latest.html), [Swagger Open Source Tools](https://swagger.io/open-source/)

## 8. Was ist am Beispiel mit `@GetMapping("/stations/add")` falsch?

Das Anlegen einer Station verändert den Serverzustand. `GET` ist für sichere Lesezugriffe vorgesehen; automatische Abrufe oder Caches könnten einen solchen Endpunkt unerwartet ausführen. Der Pfad beschreibt außerdem die Aktion `add` statt die Ressource. Für das Anlegen passt `POST /stations` mit den Daten im Request-Body, etwa über `@RequestBody`. Die Antwort sollte die angelegte Ressource und den Status `201 Created` zurückgeben; ein `Location`-Header kann auf ihre URI verweisen. Die Validierung und Speicherung erfolgen im Service beziehungsweise Repository. [RFC 9110, Abschnitte 9.2.1 und 15.3.2](https://www.rfc-editor.org/rfc/rfc9110.html), [Spring: Request Mapping](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html)
