package task1;

public class Bank {
    private static final Object TIE_LOCK = new Object();

    public void transfer(Account from, Account to, int amount) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Accounts cannot be null.");
        }
        if (amount <= 0 || from == to) {
            return;
        }

        int fromId = from.getId();
        int toId = to.getId();

        if (fromId < toId) {
            synchronized (from) {
                synchronized (to) {
                    executeTransfer(from, to, amount);
                }
            }
        } else if (fromId > toId) {
            synchronized (to) {
                synchronized (from) {
                    executeTransfer(from, to, amount);
                }
            }
        } else {
            synchronized (TIE_LOCK) {
                synchronized (from) {
                    synchronized (to) {
                        executeTransfer(from, to, amount);
                    }
                }
            }
        }
    }

/* //Deadlock
public void transfer(Account from, Account to, int amount) {
    if (from == null || to == null || amount <= 0 || from == to) {
        return;
    }
    synchronized (from) {
        synchronized (to) {
            executeTransfer(from, to, amount);
        }
    }
}
*/

/* //Race condition
    public void transfer(Account from, Account to, int amount) {
        if (from == null || to == null || amount <= 0 || from == to) {
            return;
        }
        executeTransfer(from, to, amount);
    }
*/
    private void executeTransfer(Account from, Account to, int amount) {
        if (from.getBalance() >= amount) {
            from.withdraw(amount);
            to.deposit(amount);
        }
    }
}
