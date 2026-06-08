package com.example.travel;

import java.util.List;

public class TravelPlanResponse {
    private String region;
    private List<PlaceDto> famousPlaces;
    private List<DayPlanDto> itinerary;

    public TravelPlanResponse() {}

    public TravelPlanResponse(String region, List<PlaceDto> famousPlaces, List<DayPlanDto> itinerary) {
        this.region = region;
        this.famousPlaces = famousPlaces;
        this.itinerary = itinerary;
    }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public List<PlaceDto> getFamousPlaces() { return famousPlaces; }
    public void setFamousPlaces(List<PlaceDto> famousPlaces) { this.famousPlaces = famousPlaces; }

    public List<DayPlanDto> getItinerary() { return itinerary; }
    public void setItinerary(List<DayPlanDto> itinerary) { this.itinerary = itinerary; }
}
