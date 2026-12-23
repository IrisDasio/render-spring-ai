package com.irisdasio.renderspringai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import java.util.List;
import java.util.Map;

@Service
public class GroqMenuService {
    private static final String MODEL = "openai/gpt-oss-120b";
    private final RestClient client;
    private final String apiKey;

    public GroqMenuService(@Value("${GROQ_API_KEY:}") String apiKey) {
        this.apiKey = apiKey;
        this.client = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1/chat/completions")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public String recommend(MenuRecommendationRequest request) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("서버에 GROQ_API_KEY 환경변수가 설정되지 않았습니다.");
        }
        String prompt = """
                오늘 점심 메뉴를 한국어로 추천해 주세요.
                추천 메뉴 하나를 먼저 제시하고 추천 이유, 맛과 구성, 어울리는 사이드를 설명한 뒤 대안 메뉴 2개를 제안하세요.
                실제 식당이나 가격을 확인한 것처럼 단정하지 말고, 간결하고 실용적으로 답변하세요.

                선호 취향: %s
                음식 종류: %s
                제외할 음식 및 알레르기: %s
                1인 예산: %s
                추가 요청: %s
                """.formatted(value(request.preference(), "특별한 선호 없음"),
                value(request.category(), "자유롭게 추천"),
                value(request.exclude(), "없음"),
                value(request.budget(), "제한 없음"),
                value(request.extra(), "없음"));
        Map<String, Object> payload = Map.of(
                "model", MODEL,
                "temperature", 0.8,
                "max_completion_tokens", 1200,
                "reasoning_effort", "low",
                "include_reasoning", false,
                "messages", List.of(
                        Map.of("role", "system", "content", "당신은 센스 있고 실용적인 한국 점심 메뉴 큐레이터입니다."),
                        Map.of("role", "user", "content", prompt)
                )
        );
        try {
            Map<?, ?> response = client.post()
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .body(payload).retrieve().body(Map.class);
            if (response == null || !(response.get("choices") instanceof List<?> choices)
                    || choices.isEmpty() || !(choices.get(0) instanceof Map<?, ?> choice)
                    || !(choice.get("message") instanceof Map<?, ?> message)
                    || !(message.get("content") instanceof String content) || content.isBlank()) {
                throw new IllegalStateException("Groq API에서 추천 결과를 받지 못했습니다.");
            }
            return content.trim();
        } catch (RestClientResponseException exception) {
            throw new IllegalStateException("Groq API 요청에 실패했습니다. (HTTP " + exception.getStatusCode().value() + ")", exception);
        }
    }

    private String value(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
