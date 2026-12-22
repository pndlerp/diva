package com.bebrample.diva.common.exception;


import java.time.Instant;

public record ErrorResponse(int status,
                            Instant timestamp,
                            String error,
                            String message) {

    public ErrorResponse(int status, String error, String message){
        this(status, Instant.now(), error, message);
    }
}
