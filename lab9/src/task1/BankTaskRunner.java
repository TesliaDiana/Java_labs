package task1;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BankTaskRunner {
    private static final int ACCOUNT_COUNT = 200; //2
    private static final int MAX_INITIAL_BALANCE = 10_000;
    private static final int THREAD_COUNT = 3_000; //1000
    private static final int TRANSFERS_PER_THREAD = 10; //50 000
    private static final int MAX_TRANSFER_AMOUNT = 5_000;

    public static void main(String[] args) throws InterruptedException {
        Bank bank = new Bank();
        List<Account> accounts = createAccounts(ACCOUNT_COUNT, MAX_INITIAL_BALANCE);

        long initialTotalBalance = calculateTotalBalance(accounts);
        System.out.println("Accounts created: " + ACCOUNT_COUNT);
        System.out.println("Total bank balance BEFORE transfers: " + initialTotalBalance);

        List<Thread> threads = new ArrayList<>(THREAD_COUNT);
        for (int i = 0; i < THREAD_COUNT; i++) {
            Thread worker = new Thread(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                for (int j = 0; j < TRANSFERS_PER_THREAD; j++) {
                    Account from = accounts.get(random.nextInt(ACCOUNT_COUNT));
                    Account to = accounts.get(random.nextInt(ACCOUNT_COUNT));
                    int amount = random.nextInt(1, MAX_TRANSFER_AMOUNT + 1);
                    bank.transfer(from, to, amount);
                }
            }, "TransferWorker-" + i);
            threads.add(worker);
        }

        long startTime = System.currentTimeMillis();
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        long elapsedTime = System.currentTimeMillis() - startTime;

        long finalTotalBalance = calculateTotalBalance(accounts);
        boolean hasNegativeBalance = hasAnyNegativeBalance(accounts);

        System.out.println("Total transfers attempted: " + (THREAD_COUNT * TRANSFERS_PER_THREAD));
        System.out.println("Execution time: " + elapsedTime + " ms");
        System.out.println("Total bank balance AFTER transfers:  " + finalTotalBalance);
        System.out.println("Any negative account balance:        " + hasNegativeBalance);
        System.out.println("Balances match:                      " + (initialTotalBalance == finalTotalBalance));
    }

    private static List<Account> createAccounts(int count, int maxBalance) {
        List<Account> accounts = new ArrayList<>(count);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            accounts.add(new Account(i, random.nextInt(maxBalance + 1)));
        }
        return accounts;
    }

    private static long calculateTotalBalance(List<Account> accounts) {
        long total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

    private static boolean hasAnyNegativeBalance(List<Account> accounts) {
        for (Account account : accounts) {
            if (account.getBalance() < 0) {
                return true;
            }
        }
        return false;
    }
}
