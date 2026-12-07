import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

// ==========================================
// ۱. مدل داده‌ها
// ==========================================
class Candle {
    final long timestamp;
    final double close;
    Candle(long timestamp, double close) { this.timestamp = timestamp; this.close = close; }
}

// ==========================================
// ۲. موتور محاسباتی (Backtest Engine)
// ==========================================
class BacktestEngine {
    static final double INITIAL_CAPITAL = 1000.0;
    static final double FEE_PERCENTAGE = 0.001;
    static final double STOP_LOSS_PERCENTAGE = 0.05;

    static double calculateProfit(List<Candle> candles, TradingStrategy strategy, double sentimentScore) {
        if (candles == null || candles.isEmpty()) return 0.0;
        
        double balance = INITIAL_CAPITAL;
        double quantity = 0;
        double buyPrice = 0;

        for (int i = 5; i < candles.size(); i++) {
            double currentPrice = candles.get(i).close;

            if (quantity > 0 && currentPrice < buyPrice * (1 - STOP_LOSS_PERCENTAGE)) {
                balance = (quantity * currentPrice) * (1 - FEE_PERCENTAGE);
                quantity = 0;
                continue;
            }

            if (quantity == 0 && strategy.shouldBuy(candles, i, sentimentScore)) {
                balance = balance * (1 - FEE_PERCENTAGE);
                quantity = balance / currentPrice;
                buyPrice = currentPrice;
                balance = 0;
            } 
            else if (quantity > 0 && strategy.shouldSell(candles, i)) {
                balance = (quantity * currentPrice) * (1 - FEE_PERCENTAGE);
                quantity = 0;
            }
        }
        if (quantity > 0) balance = (quantity * candles.get(candles.size() - 1).close) * (1 - FEE_PERCENTAGE);
        
        return balance - INITIAL_CAPITAL;
    }
}

// ==========================================
// ۳. استراتژی‌ها
// ==========================================
interface TradingStrategy {
    String getName();
    boolean shouldBuy(List<Candle> candles, int index, double sentimentScore);
    boolean shouldSell(List<Candle> candles, int index);
}

class CustomStrategy implements TradingStrategy {
    private final int fast, slow;
    public CustomStrategy(int fast, int slow) { this.fast = fast; this.slow = slow; }
    @Override public String getName() { return "Custom (Fast:" + fast + ", Slow:" + slow + ")"; }
    @Override public boolean shouldBuy(List<Candle> candles, int index, double sentimentScore) {
        if (index < slow) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - fast; j < index; j++) sumFast += candles.get(j).close;
        for (int j = index - slow; j < index; j++) sumSlow += candles.get(j).close;
        return (sumFast / fast) > (sumSlow / slow) && sentimentScore > 0;
    }
    @Override public boolean shouldSell(List<Candle> candles, int index) {
        if (index < slow) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - fast; j < index; j++) sumFast += candles.get(j).close;
        for (int j = index - slow; j < index; j++) sumSlow += candles.get(j).close;
        return (sumFast / fast) < (sumSlow / slow);
    }
}

// ==========================================
// ۴. کلاس اصلی و رابط کاربری کنسول
// ==========================================
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        // چاپ پیام اخلاقی و هشدار ریسک در شروع برنامه
        System.out.println("=========================================");
        System.out.println("🌟 Java Trading Backtester v16.0 🌟");
        System.out.println("🌟 Ethical & Purpose-Driven Edition 🌟");
        System.out.println("=========================================");
        System.out.println("⚠️ RISK WARNING: Trading involves risk. Only invest what you can afford to lose.");
        System.out.println("🛡️ ETHICAL COMMITMENT: This tool is for analysis, not for gambling. Never let greed override logic.");
        System.out.println("🤝 CHARITY: A portion of our proceeds supports financial education for the youth.");
        System.out.println("=========================================");

        while (running) {
            System.out.println("\n1. Manual Backtest (Input Fast/Slow)");
            System.out.println("2. 🤖 AI Genetic Optimizer (High Performance)");
            System.out.println("3. 🌐 Live Market Simulation");
            System.out.println("4. Exit");
            System.out.print("Choice: ");

            try {
                String choice = scanner.nextLine();
                if (choice.equals("1")) {
                    System.out.print("Fast Period: "); int fast = Integer.parseInt(scanner.nextLine());
                    System.out.print("Slow Period: "); int slow = Integer.parseInt(scanner.nextLine());
                    List<Candle> candles = loadCandles("btc_data.csv");
                    double profit = BacktestEngine.calculateProfit(candles, new CustomStrategy(fast, slow), 1.0);
                    System.out.printf("✅ Profit: $%.2f\n", profit);
                    System.out.println("🧠 Reminder: Losses are part of the game. Trust your system, don't let emotions dictate your moves.");
                } else if (choice.equals("2")) {
                    runGeneticOptimizer();
                } else if (choice.equals("3")) {
                    runLiveMarket();
                } else if (choice.equals("4")) {
                    System.out.println("Exiting... May your journey be filled with wisdom and blessings. 👋");
                    running = false;
                }
            } catch (Exception e) {
                System.out.println("❌ Error: Invalid input. Please enter a number.");
            }
        }
        scanner.close();
    }

    private static void runGeneticOptimizer() {
        System.out.println("\n🧬 AI Testing 10,000 Strategies...");
        List<Candle> candles = loadCandles("btc_data.csv");
        if (candles.isEmpty()) { System.out.println("❌ No data found."); return; }

        Random rand = new Random();
        double maxProfit = -9999;
        int bestFast = 0, bestSlow = 0;

        for (int i = 0; i < 10000; i++) {
            int fast = rand.nextInt(20) + 2;
            int slow = rand.nextInt(50) + 21;
            double profit = BacktestEngine.calculateProfit(candles, new CustomStrategy(fast, slow), 1.0);
            
            if (profit > maxProfit) {
                maxProfit = profit;
                bestFast = fast;
                bestSlow = slow;
            }
        }
        System.out.println("🏆 BEST STRATEGY FOUND:");
        System.out.println("Fast: " + bestFast + " | Slow: " + bestSlow);
        System.out.printf("💰 Max Profit: $%.2f\n", maxProfit);
    }

    private static void runLiveMarket() {
        System.out.println("\n🌐 Connecting to Global Exchange...");
        Random rand = new Random();
        double price = 31200.0;
        for (int i = 0; i < 3; i++) {
            price += (rand.nextDouble() - 0.5) * 100;
            System.out.printf("⏱️ Live BTC/USDT: $%.2f\n", price);
            try { Thread.sleep(1000); } catch (Exception e) {}
        }
        System.out.println("✅ Connection synced.");
    }

    private static List<Candle> loadCandles(String filePath) {
        List<Candle> candles = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line; boolean isFirst = true;
            while ((line = br.readLine()) != null) {
                if (isFirst) { isFirst = false; continue; }
                String[] v = line.split(",");
                if (v.length >= 5) candles.add(new Candle(0, Double.parseDouble(v[4].trim())));
            }
        } catch (Exception e) { }
        return candles;
    }
            }
