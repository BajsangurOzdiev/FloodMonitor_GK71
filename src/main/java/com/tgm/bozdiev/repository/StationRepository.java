package com.tgm.bozdiev.repository;

import com.tgm.bozdiev.model.Station;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Speichert die Stationen im Arbeitsspeicher (keine Datenbank nötig). */
@Repository
public class StationRepository {
    private final Map<String, Station> stations = new ConcurrentHashMap<>();

    public List<Station> findAll() {
        return stations.values().stream()
                .sorted(Comparator.comparing(Station::getId))
                .toList();
    }
    public Optional<Station> findById(String id) { return Optional.ofNullable(stations.get(id)); }
    public Station save(Station s) { stations.put(s.getId(), s); return s; }
    public void deleteAll() { stations.clear(); }   // für Tests
}
