package com.wms.servicelayer.identity;


public final class UserCommands {
    private UserCommands() {}

    public record Create(String username, String email, String displayName, String password,
                         String systemRole, boolean mustChangePassword) {}
    public record Update(long version, String username, String email, String displayName,
                         String systemRole, boolean active, boolean mustChangePassword) {}
    public record Deactivate(long version) {}
    public record ChangePassword(long version, String currentPassword, String newPassword) {}
    public record ResetPassword(long version, String newPassword, boolean mustChangePassword) {}
}
