package org.acme.health;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.redis.datasource.ReactiveRedisDataSource;
import io.quarkus.redis.datasource.value.ReactiveValueCommands;
import io.quarkus.scheduler.Scheduled;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.client.HealthDefault;
import org.acme.client.HealthFallback;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class HealthCheckScheduler {

    @Inject
    @RestClient
    HealthDefault defaultHealthClient;

    @Inject
    @RestClient
    HealthFallback fallbackHealthClient;

    private final ReactiveValueCommands<String, String> strCommands;
    private final ObjectMapper objectMapper;

    public HealthCheckScheduler(ReactiveRedisDataSource reactiveDataSource, ObjectMapper objectMapper) {
        this.strCommands = reactiveDataSource.value(String.class, String.class);
        this.objectMapper = objectMapper;
    }

    @Scheduled(every = "5s", identity = "health-check-job")
    void checkPaymentProcessorHealth() {
        Uni<String> defaultHealth = defaultHealthClient.checkHealth()
                .map(this::serializeHealthStatus)
                .onFailure().recoverWithItem("{\"failing\":true,\"minResponseTime\":9999}");

        Uni<String> fallbackHealth = fallbackHealthClient.checkHealth()
                .map(this::serializeHealthStatus)
                .onFailure().recoverWithItem("{\"failing\":true,\"minResponseTime\":9999}");

        Uni.combine().all().unis(defaultHealth, fallbackHealth).asTuple()
                .onItem().transformToUni(tuple -> {
                    Uni<Void> setDefault = strCommands.set("health:default", tuple.getItem1());
                    Uni<Void> setFallback = strCommands.set("health:fallback", tuple.getItem2());
                    return Uni.combine().all().unis(setDefault, setFallback).discardItems();
                })
                .subscribe().with(
                        success -> {}, // Silencioso em produção
                        failure -> {}  // Silencioso em produção
                );
    }

    private String serializeHealthStatus(Object status) {
        try {
            return objectMapper.writeValueAsString(status);
        } catch (JsonProcessingException e) {
            return "{\"failing\":true,\"minResponseTime\":9999}";
        }
    }
}