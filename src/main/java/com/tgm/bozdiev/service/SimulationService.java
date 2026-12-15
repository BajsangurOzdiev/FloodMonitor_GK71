package com.tgm.bozdiev.service;

import com.tgm.bozdiev.model.*;
import com.tgm.bozdiev.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Random;

/**
 * Simulationsregeln (für README übernehmen):
 *  1. Regen klingt pro Messung mit Faktor 0,7 ab; mit 15 % Wahrscheinlichkeit beginnt ein
 *     neues Regenereignis (+0 bis 30 mm/h).
 *  2. Der Wasserstand strebt einem Gleichgewichtswert zu: normal + 3 * Niederschlag.
 *     Pro Messung nähert er sich zu 20 % an + kleines Rauschen (±1 cm) -> keine Sprünge, nie negativ.
 *  3. Durchflussmenge = 120 * (Pegel / Normalpegel)^1,6 -> höherer Pegel = höherer Durchfluss.
 *  4. Temperatur: Random Walk zwischen -10 und 35 °C.
 *  5. Akku: -0,3 % pro Messung, +1,0 % Solar-Ladung bei Temperatur > 15 °C, begrenzt auf [0,100].
 *  6. Akku < 15 % -> Status MAINTENANCE; Akku <= 2 % -> Status OFFLINE.
 *  7. Deaktivierte Stationen (isActive=false) und ausgefallene Stationen (OFFLINE) liefern KEINE Messungen.
 */
@Service
public class SimulationService {

    private final StationRepository stationRepository;
    private final MeasurementRepository measurementRepository;
    private final WarningService warningService;
    private final Random random = new Random();

    @Value("${simulation.enabled:true}")
    private boolean enabled;   // für Tests abschaltbar -> deterministische Tests

    public SimulationService(StationRepository stationRepository,
                             MeasurementRepository measurementRepository,
                             WarningService warningService) {
        this.stationRepository = stationRepository;
        this.measurementRepository = measurementRepository;
        this.warningService = warningService;
    }

    /** Wird vom Scheduler im konfigurierbaren Intervall (simulation.interval) aufgerufen. */
    @Scheduled(fixedRateString = "${simulation.interval:10000}")
    public void tick() {
        if (!enabled) return;
        stationRepository.findAll().forEach(this::generateNextMeasurement);
    }

    /** Öffentlich, damit Tests gezielt Messungen erzeugen können. */
    public Optional<Measurement> generateNextMeasurement(Station station) {
        if (station == null || !station.isActive()) return Optional.empty();

        Measurement last = measurementRepository.findLatest(station.getId()).orElse(null);
        if (last != null && last.getStatus() == StationStatus.OFFLINE) return Optional.empty();

        double rainfall     = nextRainfall(last);
        double waterLevel   = nextWaterLevel(station, last, rainfall);
        double flowRate     = nextFlowRate(station, waterLevel);
        double temperature  = nextTemperature(last);
        double battery      = nextBattery(last, temperature);
        StationStatus status = nextStatus(battery);

        Measurement m = new Measurement();
        m.setStationId(station.getId());
        m.setTimestamp(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        m.setWaterLevel(round(waterLevel));
        m.setFlowRate(round(flowRate));
        m.setRainfall(round(rainfall));
        m.setTemperature(round(temperature));
        m.setBatteryLevel(round(battery));
        m.setStatus(status);
        m.setWarningLevel(warningService.calculate(station, m));
        measurementRepository.add(m);
        return Optional.of(m);
    }

    private double nextRainfall(Measurement last) {
        if (last == null) return random.nextDouble() * 3;
        double rain = last.getRainfall() * 0.7;                             // Regen klingt ab
        if (random.nextDouble() < 0.15) rain += random.nextDouble() * 30;   // neues Regenereignis
        return Math.max(0, rain + (random.nextDouble() - 0.5));
    }

    private double nextWaterLevel(Station station, Measurement last, double rainfall) {
        double current = (last == null) ? station.getNormalWaterLevel() : last.getWaterLevel();
        double target  = station.getNormalWaterLevel() + rainfall * 3.0;    // Starkregen -> Pegel steigt
        double next    = current + (target - current) * 0.2 + (random.nextDouble() - 0.5) * 2.0;
        return Math.max(0, next);                                           // nie negativ
    }

    private double nextFlowRate(Station station, double waterLevel) {
        double ratio = waterLevel / Math.max(1.0, station.getNormalWaterLevel());
        return 120.0 * Math.pow(ratio, 1.6);
    }

    private double nextTemperature(Measurement last) {
        double current = (last == null) ? 12.0 : last.getTemperature();
        return Math.min(35, Math.max(-10, current + (random.nextDouble() - 0.5) * 2.0));
    }

    private double nextBattery(Measurement last, double temperature) {
        double current = (last == null) ? 80 + random.nextDouble() * 20 : last.getBatteryLevel();
        double next = current - 0.3;
        if (temperature > 15) next += 1.0;                                  // Solarpanel
        return Math.min(100, Math.max(0, next));
    }

    private StationStatus nextStatus(double battery) {
        if (battery <= 2) return StationStatus.OFFLINE;
        if (battery < 15) return StationStatus.MAINTENANCE;
        return StationStatus.ONLINE;
    }

    private double round(double v) { return Math.round(v * 10.0) / 10.0; }
}