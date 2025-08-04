package org.acme.resource;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.*;
import java.time.format.DateTimeFormatter;

import org.acme.dto.PaymentRequest;
import org.acme.dto.PaymentSummaryResponse;
import org.acme.service.PaymentService;
import org.acme.service.SummaryService;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaymentResource {

    @Inject
    PaymentService paymentService;

    @Inject
    SummaryService summaryService;

    @POST
    @Path("/payments")
    public Uni<Response> createPayment(PaymentRequest request) {
        if (request.correlationId() == null || request.amount() == null) {
            return Uni.createFrom().item(Response.status(Response.Status.BAD_REQUEST).build());
        }

        Instant now = Instant.now();
        Instant formatted = Instant.parse(DateTimeFormatter
                .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .withZone(ZoneOffset.UTC)
                .format(now));
        final Instant requestedAt = formatted;
        return paymentService.processPayment(request.correlationId(), request.amount(), requestedAt)
                .onItem().transformToUni(paymentResult -> {
                    // Esta é a etapa final. Apenas se chegarmos aqui, a transação foi um sucesso.
                    // Agora, de forma atômica, atualizamos o contador e retornamos a resposta ao cliente.
                    return summaryService.updateSummary(paymentResult.processorType(), request.amount())
                            .replaceWith(paymentResult.response());
                })
                .onFailure().recoverWithItem(Response.status(Response.Status.SERVICE_UNAVAILABLE).build());
        // --- FIM DA CORREÇÃO CRÍTICA ---
    }

    @GET
    @Path("/payments-summary")
    public Uni<PaymentSummaryResponse> getSummary(@QueryParam("from") String from, @QueryParam("to") String to) {
        Instant fromTime = from != null ? Instant.parse(from) : Instant.MIN;
        Instant toTime   = to   != null ? Instant.parse(to) : Instant.now();
        return summaryService.getSummary(fromTime, toTime);
    }

    @DELETE
    @Path("/payments-summary")
    public Uni<Response> purgeSummary() {
        return summaryService.purgeSummary()
                .replaceWith(Response.noContent().build());
    }
}