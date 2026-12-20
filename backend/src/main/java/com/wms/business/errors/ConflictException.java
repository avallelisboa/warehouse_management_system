package com.wms.business.errors;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
