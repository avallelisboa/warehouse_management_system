package com.wms.servicelayer.identity;


public final class MembershipCommands {
    private MembershipCommands() {}

    public record Assign(long userId, long companyId, String role) {}
    public record Update(long version, String role, boolean active) {}
}
