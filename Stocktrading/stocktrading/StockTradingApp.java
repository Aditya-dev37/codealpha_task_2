package stocktrading;

import java.util.Map;
import java.util.Scanner;

/**
 * ============================================================
 *   STOCK TRADING PLATFORM — CodeAlpha Internship Task 2
 *   Author  : [Your Name]
 *   College : NIET, Greater Noida (AKTU)
 * ============================================================
 *
 * Features:
 *  - Live market data with simulated price fluctuations
 *  - Buy and Sell stocks
 *  - Portfolio tracking with P&L
 *  - Transaction history
 *  - File I/O to persist data
 */
public class StockTradingApp {

    private static Market  market;
    private static User    user;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        showWelcomeBanner();
        setupUser();

        boolean running = true;
        while (running) {
            showMainMenu();
            int choice = getIntInput("Enter your choice: ");
            System.out.println();

            switch (choice) {
                case 1 -> viewMarket();
                case 2 -> buyStock();
                case 3 -> sellStock();
                case 4 -> viewPortfolio();
                case 5 -> viewTransactionHistory();
                case 6 -> refreshMarket();
                case 7 -> FileManager.loadAndDisplaySavedData();
                case 8 -> {
                    FileManager.saveTransactions(user);
                    System.out.println("\n👋 Thank you for trading with us, " + user.getName() + "!");
                    System.out.println("   Goodbye and invest wisely! 📊");
                    running = false;
                }
                default -> System.out.println("❌ Invalid choice. Please enter 1–8.");
            }
        }
        scanner.close();
    }

    // ─────────────────────────────────────────────────
    //  SETUP
    // ─────────────────────────────────────────────────

    private static void showWelcomeBanner() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║       💹  STOCK TRADING PLATFORM  💹             ║");
        System.out.println("║          CodeAlpha Internship — Task 2           ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void setupUser() {
        System.out.print("👤 Enter your name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "Trader";

        user   = new User(name, 100000.00); // ₹1,00,000 starting balance
        market = new Market();

        System.out.println("\n✅ Welcome, " + name + "!");
        System.out.println("💰 Starting Balance: ₹1,00,000.00");
        System.out.println("   Good luck trading! 🚀");
    }

    // ─────────────────────────────────────────────────
    //  MAIN MENU
    // ─────────────────────────────────────────────────

    private static void showMainMenu() {
        System.out.println();
        System.out.println("┌─────────────────────────────────────┐");
        System.out.printf( "│  💰 Balance: ₹%-21.2f│%n", user.getBalance());
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│           MAIN MENU                 │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.println("│  1. 📊 View Market Data             │");
        System.out.println("│  2. 🟢 Buy Stock                    │");
        System.out.println("│  3. 🔴 Sell Stock                   │");
        System.out.println("│  4. 📁 View My Portfolio            │");
        System.out.println("│  5. 📜 Transaction History          │");
        System.out.println("│  6. 🔄 Refresh Market Prices        │");
        System.out.println("│  7. 📂 Load Saved Data              │");
        System.out.println("│  8. 💾 Save & Exit                  │");
        System.out.println("└─────────────────────────────────────┘");
    }

    // ─────────────────────────────────────────────────
    //  FEATURE 1 — VIEW MARKET
    // ─────────────────────────────────────────────────

    private static void viewMarket() {
        market.displayMarket();
    }

    // ─────────────────────────────────────────────────
    //  FEATURE 2 — BUY STOCK
    // ─────────────────────────────────────────────────

    private static void buyStock() {
        market.displayMarket();

        System.out.print("\n🟢 Enter stock symbol to BUY (e.g. TCS): ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        if (!market.stockExists(symbol)) {
            System.out.println("❌ Stock '" + symbol + "' not found in market.");
            return;
        }

        Stock stock = market.getStock(symbol);
        System.out.printf("   Current Price of %s: ₹%.2f%n", symbol, stock.getPrice());

        int quantity = getIntInput("   Enter quantity to buy: ");
        if (quantity <= 0) {
            System.out.println("❌ Quantity must be greater than 0.");
            return;
        }

        double totalCost = Math.round(stock.getPrice() * quantity * 100.0) / 100.0;
        System.out.printf("%n   📋 Order Summary:%n");
        System.out.printf("   Stock    : %s (%s)%n", symbol, stock.getCompanyName());
        System.out.printf("   Quantity : %d shares%n", quantity);
        System.out.printf("   Price    : ₹%.2f per share%n", stock.getPrice());
        System.out.printf("   Total    : ₹%.2f%n", totalCost);
        System.out.printf("   Balance  : ₹%.2f → ₹%.2f%n",
                user.getBalance(), user.getBalance() - totalCost);

        System.out.print("\n   Confirm purchase? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (!confirm.equals("y")) {
            System.out.println("⚠️  Purchase cancelled.");
            return;
        }

        if (!user.deductBalance(totalCost)) {
            System.out.printf("❌ Insufficient balance! You need ₹%.2f but have ₹%.2f%n",
                    totalCost, user.getBalance());
            return;
        }

        user.getPortfolio().addShares(symbol, quantity, stock.getPrice());
        Transaction t = new Transaction(Transaction.Type.BUY, symbol, quantity, stock.getPrice());
        user.addTransaction(t);

        System.out.println("\n✅ Purchase Successful!");
        System.out.printf("   Bought %d shares of %s @ ₹%.2f%n", quantity, symbol, stock.getPrice());
        System.out.printf("   💰 Remaining Balance: ₹%.2f%n", user.getBalance());
    }

    // ─────────────────────────────────────────────────
    //  FEATURE 3 — SELL STOCK
    // ─────────────────────────────────────────────────

    private static void sellStock() {
        if (user.getPortfolio().isEmpty()) {
            System.out.println("⚠️  Your portfolio is empty. Buy some stocks first!");
            return;
        }

        viewPortfolio();

        System.out.print("\n🔴 Enter stock symbol to SELL: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        int owned = user.getPortfolio().getQuantity(symbol);
        if (owned == 0) {
            System.out.println("❌ You don't own any shares of " + symbol + ".");
            return;
        }

        if (!market.stockExists(symbol)) {
            System.out.println("❌ Stock not found in market.");
            return;
        }

        Stock stock = market.getStock(symbol);
        System.out.printf("   You own: %d shares of %s%n", owned, symbol);
        System.out.printf("   Current Price: ₹%.2f%n", stock.getPrice());

        int quantity = getIntInput("   Enter quantity to sell: ");
        if (quantity <= 0) {
            System.out.println("❌ Quantity must be greater than 0.");
            return;
        }
        if (quantity > owned) {
            System.out.printf("❌ You only have %d shares. Cannot sell %d.%n", owned, quantity);
            return;
        }

        double totalRevenue = Math.round(stock.getPrice() * quantity * 100.0) / 100.0;
        double avgBuy       = user.getPortfolio().getAvgBuyPrice(symbol);
        double pnl          = Math.round((stock.getPrice() - avgBuy) * quantity * 100.0) / 100.0;

        System.out.printf("%n   📋 Order Summary:%n");
        System.out.printf("   Stock    : %s (%s)%n", symbol, stock.getCompanyName());
        System.out.printf("   Quantity : %d shares%n", quantity);
        System.out.printf("   Sell @   : ₹%.2f per share%n", stock.getPrice());
        System.out.printf("   Avg Buy  : ₹%.2f per share%n", avgBuy);
        System.out.printf("   Revenue  : ₹%.2f%n", totalRevenue);
        System.out.printf("   P&L      : %s₹%.2f%n", (pnl >= 0 ? "+" : ""), pnl);

        System.out.print("\n   Confirm sale? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (!confirm.equals("y")) {
            System.out.println("⚠️  Sale cancelled.");
            return;
        }

        user.getPortfolio().removeShares(symbol, quantity);
        user.addBalance(totalRevenue);
        Transaction t = new Transaction(Transaction.Type.SELL, symbol, quantity, stock.getPrice());
        user.addTransaction(t);

        System.out.println("\n✅ Sale Successful!");
        System.out.printf("   Sold %d shares of %s @ ₹%.2f%n", quantity, symbol, stock.getPrice());
        System.out.printf("   💰 New Balance: ₹%.2f%n", user.getBalance());
        System.out.printf("   %s P&L: %s₹%.2f%n",
                (pnl >= 0 ? "📈" : "📉"), (pnl >= 0 ? "+" : ""), pnl);
    }

    // ─────────────────────────────────────────────────
    //  FEATURE 4 — VIEW PORTFOLIO
    // ─────────────────────────────────────────────────

    private static void viewPortfolio() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.printf( "║   📁  PORTFOLIO OF: %-40s║%n", user.getName());
        System.out.println("╠══════════════════════════════════════════════════════════════╣");

        Portfolio portfolio = user.getPortfolio();

        if (portfolio.isEmpty()) {
            System.out.println("║   No holdings yet. Start buying stocks!                      ║");
        } else {
            System.out.printf("║  %-10s %-8s %-12s %-12s %-10s ║%n",
                    "SYMBOL", "QTY", "AVG BUY", "CUR PRICE", "P&L");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");

            Map<String, Stock> allStocks = market.getAllStocks();
            for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
                String symbol   = entry.getKey();
                int    qty      = entry.getValue();
                double avgBuy   = portfolio.getAvgBuyPrice(symbol);
                Stock  stock    = allStocks.get(symbol);
                double curPrice = (stock != null) ? stock.getPrice() : avgBuy;
                double pnl      = Math.round((curPrice - avgBuy) * qty * 100.0) / 100.0;
                String pnlStr   = (pnl >= 0 ? "+" : "") + "₹" + pnl;

                System.out.printf("║  %-10s %-8d ₹%-11.2f ₹%-11.2f %-10s ║%n",
                        symbol, qty, avgBuy, curPrice, pnlStr);
            }
            System.out.println("╠══════════════════════════════════════════════════════════════╣");

            double totalValue = portfolio.getTotalValue(allStocks);
            double totalPnL   = portfolio.getTotalPnL(allStocks);
            System.out.printf("║  💼 Portfolio Value : ₹%-37.2f║%n", totalValue);
            System.out.printf("║  %s Total P&L       : %s₹%-36.2f║%n",
                    (totalPnL >= 0 ? "📈" : "📉"), (totalPnL >= 0 ? "+" : ""), totalPnL);
        }

        System.out.printf("║  💰 Cash Balance    : ₹%-37.2f║%n", user.getBalance());
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    // ─────────────────────────────────────────────────
    //  FEATURE 5 — TRANSACTION HISTORY
    // ─────────────────────────────────────────────────

    private static void viewTransactionHistory() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                      📜  TRANSACTION HISTORY                        ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════════╣");

        var history = user.getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println("║  No transactions yet.                                                ║");
        } else {
            for (int i = 0; i < history.size(); i++) {
                System.out.printf("║  #%-3d %s ║%n", (i + 1), history.get(i));
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════════════════╝");
    }

    // ─────────────────────────────────────────────────
    //  FEATURE 6 — REFRESH MARKET
    // ─────────────────────────────────────────────────

    private static void refreshMarket() {
        market.refreshPrices();
        System.out.println("🔄 Market prices refreshed!");
        market.displayMarket();
    }

    // ─────────────────────────────────────────────────
    //  HELPER — SAFE INT INPUT
    // ─────────────────────────────────────────────────

    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Please enter a valid number.");
            }
        }
    }
}
