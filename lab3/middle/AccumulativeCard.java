import java.time.LocalDate;

public class AccumulativeCard extends TravelCard {
    private double balance;

    public AccumulativeCard(String id, CardCategory category, double initialBalance) {
        super(id, category, CardType.ACCUMULATIVE);
        if (category != CardCategory.REGULAR) {
            throw new IllegalArgumentException(
                    "Accumulative cards are only available for REGULAR passengers, not " + category
            );
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.balance = initialBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void topUp(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Top-up amount must be positive.");
        }
        balance += amount;
    }

    @Override
    public boolean canPass(LocalDate currentDate, double fareCost) {
        return balance >= fareCost;
    }

    @Override
    public void registerPass(double fareCost) {
        if (balance < fareCost) {
            throw new IllegalStateException("Insufficient funds on card " + getId());
        }
        balance -= fareCost;
    }

    @Override
    public String getStatusDetails() {
        return String.format("Balance: %.2f UAH (No expiration)", balance);
    }
}
