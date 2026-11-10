package com.orienting.service.exception;

public class NoExistedException extends RuntimeException {
    public NoExistedException(String message) {
        super(message);
    }
}
