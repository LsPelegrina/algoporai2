package org.acme.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record PaymentSummary(
        @JsonProperty("totalRequests") long totalRequests,
        @JsonProperty("totalAmount") BigDecimal totalAmount
) {}