package com.tgm.bozdiev.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import java.time.Instant;

// XML-Wurzelelement heißt <alert> (in JSON hat das keine Auswirkung)
@JsonRootName("alert")
@JsonPropertyOrder({"stationId", "stationName", "river", "timestamp", "waterLevel", "criticalWaterLevel", "warningLevel", "message"})   // feste Reihenfolge wie in der Aufgabenstellung
public class Alert {
    private String stationId;
    private String stationName;
    private String river;
    private Instant timestamp;
    private double waterLevel;
    private double criticalWaterLevel;
    private WarningLevel warningLevel;
    private String message;

    public Alert() {}

    public String getStationId() { return stationId; }
    public void setStationId(String v) { this.stationId = v; }
    public String getStationName() { return stationName; }
    public void setStationName(String v) { this.stationName = v; }
    public String getRiver() { return river; }
    public void setRiver(String v) { this.river = v; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant v) { this.timestamp = v; }
    public double getWaterLevel() { return waterLevel; }
    public void setWaterLevel(double v) { this.waterLevel = v; }
    public double getCriticalWaterLevel() { return criticalWaterLevel; }
    public void setCriticalWaterLevel(double v) { this.criticalWaterLevel = v; }
    public WarningLevel getWarningLevel() { return warningLevel; }
    public void setWarningLevel(WarningLevel v) { this.warningLevel = v; }
    public String getMessage() { return message; }
    public void setMessage(String v) { this.message = v; }
}