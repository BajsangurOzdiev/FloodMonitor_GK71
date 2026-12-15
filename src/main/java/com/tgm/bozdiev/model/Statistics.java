package com.tgm.bozdiev.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import java.time.Instant;

// XML-Wurzelelement heißt <statistics> (in JSON hat das keine Auswirkung)
@JsonInclude(JsonInclude.Include.NON_NULL)   // from/to weglassen, wenn nicht gesetzt
@JsonRootName("statistics")
@JsonPropertyOrder({"stationId", "from", "to", "measurementCount", "minWaterLevel", "maxWaterLevel", "avgWaterLevel", "avgFlowRate", "totalRainfall", "warningCount", "criticalCount"})   // feste Reihenfolge wie in der Aufgabenstellung
public class Statistics {
    private String stationId;
    private Instant from;
    private Instant to;
    private long measurementCount;
    private double minWaterLevel;
    private double maxWaterLevel;
    private double avgWaterLevel;
    private double avgFlowRate;
    private double totalRainfall;
    private long warningCount;
    private long criticalCount;

    public Statistics() {}

    public String getStationId() { return stationId; }
    public void setStationId(String v) { this.stationId = v; }
    public Instant getFrom() { return from; }
    public void setFrom(Instant v) { this.from = v; }
    public Instant getTo() { return to; }
    public void setTo(Instant v) { this.to = v; }
    public long getMeasurementCount() { return measurementCount; }
    public void setMeasurementCount(long v) { this.measurementCount = v; }
    public double getMinWaterLevel() { return minWaterLevel; }
    public void setMinWaterLevel(double v) { this.minWaterLevel = v; }
    public double getMaxWaterLevel() { return maxWaterLevel; }
    public void setMaxWaterLevel(double v) { this.maxWaterLevel = v; }
    public double getAvgWaterLevel() { return avgWaterLevel; }
    public void setAvgWaterLevel(double v) { this.avgWaterLevel = v; }
    public double getAvgFlowRate() { return avgFlowRate; }
    public void setAvgFlowRate(double v) { this.avgFlowRate = v; }
    public double getTotalRainfall() { return totalRainfall; }
    public void setTotalRainfall(double v) { this.totalRainfall = v; }
    public long getWarningCount() { return warningCount; }
    public void setWarningCount(long v) { this.warningCount = v; }
    public long getCriticalCount() { return criticalCount; }
    public void setCriticalCount(long v) { this.criticalCount = v; }
}