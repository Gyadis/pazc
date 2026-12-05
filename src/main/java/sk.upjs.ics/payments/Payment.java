package sk.upjs.ics.payments;

import sk.upjs.ics.serviceRequests.ServiceRequest;

import java.time.LocalDate;

public record Payment(
        Long Id,
        ServiceRequest serviceRequest,
        int amount,
        PaymentMethod paymentMethod,
        LocalDate paymentDate
) {
    public enum PaymentMethod {
        CASH,
        CARD,
        TRANSFER
    }
}
