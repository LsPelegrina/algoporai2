package org.acme.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.acme.client.PaymentProcessorClient;

@RegisterRestClient(configKey = "payment-processor-fallback")
public interface PaymentProcessFallback extends PaymentProcessorClient {}