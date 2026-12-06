import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// ==========================================
// کلاس Candle (مدل داده)
// ==========================================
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

// ==========================================
// کلاس SentimentAnalyzer (تحلیل احساسات)
// ==========================================
class SentimentAnalyzer {
    private static final Map<String, Integer> SENTIMENT_WORDS = new HashMap<>();

    static {
        SENTIMENT_WORDS.put("bullish", 1);
        SENTIMENT_WORDS.put("surge", 1);
        SENTIMENT_WORDS.put("rally", 1);
        SENTIMENT_WORDS.put("gain", 1);
        SENTIMENT_WORDS.put("profit", 1);
        SENTIMENT_WORDS.put("up", 1);

        SENTIMENT_WORDS.put("bearish", -1);
        SENTIMENT_WORDS.put("crash", -1);
        SENTIMENT_WORDS.put("drop", -1);
        SENTIMENT_WORDS.put("loss", -1);
        SENTIMENT_WORDS.put("down", -1);
        SENTIMENT_WORDS.put("fear", -1);
    }

    public static double analyze(String newsText) {
        if (newsText == null || newsText.isEmpty()) return 0.0;
        String lowerText = newsText.toLowerCase();
        int score = 0;
        int wordCount = 0;
        String[] words = lowerText.split("\\W+");
        for (String word : words) {
            if (SENTIMENT_WORDS.containsKey(word)) {
                score += SENTIMENT_WORDS.get(word);
                wordCount++;
            }
        }
        if (wordCount == 0) return 0.0;
        double normalizedScore = (double) score / wordCount;
        return Math.max(-1.0, Math.min(1.0, normalizedScore));
    }
}

// ==========================================
// کلاس Main (برنامه اصلی)
// ==========================================
public class Main {
    static final double INITIAL_CAPITAL = 1000.0;
    static final double FEE_PERCENTAGE = 0.001;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("🌟 Java Trading Backtester v3.1 🌟");
        System.out.println("🌟 Now with Price Forecasting! 🌟");
        System.out.println("=========================================");

        while (running) {
            System.out.println("\nPlease select an option:");
            System.out.println("1. Run Backtest (with Positive News)");
            System.out.println("2. Run Backtest (with Negative News)");
            System.out.println("3. Predict Next Price (Forecast)");
            System.out.println("4. Exit");
            System.out.print("Enter your choice (1, 2, 3, or 4): ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                runBacktest("Bitcoin is showing a massive bullish surge today!");
            } else if (choice.equals("2")) {
                runBacktest("Market crash! Huge drop in prices, investors fear.");
            } else if (choice.equals("3")) {
                predictNextPrice();
            } else if (choice.equals("4")) {
                System.out.println("Exiting... Goodbye! 👋");
                running = false;
            } else {
                System.out.println("❌ Invalid choice.");
            }
        }
        scanner.close();
    }

    private static void predictNextPrice() {
        System.out.println("\n🔮 Forecasting Next Price...");
        List<Candle> candles = loadCandles("btc_data.csv");

        if (candles.size() < 5) {
            System.out.println("❌ Not enough data to predict.");
            return;
        }

        // محاسبه میانگین ۵ کندل آخر برای پیش‌بینی
        double sum = 0;
        for (int i = candles.size() - 5; i < candles.size(); i++) {
            sum += candles.get(i).getClose();
        }
        double average = sum / 5.0;
        
        double lastPrice = candles.get(candles.size() - 1).getClose();
        double predictedPrice = (lastPrice + average) / 2.0;

        System.out.println("📉 Last Price: $" + lastPrice);
        System.out.println("📊 5-Candle Average: $" + String.format("%.2f", average));
        System.out.println("🔮 Predicted Next Price: $" + String.format("%.2f", predictedPrice));
        System.out.println("-----------------------------------------");
    }

    private static void runBacktest(String newsHeadline) {
        System.out.println("\n🚀 Starting Backtest Engine...");
        
        double sentimentScore = SentimentAnalyzer.analyze(newsHeadline);
        System.out.println("📰 News: \"" + newsHeadline + "\"");
        System.out.println("🧠 Sentiment Score: " + String.format("%.2f", sentimentScore));
        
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

            if (quantity == 0 && fastMA > slowMA && sentimentScore > 0) {
                double fee = balance * FEE_PERCENTAGE;
                double availableCapital = balance - fee;
                quantity = availableCapital / currentPrice;
                balance = 0;
                totalTrades++;
                System.out.println("🟢 BUY signal (Tech + Sentiment) | Price: " + currentPrice);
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
