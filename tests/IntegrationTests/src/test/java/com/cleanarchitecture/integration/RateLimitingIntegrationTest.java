package com.cleanarchitecture.integration;

import com.cleanarchitecture.WebApiApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pins the 429 contract of the authentication rate-limit policy with a low
 * permit limit; the shared BaseIntegrationTest context raises the limits and
 * can never exercise this path.
 */
@SpringBootTest(
    classes = WebApiApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "rate-limiting.global.permit-limit=1000",
        "rate-limiting.authentication.permit-limit=3",
        "spring.flyway.enabled=true",
        "jwt.secret=super-duper-secret-value-that-should-be-in-user-secrets",
        "jwt.issuer=clean-architecture",
        "jwt.audience=developers",
        "jwt.expiration-in-minutes=60"
    })
@Import(TestcontainersConfiguration.class)
@AutoConfigureTestRestTemplate
class RateLimitingIntegrationTest {

    private record LoginRequest(String email, String password) {
    }

    @Autowired
    private TestRestTemplate httpClient;

    @Test
    void login_shouldReturnTooManyRequests_whenAuthLimitIsExceeded() {
        // Arrange
        LoginRequest request = new LoginRequest("rate-limit@test.com", "irrelevant");

        // Act
        ResponseEntity<String> lastResponse = null;
        for (int attempt = 0; attempt < 4; attempt++) {
            lastResponse = httpClient.postForEntity("/users/login", request, String.class);
        }

        // Assert
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }
}
