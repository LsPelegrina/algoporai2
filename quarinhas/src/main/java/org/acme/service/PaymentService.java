package org.acme.service;

import io.smallrye.mutiny.TimeoutException;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.acme.client.PaymentProcessDefault;
import org.acme.client.PaymentProcessFallback;
import org.acme.dto.PaymentRequest;
import org.acme.dto.PaymentResult;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class PaymentService {

    @Inject
    @RestClient
    PaymentProcessDefault defaultProcessor;

    @Inject
    @RestClient
    PaymentProcessFallback fallbackProcessor;

    @Inject
    SummaryService summaryService;

    @Timeout(value = 5000, unit = ChronoUnit.MILLIS)
    @Retry(maxRetries = 15, delay = 350, delayUnit = ChronoUnit.MILLIS, abortOn = TimeoutException.class)
    @Fallback(fallbackMethod = "processWithFallback")
    @CircuitBreaker(requestVolumeThreshold = 50, failureRatio = 0.5, delay = 2, delayUnit = ChronoUnit.SECONDS)
    // --- FIM DA OTIMIZAÇÃO FINAL ---
    public Uni<PaymentResult> processPayment(UUID correlationId, BigDecimal amount, Instant requestedAt) {
        var request = new PaymentRequest(correlationId, amount, requestedAt);
        return defaultProcessor.process(request)
                .onItem().transformToUni(response -> {
                    if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                        // SUCESSO: Retorna um objeto de resultado indicando o processador 'default'.
                        return Uni.createFrom().item(new PaymentResult(response, "default"));
                    } else {
                        // FALHA: Propaga a falha para acionar o @Retry/@Fallback.
                        return Uni.createFrom().failure(new WebApplicationException(response));
                    }
                });
    }

    @Timeout(value = 5500, unit = ChronoUnit.MILLIS)
    @CircuitBreaker(requestVolumeThreshold = 10, failureRatio = 0.75, delay = 5, delayUnit = ChronoUnit.SECONDS)
    public Uni<PaymentResult> processWithFallback(UUID correlationId, BigDecimal amount, Instant requestedAt) {
        var request = new PaymentRequest(correlationId, amount, requestedAt);
        return fallbackProcessor.process(request)
                .onItem().transformToUni(response -> {
                    if (response.getStatusInfo().getFamily() == Response.Status.Family.SUCCESSFUL) {
                        // SUCESSO: Retorna um objeto de resultado indicando o processador 'fallback'.
                        return Uni.createFrom().item(new PaymentResult(response, "fallback"));
                    } else {
                        return Uni.createFrom().failure(new WebApplicationException(response));
                    }
                });
    }
}