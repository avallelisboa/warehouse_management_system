package com.wms.business.identity;

public interface PasswordHasher {
    String hash(String password);
    boolean matches(String password, String encodedPassword);
}
