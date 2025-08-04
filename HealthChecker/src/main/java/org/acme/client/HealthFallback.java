package org.acme.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "health-check-fallback")
public interface HealthFallback extends HealthCheckClient {}