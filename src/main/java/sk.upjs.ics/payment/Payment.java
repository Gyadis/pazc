package sk.upjs.ics.payment;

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
