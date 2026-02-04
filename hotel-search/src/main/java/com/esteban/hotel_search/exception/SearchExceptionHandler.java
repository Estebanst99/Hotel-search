package com.esteban.hotel_search.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class SearchExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(SearchExceptionHandler.class);
    public static final String TIMESTAMP = "timestamp";
    public static final String STATUS = "status";
    public static final String ERROR = "error";
    public static final String MESSAGE = "message";


    @ExceptionHandler(SearchNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSearchNotFoundException(SearchNotFoundException ex) {
        LOGGER.error("SearchNotFoundException: {}", ex.getMessage());
        Map<String, Object> body = new HashMap<>();
        body.put(TIMESTAMP, Instant.now().toString());
        body.put(STATUS, HttpStatus.NOT_FOUND.value());
        body.put(ERROR, "Not Found");
        body.put(MESSAGE, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        LOGGER.error("Validacion error: {}", ex.getMessage());
        Map<String, Object> body = new HashMap<>();
        body.put(TIMESTAMP, Instant.now().toString());
        body.put(STATUS, HttpStatus.BAD_REQUEST.value());
        body.put(ERROR, "Bad Request");
        body.put(MESSAGE, "Validacion failed");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(SearchRequestValidatorException.class)
    public ResponseEntity<Map<String, Object>> handleSearchRequestValidatorException(SearchRequestValidatorException ex) {
        LOGGER.error("SearchRequestValidatorException: {}", ex.getMessage());
        Map<String, Object> body = new HashMap<>();
        body.put(TIMESTAMP, Instant.now().toString());
        body.put(STATUS, HttpStatus.BAD_REQUEST.value());
        body.put(ERROR, "Bad Request");
        body.put(MESSAGE, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(SearchMapperException.class)
    public ResponseEntity<Map<String, Object>> handleSearchMapperException(SearchMapperException ex) {
        LOGGER.error("SearchMapperException: {}", ex.getMessage());
        Map<String, Object> body = new HashMap<>();
        body.put(TIMESTAMP, Instant.now().toString());
        body.put(STATUS, HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put(ERROR, "Internal Server Error");
        body.put(MESSAGE, "Error procesando search data: " + ex.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }


    //Si pasa algo que no esta bajo control,devolver ISE
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        LOGGER.error("Unexpected error: ", ex);
        Map<String, Object> body = new HashMap<>();
        body.put(TIMESTAMP, Instant.now().toString());
        body.put(STATUS, HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put(ERROR, "Internal Server Error");
        body.put(MESSAGE, "Unexpected error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }


}
