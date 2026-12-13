package sk.upjs.ics.requestParts;

import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.spareParts.SparePart;

import java.math.BigDecimal;

public record RequestPart(
        Long id,
        ServiceRequest serviceRequest,
        SparePart sparePart,
        int quantity,
        BigDecimal unitPrice

) {
    @Override
    public String toString() {
        return sparePart.name() + " x" + quantity + " (" + unitPrice + " €/pc)";
    }
}
