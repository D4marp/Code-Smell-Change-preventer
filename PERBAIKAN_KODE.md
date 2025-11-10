# Dokumentasi Perbaikan Code Smell — Change Preventers

Dokumen ini menampilkan kode **SEBELUM** dan **SESUDAH** perbaikan untuk ketiga file utama.

---

## 1. Vehicle.java — Parallel Inheritance Hierarchies

### SEBELUM (Masalah)
```java
// Parallel Inheritance Hierarchies: setiap menambah jenis Vehicle,
// kita juga harus menambah Maintenance class baru.

abstract class Vehicle {
    abstract void drive();
}
class Car extends Vehicle { void drive() { System.out.println("Mengemudi mobil"); } }
class Motorcycle extends Vehicle { void drive() { System.out.println("Mengendarai motor"); } }
class Truck extends Vehicle { void drive() { System.out.println("Mengemudi truk"); } }

abstract class Maintenance {
    abstract void performMaintenance();
}
class CarMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis mobil"); } }
class MotorcycleMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis motor"); } }
class TruckMaintenance extends Maintenance { void performMaintenance() { System.out.println("Servis truk"); } }

public class ParallelVehicle {
    public static void main(String[] args) {
        Vehicle v = new Car();
        Maintenance m = new CarMaintenance();

        v.drive();
        m.performMaintenance();
    }
}
```

**Masalah identifikasi:**
- **Code Smell**: Parallel Inheritance Hierarchies
- Setiap kali menambah jenis vehicle (mis. Bus), kita **harus** menambah BusMaintenance.
- Dua hirarki kelas terpisah tapi saling bergantung → change preventer.
- Modifikasi kecil pada struktur vehicle memaksa modifikasi di banyak tempat.

### SESUDAH (Perbaikan yang direkomendasikan)
**Opsi 1: Komposisi (Recommended)**
```java
// Perbaikan: Gunakan komposisi dan interface
interface MaintenanceBehavior {
    void performMaintenance();
}

class VehicleWithMaintenance {
    private String type;
    private MaintenanceBehavior maintenance;
    
    public VehicleWithMaintenance(String type, MaintenanceBehavior maintenance) {
        this.type = type;
        this.maintenance = maintenance;
    }
    
    void drive() {
        System.out.println("Mengemudi " + type);
    }
    
    void maintain() {
        maintenance.performMaintenance();
    }
}

// Implementasi maintenance terpisah
class BasicMaintenance implements MaintenanceBehavior {
    private String vehicleType;
    
    public BasicMaintenance(String vehicleType) {
        this.vehicleType = vehicleType;
    }
    
    @Override
    public void performMaintenance() {
        System.out.println("Servis " + vehicleType);
    }
}

// Demo
public class ImprovedVehicle {
    public static void main(String[] args) {
        // Menambah jenis vehicle baru = cukup instantiate baru, tanpa class baru
        VehicleWithMaintenance car = new VehicleWithMaintenance("mobil", new BasicMaintenance("mobil"));
        VehicleWithMaintenance motorcycle = new VehicleWithMaintenance("motor", new BasicMaintenance("motor"));
        VehicleWithMaintenance bus = new VehicleWithMaintenance("bus", new BasicMaintenance("bus"));
        
        car.drive();
        car.maintain();
        
        bus.drive();
        bus.maintain();
    }
}
```

**Keuntungan perbaikan:**
- ✅ Tidak perlu menambah kelas baru untuk vehicle tipe baru.
- ✅ Maintenance logic terpisah dalam implementasi interface.
- ✅ Mudah di-test: bisa mock MaintenanceBehavior.
- ✅ Sesuai prinsip: Single Responsibility, Open/Closed, DIP.

---

## 2. OnlinePaymentService.java — Divergent Change

### SEBELUM (Masalah)
```java
class Payment {
    String id;
    double amount;
    String currency;
    String userEmail;
}

public class OnlinePaymentService {

    public void processPayment(Payment p) {
        // 1) Validasi input (berubah jika aturan validasi berubah)
        if (p.amount <= 0) throw new IllegalArgumentException("Jumlah tidak valid");
        if (p.userEmail == null || !p.userEmail.contains("@")) throw new IllegalArgumentException("Email tidak valid");

        // 2) Konversi mata uang (berubah jika kurs berubah)
        if (!p.currency.equals("IDR")) {
            if (p.currency.equals("USD")) p.amount *= 16000;
            else if (p.currency.equals("EUR")) p.amount *= 17000;
        }

        // 3) Simpan transaksi (berubah jika sistem database berubah)
        System.out.println("Menyimpan transaksi: " + p.id + " sejumlah " + p.amount + " " + p.currency);

        // 4) Kirim email (berubah jika template atau provider email berubah)
        System.out.println("Mengirim email ke " + p.userEmail + " untuk transaksi " + p.id);
    }

    public static void main(String[] args) {
        Payment p = new Payment();
        p.id = "TX001";
        p.amount = 10;
        p.currency = "USD";
        p.userEmail = "user@example.com";

        new OnlinePaymentService().processPayment(p);
    }
}
```

