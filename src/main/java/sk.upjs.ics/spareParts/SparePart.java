package sk.upjs.ics.spareParts;

public record SparePart(
        Long id,
        String name,
        String manufacturer,
        String category,
        int quantity,
        int purchasePrice,
        int sellingPrice
) {
}
