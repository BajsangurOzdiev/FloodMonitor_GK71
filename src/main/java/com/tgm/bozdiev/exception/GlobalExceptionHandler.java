package com.tgm.bozdiev.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Zentrale Fehlerbehandlung: jede Exception wird hier in eine ErrorResponse
 * mit passendem HTTP-Statuscode umgewandelt. Es werden nie Stacktraces ausgegeben.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // baut die einheitliche Fehlerantwort; forceJson=true erzwingt JSON
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message,
                                                HttpServletRequest req, boolean forceJson) {
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(status);
        if (forceJson) builder.contentType(MediaType.APPLICATION_JSON);
        return builder.body(new ErrorResponse(Instant.now().truncatedTo(ChronoUnit.SECONDS), status.value(),
                status.getReasonPhrase(), message, req.getRequestURI()));
    }

    // 404: unbekannte Station / keine Messung
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(NotFoundException e, HttpServletRequest r) {
        return build(HttpStatus.NOT_FOUND, e.getMessage(), r, false);
    }

    // 404: Pfad existiert gar nicht (z.B. /api/v1/xyz)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> noResource(NoResourceFoundException e, HttpServletRequest r) {
        return build(HttpStatus.NOT_FOUND, "Pfad " + r.getRequestURI() + " existiert nicht", r, false);
    }

    // 400: eigene Validierung (Zeitraum, limit, Warnstufe, Datumsformat)
    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<ErrorResponse> invalid(InvalidParameterException e, HttpServletRequest r) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage(), r, false);
    }

    // 400: falscher Datentyp, z.B. limit=abc oder isActive=vielleicht
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> typeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest r) {
        return build(HttpStatus.BAD_REQUEST,
                "Ungültiger Wert für Parameter '" + e.getName() + "': " + e.getValue(), r, false);
    }

    // 405: z.B. POST auf einen GET-Endpunkt
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> methodNotAllowed(HttpRequestMethodNotSupportedException e, HttpServletRequest r) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Methode " + e.getMethod() + " ist hier nicht erlaubt", r, false);
    }

    // 406: Client verlangt ein Format, das wir nicht liefern (z.B. Accept: text/csv)
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErrorResponse> notAcceptable(HttpMediaTypeNotAcceptableException e, HttpServletRequest r) {
        return build(HttpStatus.NOT_ACCEPTABLE,
                "Format nicht unterstützt. Erlaubt: application/json, application/xml", r, true);
    }

    // 415: Client schickt einen Body in einem Format, das wir nicht lesen können
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> unsupported(HttpMediaTypeNotSupportedException e, HttpServletRequest r) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Medientyp nicht unterstützt", r, true);
    }

    // 500: alles Unerwartete – Details nur im Server-Log, nie an den Client
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> other(Exception e, HttpServletRequest r) {
        log.error("Unerwarteter Fehler bei {}", r.getRequestURI(), e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Interner Fehler", r, true);
    }
}
