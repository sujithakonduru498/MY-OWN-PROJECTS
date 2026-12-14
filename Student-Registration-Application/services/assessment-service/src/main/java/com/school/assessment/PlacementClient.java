package com.school.assessment;

import com.school.assessment.AssessmentModels.ExamEvaluatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PlacementClient {
    private final RestClient restClient;

    public PlacementClient(@Value("${assessment.placement-base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public void publishEvaluation(ExamEvaluatedEvent event) {
        restClient.post()
                .uri("/api/v1/internal/exam-evaluated")
                .body(event)
                .retrieve()
                .toBodilessEntity();
    }
}
