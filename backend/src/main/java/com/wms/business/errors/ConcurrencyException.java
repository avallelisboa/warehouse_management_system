package com.wms.business.errors;

public class ConcurrencyException extends RuntimeException {
    public ConcurrencyException(String message) { super(message); }
}
