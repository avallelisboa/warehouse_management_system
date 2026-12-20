package com.wms.dataaccess;

public record DatabaseConfiguration(String jdbcUrl, String username, String password) {
    public DatabaseConfiguration {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new IllegalArgumentException("Database JDBC URL is required");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Database username is required");
        }
        if (password == null) {
            throw new IllegalArgumentException("Database password is required");
        }
    }
}
