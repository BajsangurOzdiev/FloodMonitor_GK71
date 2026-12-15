package com.tgm.bozdiev.repository;

import com.tgm.bozdiev.model.Measurement;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Speichert alle Messungen im Arbeitsspeicher, gruppiert nach Station. */
@Repository
public class MeasurementRepository {
    private final Map<String, List<Measurement>> data = new ConcurrentHashMap<>();

    public void add(Measurement m) {
        data.computeIfAbsent(m.getStationId(), k -> new CopyOnWriteArrayList<>()).add(m);
    }

    // älteste zuerst (der Service verlässt sich darauf)
    public List<Measurement> findByStation(String stationId) {
        return data.getOrDefault(stationId, List.of()).stream()
                .sorted(Comparator.comparing(Measurement::getTimestamp))
                .toList();
    }

    public Optional<Measurement> findLatest(String stationId) {
        List<Measurement> list = findByStation(stationId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(list.size() - 1));
    }

    public void deleteAll() { data.clear(); }   // für Tests
}
