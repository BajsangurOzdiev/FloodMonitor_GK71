package com.tgm.bozdiev;

import com.tgm.bozdiev.model.Location;
import com.tgm.bozdiev.model.Measurement;
import com.tgm.bozdiev.model.Station;
import com.tgm.bozdiev.model.WarningLevel;
import com.tgm.bozdiev.service.WarningService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Unit-Tests für die Warnstufen-Regeln (ohne Spring, reines Java). */
class WarningServiceTests {

    private final WarningService service = new WarningService();
    // Warnwert 450 cm, kritisch ab 550 cm
    private final Station station = new Station("ST-001", "Pegelturm Linz", "Donau",
            new Location(48.3, 14.3), 300, 450, 550, true);

    private Measurement measurement(double waterLevel, double rainfall, Instant time) {
        Measurement m = new Measurement();
        m.setTimestamp(time);
        m.setWaterLevel(waterLevel);
        m.setRainfall(rainfall);
        return m;
    }

    @Test
    void warnstufeNormal() {
        assertEquals(WarningLevel.NORMAL, service.calculate(station, measurement(449.9, 0, Instant.now())));
    }

    @Test
    void warnstufeWarning() {
        assertEquals(WarningLevel.WARNING, service.calculate(station, measurement(450, 0, Instant.now())));
    }

    @Test
    void warnstufeCritical() {
        assertEquals(WarningLevel.CRITICAL, service.calculate(station, measurement(550, 0, Instant.now())));
    }

    @Test
    void ohneMessungUnknown() {
        assertEquals(WarningLevel.UNKNOWN, service.calculate(station, null));
    }

    @Test
    void messungOhneZeitstempelIstUnknown() {
        assertEquals(WarningLevel.UNKNOWN, service.calculate(station, measurement(300, 0, null)));
    }

    @Test
    void veralteteMessungUnknown() {
        Instant vorEinerStunde = Instant.now().minus(60, ChronoUnit.MINUTES);
        assertEquals(WarningLevel.UNKNOWN, service.calculate(station, measurement(300, 0, vorEinerStunde)));
    }

    @Test
    void starkregenHebtNormalAufWarning() {
        assertEquals(WarningLevel.WARNING, service.calculate(station, measurement(300, 30, Instant.now())));
    }
}
