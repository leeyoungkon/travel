package com.example.travel;


import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/travel")
@CrossOrigin(origins = "*")
public class TravelController {

    private final GeminiService geminiService;

    public TravelController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/plan")
    public TravelPlanResponse getTravelPlan(@RequestParam String region) {
        return geminiService.createTravelPlan(region);
    }
}