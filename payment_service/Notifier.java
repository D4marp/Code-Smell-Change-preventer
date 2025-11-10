public interface Notifier {
    void notify(String userEmail, String paymentId, double amount, String currency);
}
