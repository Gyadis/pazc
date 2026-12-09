package sk.upjs.ics.spareParts;

import java.math.BigDecimal;

public record SparePart(
        Long id,
        String name,
        String manufacturer,
        String category,
        int quantity,
        BigDecimal purchasePrice,
        BigDecimal sellingPrice
) {
}
