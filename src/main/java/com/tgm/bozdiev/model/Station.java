package com.tgm.bozdiev.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonProperty;

// XML-Wurzelelement heißt <station> (in JSON hat das keine Auswirkung)
@JsonRootName("station")
@JsonPropertyOrder({"id", "name", "river", "location", "normalWaterLevel", "warningWaterLevel", "criticalWaterLevel", "isActive"})   // feste Reihenfolge wie in der Aufgabenstellung
public class Station {
    private String id;
    private String name;
    private String river;
    private Location location;
    private double normalWaterLevel;
    private double warningWaterLevel;
    private double criticalWaterLevel;
    private boolean active = true;

    public Station() {}
    public Station(String id, String name, String river, Location location,
                   double normal, double warning, double critical, boolean active) {
        this.id = id;
        this.name = name;
        this.river = river;
        this.location = location;
        this.normalWaterLevel = normal;
        this.warningWaterLevel = warning;
        this.criticalWaterLevel = critical;
        this.active = active;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRiver() { return river; }
    public void setRiver(String river) { this.river = river; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    public double getNormalWaterLevel() { return normalWaterLevel; }
    public void setNormalWaterLevel(double v) { this.normalWaterLevel = v; }
    public double getWarningWaterLevel() { return warningWaterLevel; }
    public void setWarningWaterLevel(double v) { this.warningWaterLevel = v; }
    public double getCriticalWaterLevel() { return criticalWaterLevel; }
    public void setCriticalWaterLevel(double v) { this.criticalWaterLevel = v; }

    // @JsonProperty: im JSON/XML heißt das Feld "isActive" (nicht "active")
    @JsonProperty("isActive")
    public boolean isActive() { return active; }
    @JsonProperty("isActive")
    public void setActive(boolean active) { this.active = active; }
}