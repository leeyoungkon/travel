package com.example.travel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private static final int MAX_RETRIES_ON_429 = 2;
    private static final long INITIAL_BACKOFF_MILLIS = 700L;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.model}")
    private String model;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://generativelanguage.googleapis.com")
            .build();

    public TravelPlanResponse createTravelPlan(String region) {
        String prompt = """
                %s 지역의 유명하거나 아름다운 여행지 5곳을 추천해줘.
                그리고 1박 2일 여행 일정을 만들어줘.
                응답은 한국어로 해줘.
                """.formatted(region);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        try {
            Map<?, ?> response = callGeminiWithRetry(requestBody);
            String aiText = extractText(response);
            return convertToSimpleResponse(region, aiText);
        } catch (WebClientResponseException.TooManyRequests e) {
            return buildFallbackResponse(
                    region,
                    "요청이 많아 AI 응답이 지연되고 있습니다. 잠시 후 다시 시도해 주세요."
            );
        } catch (WebClientResponseException e) {
            return buildFallbackResponse(
                    region,
                    "AI 서비스 호출 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요."
            );
        } catch (Exception e) {
            return buildFallbackResponse(
                    region,
                    "일시적인 오류가 발생했습니다. 잠시 후 다시 시도해 주세요."
            );
        }
    }

    private Map<?, ?> callGeminiWithRetry(Map<String, Object> requestBody) {
        long backoff = INITIAL_BACKOFF_MILLIS;

        for (int attempt = 0; attempt <= MAX_RETRIES_ON_429; attempt++) {
            try {
                return webClient.post()
                        .uri("/v1beta/models/" + model + ":generateContent?key=" + apiKey)
                        .bodyValue(requestBody)
                        .retrieve()
                        .bodyToMono(Map.class)
                        .block();
            } catch (WebClientResponseException.TooManyRequests e) {
                if (attempt == MAX_RETRIES_ON_429) {
                    throw e;
                }
                sleepQuietly(backoff);
                backoff *= 2;
            }
        }

        throw new IllegalStateException("Gemini 호출 재시도 로직이 비정상 종료되었습니다.");
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("재시도 대기 중 인터럽트가 발생했습니다.", e);
        }
    }

    private String extractText(Map<?, ?> response) {
        if (response == null) {
            return "AI 응답을 받지 못했습니다.";
        }

        try {
            List<?> candidates = (List<?>) response.get("candidates");
            Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
            Map<?, ?> content = (Map<?, ?>) candidate.get("content");
            List<?> parts = (List<?>) content.get("parts");
            Map<?, ?> part = (Map<?, ?>) parts.get(0);
            Object text = part.get("text");
            return text == null ? "AI 응답을 읽을 수 없습니다." : text.toString();
        } catch (Exception e) {
            return "AI 응답을 읽을 수 없습니다.";
        }
    }

    private TravelPlanResponse buildFallbackResponse(String region, String message) {
        return new TravelPlanResponse(
                region,
                List.of(
                        new PlaceDto("요청 처리 안내", message, "외부 AI API 호출 제한 또는 일시적 장애")
                ),
                List.of(
                        new DayPlanDto(1, List.of("요청 재시도"), message),
                        new DayPlanDto(2, List.of("잠시 후 다시 요청"), message)
                )
        );
    }

    private TravelPlanResponse convertToSimpleResponse(String region, String aiText) {
        return new TravelPlanResponse(
                region,
                List.of(
                        new PlaceDto("AI 추천 결과", aiText, "Gemini API가 생성한 여행 추천입니다.")
                ),
                List.of(
                        new DayPlanDto(1, List.of("AI 추천 일정 참고"), aiText),
                        new DayPlanDto(2, List.of("AI 추천 일정 참고"), aiText)
                )
        );
    }
}
