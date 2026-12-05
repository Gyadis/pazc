package sk.upjs.ics.requestParts;

import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.spareParts.SparePart;

import java.time.LocalDate;

public record RequestPart(
        Long id,
        ServiceRequest serviceRequest,
        SparePart sparePart,
        int quantity,
        int unitPrice
) {
}
