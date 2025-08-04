package org.acme.client;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.acme.dto.HealthStatus;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/payments/service-health")
@RegisterRestClient
public interface HealthCheckClient {
    @GET
    Uni<HealthStatus> checkHealth();
}