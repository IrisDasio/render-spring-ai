package com.irisdasio.renderspringai;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/menu")
public class MenuRecommendationController {
    private final GroqMenuService service;
    public MenuRecommendationController(GroqMenuService service) { this.service = service; }

    @PostMapping("/recommend")
    public MenuRecommendationResponse recommend(@RequestBody MenuRecommendationRequest request) {
        try {
            return new MenuRecommendationResponse(service.recommend(request));
        } catch (IllegalStateException exception) {
            HttpStatus status = exception.getMessage() != null && exception.getMessage().contains("GROQ_API_KEY")
                    ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.BAD_GATEWAY;
            throw new ResponseStatusException(status, exception.getMessage());
        }
    }
}
