package sk.upjs.ics;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.devices.Device;
import sk.upjs.ics.requestParts.RequestPart;
import sk.upjs.ics.requestParts.RequestPartDao;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.serviceRequests.ServiceRequestDao;
import sk.upjs.ics.spareParts.SparePart;
import sk.upjs.ics.spareParts.SparePartDao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ServiceRequestAndPartsTest {

    private final ServiceRequestDao requestDao = DaoFactory.INSTANCE.getServiceRequestDao();
    private final SparePartDao sparePartDao = DaoFactory.INSTANCE.getSparePartDao();
    private final RequestPartDao requestPartDao = DaoFactory.INSTANCE.getRequestPartDao();

    @Test
    void testRequestLifecycleWithSparePart() {
        Device device = DaoFactory.INSTANCE.getDeviceDao().findAll().stream()
                .findFirst()
                .orElseThrow();

        SparePart part = sparePartDao.save(new SparePart(
                null, "Test Battery", "TestMfg", "Battery",
                5, new BigDecimal("20.00"), new BigDecimal("35.00")
        ));

        ServiceRequest request = requestDao.save(new ServiceRequest(
                null,
                device.user(),
                null,
                device,
                "JUnit Battery Replacement",
                "Battery drains fast",
                null,
                ServiceRequest.Status.RECEIVED,
                ServiceRequest.Priority.HIGH,
                LocalDateTime.now().withNano(0),
                null,
                BigDecimal.ZERO
        ));

        RequestPart linkedPart = null;

        try {
            assertNotNull(request.id());

            linkedPart = requestPartDao.save(new RequestPart(
                    null,
                    request,
                    part,
                    1,
                    part.sellingPrice()
            ));
            assertNotNull(linkedPart.id());

            ServiceRequest updatedReq = new ServiceRequest(
                    request.id(),
                    request.customer(),
                    request.employee(),
                    request.device(),
                    request.title(),
                    request.problemDescription(),
                    "Dead cells confirmed",
                    ServiceRequest.Status.IN_PROGRESS,
                    request.priority(),
                    request.createdAt(),
                    null,
                    new BigDecimal("50.00")
            );
            requestDao.save(updatedReq);

            ServiceRequest fetched = requestDao.findById(request.id()).orElseThrow();
            assertEquals(ServiceRequest.Status.IN_PROGRESS, fetched.status());
            assertEquals("Dead cells confirmed", fetched.diagnosis());
        } finally {
            if (linkedPart != null && linkedPart.id() != null) {
                requestPartDao.deleteById(linkedPart.id());
            }
            if (request.id() != null) {
                requestDao.deleteById(request.id());
            }
            if (part.id() != null) {
                sparePartDao.deleteById(part.id());
            }
        }
    }
}