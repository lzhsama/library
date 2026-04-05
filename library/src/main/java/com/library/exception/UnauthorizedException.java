package com.library.exception;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException() {
        super("未授权的访问");
    }

    public UnauthorizedException(String message) {
        super(message);
    }
}

