package stocktrading;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Records a single BUY or SELL transaction.
 */
public class Transaction {

    public enum Type { BUY, SELL }

    private Type   type;
    private String stockSymbol;
    private int    quantity;
    private double pricePerShare;
    private double totalAmount;
    private String timestamp;

    public Transaction(Type type, String stockSymbol, int quantity, double pricePerShare) {
        this.type          = type;
        this.stockSymbol   = stockSymbol;
        this.quantity      = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount   = Math.round(quantity * pricePerShare * 100.0) / 100.0;
        this.timestamp     = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    public Type   getType()          { return type; }
    public String getStockSymbol()   { return stockSymbol; }
    public int    getQuantity()      { return quantity; }
    public double getPricePerShare() { return pricePerShare; }
    public double getTotalAmount()   { return totalAmount; }
    public String getTimestamp()     { return timestamp; }

    @Override
    public String toString() {
        return String.format("[%s] %-4s | %-10s | Qty: %-5d | @₹%-10.2f | Total: ₹%.2f",
                timestamp, type, stockSymbol, quantity, pricePerShare, totalAmount);
    }
}
