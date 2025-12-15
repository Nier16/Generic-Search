package com.example.resource.exception;

public abstract class ResourceException {

    public static class ResourceNotFound extends HttpException {
        public ResourceNotFound(String id) {
            super(ErrorMessageResolver.RESOURCE_NOTFOUND.getErrorMessage(), id);
        }
    }
}
