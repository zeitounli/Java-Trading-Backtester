import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Candle {
    private final long timestamp;
    private final double close;

    public Candle(long timestamp, double close) {
        this.timestamp = timestamp;
        this.close = close;
    }
    public long getTimestamp() { return timestamp; }
    public double getClose() { return close; }
}

public class Main {
    static final double INITIAL_CAPITAL = 1000.0;
    static final double FEE_PERCENTAGE = 0.001;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("🌟 Welcome to Java Trading Backtester v2.1 🌟");
        System.out.println("=========================================");

        while (running) {
            System.out.println("\nPlease select an option:");
            System.out.println("1. Run Backtest (Moving Average Crossover)");
            System.out.println("2. Exit");
            System.out.print("Enter your choice (1 or 2): ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                runBacktest();
            } else if (choice.equals("2")) {
                System.out.println("Exiting... Goodbye! 👋");
                running = false;
            } else {
                System.out.println("❌ Invalid choice. Please enter 1 or 2.");
            }
        }
        scanner.close();
    }

    private static void runBacktest() {
        System.out.println("\n🚀 Starting Backtest Engine...");
        List<Candle> candles = loadCandles("btc_data.csv");

        if (candles.isEmpty()) {
            System.out.println("❌ Error: Data file empty or not found.");
            return;
        }

        System.out.println("✅ Loaded " + candles.size() + " candles.");
        System.out.println("-----------------------------------------");

        double balance = INITIAL_CAPITAL;
        double quantity = 0;
        int totalTrades = 0;

        for (int i = 5; i < candles.size(); i++) {
            double sumFast = 0;
            for (int j = i - 3; j < i; j++) sumFast += candles.get(j).getClose();
            double fastMA = sumFast / 3.0;

            double sumSlow = 0;
            for (int j = i - 5; j < i; j++) sumSlow += candles.get(j).getClose();
            double slowMA = sumSlow / 5.0;

            double currentPrice = candles.get(i).getClose();

            if (quantity == 0 && fastMA > slowMA) {
                double fee = balance * FEE_PERCENTAGE;
                double availableCapital = balance - fee;
                quantity = availableCapital / currentPrice;
                balance = 0;
                totalTrades++;
                System.out.println("🟢 BUY signal | Price: " + currentPrice);
            } else if (quantity > 0 && fastMA < slowMA) {
                double grossValue = quantity * currentPrice;
                double fee = grossValue * FEE_PERCENTAGE;
                balance = grossValue - fee;
                totalTrades++;
                System.out.println("🔴 SELL signal | Price: " + currentPrice + " | Balance: " + String.format("%.2f", balance));
                quantity = 0;
            }
        }

        if (quantity > 0) {
            double lastPrice = candles.get(candles.size() - 1).getClose();
            double grossValue = quantity * lastPrice;
            double fee = grossValue * FEE_PERCENTAGE;
            balance = grossValue - fee;
            totalTrades++;
            System.out.println("⚠️ Closed open position at the end. Price: " + lastPrice);
        }

        System.out.println("-----------------------------------------");
        System.out.println("📊 Total Trades: " + totalTrades);
        System.out.println("💰 Final Balance: " + String.format("%.2f", balance) + " USD");
        double totalProfit = balance - INITIAL_CAPITAL;
        System.out.println("📈 Total Profit/Loss: " + String.format("%.2f", totalProfit) + " USD");
        System.out.println("=========================================");
    }

    private static List<Candle> loadCandles(String filePath) {
        List<Candle> candles = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) { isFirstLine = false; continue; }
                String[] values = line.split(",");
                if (values.length >= 5) {
                    long timestamp = Long.parseLong(values[0].trim());
                    double close = Double.parseDouble(values[4].trim());
                    candles.add(new Candle(timestamp, close));
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        return candles;
    }
                }
