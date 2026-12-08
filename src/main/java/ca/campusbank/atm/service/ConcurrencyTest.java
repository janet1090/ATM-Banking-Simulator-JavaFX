
package ca.campusbank.atm.service;

import ca.campusbank.atm.dao.AccountDao;
import ca.campusbank.atm.model.Account;
import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;

public class ConcurrencyTest {

    public static void main(String[] args) throws Exception {

        AccountDao accountDao = new AccountDao();
        AtmService atmService = new AtmService();

        Account account = accountDao.login("100002", "5678");

        if (account == null) {
            System.out.println("Test account not found.");
            return;
        }

        int accountId = account.getAccountId();

        BigDecimal startingBalance =
                accountDao.getBalance(accountId);

        BigDecimal amount = new BigDecimal("400.00");

        if (startingBalance.compareTo(
                new BigDecimal("500.00")) != 0) {

            System.out.println(
                    "Test requires a starting balance of $500.");
            return;
        }

        System.out.println("=== CONCURRENT ATM TEST ===");
        System.out.println("Customer: "
                + account.getCustomerName());

        System.out.println("Starting balance: $"
                + startingBalance);

        System.out.println(
                "Two ATM sessions requesting $400 each.");

        CountDownLatch startSignal = new CountDownLatch(1);

        Runnable withdrawal = () -> {

            String atm = Thread.currentThread().getName();

            try {

                startSignal.await();

                System.out.println(
                        atm + " requesting withdrawal...");

                BigDecimal balance =
                        atmService.withdraw(accountId, amount);

                System.out.println(
                        atm + " SUCCESS. Balance: $" + balance);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } catch (Exception e) {

                System.out.println(
                        atm + " FAILED: " + e.getMessage());
            }
        };

        Thread atm1 = new Thread(withdrawal, "ATM 1");
        Thread atm2 = new Thread(withdrawal, "ATM 2");

        atm1.start();
        atm2.start();

        startSignal.countDown();

        atm1.join();
        atm2.join();

        BigDecimal finalBalance =
                accountDao.getBalance(accountId);

        System.out.println("---------------------------");

        System.out.println(
                "Final balance: $" + finalBalance);

        if (finalBalance.compareTo(
                new BigDecimal("100.00")) == 0) {

            System.out.println(
                    "TEST PASSED: Overdraft prevented.");

        } else {

            System.out.println("TEST FAILED.");
        }
    }
}

