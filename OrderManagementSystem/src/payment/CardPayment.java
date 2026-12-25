package payment;

public class CardPayment implements PaymentMethod {
    private final String cardHolderName;
    private final String cardNumber;
    private double availableLimit;

    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        if (cardHolderName == null || cardHolderName.isBlank()) {
            throw new IllegalArgumentException("Card holder name cannot be empty.");
        }
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        if (availableLimit <= 0) {
            throw new IllegalArgumentException("Available limit must be greater than 0.");
        }
        this.cardHolderName = cardHolderName.trim();
        this.cardNumber = cardNumber;
        this.availableLimit = availableLimit;
    }

    @Override
    public String getName() {
        String last4 = cardNumber.substring(cardNumber.length() - 4);
        return "Card ending " + last4;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return orderTotal * 0.02;
    }

    @Override
    public boolean pay(double amount) {
        if (amount <= availableLimit) {
            availableLimit -= amount;
            return true;
        }
        return false;
    }
}
