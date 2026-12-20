package com.wms.servicelayer.identity;


public final class CompanyCommands {
    private CompanyCommands() {}

    public record Create(String code, String name) {}
    public record Update(long version, String code, String name, boolean active) {}
    public record Deactivate(long version) {}
    public record Search(int page, int size, String sortBy, String sortDirection, String search) {}
}
