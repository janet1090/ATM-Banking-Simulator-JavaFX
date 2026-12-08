
package ca.campusbank.atm.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankTransaction {

    private long transactionId;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private LocalDateTime transactionTime;

    public BankTransaction(long transactionId,
                           String transactionType,
                           BigDecimal amount,
                           BigDecimal balanceAfter,
                           LocalDateTime transactionTime) {

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transactionTime = transactionTime;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }
}

