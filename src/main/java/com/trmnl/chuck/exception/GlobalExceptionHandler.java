package com.trmnl.chuck.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(JokeReadException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleJokeReadException(JokeReadException e) {
        log.error("Failed to read joke from jokes.json", e);
        return Map.of("error", "Failed to read joke from storage");
    }


    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleIllegalStateException(IllegalStateException e) {
        log.error("Application failed to initialize joke repository", e);
        return Map.of("error", "Joke repository initialization failed");
    }

    @ExceptionHandler(NumberFormatException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleNumberFormatException(NumberFormatException e) {
        log.error("Failed to parse current_index.txt — file may be corrupted", e);
        return Map.of("error", "Joke index file is corrupted");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> handleGenericException(Exception e) {
        log.error("Unexpected error in Chuck Norris plugin", e);
        return Map.of("error", "Unexpected error occurred");
    }
}