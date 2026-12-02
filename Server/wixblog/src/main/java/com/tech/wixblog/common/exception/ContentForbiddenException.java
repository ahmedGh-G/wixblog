package com.tech.wixblog.common.exception;

public class ContentForbiddenException extends RuntimeException {
    public ContentForbiddenException (String message) {
        super(message);
    }
}
