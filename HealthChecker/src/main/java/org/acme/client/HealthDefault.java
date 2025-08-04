package org.acme.client;


import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "health-check-default")
public interface HealthDefault extends HealthCheckClient {}