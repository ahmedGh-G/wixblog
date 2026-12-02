package com.tech.wixblog.common.exception;

// Custom runtime exception helper class
public class TokenRefreshException extends RuntimeException {
    public TokenRefreshException (String message, String token) {
        super(String.format("Failed for [%s]: [%s]", token, message));
    }
}
