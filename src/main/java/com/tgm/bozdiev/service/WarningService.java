package com.tgm.bozdiev.service;

import com.tgm.bozdiev.model.*;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;

/**
 * Regeln (auch im README dokumentieren!):
 *  - keine Messung ODER Messung älter als 30 Minuten  -> UNKNOWN
 *  - Wasserstand >= criticalWaterLevel               -> CRITICAL
 *  - Wasserstand >= warningWaterLevel                -> WARNING
 *  - sonst                                           -> NORMAL
 *  - optional: Starkregen (>= 25 mm/h) hebt NORMAL auf WARNING
 */
@Service
public class WarningService {

    static final Duration MAX_AGE = Duration.ofMinutes(30);
    static final double HEAVY_RAIN = 25.0;

    public WarningLevel calculate(Station station, Measurement last) {
        if (station == null || last == null || last.getTimestamp() == null) return WarningLevel.UNKNOWN;
        if (last.getTimestamp().isBefore(Instant.now().minus(MAX_AGE))) return WarningLevel.UNKNOWN;

        WarningLevel level;
        if (last.getWaterLevel() >= station.getCriticalWaterLevel())      level = WarningLevel.CRITICAL;
        else if (last.getWaterLevel() >= station.getWarningWaterLevel()) level = WarningLevel.WARNING;
        else                                                              level = WarningLevel.NORMAL;

        if (level == WarningLevel.NORMAL && last.getRainfall() >= HEAVY_RAIN) {
            level = WarningLevel.WARNING;   // optionale Regel: Starkregen eskaliert
        }
        return level;
    }
}
