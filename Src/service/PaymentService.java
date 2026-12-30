package service;

public class PaymentService {
    public String processPayment(double amount, String paymentMethod) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid payment amount.");
        }
        String method = (paymentMethod == null || paymentMethod.isBlank()) ? "Card" : paymentMethod.trim();
        return "PAID (" + method + ")";
    }
}