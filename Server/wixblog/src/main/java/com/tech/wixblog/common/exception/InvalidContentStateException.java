package com.tech.wixblog.common.exception;

public class InvalidContentStateException extends RuntimeException {
    public InvalidContentStateException (String message) {
        super(message);
    }
}
