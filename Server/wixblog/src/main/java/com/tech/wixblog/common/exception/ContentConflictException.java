package com.tech.wixblog.common.exception;

public class ContentConflictException extends RuntimeException {
    public ContentConflictException (String message) {
        super(message);
    }
}
