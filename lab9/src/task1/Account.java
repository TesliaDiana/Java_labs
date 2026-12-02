package task1;

public class Account {
    private final int id;
    private int balance;

    public Account(int id, int initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public synchronized int getBalance() {
        return balance;
    }

    public synchronized void withdraw(int amount) { // Видалити synchronized, для race condition
        if (amount < 0) {
            throw new IllegalArgumentException("Withdrawal amount cannot be negative.");
        }
        if (balance < amount) { // Коментувати цю перевірку, для race condition
            throw new IllegalStateException("Insufficient funds on account #" + id);
        }
        balance -= amount;
    }

    public synchronized void deposit(int amount) { // Видалити synchronized, для race condition
        if (amount < 0) {
            throw new IllegalArgumentException("Deposit amount cannot be negative.");
        }
        balance += amount;
    }
}
