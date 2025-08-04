package org.acme.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentSummaryResponse(
        @JsonProperty("default") PaymentSummary defaultProcessor,
        @JsonProperty("fallback") PaymentSummary fallbackProcessor
) {}