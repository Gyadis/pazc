package sk.upjs.ics;

import org.junit.jupiter.api.Test;
import sk.upjs.ics.spareParts.SparePart;
import sk.upjs.ics.spareParts.SparePartDao;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SparePartDaoTest {

    private final SparePartDao sparePartDao = DaoFactory.INSTANCE.getSparePartDao();

    @Test
    void testCrudOperations() {
        SparePart newPart = new SparePart(
                null,
                "JUnit Test SSD",
                "TestCorp",
                "Storage",
                10,
                new BigDecimal("40.00"),
                new BigDecimal("65.00")
        );

        SparePart saved = sparePartDao.save(newPart);
        assertNotNull(saved.id(), "Saved part must have a generated ID");

        try {
            Optional<SparePart> foundOpt = sparePartDao.findById(saved.id());
            assertTrue(foundOpt.isPresent());
            assertEquals("JUnit Test SSD", foundOpt.get().name());
            assertEquals(10, foundOpt.get().quantity());

            SparePart toUpdate = new SparePart(
                    saved.id(),
                    "JUnit Test SSD Pro",
                    "TestCorp",
                    "Storage",
                    7,
                    new BigDecimal("40.00"),
                    new BigDecimal("70.00")
            );
            sparePartDao.save(toUpdate);

            SparePart updated = sparePartDao.findById(saved.id()).orElseThrow();
            assertEquals("JUnit Test SSD Pro", updated.name());
            assertEquals(7, updated.quantity());
            assertEquals(0, new BigDecimal("70.00").compareTo(updated.sellingPrice()));
        } finally {
            sparePartDao.deleteById(saved.id());
            assertTrue(sparePartDao.findById(saved.id()).isEmpty(), "Test part should be deleted");
        }
    }
}