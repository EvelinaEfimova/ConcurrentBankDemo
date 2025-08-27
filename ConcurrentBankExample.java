public class ConcurrentBankExample {
    public static void main(String[] args) {
        ConcurrentBank bank = new ConcurrentBank();

        BankAccount account1 = bank.createAccount(1000);
        BankAccount account2 = bank.createAccount(500);

        Thread transferThread1 = new Thread(() -> {
            boolean ok = bank.transfer(account1, account2, 200);
            System.out.println("T1 transfer 200 A1->A2: " + ok);
        });
        Thread transferThread2 = new Thread(() -> {
            boolean ok = bank.transfer(account2, account1, 100);
            System.out.println("T2 transfer 100 A2->A1: " + ok);
        });

        transferThread1.start();
        transferThread2.start();

        try {
            transferThread1.join();
            transferThread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("A1 balance: " + account1.getBalance());
        System.out.println("A2 balance: " + account2.getBalance());
        System.out.println("Total balance: " + bank.getTotalBalance());
    }
}
