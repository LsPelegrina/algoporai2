package org.acme.client;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.acme.client.PaymentProcessorClient;

@RegisterRestClient(configKey = "payment-processor-default")
public interface PaymentProcessDefault extends PaymentProcessorClient {}