**Masalah identifikasi:**
- **Code Smell**: Divergent Change / God Method
- Satu method menanggung **4 alasan berubah**: validasi, konversi kurs, penyimpanan, notifikasi.
- Bila aturan validasi berubah → ubah method ini.
- Bila kurs berubah → ubah method ini.
- Bila database provider berubah → ubah method ini.
- Sangat sulit di-test karena semua logic tercampur.

### SESUDAH (Perbaikan Applied)
**Struktur perbaikan:**
- ✅ Ekstrak `PaymentValidator` interface + implementasi
- ✅ Ekstrak `CurrencyConverter` interface + implementasi
- ✅ Ekstrak `PaymentRepository` interface + implementasi
- ✅ Ekstrak `Notifier` interface + implementasi
- ✅ `OnlinePaymentService` bergantung pada abstraksi (Dependency Injection)

**File-file yang dibuat:**

**`PaymentValidator.java` (interface)**
```java
public interface PaymentValidator {
    void validate(Payment p);
}
```

**`SimpleValidator.java` (implementasi)**
```java
public class SimpleValidator implements PaymentValidator {
    @Override
    public void validate(Payment p) {
        if (p == null) throw new IllegalArgumentException("Payment is null");
        if (p.amount <= 0) throw new IllegalArgumentException("Jumlah tidak valid");
        if (p.userEmail == null || !p.userEmail.contains("@")) throw new IllegalArgumentException("Email tidak valid");
    }
}
```

**`CurrencyConverter.java` (interface)**
```java
public interface CurrencyConverter {
    double toIdr(double amount, String currency);
}
```

**`SimpleCurrencyConverter.java` (implementasi)**
```java
public class SimpleCurrencyConverter implements CurrencyConverter {
    @Override
    public double toIdr(double amount, String currency) {
        if (currency == null) return amount;
        switch (currency) {
            case "IDR":
                return amount;
            case "USD":
                return amount * 16000;
            case "EUR":
                return amount * 17000;
            default:
                return amount;
        }
    }
}
```

**`PaymentRepository.java` (interface)**
```java
public interface PaymentRepository {
    void save(String id, double amount, String currency);
}
```

**`ConsolePaymentRepository.java` (implementasi)**
```java
public class ConsolePaymentRepository implements PaymentRepository {
    @Override
    public void save(String id, double amount, String currency) {
        System.out.println("Menyimpan transaksi: " + id + " sejumlah " + amount + " " + currency);
    }
}
```

**`Notifier.java` (interface)**
```java
public interface Notifier {
    void notify(String userEmail, String paymentId, double amount, String currency);
}
```

**`EmailNotifier.java` (implementasi)**
```java
public class EmailNotifier implements Notifier {
    @Override
    public void notify(String userEmail, String paymentId, double amount, String currency) {
        System.out.println("Mengirim email ke " + userEmail + " untuk transaksi " + paymentId + " sejumlah " + amount + " " + currency);
    }
}
```

**`OnlinePaymentService.java` (Service Refactored)**
```java
public class OnlinePaymentService {

    private final PaymentValidator validator;
    private final CurrencyConverter converter;
    private final PaymentRepository repository;
    private final Notifier notifier;

    // Dependency injection constructor
    public OnlinePaymentService(PaymentValidator validator,
                                CurrencyConverter converter,
                                PaymentRepository repository,
                                Notifier notifier) {
        this.validator = validator;
        this.converter = converter;
        this.repository = repository;
        this.notifier = notifier;
    }

    // Default constructor (backward compatible)
    public OnlinePaymentService() {
        this(new SimpleValidator(), new SimpleCurrencyConverter(), new ConsolePaymentRepository(), new EmailNotifier());
    }

    public void processPayment(Payment p) {
        validator.validate(p);
        double amountIdr = converter.toIdr(p.amount, p.currency);
        repository.save(p.id, amountIdr, "IDR");
        notifier.notify(p.userEmail, p.id, amountIdr, "IDR");
    }

    public static void main(String[] args) {
        Payment p = new Payment("TX001", 10, "USD", "user@example.com");
        new OnlinePaymentService().processPayment(p);
    }
}
```

**Keuntungan perbaikan:**
- ✅ Setiap alasan berubah terisolasi di kelas sendiri.
- ✅ Mudah di-test: bisa mock validator, converter, repository, notifier.
- ✅ Mudah di-extend: tambah MailChimpNotifier, DatabaseRepository, dll tanpa ubah service.
- ✅ Sesuai prinsip: Single Responsibility, Dependency Inversion.

---

## 3. PaymentProcessor_Bad.java — Switch-on-Type / Open/Closed Violation

