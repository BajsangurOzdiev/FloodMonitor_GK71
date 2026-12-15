package com.tgm.bozdiev;

import com.tgm.bozdiev.model.Location;
import com.tgm.bozdiev.model.Measurement;
import com.tgm.bozdiev.model.Station;
import com.tgm.bozdiev.repository.MeasurementRepository;
import com.tgm.bozdiev.repository.StationRepository;
import com.tgm.bozdiev.service.SimulationService;
import com.tgm.bozdiev.service.WarningService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prüft die Simulationsregeln. Die Werte sind zufällig, aber die Regeln gelten IMMER –
 * deshalb schlagen diese Tests nie zufällig fehl.
 */
class SimulationServiceTests {

    private final StationRepository stations = new StationRepository();
    private final MeasurementRepository measurements = new MeasurementRepository();
    private final SimulationService simulation =
            new SimulationService(stations, measurements, new WarningService());

    private final Station active = new Station("ST-001", "Pegelturm Linz", "Donau",
            new Location(48.3, 14.3), 300, 450, 550, true);
    private final Station inactive = new Station("ST-002", "Wehr Steyr", "Steyr",
            new Location(48.1, 14.4), 150, 250, 350, false);

    @Test
    void werteBleibenImGueltigenBereich() {
        for (int i = 0; i < 500; i++) simulation.generateNextMeasurement(active);

        for (Measurement m : measurements.findByStation("ST-001")) {
            assertTrue(m.getWaterLevel() >= 0, "Wasserstand darf nicht negativ sein");
            assertTrue(m.getBatteryLevel() >= 0 && m.getBatteryLevel() <= 100, "Akku muss 0-100 % sein");
            assertTrue(m.getRainfall() >= 0, "Niederschlag darf nicht negativ sein");
            assertNotNull(m.getWarningLevel(), "Warnstufe wird serverseitig berechnet");
        }
    }

    @Test
    void wasserstandSpringtNichtZufaellig() {
        for (int i = 0; i < 200; i++) simulation.generateNextMeasurement(active);

        List<Measurement> list = measurements.findByStation("ST-001");
        for (int i = 1; i < list.size(); i++) {
            double diff = Math.abs(list.get(i).getWaterLevel() - list.get(i - 1).getWaterLevel());
            // Regen kann rechnerisch höchstens ~102 mm/h erreichen (30,5 / 0,3)
            // -> Ziel max. 306 cm über Normal, davon 20 % pro Schritt + 1 cm Rauschen = max. ~62 cm
            assertTrue(diff <= 62.5, "Sprung zu groß: " + diff + " cm");
        }
    }

    @Test
    void inaktiveStationLiefertKeineMessung() {
        assertTrue(simulation.generateNextMeasurement(inactive).isEmpty());
        assertTrue(measurements.findByStation("ST-002").isEmpty());
    }
}
