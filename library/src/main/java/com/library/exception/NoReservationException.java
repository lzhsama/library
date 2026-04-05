package com.library.exception;

public class NoReservationException extends RuntimeException {
    public NoReservationException(String message) {
        super(message);
    }
}

