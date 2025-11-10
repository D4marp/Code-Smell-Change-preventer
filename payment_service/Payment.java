public class Payment {
    public String id;
    public double amount;
    public String currency;
    public String userEmail;

    public Payment() {}

    public Payment(String id, double amount, String currency, String userEmail) {
        this.id = id;
        this.amount = amount;
        this.currency = currency;
        this.userEmail = userEmail;
    }
}
