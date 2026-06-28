package stocktrading;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a trader/user of the platform.
 */
public class User {

    private String    name;
    private double    balance;
    private Portfolio portfolio;
    private List<Transaction> transactionHistory;

    public User(String name, double initialBalance) {
        this.name               = name;
        this.balance            = initialBalance;
        this.portfolio          = new Portfolio();
        this.transactionHistory = new ArrayList<>();
    }

    /** Deduct money for a BUY */
    public boolean deductBalance(double amount) {
        if (amount > balance) return false;
        balance = Math.round((balance - amount) * 100.0) / 100.0;
        return true;
    }

    /** Add money after a SELL */
    public void addBalance(double amount) {
        balance = Math.round((balance + amount) * 100.0) / 100.0;
    }

    public void addTransaction(Transaction t) {
        transactionHistory.add(t);
    }

    public String              getName()              { return name; }
    public double              getBalance()           { return balance; }
    public Portfolio           getPortfolio()         { return portfolio; }
    public List<Transaction>   getTransactionHistory() { return transactionHistory; }
}
