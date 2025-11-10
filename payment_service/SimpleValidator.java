public class SimpleValidator implements PaymentValidator {
    @Override
    public void validate(Payment p) {
        if (p == null) throw new IllegalArgumentException("Payment is null");
        if (p.amount <= 0) throw new IllegalArgumentException("Jumlah tidak valid");
        if (p.userEmail == null || !p.userEmail.contains("@")) throw new IllegalArgumentException("Email tidak valid");
    }
}
