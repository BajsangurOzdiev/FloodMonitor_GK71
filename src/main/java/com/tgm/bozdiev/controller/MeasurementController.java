package com.tgm.bozdiev.controller;

import com.tgm.bozdiev.exception.InvalidParameterException;
import com.tgm.bozdiev.model.*;
import com.tgm.bozdiev.service.FloodMonitorService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping(value = "/api/v1/stations", produces = {"application/json", "application/xml"})
public class MeasurementController {

    private final FloodMonitorService service;

    public MeasurementController(FloodMonitorService service) { this.service = service; }

    @GetMapping("/{stationId}/measurements/latest")
    public Measurement getLatest(@PathVariable String stationId) {
        return service.getLatestMeasurement(stationId);
    }

    @GetMapping("/{stationId}/measurements")
    public MeasurementList getMeasurements(@PathVariable String stationId,
                                           @RequestParam(required = false) String from,
                                           @RequestParam(required = false) String to,
                                           @RequestParam(required = false) Integer limit,
                                           @RequestParam(required = false) String warningLevel) {
        return new MeasurementList(service.findMeasurements(stationId,
                parseInstant("from", from), parseInstant("to", to), limit,
                RequestParams.parseWarningLevel(warningLevel)));
    }

    @GetMapping("/{stationId}/statistics")
    public Statistics getStatistics(@PathVariable String stationId,
                                    @RequestParam(required = false) String from,
                                    @RequestParam(required = false) String to) {
        return service.calculateStatistics(stationId, parseInstant("from", from), parseInstant("to", to));
    }

    // Text -> Instant; falsches Format = 400
    private Instant parseInstant(String name, String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException e) {
            throw new InvalidParameterException("Parameter '" + name
                    + "' hat ein ungültiges Datumsformat: '" + value
                    + "' (erwartet: ISO-8601, z.B. 2026-05-01T08:00:00Z)");
        }
    }
}