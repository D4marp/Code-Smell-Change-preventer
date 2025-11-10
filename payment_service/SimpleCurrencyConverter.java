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
                // Fallback: assume amount already in IDR
                return amount;
        }
    }
}
