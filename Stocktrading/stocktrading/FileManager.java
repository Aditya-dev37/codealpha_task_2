package stocktrading;

import java.io.*;
import java.util.List;

/**
 * Handles saving and loading transaction history to/from a file.
 */
public class FileManager {

    private static final String FILE_NAME = "portfolio_data.txt";

    /** Save all transactions to file */
    public static void saveTransactions(User user) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            writer.println("=== PORTFOLIO DATA FOR: " + user.getName() + " ===");
            writer.println("Balance: ₹" + user.getBalance());
            writer.println();
            writer.println("--- TRANSACTION HISTORY ---");
            List<Transaction> history = user.getTransactionHistory();
            if (history.isEmpty()) {
                writer.println("No transactions found.");
            } else {
                for (Transaction t : history) {
                    writer.println(t.toString());
                }
            }
            writer.println();
            writer.println("--- CURRENT HOLDINGS ---");
            if (user.getPortfolio().isEmpty()) {
                writer.println("No holdings.");
            } else {
                for (var entry : user.getPortfolio().getHoldings().entrySet()) {
                    writer.printf("%-10s : %d shares (Avg Buy: ₹%.2f)%n",
                            entry.getKey(),
                            entry.getValue(),
                            user.getPortfolio().getAvgBuyPrice(entry.getKey()));
                }
            }
            System.out.println("\n✅ Data saved to '" + FILE_NAME + "' successfully.");
        } catch (IOException e) {
            System.out.println("❌ Error saving data: " + e.getMessage());
        }
    }

    /** Load and display previously saved data */
    public static void loadAndDisplaySavedData() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("⚠️  No saved data found.");
            return;
        }
        System.out.println("\n📂 Loading saved data from '" + FILE_NAME + "'...");
        System.out.println("─".repeat(60));
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("❌ Error reading file: " + e.getMessage());
        }
        System.out.println("─".repeat(60));
    }
}
