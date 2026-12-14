package sk.upjs.ics;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.devices.Device;
import sk.upjs.ics.devices.DeviceDao;
import sk.upjs.ics.users.User;

import static org.junit.jupiter.api.Assertions.*;

class DeviceDaoTest {

    private final DeviceDao deviceDao = DaoFactory.INSTANCE.getDeviceDao();

    @Test
    void testCrudOperations() {
        User owner = DaoFactory.INSTANCE.getUserDao().findAll().stream()
                .filter(u -> u.role() == User.Role.CUSTOMER)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No customer in DB for testing"));

        Device newDevice = new Device(
                null,
                owner,
                Device.DeviceType.LAPTOP,
                "TestBrand",
                "TestBook 15",
                "SN-TEST-999",
                "Initial test device"
        );

        Device saved = deviceDao.save(newDevice);
        assertNotNull(saved.id());

        try {
            Device found = deviceDao.findById(saved.id()).orElseThrow();
            assertEquals("TestBook 15", found.model());
            assertEquals(owner.id(), found.user().id());

            Device toUpdate = new Device(
                    saved.id(),
                    owner,
                    Device.DeviceType.LAPTOP,
                    "TestBrand",
                    "TestBook 15 Pro",
                    "SN-TEST-999",
                    "Updated description"
            );
            deviceDao.save(toUpdate);

            Device updated = deviceDao.findById(saved.id()).orElseThrow();
            assertEquals("TestBook 15 Pro", updated.model());
            assertEquals("Updated description", updated.description());
        } finally {
            deviceDao.deleteById(saved.id());
            assertTrue(deviceDao.findById(saved.id()).isEmpty());
        }
    }
}