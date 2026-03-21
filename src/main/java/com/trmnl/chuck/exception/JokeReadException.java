package com.trmnl.chuck.exception;

public class JokeReadException extends RuntimeException {
    public JokeReadException(String message, Throwable cause) {
        super(message, cause);
    }
}