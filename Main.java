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
        SENTIMENT_WORDS.put("bullish", 1); SENTIMENT_WORDS.put("surge", 1);
        SENTIMENT_WORDS.put("rally", 1); SENTIMENT_WORDS.put("gain", 1);
        SENTIMENT_WORDS.put("profit", 1); SENTIMENT_WORDS.put("up", 1);
        SENTIMENT_WORDS.put("bearish", -1); SENTIMENT_WORDS.put("crash", -1);
        SENTIMENT_WORDS.put("drop", -1); SENTIMENT_WORDS.put("loss", -1);
        SENTIMENT_WORDS.put("down", -1); SENTIMENT_WORDS.put("fear", -1);
    }
    public static double analyze(String newsText) {
        if (newsText == null || newsText.isEmpty()) return 0.0;
        String lowerText = newsText.toLowerCase();
        int score = 0; int wordCount = 0;
        String[] words = lowerText.split("\\W+");
        for (String word : words) {
            if (SENTIMENT_WORDS.containsKey(word)) {
                score += SENTIMENT_WORDS.get(word); wordCount++;
            }
        }
        if (wordCount == 0) return 0.0;
        return Math.max(-1.0, Math.min(1.0, (double) score / wordCount));
    }
}

// ==========================================
// رابط استراتژی (Strategy Interface)
// ==========================================
interface TradingStrategy {
    String getName();
    boolean shouldBuy(List<Candle> candles, int index, double sentimentScore);
    boolean shouldSell(List<Candle> candles, int index);
}

// ==========================================
// استراتژی ۱: تقاطع میانگین‌ها (MA Crossover)
// ==========================================
class MovingAverageStrategy implements TradingStrategy {
    @Override
    public String getName() { return "Moving Average Crossover"; }

    @Override
    public boolean shouldBuy(List<Candle> candles, int index, double sentimentScore) {
        if (index < 5) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - 3; j < index; j++) sumFast += candles.get(j).getClose();
        for (int j = index - 5; j < index; j++) sumSlow += candles.get(j).getClose();
        return (sumFast / 3.0) > (sumSlow / 5.0) && sentimentScore > 0;
    }

    @Override
    public boolean shouldSell(List<Candle> candles, int index) {
        if (index < 5) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - 3; j < index; j++) sumFast += candles.get(j).getClose();
        for (int j = index - 5; j < index; j++) sumSlow += candles.get(j).getClose();
        return (sumFast / 3.0) < (sumSlow / 5.0);
    }
}

// ==========================================
// استراتژی ۲: RSI ساده (Simple RSI)
// ==========================================
class SimpleRSIStrategy implements TradingStrategy {
    @Override
    public String getName() { return "Simple RSI (Oversold/Overbought)"; }

    @Override
    public boolean shouldBuy(List<Candle> candles, int index, double sentimentScore) {
        if (index < 5) return false;
        // اگر قیمت ۳ کندل اخیر از ۵ کندل قبلی کمتر باشد (اشباع فروش)
        double currentPrice = candles.get(index).getClose();
        double oldPrice = candles.get(index - 3).getClose();
        return currentPrice < oldPrice && sentimentScore > 0;
    }

    @Override
    public boolean shouldSell(List<Candle> candles, int index) {
        if (index < 5) return false;
        double currentPrice = candles.get(index).getClose();
        double oldPrice = candles.get(index - 3).getClose();
        return currentPrice > oldPrice;
    }
}

// ==========================================
// کلاس Main (برنامه اصلی)
// ==========================================
public class Main {
    static final double INITIAL_CAPITAL = 1000.0;
    static final double FEE_PERCENTAGE = 0.001;
    static final double STOP_LOSS_PERCENTAGE = 0.05;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("🌟 Java Trading Backtester v5.0 🌟");
        System.out.println("🌟 Now with Multiple Strategies! 🌟");
        System.out.println("=========================================");

        while (running) {
            System.out.println("\nPlease select an option:");
            System.out.println("1. Run Backtest (Moving Average)");
            System.out.println("2. Run Backtest (Simple RSI)");
            System.out.println("3. Exit");
            System.out.print("Enter your choice (1, 2, or 3): ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) runBacktest(new MovingAverageStrategy(), "Bitcoin is showing a massive bullish surge today!");
            else if (choice.equals("2")) runBacktest(new SimpleRSIStrategy(), "Market is looking bullish today!");
            else if (choice.equals("3")) { System.out.println("Exiting... Goodbye! 👋"); running = false; }
            else System.out.println("❌ Invalid choice.");
        }
        scanner.close();
    }

    private static void runBacktest(TradingStrategy strategy, String newsHeadline) {
        System.out.println("\n🚀 Starting Backtest with Strategy: " + strategy.getName());
        double sentimentScore = SentimentAnalyzer.analyze(newsHeadline);
        System.out.println("📰 News: \"" + newsHeadline + "\"");
        System.out.println("🧠 Sentiment Score: " + String.format("%.2f", sentimentScore));
        
        List<Candle> candles = loadCandles("btc_data.csv");
        if (candles.isEmpty()) { System.out.println("❌ Error: Data file empty."); return; }

        System.out.println("✅ Loaded " + candles.size() + " candles.");
        System.out.println("-----------------------------------------");

        double balance = INITIAL_CAPITAL;
        double quantity = 0;
        double buyPrice = 0;
        int totalTrades = 0;

        for (int i = 5; i < candles.size(); i++) {
            double currentPrice = candles.get(i).getClose();

            // حد ضرر
            if (quantity > 0 && currentPrice < buyPrice * (1 - STOP_LOSS_PERCENTAGE)) {
                double fee = (quantity * currentPrice) * FEE_PERCENTAGE;
                balance = (quantity * currentPrice) - fee;
                totalTrades++;
                System.out.println("🛑 STOP-LOSS | Sold at: " + currentPrice);
                quantity = 0;
                continue;
            }

            // خرید
            if (quantity == 0 && strategy.shouldBuy(candles, i, sentimentScore)) {
                double fee = balance * FEE_PERCENTAGE;
                quantity = (balance - fee) / currentPrice;
                buyPrice = currentPrice;
                balance = 0;
                totalTrades++;
                System.out.println("🟢 BUY | Price: " + currentPrice);
            } 
            // فروش
            else if (quantity > 0 && strategy.shouldSell(candles, i)) {
                double fee = (quantity * currentPrice) * FEE_PERCENTAGE;
                balance = (quantity * currentPrice) - fee;
                totalTrades++;
                System.out.println("🔴 SELL | Price: " + currentPrice + " | Balance: " + String.format("%.2f", balance));
                quantity = 0;
            }
        }

        if (quantity > 0) {
            double lastPrice = candles.get(candles.size() - 1).getClose();
            double fee = (quantity * lastPrice) * FEE_PERCENTAGE;
            balance = (quantity * lastPrice) - fee;
            totalTrades++;
            System.out.println("⚠️ Closed position at end. Price: " + lastPrice);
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
            String line; boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) { isFirstLine = false; continue; }
                String[] values = line.split(",");
                if (values.length >= 5) {
                    candles.add(new Candle(Long.parseLong(values[0].trim()), Double.parseDouble(values[4].trim())));
                }
            }
        } catch (IOException e) { System.err.println("Error: " + e.getMessage()); }
        return candles;
    }
                }
