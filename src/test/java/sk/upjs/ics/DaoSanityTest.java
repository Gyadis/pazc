package sk.upjs.ics;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.users.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DaoSanityTest {

    @Test
    void testDatabaseConnectionAndInitialData() {
        List<User> users = DaoFactory.INSTANCE.getUserDao().findAll();
        assertFalse(users.isEmpty(), "");

        List<ServiceRequest> requests = DaoFactory.INSTANCE.getServiceRequestDao().findAll();
        assertEquals(3, requests.size(), "");

        ServiceRequest unassigned = requests.stream()
                .filter(r -> r.id() == 3L)
                .findFirst()
                .orElseThrow();
        assertNull(unassigned.employee(), "");
        assertNotNull(unassigned.customer(), "");
    }
}