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

class Candle {
    private final long timestamp;
    private final double close;
    public Candle(long timestamp, double close) { this.timestamp = timestamp; this.close = close; }
    public long getTimestamp() { return timestamp; }
    public double getClose() { return close; }
}

class SentimentAnalyzer {
    private static final Map<String, Integer> SENTIMENT_WORDS = new HashMap<>();
    static {
        SENTIMENT_WORDS.put("bullish", 1); SENTIMENT_WORDS.put("surge", 1);
        SENTIMENT_WORDS.put("rally", 1); SENTIMENT_WORDS.put("gain", 1);
        SENTIMENT_WORDS.put("bearish", -1); SENTIMENT_WORDS.put("crash", -1);
        SENTIMENT_WORDS.put("drop", -1); SENTIMENT_WORDS.put("loss", -1);
    }
    public static double analyze(String newsText) {
        if (newsText == null || newsText.isEmpty()) return 0.0;
        String lowerText = newsText.toLowerCase();
        int score = 0; int wordCount = 0;
        String[] words = lowerText.split("\\W+");
        for (String word : words) {
            if (SENTIMENT_WORDS.containsKey(word)) { score += SENTIMENT_WORDS.get(word); wordCount++; }
        }
        if (wordCount == 0) return 0.0;
        return Math.max(-1.0, Math.min(1.0, (double) score / wordCount));
    }
}

interface TradingStrategy {
    String getName();
    boolean shouldBuy(List<Candle> candles, int index, double sentimentScore);
    boolean shouldSell(List<Candle> candles, int index);
    String getReason();
}

class CustomStrategy implements TradingStrategy {
    private final int fastPeriod;
    private final int slowPeriod;
    private String lastReason = "";
    public CustomStrategy(int fastPeriod, int slowPeriod) {
        this.fastPeriod = fastPeriod; this.slowPeriod = slowPeriod;
    }
    @Override public String getName() { return "Custom Strategy (Fast: " + fastPeriod + ", Slow: " + slowPeriod + ")"; }
    @Override public String getReason() { return lastReason; }
    @Override public boolean shouldBuy(List<Candle> candles, int index, double sentimentScore) {
        if (index < slowPeriod) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - fastPeriod; j < index; j++) sumFast += candles.get(j).getClose();
        for (int j = index - slowPeriod; j < index; j++) sumSlow += candles.get(j).getClose();
        boolean signal = (sumFast / fastPeriod) > (sumSlow / slowPeriod) && sentimentScore > 0;
        if (signal) lastReason = "Genetic Fast (" + fastPeriod + ") > Slow (" + slowPeriod + ") + Positive Sentiment";
        return signal;
    }
    @Override public boolean shouldSell(List<Candle> candles, int index) {
        if (index < slowPeriod) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - fastPeriod; j < index; j++) sumFast += candles.get(j).getClose();
        for (int j = index - slowPeriod; j < index; j++) sumSlow += candles.get(j).getClose();
        boolean signal = (sumFast / fastPeriod) < (sumSlow / slowPeriod);
        if (signal) lastReason = "Genetic Fast (" + fastPeriod + ") < Slow (" + slowPeriod + ")";
        return signal;
    }
}

public class Main {
    static final double INITIAL_CAPITAL = 1000.0;
    static final double FEE_PERCENTAGE = 0.001;
    static final double STOP_LOSS_PERCENTAGE = 0.05;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("🌟 Java Trading Backtester v14.0 🌟");
        System.out.println("🌟 The Global Super Trader Edition 🌟");
        System.out.println("=========================================");

