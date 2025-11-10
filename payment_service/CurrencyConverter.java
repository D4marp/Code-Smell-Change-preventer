public interface CurrencyConverter {
    /**
     * Convert given amount in currency to IDR.
     */
    double toIdr(double amount, String currency);
}
