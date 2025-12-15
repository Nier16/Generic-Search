package com.example.resource.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class HttpException extends Exception {
    private final String code;
    private final HttpStatus status;

    public HttpException(String code, HttpStatus status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public HttpException(ErrorMessage errorMessage, Object... formatData) {
        this(errorMessage.code(), errorMessage.status(), errorMessage.message().formatted(formatData));
    }

    public HttpException(String code, HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.status = status;
    }

    public HttpException(String code, String message) {
        super(message);
        this.code = code;
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
