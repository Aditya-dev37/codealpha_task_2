package stocktrading;

/**
 * Represents a stock available in the market.
 */
public class Stock {

    private String symbol;
    private String companyName;
    private double price;
    private double previousPrice;

    public Stock(String symbol, String companyName, double price) {
        this.symbol        = symbol;
        this.companyName   = companyName;
        this.price         = price;
        this.previousPrice = price;
    }

    /** Simulates market price fluctuation of ±5% */
    public void fluctuatePrice() {
        previousPrice = price;
        double changePercent = (Math.random() * 10) - 5; // -5% to +5%
        price = Math.round((price + price * changePercent / 100) * 100.0) / 100.0;
        if (price < 1.0) price = 1.0; // price floor
    }

    public double getChange() {
        return Math.round((price - previousPrice) * 100.0) / 100.0;
    }

    public double getChangePercent() {
        return Math.round(((price - previousPrice) / previousPrice) * 10000.0) / 100.0;
    }

    public String getSymbol()        { return symbol; }
    public String getCompanyName()   { return companyName; }
    public double getPrice()         { return price; }
    public double getPreviousPrice() { return previousPrice; }

    @Override
    public String toString() {
        String arrow = (getChange() >= 0) ? "▲" : "▼";
        return String.format("%-10s %-28s ₹%-10.2f %s %-8.2f (%.2f%%)",
                symbol, companyName, price, arrow, Math.abs(getChange()), getChangePercent());
    }
}
