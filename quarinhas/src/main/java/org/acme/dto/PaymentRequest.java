package org.acme.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentRequest(UUID correlationId, BigDecimal amount, Instant requestedAt) {
}