package product;

public class BulkProduct extends Product {
    private final int bulkThreshold;
    private final double discountPercent;

    public BulkProduct(String id, String name, double basePrice, int bulkThreshold, double discountPercent) {
        super(id, name, basePrice);
        if (bulkThreshold < 2) {
            throw new IllegalArgumentException("Bulk threshold must be at least 2.");
        }
        if (discountPercent <= 0 || discountPercent > 50) {
            throw new IllegalArgumentException("Discount percent must be greater than 0 and at most 50.");
        }
        this.bulkThreshold = bulkThreshold;
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        double subtotal = getBasePrice() * quantity;
        if (quantity >= bulkThreshold) {
            subtotal -= subtotal * (discountPercent / 100.0);
        }
        return subtotal;
    }

    @Override
    public String getPricingNote() {
        String discountText = (discountPercent == (long) discountPercent)
                ? String.format("%d", (long) discountPercent)
                : String.valueOf(discountPercent);
        return discountText + "% off when buying " + bulkThreshold + " or more";
    }
}