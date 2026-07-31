package com.cleanarchitecture.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SystemIntegrationTest extends BaseIntegrationTest {

    private static final String CORRELATION_ID_HEADER = "Correlation-Id";

    @Test
    void health_shouldBePublicAndReportUp() {
        ResponseEntity<String> response = httpClient.getForEntity("/health", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"status\":\"UP\"");
    }

    @Test
    void correlationId_shouldNotBeEchoedOnResponse() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(CORRELATION_ID_HEADER, UUID.randomUUID().toString());

        ResponseEntity<String> response = httpClient.exchange(
            "/health",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            String.class);

        assertThat(response.getHeaders().getFirst(CORRELATION_ID_HEADER)).isNull();
    }
}
