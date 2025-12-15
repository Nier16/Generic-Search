package com.example.resource.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.Properties;

@AllArgsConstructor
@Getter
public enum ErrorMessageResolver {

    ERROR_MESSAGE_DOES_NOT_EXIST("resource.error.0001", HttpStatus.INTERNAL_SERVER_ERROR),
    RESOURCE_NOTFOUND("resource.error.1000", HttpStatus.NOT_FOUND),
    BAD_GENERIC_SEARCH_FORMAT("resource.error.0002", HttpStatus.BAD_REQUEST);

    private static final String MESSAGES_FILE = "messages.properties";
    private static final Properties PROPERTIES = new Properties();

    private final String code;
    private final HttpStatus status;


    static {
        resolveMessages();
    }

    private static void resolveMessages() {
        try (InputStream inputStream = ErrorMessageResolver.class.getClassLoader().getResourceAsStream(MESSAGES_FILE)) {
            PROPERTIES.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public ErrorMessage getErrorMessage() throws ConfigurationException {
        return Optional.of(PROPERTIES.getProperty(code))
                .map(message -> new ErrorMessage(message, status, code))
                .orElseThrow(() -> new ConfigurationException(ERROR_MESSAGE_DOES_NOT_EXIST.getErrorMessage().message().formatted(code)));
    }

}
