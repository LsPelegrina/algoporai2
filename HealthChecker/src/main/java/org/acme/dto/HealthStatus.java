package org.acme.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HealthStatus(
        @JsonProperty("failing") boolean failing,
        @JsonProperty("minResponseTime") int minResponseTime
) {}