package com.example.travel;

public class PlaceDto {
    private String name;
    private String description;
    private String reason;

    public PlaceDto() {}

    public PlaceDto(String name, String description, String reason) {
        this.name = name;
        this.description = description;
        this.reason = reason;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getReason() { return reason; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setReason(String reason) { this.reason = reason; }
}
