package com.cleanarchitecture.webapi.infrastructure;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

/**
 * Exports to an OTLP-compatible backend only when an endpoint is configured via
 * the standard OTEL_EXPORTER_OTLP_ENDPOINT variable.
 */
public final class OtlpExporterEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String endpoint = environment.getProperty("OTEL_EXPORTER_OTLP_ENDPOINT");
        if (endpoint == null || endpoint.isBlank()) {
            environment.getPropertySources().addFirst(new MapPropertySource(
                "otlpExporterGate",
                Map.of(
                    "management.otlp.metrics.export.enabled", "false",
                    "management.tracing.export.enabled", "false",
                    "management.logging.export.otlp.enabled", "false",
                    "management.otlp.logging.export.enabled", "false")));
        }
    }
}
