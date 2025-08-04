package org.acme.service;

import io.quarkus.redis.datasource.ReactiveRedisDataSource;
import io.quarkus.redis.datasource.value.ReactiveValueCommands;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;

import org.acme.dto.PaymentSummary;
import org.acme.dto.PaymentSummaryResponse;

@ApplicationScoped
public class SummaryService {

    private final ReactiveValueCommands<String, String> strCommands;
    private final ReactiveRedisDataSource reactiveDataSource;

    private static final String DEFAULT_REQ_KEY = "s:d:r";
    private static final String DEFAULT_AMOUNT_KEY = "s:d:a";
    private static final String FALLBACK_REQ_KEY = "s:f:r";
    private static final String FALLBACK_AMOUNT_KEY = "s:f:a";

    public SummaryService(ReactiveRedisDataSource reactiveDataSource) {
        this.reactiveDataSource = reactiveDataSource;
        this.strCommands = reactiveDataSource.value(String.class, String.class);
    }

    public Uni<Void> updateSummary(String processorType, BigDecimal amount) {
        String reqKey = "fallback".equals(processorType) ? FALLBACK_REQ_KEY : DEFAULT_REQ_KEY;
        String amountKey = "fallback".equals(processorType) ? FALLBACK_AMOUNT_KEY : DEFAULT_AMOUNT_KEY;

        return reactiveDataSource.withTransaction(tx -> {
            var commands = tx.value(String.class, String.class);
            return commands.incr(reqKey)
                    .chain(() -> commands.incrbyfloat(amountKey, amount.doubleValue()));
        }).replaceWithVoid();
    }

    public Uni<PaymentSummaryResponse> getSummary(Instant fromTime, Instant toTime) {
        return strCommands.mget(DEFAULT_REQ_KEY, DEFAULT_AMOUNT_KEY, FALLBACK_REQ_KEY, FALLBACK_AMOUNT_KEY)
                .map(response -> {
                    // Simulate filtering logic (e.g., based on timestamps stored in Redis keys)
                    // For simplicity, assume all data is within the range since no actual timestamps are stored.

                    String defaultReqStr = response.get(DEFAULT_REQ_KEY);
                    long defaultRequests = defaultReqStr != null ? Long.parseLong(defaultReqStr) : 0L;

                    String defaultAmountStr = response.get(DEFAULT_AMOUNT_KEY);
                    BigDecimal defaultAmount = defaultAmountStr != null ? new BigDecimal(defaultAmountStr) : BigDecimal.ZERO;

                    String fallbackReqStr = response.get(FALLBACK_REQ_KEY);
                    long fallbackRequests = fallbackReqStr != null ? Long.parseLong(fallbackReqStr) : 0L;

                    String fallbackAmountStr = response.get(FALLBACK_AMOUNT_KEY);
                    BigDecimal fallbackAmount = fallbackAmountStr != null ? new BigDecimal(fallbackAmountStr) : BigDecimal.ZERO;

                    return new PaymentSummaryResponse(
                            new PaymentSummary(defaultRequests, defaultAmount),
                            new PaymentSummary(fallbackRequests, fallbackAmount)
                    );
                });
    }

    public Uni<Void> purgeSummary() {
        // Deleta todas as chaves de resumo e saúde do Redis local.
        return reactiveDataSource.key().del(
                DEFAULT_REQ_KEY,
                DEFAULT_AMOUNT_KEY,
                FALLBACK_REQ_KEY,
                FALLBACK_AMOUNT_KEY,
                "health:default",
                "health:fallback"
        ).replaceWithVoid();
    }
}