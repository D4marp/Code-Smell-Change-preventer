// Refactored: Pisahkan tanggung jawab (Single Responsibility) dan dependensi pada abstraksi.
// OnlinePaymentService sekarang berkomposisi dari beberapa strategi kecil sehingga perubahan
// pada validasi, konversi, penyimpanan, atau notifikasi tidak memaksa perubahan di sini.

public class OnlinePaymentService {

    private final PaymentValidator validator;
    private final CurrencyConverter converter;
    private final PaymentRepository repository;
    private final Notifier notifier;

    // Konstruktor untuk dependency injection (dapat diisi oleh container atau manual)
    public OnlinePaymentService(PaymentValidator validator,
                                CurrencyConverter converter,
                                PaymentRepository repository,
                                Notifier notifier) {
        this.validator = validator;
        this.converter = converter;
        this.repository = repository;
        this.notifier = notifier;
    }

    // Default constructor yang mengikat implementasi sederhana (backwards-friendly)
    public OnlinePaymentService() {
        this(new SimpleValidator(), new SimpleCurrencyConverter(), new ConsolePaymentRepository(), new EmailNotifier());
    }

    public void processPayment(Payment p) {
        // 1) Validasi
        validator.validate(p);

        // 2) Konversi mata uang -> mengembalikan amount dalam IDR
        double amountIdr = converter.toIdr(p.amount, p.currency);

        // 3) Simpan transaksi
        repository.save(p.id, amountIdr, "IDR");

        // 4) Notifikasi
        notifier.notify(p.userEmail, p.id, amountIdr, "IDR");
    }

    public static void main(String[] args) {
        Payment p = new Payment("TX001", 10, "USD", "user@example.com");
        new OnlinePaymentService().processPayment(p);
    }
}
