public class EmailNotifier implements Notifier {
    @Override
    public void notify(String userEmail, String paymentId, double amount, String currency) {
        System.out.println("Mengirim email ke " + userEmail + " untuk transaksi " + paymentId + " sejumlah " + amount + " " + currency);
    }
}
