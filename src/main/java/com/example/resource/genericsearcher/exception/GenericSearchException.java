package com.example.resource.genericsearcher.exception;


import com.example.resource.exception.ErrorMessageResolver;
import com.example.resource.exception.HttpException;

public class GenericSearchException extends HttpException {
    public GenericSearchException(String message, Object... messageParams) {
        super(ErrorMessageResolver.BAD_GENERIC_SEARCH_FORMAT.getCode(), ErrorMessageResolver.BAD_GENERIC_SEARCH_FORMAT.getStatus(), String.format(message, messageParams));
    }
}
