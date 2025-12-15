package com.example.resource.genericsearcher.exception;

public class BadConfigException extends RuntimeException {

  public BadConfigException(String message, Throwable source) {
    super(message, source);
  }

  public BadConfigException(String message, Object... messageParams) {
    super(String.format(message, messageParams));
  }
}
