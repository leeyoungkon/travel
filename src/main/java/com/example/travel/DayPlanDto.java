package com.example.travel;

import java.util.List;

public class DayPlanDto {
    private int day;
    private List<String> places;
    private String summary;

    public DayPlanDto() {}

    public DayPlanDto(int day, List<String> places, String summary) {
        this.day = day;
        this.places = places;
        this.summary = summary;
    }

    public int getDay() { return day; }
    public List<String> getPlaces() { return places; }
    public String getSummary() { return summary; }

    public void setDay(int day) { this.day = day; }
    public void setPlaces(List<String> places) { this.places = places; }
    public void setSummary(String summary) { this.summary = summary; }
}
