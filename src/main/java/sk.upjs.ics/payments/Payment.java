package sk.upjs.ics.payments;

import sk.upjs.ics.serviceRequests.ServiceRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Payment(
        Long id,
        ServiceRequest serviceRequest,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        LocalDateTime paymentDate
) {
    public enum PaymentMethod {
        CASH,
        CARD,
        TRANSFER
    }
}
