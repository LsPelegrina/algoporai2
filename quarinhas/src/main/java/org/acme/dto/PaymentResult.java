package org.acme.dto;

import jakarta.ws.rs.core.Response;

public record PaymentResult(Response response, String processorType) {
    @Override
    public Response response() {
        return response;
    }

    @Override
    public String processorType() {
        return processorType;
    }
}