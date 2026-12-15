package com.tgm.bozdiev.service;

import com.tgm.bozdiev.exception.*;
import com.tgm.bozdiev.model.*;
import com.tgm.bozdiev.repository.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Geschäftslogik der REST-Schnittstelle: Filtern, Validieren, Warnungen und Statistik.
 * Die Controller rufen nur diese Methoden auf und enthalten selbst keine Logik.
 */
@Service
public class FloodMonitorService {

    private static final int MAX_LIMIT = 1000;
    private static final int DEFAULT_LIMIT = 100;

    private final StationRepository stationRepository;
    private final MeasurementRepository measurementRepository;
    private final WarningService warningService;

    public FloodMonitorService(StationRepository stationRepository,
                               MeasurementRepository measurementRepository,
                               WarningService warningService) {
        this.stationRepository = stationRepository;
        this.measurementRepository = measurementRepository;
        this.warningService = warningService;
    }

    // ---------- Stationen ----------

    public List<Station> findStations(String river, Boolean isActive, WarningLevel warningLevel) {
        return stationRepository.findAll().stream()
                .filter(s -> river == null || river.isBlank() || s.getRiver().equalsIgnoreCase(river))
                .filter(s -> isActive == null || s.isActive() == isActive)
                .filter(s -> warningLevel == null || currentWarningLevel(s) == warningLevel)
                .toList();
    }

    public Station getStation(String stationId) {
        return stationRepository.findById(stationId)
                .orElseThrow(() -> new NotFoundException("Station " + stationId + " wurde nicht gefunden"));
    }

    // ---------- Messungen ----------

    public Measurement getLatestMeasurement(String stationId) {
        Station station = getStation(stationId);
        Measurement latest = measurementRepository.findLatest(stationId)
                .orElseThrow(() -> new NotFoundException("Für Station " + stationId + " liegt noch keine Messung vor"));

        // UNKNOWN hängt vom Alter ab und wird deshalb bei jeder aktuellen Abfrage neu bestimmt.
        Measurement response = new Measurement();
        response.setStationId(latest.getStationId());
        response.setTimestamp(latest.getTimestamp());
        response.setWaterLevel(latest.getWaterLevel());
        response.setFlowRate(latest.getFlowRate());
        response.setRainfall(latest.getRainfall());
        response.setTemperature(latest.getTemperature());
        response.setBatteryLevel(latest.getBatteryLevel());
        response.setStatus(latest.getStatus());
        response.setWarningLevel(warningService.calculate(station, latest));
        return response;
    }

    public List<Measurement> findMeasurements(String stationId, Instant from, Instant to,
                                              Integer limit, WarningLevel warningLevel) {
        getStation(stationId);
        validateRange(from, to);
        int effectiveLimit = (limit == null) ? DEFAULT_LIMIT : limit;
        if (effectiveLimit < 1 || effectiveLimit > MAX_LIMIT)
            throw new InvalidParameterException("limit muss zwischen 1 und " + MAX_LIMIT + " liegen: " + limit);

        List<Measurement> result = measurementRepository.findByStation(stationId).stream()
                .filter(m -> from == null || !m.getTimestamp().isBefore(from))
                .filter(m -> to == null || !m.getTimestamp().isAfter(to))
                .filter(m -> warningLevel == null || m.getWarningLevel() == warningLevel)
                .toList();
        if (result.size() > effectiveLimit) {   // behält die NEUSTEN Messungen
            result = result.subList(result.size() - effectiveLimit, result.size());
        }
        return result;
    }

    // ---------- Warnungen ----------

    public List<Alert> findAlerts(WarningLevel warningLevel, String river) {
        List<Alert> alerts = new ArrayList<>();
        for (Station station : stationRepository.findAll()) {
            if (river != null && !river.isBlank() && !station.getRiver().equalsIgnoreCase(river)) continue;
            Measurement latest = measurementRepository.findLatest(station.getId()).orElse(null);
            WarningLevel level = warningService.calculate(station, latest);
            boolean report = (warningLevel == null)
                    ? (level == WarningLevel.WARNING || level == WarningLevel.CRITICAL)  // Standard
                    : (level == warningLevel);                                          // expliziter Filter
            if (report && latest != null) alerts.add(toAlert(station, latest, level));
        }
        return alerts;
    }

    private Alert toAlert(Station station, Measurement m, WarningLevel level) {
        Alert a = new Alert();
        a.setStationId(station.getId());
        a.setStationName(station.getName());
        a.setRiver(station.getRiver());
        a.setTimestamp(m.getTimestamp());
        a.setWaterLevel(m.getWaterLevel());
        a.setCriticalWaterLevel(station.getCriticalWaterLevel());
        a.setWarningLevel(level);
        a.setMessage(switch (level) {
            case CRITICAL -> "Wasserstand " + m.getWaterLevel() + " cm überschreitet die kritische Marke von "
                    + station.getCriticalWaterLevel() + " cm";
            case WARNING -> "Wasserstand " + m.getWaterLevel() + " cm erreicht die Warnmarke von "
                    + station.getWarningWaterLevel() + " cm";
            case NORMAL -> "Wasserstand " + m.getWaterLevel() + " cm liegt im normalen Bereich";
            case UNKNOWN -> "Keine aktuelle Messung vorhanden";
        });
        return a;
    }

    // ---------- Statistik ----------

    public Statistics calculateStatistics(String stationId, Instant from, Instant to) {
        getStation(stationId);
        validateRange(from, to);
        List<Measurement> ms = measurementRepository.findByStation(stationId).stream()
                .filter(m -> from == null || !m.getTimestamp().isBefore(from))
                .filter(m -> to == null || !m.getTimestamp().isAfter(to))
                .toList();

        Statistics s = new Statistics();
        s.setStationId(stationId);
        s.setFrom(from);
        s.setTo(to);
        s.setMeasurementCount(ms.size());
        if (ms.isEmpty()) return s;

        s.setMinWaterLevel(round(ms.stream().mapToDouble(Measurement::getWaterLevel).min().orElse(0)));
        s.setMaxWaterLevel(round(ms.stream().mapToDouble(Measurement::getWaterLevel).max().orElse(0)));
        s.setAvgWaterLevel(round(ms.stream().mapToDouble(Measurement::getWaterLevel).average().orElse(0)));
        s.setAvgFlowRate(round(ms.stream().mapToDouble(Measurement::getFlowRate).average().orElse(0)));
        s.setTotalRainfall(round(ms.stream().mapToDouble(Measurement::getRainfall).sum()));
        s.setWarningCount(ms.stream().filter(m -> m.getWarningLevel() == WarningLevel.WARNING).count());
        s.setCriticalCount(ms.stream().filter(m -> m.getWarningLevel() == WarningLevel.CRITICAL).count());
        return s;
    }

    // ---------- Helfer ----------

    public WarningLevel currentWarningLevel(Station station) {
        return warningService.calculate(station, measurementRepository.findLatest(station.getId()).orElse(null));
    }

    private void validateRange(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidParameterException(
                    "Ungültiger Zeitraum: from (" + from + ") liegt nach to (" + to + ")");
        }
    }

    private double round(double v) { return Math.round(v * 10.0) / 10.0; }
}
