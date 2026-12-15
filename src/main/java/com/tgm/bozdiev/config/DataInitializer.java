package com.tgm.bozdiev.config;

import com.tgm.bozdiev.model.Location;
import com.tgm.bozdiev.model.Station;
import com.tgm.bozdiev.repository.StationRepository;
import com.tgm.bozdiev.service.SimulationService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.init-data", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final StationRepository repo;
    private final SimulationService simulation;

    public DataInitializer(StationRepository repo, SimulationService simulation) {
        this.repo = repo;
        this.simulation = simulation;
    }

    @Override
    public void run(String... args) {
        repo.save(new Station("ST-001", "Pegelturm Linz", "Donau", new Location(48.3069, 14.2858), 300, 450, 550, true));
        repo.save(new Station("ST-002", "Wehr Steyr", "Steyr", new Location(48.0769, 14.4181), 150, 250, 350, true));
        repo.save(new Station("ST-003", "Messstelle Krems", "Donau", new Location(48.409, 15.6), 250, 400, 500, true));
        repo.save(new Station("ST-004", "Pegel Salzburg", "Salzach", new Location(47.795, 13.047), 200, 350, 480, true));

        // sofort eine erste Messung pro Station
        repo.findAll().forEach(simulation::generateNextMeasurement);
    }
}