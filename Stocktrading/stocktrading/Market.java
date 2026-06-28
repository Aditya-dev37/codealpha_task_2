package stocktrading;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manages all available stocks in the simulated market.
 */
public class Market {

    private Map<String, Stock> stocks;

    public Market() {
        stocks = new LinkedHashMap<>();
        initializeStocks();
    }

    /** Pre-load market with popular Indian stocks */
    private void initializeStocks() {
        stocks.put("RELIANCE",  new Stock("RELIANCE",  "Reliance Industries Ltd",    2450.00));
        stocks.put("TCS",       new Stock("TCS",       "Tata Consultancy Services",  3800.00));
        stocks.put("INFY",      new Stock("INFY",      "Infosys Ltd",                1520.00));
        stocks.put("HDFC",      new Stock("HDFC",      "HDFC Bank Ltd",              1650.00));
        stocks.put("WIPRO",     new Stock("WIPRO",     "Wipro Ltd",                   480.00));
        stocks.put("ICICIBANK", new Stock("ICICIBANK", "ICICI Bank Ltd",             1020.00));
        stocks.put("HCLTECH",   new Stock("HCLTECH",   "HCL Technologies Ltd",       1350.00));
        stocks.put("SBIN",      new Stock("SBIN",      "State Bank of India",         620.00));
    }

    /** Simulate price changes for all stocks */
    public void refreshPrices() {
        for (Stock s : stocks.values()) {
            s.fluctuatePrice();
        }
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol.toUpperCase());
    }

    public boolean stockExists(String symbol) {
        return stocks.containsKey(symbol.toUpperCase());
    }

    public Map<String, Stock> getAllStocks() {
        return stocks;
    }

    public void displayMarket() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    📈  LIVE MARKET DATA                         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.printf("║  %-10s %-28s %-12s %-14s ║%n",
                "SYMBOL", "COMPANY", "PRICE", "CHANGE");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        for (Stock s : stocks.values()) {
            System.out.println("║  " + s + " ║");
        }
        System.out.println("╚══════════════════════════════════════════════════════════════════╝");
    }
}
