import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class BankAccount {
    private final long id;
    private long balance;
    private final Lock lock = new ReentrantLock();

    BankAccount(long id, long initialBalance) {
        this.id = id;
        this.balance = initialBalance;
    }

    public long getId() {
        return id;
    }

    public void deposit(long amount) {
        if (amount < 0) throw new IllegalArgumentException("amount must be >= 0");
        lock.lock();
        try {
            balance += amount;
        } finally {
            lock.unlock();
        }
    }

    public boolean withdraw(long amount) {
        if (amount < 0) throw new IllegalArgumentException("amount must be >= 0");
        lock.lock();
        try {
            if (balance >= amount) {
                balance -= amount;
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    public long getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    Lock lock() { return lock; }
}
