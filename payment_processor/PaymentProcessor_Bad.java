// Refactored: gunakan interface PaymentProcessor dan implementasi terpisah

interface PaymentProcessor {
    void process(double amount);
}

class CashPaymentProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.println("Processing cash: " + amount);
    }
}

class CardPaymentProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.println("Processing credit card: " + amount);
    }
}

class EWalletPaymentProcessor implements PaymentProcessor {
    @Override
    public void process(double amount) {
        System.out.println("Processing e-wallet: " + amount);
    }
}

public class PaymentProcessor_Bad {
    public static void main(String[] args) {
        PaymentProcessor cash = new CashPaymentProcessor();
        PaymentProcessor card = new CardPaymentProcessor();
        PaymentProcessor ewallet = new EWalletPaymentProcessor();

        cash.process(100000);
        card.process(200000);
        ewallet.process(50000);
    }
}
