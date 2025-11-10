# Laporan Analisis & Perbaikan — Change Preventers 1

- Penulis: (isi nama Anda)
- Tanggal: 10 November 2025
- Lokasi: folder `change preventers`

## Ringkasan
Laporan ini mendokumentasikan analisis dan perbaikan code smell tipe "change preventers" pada tiga berkas contoh: `Vehicle.java`, `OnlinePaymentService.java`, dan `PaymentProcessor_Bad.java`. Perbaikan fokus pada penerapan prinsip SOLID (terutama Single Responsibility dan Open/Closed) dengan ekstraksi abstraksi dan penggantian switch-case menjadi pola berbasis interface.

---

## 1. Analisis per-file (3 poin tiap file)

### 1.1 `Vehicle.java`
1) Tujuan / Isi:
- Menampilkan dua hirarki paralel: `Vehicle` dan `Maintenance`, serta kelas demo `ParallelVehicle`.
2) Masalah (code smell):
- Parallel Inheritance Hierarchies — menambah jenis vehicle mengharuskan menambah kelas maintenance yang matching.
3) Rekomendasi / Tindakan:
- Desain ulang dengan komposisi atau konsolidasi tanggung jawab (mis. tambahkan `performMaintenance()` di `Vehicle` atau gunakan Strategy/Visitor). Pada perbaikan minimal di repo ini, kelas demo dibuat package-private untuk memperbaiki kompilasi.

### 1.2 `OnlinePaymentService.java`
1) Tujuan / Isi:
- Memproses pembayaran: validasi, konversi mata uang, penyimpanan transaksi, dan notifikasi.
2) Masalah (code smell):
- Divergent Change / God Method — banyak alasan berubah dalam satu method.
3) Rekomendasi / Tindakan:
- Ekstraksi menjadi abstraksi: `PaymentValidator`, `CurrencyConverter`, `PaymentRepository`, `Notifier`. `OnlinePaymentService` direfaktor untuk menerima dependensi ini via konstruktor, dan juga menyediakan konstruktor default yang mengikat implementasi sederhana.

### 1.3 `PaymentProcessor_Bad.java`
1) Tujuan / Isi:
- Memproses pembayaran berdasarkan tipe menggunakan `switch` pada string.
2) Masalah (code smell):
- Switch-on-type / pelanggaran Open/Closed — menambah tipe baru memaksa mengedit switch.
3) Rekomendasi / Tindakan:
- Gunakan interface `PaymentProcessor` dan implementasi terpisah (`CashPaymentProcessor`, `CardPaymentProcessor`, `EWalletPaymentProcessor`). Perubahan sudah diterapkan di repo.

---

## 2. Perubahan yang dilakukan
- Menambahkan model dan abstraksi: `Payment.java`, `PaymentValidator` (+ `SimpleValidator`), `CurrencyConverter` (+ `SimpleCurrencyConverter`), `PaymentRepository` (+ `ConsolePaymentRepository`), `Notifier` (+ `EmailNotifier`).
- Merombak `OnlinePaymentService` agar bergantung pada abstraksi di atas.
- Mengganti `PaymentProcessor_Bad` dari switch-case ke interface + implementasi.
- Memperbaiki `Vehicle.java` demo class agar tidak `public` untuk menghindari error kompilasi.

## 3. Verifikasi
- Kompilasi diuji dengan perintah:
```bash
cd "/Users/HCMPublic/Kuliah/Code Smell/change preventers"
javac *.java
```
- Hasil: kompilasi berhasil (exit code 0) setelah perbaikan.

## 4. Cara menjalankan demo
Dari direktori `change preventers`, jalankan:
```bash
javac *.java
java OnlinePaymentService      # demo processing pembayaran
java PaymentProcessor_Bad      # demo payment processors
java ParallelVehicle           # demo vehicle + maintenance
```

## 5. Rekomendasi lanjutan
- Struktur paket: pindahkan kelas ke package yang terstruktur (mis. `com.univ.payment`).
- Unit tests: tambahkan JUnit tests untuk validator, converter, dan service (mock repository/notifier).
- Konfigurasikan rates dan provider (email/db) melalui konfigurasi eksternal atau service.
- Gunakan DI framework (mis. Spring) untuk wiring implementasi di proyek nyata.

## 6. Kesimpulan (bisa disalin ke laporan tugas)
Analisis menemukan beberapa change preventers: Parallel Inheritance Hierarchies, Divergent Change, dan pelanggaran Open/Closed. Dengan menerapkan pemisahan tanggung jawab dan pola berbasis interface, kode menjadi lebih modular, mudah diuji, dan lebih tahan terhadap perubahan. Verifikasi kompilasi menunjukkan perbaikan berhasil. Rekomendasi selanjutnya termasuk penambahan unit test, paketisasi, dan pemisahan konfigurasi lingkungan produksi.

---

Jika Anda mau, saya bisa juga menghasilkan versi `LAPORAN.pdf` atau menambahkan bagian referensi teori (mis. penjelasan SOLID dan contoh UML sederhana). Mau lanjut ke mana? 
