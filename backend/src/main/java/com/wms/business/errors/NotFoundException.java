package com.wms.business.errors;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
