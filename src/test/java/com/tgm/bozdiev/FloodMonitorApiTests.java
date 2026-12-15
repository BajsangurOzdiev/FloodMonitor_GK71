package com.tgm.bozdiev;

import com.tgm.bozdiev.model.Location;
import com.tgm.bozdiev.model.Measurement;
import com.tgm.bozdiev.model.Station;
import com.tgm.bozdiev.model.StationStatus;
import com.tgm.bozdiev.repository.MeasurementRepository;
import com.tgm.bozdiev.repository.StationRepository;
import com.tgm.bozdiev.service.WarningService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testet die REST-Schnittstelle über MockMvc (simulierte HTTP-Anfragen, kein echter Server).
 * Die Simulation ist in src/test/resources/application.properties abgeschaltet,
 * die Testdaten werden vor jedem Test fest angelegt.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FloodMonitorApiTests {

    private static final String API = "/api/v1";

    @Autowired private MockMvc mvc;
    @Autowired private StationRepository stationRepository;
    @Autowired private MeasurementRepository measurementRepository;
    @Autowired private WarningService warningService;

    private Instant now;

    @BeforeEach
    void setUp() {
        stationRepository.deleteAll();
        measurementRepository.deleteAll();
        now = Instant.now().truncatedTo(ChronoUnit.SECONDS);

        // Warnwert 450 cm, kritisch ab 550 cm
        Station linz = stationRepository.save(new Station("ST-001", "Pegelturm Linz", "Donau",
                new Location(48.3069, 14.2858), 300, 450, 550, true));
        stationRepository.save(new Station("ST-002", "Wehr Steyr", "Steyr",
                new Location(48.0769, 14.4181), 150, 250, 350, true));
        stationRepository.save(new Station("ST-003", "Messstelle Krems", "Donau",
                new Location(48.409, 15.6), 250, 400, 500, false));

        // ST-001: Pegel steigt von NORMAL über WARNING auf CRITICAL
        addMeasurement(linz, now.minus(20, ChronoUnit.MINUTES), 300);   // NORMAL
        addMeasurement(linz, now.minus(10, ChronoUnit.MINUTES), 460);   // WARNING
        addMeasurement(linz, now, 560);                                 // CRITICAL
    }

    private void addMeasurement(Station station, Instant time, double waterLevel) {
        Measurement m = new Measurement();
        m.setStationId(station.getId());
        m.setTimestamp(time);
        m.setWaterLevel(waterLevel);
        m.setFlowRate(100);
        m.setRainfall(0);
        m.setTemperature(12);
        m.setBatteryLevel(90);
        m.setStatus(StationStatus.ONLINE);
        m.setWarningLevel(warningService.calculate(station, m));
        measurementRepository.add(m);
    }

    // ---------- Stationen ----------

    @Test
    void alleStationenAlsJson() throws Exception {
        mvc.perform(get(API + "/stations").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.stations.length()").value(3))
                .andExpect(jsonPath("$.stations[0].id").value("ST-001"));
    }

    @Test
    void alleStationenAlsXml() throws Exception {
        mvc.perform(get(API + "/stations").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/stations/station").nodeCount(3))
                .andExpect(xpath("/stations/station[1]/id").string("ST-001"));
    }

    @Test
    void ohneAcceptHeaderKommtJson() throws Exception {
        mvc.perform(get(API + "/stations"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void stationenNachFlussFiltern() throws Exception {
        mvc.perform(get(API + "/stations").param("river", "Donau"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stations.length()").value(2));
    }

    @Test
    void stationenNachAktivFiltern() throws Exception {
        mvc.perform(get(API + "/stations").param("isActive", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stations.length()").value(1))
                .andExpect(jsonPath("$.stations[0].id").value("ST-003"));
    }

    @Test
    void existierendeStation() throws Exception {
        mvc.perform(get(API + "/stations/ST-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("ST-001"))
                .andExpect(jsonPath("$.name").value("Pegelturm Linz"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void unbekannteStation() throws Exception {
        mvc.perform(get(API + "/stations/ST-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Station ST-999 wurde nicht gefunden"))
                .andExpect(jsonPath("$.path").value("/api/v1/stations/ST-999"));
    }

    @Test
    void fehlerantwortAlsXml() throws Exception {
        mvc.perform(get(API + "/stations/ST-999").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/error/status").number(404.0))
                .andExpect(xpath("/error/path").string("/api/v1/stations/ST-999"));
    }

    // ---------- Messungen ----------

    @Test
    void aktuellsterMesswert() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationId").value("ST-001"))
                .andExpect(jsonPath("$.waterLevel").value(560.0))
                .andExpect(jsonPath("$.warningLevel").value("CRITICAL"));
    }

    @Test
    void veralteterAktuellerMesswertWirdAlsUnknownAusgegeben() throws Exception {
        Measurement stale = new Measurement();
        stale.setStationId("ST-001");
        stale.setTimestamp(now.minus(31, ChronoUnit.MINUTES));
        stale.setWaterLevel(560);
        stale.setFlowRate(100);
        stale.setRainfall(0);
        stale.setTemperature(12);
        stale.setBatteryLevel(90);
        stale.setStatus(StationStatus.ONLINE);
        stale.setWarningLevel(com.tgm.bozdiev.model.WarningLevel.CRITICAL);
        measurementRepository.deleteAll();
        measurementRepository.add(stale);

        mvc.perform(get(API + "/stations/ST-001/measurements/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warningLevel").value("UNKNOWN"));
    }

    @Test
    void aktuellsterMesswertAlsXml() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements/latest").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(xpath("/measurement/waterLevel").number(560.0))
                .andExpect(xpath("/measurement/warningLevel").string("CRITICAL"));
    }

    @Test
    void filterungNachZeitraum() throws Exception {
        // nur die Messung von vor 10 Minuten liegt in diesem Fenster
        mvc.perform(get(API + "/stations/ST-001/measurements")
                        .param("from", now.minus(15, ChronoUnit.MINUTES).toString())
                        .param("to", now.minus(5, ChronoUnit.MINUTES).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurements.length()").value(1))
                .andExpect(jsonPath("$.measurements[0].waterLevel").value(460.0));
    }

    @Test
    void ungueltigerZeitraumFromNachTo() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements")
                        .param("from", "2026-05-01T12:00:00Z")
                        .param("to", "2026-05-01T08:00:00Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void ungueltigesDatumsformat() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements").param("from", "gestern"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ungueltigeWarnstufe() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements").param("warningLevel", "ROT"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void messwerteNachWarnstufeFiltern() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements").param("warningLevel", "WARNING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurements.length()").value(1))
                .andExpect(jsonPath("$.measurements[0].warningLevel").value("WARNING"));
    }

    // ---------- limit ----------

    @Test
    void maximalesLimitIstErlaubt() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements").param("limit", "1000"))
                .andExpect(status().isOk());
    }

    @Test
    void zuGrossesLimit() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements").param("limit", "1001"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negativesLimit() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements").param("limit", "-5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void limitLiefertDieNeuestenMessungen() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/measurements").param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurements.length()").value(2))
                .andExpect(jsonPath("$.measurements[1].waterLevel").value(560.0));
    }

    // ---------- Format & Warnungen ----------

    @Test
    void nichtUnterstuetztesFormat() throws Exception {
        mvc.perform(get(API + "/stations").accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isNotAcceptable());
    }

    @Test
    void warnungenAbrufen() throws Exception {
        mvc.perform(get(API + "/alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alerts.length()").value(1))
                .andExpect(jsonPath("$.alerts[0].stationId").value("ST-001"))
                .andExpect(jsonPath("$.alerts[0].warningLevel").value("CRITICAL"));
    }

    @Test
    void warnungenNachFlussFiltern() throws Exception {
        mvc.perform(get(API + "/alerts").param("river", "Steyr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alerts.length()").value(0));
    }

    @Test
    void statistik() throws Exception {
        mvc.perform(get(API + "/stations/ST-001/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurementCount").value(3))
                .andExpect(jsonPath("$.minWaterLevel").value(300.0))
                .andExpect(jsonPath("$.maxWaterLevel").value(560.0))
                .andExpect(jsonPath("$.warningCount").value(1))
                .andExpect(jsonPath("$.criticalCount").value(1));
    }
}
