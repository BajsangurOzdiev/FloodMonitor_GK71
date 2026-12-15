package com.tgm.bozdiev.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import java.time.Instant;

// XML-Wurzelelement heißt <measurement> (in JSON hat das keine Auswirkung)
@JsonRootName("measurement")
@JsonPropertyOrder({"stationId", "timestamp", "waterLevel", "flowRate", "rainfall", "temperature", "batteryLevel", "status", "warningLevel"})   // feste Reihenfolge wie in der Aufgabenstellung
public class Measurement {
    private String stationId;
    private Instant timestamp;
    private double waterLevel;
    private double flowRate;
    private double rainfall;
    private double temperature;
    private double batteryLevel;
    private StationStatus status;
    private WarningLevel warningLevel;

    public Measurement() {}

    public String getStationId() { return stationId; }
    public void setStationId(String v) { this.stationId = v; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant v) { this.timestamp = v; }
    public double getWaterLevel() { return waterLevel; }
    public void setWaterLevel(double v) { this.waterLevel = v; }
    public double getFlowRate() { return flowRate; }
    public void setFlowRate(double v) { this.flowRate = v; }
    public double getRainfall() { return rainfall; }
    public void setRainfall(double v) { this.rainfall = v; }
    public double getTemperature() { return temperature; }
    public void setTemperature(double v) { this.temperature = v; }
    public double getBatteryLevel() { return batteryLevel; }
    public void setBatteryLevel(double v) { this.batteryLevel = v; }
    public StationStatus getStatus() { return status; }
    public void setStatus(StationStatus v) { this.status = v; }
    public WarningLevel getWarningLevel() { return warningLevel; }
    public void setWarningLevel(WarningLevel v) { this.warningLevel = v; }
}