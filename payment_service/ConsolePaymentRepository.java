public class ConsolePaymentRepository implements PaymentRepository {
    @Override
    public void save(String id, double amount, String currency) {
        System.out.println("Menyimpan transaksi: " + id + " sejumlah " + amount + " " + currency);
    }
}
