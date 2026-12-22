package com.bebrample.diva.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> HandleAllUncaughtExceptions(Exception e) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ErrorResponse response = buildResponse(status, e);
        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(ResourcesNotFoundException.class)
    public ResponseEntity<ErrorResponse> HandleResourcesNotFound(ResourcesNotFoundException e) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        ErrorResponse response = buildResponse(status, e);
        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(DuplicateResourcesException.class)
    public ResponseEntity<ErrorResponse> HandleDuplicates(DuplicateResourcesException e) {
        HttpStatus status = HttpStatus.CONFLICT;
        ErrorResponse response = buildResponse(status, e);
        return new ResponseEntity<>(response, status);

    }

    @ExceptionHandler(NotEnoughAuthoritiesException.class)
    public ResponseEntity<ErrorResponse> HandleNotEnoughAuthorities(NotEnoughAuthoritiesException e) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        ErrorResponse response = buildResponse(status, e);
        return new ResponseEntity<>(response, status);
    }

    private ErrorResponse buildResponse(HttpStatus status, Exception e){
        return new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                e.getMessage()
        );
    }
}
