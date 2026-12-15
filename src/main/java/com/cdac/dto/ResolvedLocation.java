package com.cdac.dto;

import java.util.Map;
import java.util.UUID;
import lombok.Getter;

@Getter
public class ResolvedLocation {
    private final String selection = UUID.randomUUID().toString();
    private final String address;
    private final Map<String, String> fields;
    private final boolean gps;

    public ResolvedLocation(String address, Map<String, String> fields, boolean gps) {
        this.address = address;
        this.fields = fields;
        this.gps = gps;
    }
}
