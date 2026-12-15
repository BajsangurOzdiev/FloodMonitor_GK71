package com.tgm.bozdiev.controller;

import com.tgm.bozdiev.exception.InvalidParameterException;
import com.tgm.bozdiev.model.WarningLevel;

public class RequestParams {

    // Text -> Enum; leer = kein Filter; falsch = 400
    public static WarningLevel parseWarningLevel(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return WarningLevel.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidParameterException(
                    "Ungültige Warnstufe: " + value + " (erlaubt: NORMAL, WARNING, CRITICAL, UNKNOWN)");
        }
    }
}