package com.cleanarchitecture.integration;

import com.cleanarchitecture.WebApiApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

/**
 * Runs the real API against a Testcontainers PostgreSQL over real HTTP.
 * Rate limits are raised so tests never hit 429.
 */
@SpringBootTest(
    classes = WebApiApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "rate-limiting.global.permit-limit=100000",
        "rate-limiting.authentication.permit-limit=100000",
        "spring.flyway.enabled=true",
        "jwt.secret=super-duper-secret-value-that-should-be-in-user-secrets",
        "jwt.issuer=clean-architecture",
        "jwt.audience=developers",
        "jwt.expiration-in-minutes=60"
    })
@Import(TestcontainersConfiguration.class)
@AutoConfigureTestRestTemplate
public abstract class BaseIntegrationTest {

    public record Tokens(String accessToken, String refreshToken) {
    }

    public record RegisteredUser(UUID userId, Tokens tokens) {
    }

    @Autowired
    protected TestRestTemplate httpClient;

    protected RegisteredUser registerAndLogin() {
        String email = "user-%s@test.com".formatted(UUID.randomUUID());
        String password = "password123";

        ResponseEntity<UUID> registerResponse = httpClient.postForEntity(
            "/users/register",
            new RegisterRequest(email, "Integration", "Test", password),
            UUID.class);
        UUID userId = registerResponse.getBody();

        ResponseEntity<Tokens> loginResponse = httpClient.postForEntity(
            "/users/login",
            new LoginRequest(email, password),
            Tokens.class);

        return new RegisteredUser(userId, loginResponse.getBody());
    }

    protected HttpHeaders authHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        return headers;
    }

    protected <T> ResponseEntity<T> get(String path, String accessToken, Class<T> responseType) {
        return httpClient.exchange(
            path, HttpMethod.GET, new HttpEntity<>(authHeaders(accessToken)), responseType);
    }

    protected <T> ResponseEntity<T> post(
            String path, Object body, String accessToken, Class<T> responseType) {
        return httpClient.exchange(
            path, HttpMethod.POST, new HttpEntity<>(body, authHeaders(accessToken)), responseType);
    }

    protected <T> ResponseEntity<T> put(
            String path, Object body, String accessToken, Class<T> responseType) {
        return httpClient.exchange(
            path, HttpMethod.PUT, new HttpEntity<>(body, authHeaders(accessToken)), responseType);
    }

    protected <T> ResponseEntity<T> patch(String path, String accessToken, Class<T> responseType) {
        return httpClient.exchange(
            path, HttpMethod.PATCH, new HttpEntity<>(authHeaders(accessToken)), responseType);
    }

    protected <T> ResponseEntity<T> delete(String path, String accessToken, Class<T> responseType) {
        return httpClient.exchange(
            path, HttpMethod.DELETE, new HttpEntity<>(authHeaders(accessToken)), responseType);
    }

    public record RegisterRequest(String email, String firstName, String lastName, String password) {
    }

    public record LoginRequest(String email, String password) {
    }
}
