package com.tgm.bozdiev.exception;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;

import java.time.Instant;

/**
 * Einheitliche Fehlerantwort (JSON oder XML, je nach Accept-Header).
 * Beispiel: {"timestamp":"...","status":404,"error":"Not Found","message":"...","path":"..."}
 */
@JsonRootName("error")
@JsonPropertyOrder({"timestamp", "status", "error", "message", "path"})   // feste Reihenfolge wie in der Aufgabenstellung
public class ErrorResponse {
    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    public ErrorResponse() {}
    public ErrorResponse(Instant timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public Instant getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
}
