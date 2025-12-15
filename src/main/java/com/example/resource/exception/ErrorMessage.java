package com.example.resource.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ErrorMessage(String message, HttpStatus status, String code, LocalDateTime timestamp) {
    public ErrorMessage(String message, HttpStatus status, String code) {
        this(message, status, code, LocalDateTime.now());
    }
}
