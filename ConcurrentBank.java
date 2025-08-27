import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ConcurrentBank {

    private final AtomicLong idSeq = new AtomicLong(1);
    private final ConcurrentHashMap<Long, BankAccount> accounts = new ConcurrentHashMap<>();

    public BankAccount createAccount(long initialBalance) {
        if (initialBalance < 0) throw new IllegalArgumentException("initialBalance must be >= 0");
        long id = idSeq.getAndIncrement();
        BankAccount acc = new BankAccount(id, initialBalance);
        accounts.put(id, acc);
        return acc;
    }

    public boolean transfer(BankAccount from, BankAccount to, long amount) {
        if (from == null || to == null) throw new IllegalArgumentException("accounts must not be null");
        if (amount < 0) throw new IllegalArgumentException("amount must be >= 0");
        if (from == to) return true;

        BankAccount first = from.getId() < to.getId() ? from : to;
        BankAccount second = from.getId() < to.getId() ? to : from;

        first.lock().lock();
        try {
            second.lock().lock();
            try {
                if (from.withdraw(amount)) {
                    to.deposit(amount);
                    return true;
                } else {
                    return false;
                }
            } finally {
                second.lock().unlock();
            }
        } finally {
            first.lock().unlock();
        }
    }

    public long getTotalBalance() {
        List<Long> ids = new ArrayList<>(accounts.keySet());
        ids.sort(Long::compare);

        long total = 0L;
        List<BankAccount> locked = new ArrayList<>(ids.size());
        try {
            for (Long id : ids) {
                BankAccount acc = accounts.get(id);
                if (acc != null) {
                    acc.lock().lock();
                    locked.add(acc);
                }
            }
            for (BankAccount acc : locked) {
                total += acc.getBalance();
            }
            return total;
        } finally {
            for (int i = locked.size() - 1; i >= 0; i--) {
                locked.get(i).lock().unlock();
            }
        }
    }
}