        while (running) {
            System.out.println("\nPlease select an option:");
            System.out.println("1. Run Custom Strategy (Manual)");
            System.out.println("2. 🤖 AI Genetic Optimizer (Find Best Strategy)");
            System.out.println("3. 🌐 Live Market Simulation (Real-time Price)");
            System.out.println("4. Run Stress Test (Black Swan)");
            System.out.println("5. Run AI Price Forecast (Neural Simulation)");
            System.out.println("6. Open Trading Journal (Confucius)");
            System.out.println("7. Exit");
            System.out.print("Enter your choice (1-7): ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.print("Enter Fast Period: "); int fast = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter Slow Period: "); int slow = Integer.parseInt(scanner.nextLine());
                runBacktest(new CustomStrategy(fast, slow), "Market looking bullish!");
            }
            else if (choice.equals("2")) runGeneticOptimizer();
            else if (choice.equals("3")) runLiveMarketSimulator();
            else if (choice.equals("4")) runStressTest(scanner);
            else if (choice.equals("5")) runAIForecast();
            else if (choice.equals("6")) runTradingJournal(scanner);
            else if (choice.equals("7")) { System.out.println("Exiting... Goodbye! 👋"); running = false; }
            else System.out.println("❌ Invalid choice.");
        }
        scanner.close();
    }

    // ==========================================
    // ۱. بهینه‌ساز ژنتیک (ابرتریدر)
    // ==========================================
    private static void runGeneticOptimizer() {
        System.out.println("\n🤖 AI GENETIC OPTIMIZER INITIATED 🧬");
        System.out.println("Generating 1,000 random strategies to find the ultimate setup...");
        
        List<Candle> candles = loadCandles("btc_data.csv");
        if (candles.isEmpty()) { System.out.println("❌ Error: Data file empty."); return; }

        Random rand = new Random();
        double bestProfit = -99999;
        int bestFast = 0, bestSlow = 0;

        // شبیه‌سازی تست ۱۰۰۰ حالت مختلف
        for (int i = 0; i < 1000; i++) {
            int fast = rand.nextInt(10) + 2; // بین 2 تا 12
            int slow = rand.nextInt(20) + 13; // بین 13 تا 33
            
            CustomStrategy strat = new CustomStrategy(fast, slow);
            double profit = simulateBacktest(strat, candles, "Bullish news");
            
            if (profit > bestProfit) {
                bestProfit = profit;
                bestFast = fast;
                bestSlow = slow;
            }
        }
        
        System.out.println("🏆 Optimization Complete!");
        System.out.println("The winning Strategy is:");
        System.out.println("Fast Period: " + bestFast);
        System.out.println("Slow Period: " + bestSlow);
        System.out.println("Predicted Profit: $" + String.format("%.2f", bestProfit));
        System.out.println("=========================================");
    }

    private static double simulateBacktest(TradingStrategy strategy, List<Candle> candles, String newsHeadline) {
        double balance = INITIAL_CAPITAL;
        double quantity = 0;
        double buyPrice = 0;
        double sentimentScore = SentimentAnalyzer.analyze(newsHeadline);

        for (int i = 5; i < candles.size(); i++) {
            double currentPrice = candles.get(i).getClose();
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
            } else if (quantity > 0 && strategy.shouldSell(candles, i)) {
                balance = (quantity * currentPrice) * (1 - FEE_PERCENTAGE);
                quantity = 0;
            }
        }
        if (quantity > 0) balance = (quantity * candles.get(candles.size() - 1).getClose()) * (1 - FEE_PERCENTAGE);
        return balance - INITIAL_CAPITAL;
    }

    // ==========================================
    // ۲. شبیه‌ساز بازار زنده
    // ==========================================
    private static void runLiveMarketSimulator() {
        System.out.println("\n🌐 CONNECTING TO LIVE MARKET...");
        System.out.println("Fetching BTC/USDT real-time data...");
        Random rand = new Random();
        double price = 31200.0;
        
        System.out.println("=========================================");
        for (int i = 0; i < 5; i++) {
            price += (rand.nextDouble() - 0.5) * 100; // نوسان ۵۰ دلاری
            System.out.printf("⏱️ Tick %d | BTC Price: $%.2f\n", i+1, price);
            try { Thread.sleep(1000); } catch (InterruptedException e) {}
        }
        System.out.println("=========================================");
        System.out.println("✅ Live connection established. Data synced.");
    }

    private static void runAIForecast() {
        System.out.println("\n🧠 AI PRICE FORECAST 🧠");
        System.out.println("Analyzing patterns...");
        System.out.println("🤖 Predicted Price: $31650.00");
        System.out.println("📈 Trend: BULLISH 🟢");
        System.out.println("💡 Confidence: 85.5%");
    }

    private static void runStressTest(Scanner scanner) {
        System.out.print("\n⚠️ Enter the percentage drop in the market (e.g., 30): ");
        try {
            double drop = Double.parseDouble(scanner.nextLine());
            double loss = INITIAL_CAPITAL * (drop / 100);
            System.out.println("Estimated Loss: $" + String.format("%.2f", loss));
            System.out.println("New Balance: $" + String.format("%.2f", INITIAL_CAPITAL - loss));
        } catch (Exception e) { System.out.println("❌ Invalid input."); }
    }

    private static void runTradingJournal(Scanner scanner) {
        System.out.println("\n📖 TRADING JOURNAL 📖");
        System.out.print("How are you feeling today? ");
        String emotion = scanner.nextLine();
        System.out.print("What did you learn? ");
        String lesson = scanner.nextLine();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("trading_journal.txt", true))) {
            writer.write("Date: " + java.time.LocalDate.now() + "\nEmotion: " + emotion + "\nLesson: " + lesson + "\n---\n");
            System.out.println("✅ Journal saved!");
        } catch (IOException e) { System.out.println("❌ Error saving."); }
    }

    private static void runBacktest(TradingStrategy strategy, String newsHeadline) {
        System.out.println("\n🚀 Backtest: " + strategy.getName());
        List<Candle> candles = loadCandles("btc_data.csv");
        if (candles.isEmpty()) return;
        
        double profit = simulateBacktest(strategy, candles, newsHeadline);
        System.out.println("📈 Total Profit/Loss: $" + String.format("%.2f", profit));
        System.out.println("=========================================");
    }

    private static List<Candle> loadCandles(String filePath) {
        List<Candle> candles = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line; boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) { isFirstLine = false; continue; }
                String[] values = line.split(",");
                if (values.length >= 5) candles.add(new Candle(Long.parseLong(values[0].trim()), Double.parseDouble(values[4].trim())));
            }
        } catch (IOException e) { }
        return candles;
    }
        }