### SEBELUM (Masalah)
```java
class PaymentProcessor_Bad {
    void processPayment(String type, double amount) {
        switch (type) {
            case "CASH":
                System.out.println("Processing cash: " + amount);
                break;
            case "CARD":
                System.out.println("Processing credit card: " + amount);
                break;
            case "EWALLET":
                System.out.println("Processing e-wallet: " + amount);
                break;
            default:
                System.out.println("Unknown payment type");
        }
    }

    public static void main(String[] args) {
        PaymentProcessor_Bad processor = new PaymentProcessor_Bad();
        processor.processPayment("CASH", 100000);
        processor.processPayment("CARD", 200000);
        processor.processPayment("EWALLET", 50000);
    }
}
```

**Masalah identifikasi:**
- **Code Smell**: Switch-on-Type / pelanggaran Open/Closed Principle
- Untuk menambah tipe pembayaran baru (mis. "CRYPTOCURRENCY") → **harus** edit method ini.
- Kelas tidak "open for extension, closed for modification".
- Mudah introduce bug saat menambah case baru.

### SESUDAH (Perbaikan Applied)
```java
// Interface abstraksi
interface PaymentProcessor {
    void process(double amount);
}

// Implementasi: Cash
class CashPaymentProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.println("Processing cash: " + amount);
    }
}

// Implementasi: Credit Card
class CardPaymentProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.println("Processing credit card: " + amount);
    }
}

// Implementasi: E-Wallet
class EWalletPaymentProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.println("Processing e-wallet: " + amount);
    }
}

// Contoh: Implementasi baru untuk cryptocurrency (TIDAK ubah kode yang ada!)
class CryptoPaymentProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.println("Processing cryptocurrency: " + amount);
    }
}

// Service yang menggunakan interface (bukan switch)
public class PaymentProcessor_Bad {
    public static void main(String[] args) {
        // Sebelumnya: switch(type) { case "CASH": ... }
        // Sekarang: gunakan interface + implementasi
        
        PaymentProcessor cash = new CashPaymentProcessor();
        PaymentProcessor card = new CardPaymentProcessor();
        PaymentProcessor ewallet = new EWalletPaymentProcessor();
        PaymentProcessor crypto = new CryptoPaymentProcessor();  // BARU - tidak ubah kode existing

        cash.process(100000);
        card.process(200000);
        ewallet.process(50000);
        crypto.process(0.5);  // cryptocurrency amount
    }
}
```

**Keuntungan perbaikan:**
- ✅ Menambah jenis pembayaran baru = cukup buat kelas baru (implementasi interface).
- ✅ Tidak perlu edit kode yang sudah ada (Open/Closed Principle).
- ✅ Mudah di-test: setiap processor punya test sendiri.
- ✅ Mudah di-maintain: logic terpisah per tipe.
- ✅ Scalable: bisa pakai Factory atau Strategy pattern untuk wiring.

**Opsional: Factory Pattern untuk cleaner instantiation**
```java
public class PaymentProcessorFactory {
    public static PaymentProcessor create(String type) {
        switch (type) {
            case "CASH":
                return new CashPaymentProcessor();
            case "CARD":
                return new CardPaymentProcessor();
            case "EWALLET":
                return new EWalletPaymentProcessor();
            case "CRYPTO":
                return new CryptoPaymentProcessor();
            default:
                throw new IllegalArgumentException("Unknown payment type: " + type);
        }
    }
}

// Penggunaan
PaymentProcessor processor = PaymentProcessorFactory.create("CASH");
processor.process(100000);
```

---

## Ringkasan Prinsip SOLID yang Diterapkan

| Prinsip | File | Penjelasan |
|---------|------|-----------|
| **S**ingle Responsibility | payment_service | Setiap kelas menanggung satu alasan berubah (validator, converter, dll) |
| **O**pen/Closed | payment_processor | Terbuka untuk extension (tambah processor baru), tertutup untuk modification (kode existing tetap) |
| **L**iskov Substitution | semua | Implementasi interface bisa saling substitusi tanpa mengubah perilaku |
| **I**nterface Segregation | payment_service | Interface kecil dan spesifik (PaymentValidator, CurrencyConverter, dll) |
| **D**ependency Inversion | payment_service, payment_processor | Bergantung pada abstraksi (interface), bukan implementasi konkret |

---

## Cara Compile & Test

Dari folder `/Users/HCMPublic/Kuliah/Code Smell/change preventers`:

```bash
# Compile semua
javac */*.java

# Jalankan demo
java OnlinePaymentService      # dari payment_service/
java PaymentProcessor_Bad      # dari payment_processor/
java ParallelVehicle           # dari vehicle/
```

**Output yang diharapkan:**
```
Menyimpan transaksi: TX001 sejumlah 160000.0 IDR
Mengirim email ke user@example.com untuk transaksi TX001 sejumlah 160000.0 IDR

Processing cash: 100000.0
Processing credit card: 200000.0
Processing e-wallet: 50000.0

Mengemudi mobil
Servis mobil
```

---

**Dokumen ini bisa disalin langsung ke laporan tugas Anda.**
