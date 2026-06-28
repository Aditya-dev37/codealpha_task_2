package stocktrading;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks the user's stock holdings and average buy prices.
 */
public class Portfolio {

    // symbol → quantity held
    private Map<String, Integer> holdings;

    // symbol → average buy price (for profit/loss calculation)
    private Map<String, Double> avgBuyPrice;

    public Portfolio() {
        holdings    = new HashMap<>();
        avgBuyPrice = new HashMap<>();
    }

    /** Add shares after a BUY */
    public void addShares(String symbol, int quantity, double buyPrice) {
        int    currentQty   = holdings.getOrDefault(symbol, 0);
        double currentAvg   = avgBuyPrice.getOrDefault(symbol, 0.0);

        double newAvg = ((currentQty * currentAvg) + (quantity * buyPrice))
                        / (currentQty + quantity);

        holdings.put(symbol, currentQty + quantity);
        avgBuyPrice.put(symbol, Math.round(newAvg * 100.0) / 100.0);
    }

    /** Remove shares after a SELL. Returns false if not enough shares. */
    public boolean removeShares(String symbol, int quantity) {
        int currentQty = holdings.getOrDefault(symbol, 0);
        if (currentQty < quantity) return false;

        if (currentQty == quantity) {
            holdings.remove(symbol);
            avgBuyPrice.remove(symbol);
        } else {
            holdings.put(symbol, currentQty - quantity);
        }
        return true;
    }

    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol, 0);
    }

    public double getAvgBuyPrice(String symbol) {
        return avgBuyPrice.getOrDefault(symbol, 0.0);
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public boolean isEmpty() {
        return holdings.isEmpty();
    }

    /** Calculate total portfolio value at current market prices */
    public double getTotalValue(Map<String, Stock> market) {
        double total = 0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock stock = market.get(entry.getKey());
            if (stock != null) {
                total += stock.getPrice() * entry.getValue();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /** Calculate total profit or loss */
    public double getTotalPnL(Map<String, Stock> market) {
        double pnl = 0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            String symbol = entry.getKey();
            int    qty    = entry.getValue();
            Stock  stock  = market.get(symbol);
            if (stock != null) {
                pnl += (stock.getPrice() - avgBuyPrice.getOrDefault(symbol, 0.0)) * qty;
            }
        }
        return Math.round(pnl * 100.0) / 100.0;
    }
}
