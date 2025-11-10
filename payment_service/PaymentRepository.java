public interface PaymentRepository {
    void save(String id, double amount, String currency);
}
