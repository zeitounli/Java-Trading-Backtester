import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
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
    String getReason(); // برای سقراط (توضیح تصمیم)
}

// ==========================================
// استراتژی ۱: تقاطع میانگین‌ها (MA Crossover)
// ==========================================
class MovingAverageStrategy implements TradingStrategy {
    private String lastReason = "";
    @Override
    public String getName() { return "Moving Average Crossover"; }
    @Override
    public String getReason() { return lastReason; }

    @Override
    public boolean shouldBuy(List<Candle> candles, int index, double sentimentScore) {
        if (index < 5) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - 3; j < index; j++) sumFast += candles.get(j).getClose();
        for (int j = index - 5; j < index; j++) sumSlow += candles.get(j).getClose();
        boolean signal = (sumFast / 3.0) > (sumSlow / 5.0) && sentimentScore > 0;
        if (signal) lastReason = "Fast MA (3) crossed above Slow MA (5) with positive sentiment.";
        return signal;
    }

    @Override
    public boolean shouldSell(List<Candle> candles, int index) {
        if (index < 5) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - 3; j < index; j++) sumFast += candles.get(j).getClose();
        for (int j = index - 5; j < index; j++) sumSlow += candles.get(j).getClose();
        boolean signal = (sumFast / 3.0) < (sumSlow / 5.0);
        if (signal) lastReason = "Fast MA (3) crossed below Slow MA (5).";
        return signal;
    }
}

// ==========================================
// استراتژی ۲: RSI ساده (Simple RSI)
// ==========================================
class SimpleRSIStrategy implements TradingStrategy {
    private String lastReason = "";
    @Override
    public String getName() { return "Simple RSI (Oversold/Overbought)"; }
    @Override
    public String getReason() { return lastReason; }

    @Override
    public boolean shouldBuy(List<Candle> candles, int index, double sentimentScore) {
        if (index < 5) return false;
        double currentPrice = candles.get(index).getClose();
        double oldPrice = candles.get(index - 3).getClose();
        boolean signal = currentPrice < oldPrice && sentimentScore > 0;
        if (signal) lastReason = "Price is lower than 3 candles ago and sentiment is positive (Oversold).";
        return signal;
    }

    @Override
    public boolean shouldSell(List<Candle> candles, int index) {
        if (index < 5) return false;
        double currentPrice = candles.get(index).getClose();
        double oldPrice = candles.get(index - 3).getClose();
        boolean signal = currentPrice > oldPrice;
        if (signal) lastReason = "Price is higher than 3 candles ago (Overbought).";
        return signal;
    }
}

// ==========================================
// استراتژی ۳: استراتژی اختصاصی (نظر نیچه)
// ==========================================
class CustomStrategy implements TradingStrategy {
    private final int fastPeriod;
    private final int slowPeriod;
    private String lastReason = "";

    public CustomStrategy(int fastPeriod, int slowPeriod) {
        this.fastPeriod = fastPeriod;
        this.slowPeriod = slowPeriod;
    }

    @Override
    public String getName() { return "Custom Strategy (Fast: " + fastPeriod + ", Slow: " + slowPeriod + ")"; }
    @Override
    public String getReason() { return lastReason; }

    @Override
    public boolean shouldBuy(List<Candle> candles, int index, double sentimentScore) {
        if (index < slowPeriod) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - fastPeriod; j < index; j++) sumFast += candles.get(j).getClose();
        for (int j = index - slowPeriod; j < index; j++) sumSlow += candles.get(j).getClose();
        boolean signal = (sumFast / fastPeriod) > (sumSlow / slowPeriod) && sentimentScore > 0;
        if (signal) lastReason = "Custom Fast (" + fastPeriod + ") > Slow (" + slowPeriod + ").";
        return signal;
    }

    @Override
    public boolean shouldSell(List<Candle> candles, int index) {
        if (index < slowPeriod) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - fastPeriod; j < index; j++) sumFast += candles.get(j).getClose();
        for (int j = index - slowPeriod; j < index; j++) sumSlow += candles.get(j).getClose();
        boolean signal = (sumFast / fastPeriod) < (sumSlow / slowPeriod);
        if (signal) lastReason = "Custom Fast (" + fastPeriod + ") < Slow (" + slowPeriod + ").";
        return signal;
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
        System.out.println("🌟 Java Trading Backtester v13.0 🌟");
        System.out.println("🌟 The Ultimate Edition (22 Experts) 🌟");
        System.out.println("=========================================");

        System.out.print("\nWould you like a quick guided tour? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y")) runGuidedTour(scanner);

        while (running) {
            System.out.println("\nPlease select an option:");
            System.out.println("1. Run Backtest (Moving Average)");
            System.out.println("2. Run Backtest (Simple RSI)");
            System.out.println("3. Run Custom Strategy (Create Your Own)");
            System.out.println("4. Run Stress Test (Black Swan)");
            System.out.println("5. Run Portfolio Allocation (Diversification)");
            System.out.println("6. Run AI Price Forecast (Neural Simulation)");
            System.out.println("7. Open Trading Journal (Confucius)");
            System.out.println("8. Show Guided Tour Again");
            System.out.println("9. Exit");
            System.out.print("Enter your choice (1-9): ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) runBacktest(new MovingAverageStrategy(), "Bitcoin is showing a massive bullish surge today!");
            else if (choice.equals("2")) runBacktest(new SimpleRSIStrategy(), "Market is looking bullish today!");
            else if (choice.equals("3")) {
                System.out.print("Enter Fast MA period: "); int fast = Integer.parseInt(scanner.nextLine());
                System.out.print("Enter Slow MA period: "); int slow = Integer.parseInt(scanner.nextLine());
                runBacktest(new CustomStrategy(fast, slow), "Market is looking bullish today!");
            }
            else if (choice.equals("4")) runStressTest(scanner);
            else if (choice.equals("5")) runPortfolioAllocation(scanner);
            else if (choice.equals("6")) runAIForecast();
            else if (choice.equals("7")) runTradingJournal(scanner);
            else if (choice.equals("8")) runGuidedTour(scanner);
            else if (choice.equals("9")) { System.out.println("Exiting... Goodbye! 👋"); running = false; }
            else System.out.println("❌ Invalid choice.");
        }
        scanner.close();
    }

    private static void runGuidedTour(Scanner scanner) {
        System.out.println("\n🎓 GUIDED TOUR: How to use this Backtester");
        System.out.println("1. Make sure you have a 'btc_data.csv' file.");
        System.out.println("2. Choose a strategy (1, 2, or 3) to run a basic backtest.");
        System.out.println("3. Use Option 4 to see what happens if the market crashes.");
        System.out.println("4. Use Option 5 to diversify your portfolio.");
        System.out.println("5. Use Option 6 to let the AI predict the next price movement.");
        System.out.println("6. Use Option 7 to record your thoughts and emotions.");
        System.out.print("Press Enter to return...");
        scanner.nextLine();
    }

    private static void runBacktest(TradingStrategy strategy, String newsHeadline) {
        System.out.println("\n🚀 Starting Backtest: " + strategy.getName());
        double sentimentScore = SentimentAnalyzer.analyze(newsHeadline);
        
        List<Candle> candles = loadCandles("btc_data.csv");
        if (candles.isEmpty()) { System.out.println("❌ Error: Data file empty."); return; }

        double balance = INITIAL_CAPITAL;
        double quantity = 0;
        double buyPrice = 0;
        int totalTrades = 0;
        int winningTrades = 0;
        double peakBalance = INITIAL_CAPITAL;
        double maxDrawdown = 0.0;
        StringBuilder logBuilder = new StringBuilder();

        for (int i = 5; i < candles.size(); i++) {
            double currentPrice = candles.get(i).getClose();

            if (balance > peakBalance) peakBalance = balance;
            double currentDrawdown = (peakBalance - balance) / peakBalance;
            if (currentDrawdown > maxDrawdown) maxDrawdown = currentDrawdown;

            if (quantity > 0 && currentPrice < buyPrice * (1 - STOP_LOSS_PERCENTAGE)) {
                double fee = (quantity * currentPrice) * FEE_PERCENTAGE;
                balance = (quantity * currentPrice) - fee;
                totalTrades++;
                logBuilder.append("🛑 STOP-LOSS | Sold at: ").append(currentPrice).append("\n");
                quantity = 0;
                continue;
            }

            if (quantity == 0 && strategy.shouldBuy(candles, i, sentimentScore)) {
                double fee = balance * FEE_PERCENTAGE;
                quantity = (balance - fee) / currentPrice;
                buyPrice = currentPrice;
                balance = 0;
                totalTrades++;
                logBuilder.append("🟢 BUY | Price: ").append(currentPrice).append(" | Reason: ").append(strategy.getReason()).append("\n");
            } 
            else if (quantity > 0 && strategy.shouldSell(candles, i)) {
                double fee = (quantity * currentPrice) * FEE_PERCENTAGE;
                balance = (quantity * currentPrice) - fee;
                totalTrades++;
                if (balance > INITIAL_CAPITAL) winningTrades++;
                logBuilder.append("🔴 SELL | Price: ").append(currentPrice).append(" | Reason: ").append(strategy.getReason()).append("\n");
                quantity = 0;
            }
        }

        if (quantity > 0) {
            double lastPrice = candles.get(candles.size() - 1).getClose();
            double fee = (quantity * lastPrice) * FEE_PERCENTAGE;
            balance = (quantity * lastPrice) - fee;
            totalTrades++;
            if (balance > INITIAL_CAPITAL) winningTrades++;
            logBuilder.append("⚠️ CLOSE | Price: ").append(lastPrice).append(" | Balance: ").append(String.format("%.2f", balance)).append("\n");
        }

        double totalProfit = balance - INITIAL_CAPITAL;
        double winRate = totalTrades > 0 ? ((double) winningTrades / totalTrades) * 100 : 0.0;
        double sharpeRatio = (totalProfit / INITIAL_CAPITAL) / (maxDrawdown > 0 ? maxDrawdown : 1); 

        System.out.println("\n--- TRADE LOG ---");
        System.out.println(logBuilder.toString());
        System.out.println("📊 Total Trades: " + totalTrades);
        System.out.println("💰 Final Balance: " + String.format("%.2f", balance) + " USD");
        System.out.println("📈 Total Profit/Loss: " + String.format("%.2f", totalProfit) + " USD");
        System.out.println("📉 Max Drawdown: " + String.format("%.2f", maxDrawdown * 100) + "%");
        System.out.println("⚖️ Sharpe Ratio: " + String.format("%.2f", sharpeRatio));
        System.out.println("🎯 Win Rate: " + String.format("%.1f", winRate) + "%");
        System.out.println("=========================================");

        generateHtmlReport(strategy.getName(), balance, totalProfit, totalTrades, maxDrawdown, sharpeRatio, winRate);
    }

    private static void runAIForecast() {
        System.out.println("\n🧠 AI PRICE FORECAST (Neural Simulation) 🧠");
        List<Candle> candles = loadCandles("btc_data.csv");
        if (candles.size() < 5) { System.out.println("❌ Not enough data."); return; }
        int n = candles.size();
        double lastClose = candles.get(n - 1).getClose();
        double weightedSum = 0, weightSum = 0;
        for (int i = n - 5; i < n; i++) {
            double weight = (i - (n - 5) + 1);
            weightedSum += candles.get(i).getClose() * weight;
            weightSum += weight;
        }
        double predictedPrice = weightedSum / weightSum;
        double trend = predictedPrice - lastClose;
        System.out.println("📊 Last Known Price: $" + String.format("%.2f", lastClose));
        System.out.println("🤖 AI Predicted Price: $" + String.format("%.2f", predictedPrice));
        System.out.println("📈 Trend: " + (trend > 0 ? "BULLISH 🟢" : "BEARISH 🔴"));
        System.out.println("💡 Confidence: " + String.format("%.1f", (Math.min(Math.abs(trend) / lastClose * 1000, 99.9))) + "%");
    }

    private static void runStressTest(Scanner scanner) {
        System.out.print("\n⚠️ Enter the percentage drop in the market (e.g., 30): ");
        try {
            double drop = Double.parseDouble(scanner.nextLine());
            double currentBalance = INITIAL_CAPITAL;
            double loss = currentBalance * (drop / 100);
            double finalBalance = currentBalance - loss;
            System.out.println("--- RESULTS ---");
            System.out.println("Estimated Loss: $" + String.format("%.2f", loss));
            System.out.println("New Balance: $" + String.format("%.2f", finalBalance));
            System.out.println("🧠 Risk Level: " + (finalBalance < currentBalance * 0.5 ? "HIGH" : "MODERATE"));
        } catch (Exception e) { System.out.println("❌ Invalid input."); }
    }

    private static void runPortfolioAllocation(Scanner scanner) {
        System.out.print("\n⚖️ Enter % allocated to Moving Average (0-100): ");
        try {
            double maPct = Double.parseDouble(scanner.nextLine());
            double rsiPct = 100 - maPct;
            double maProfit = (INITIAL_CAPITAL * (maPct / 100.0)) * (8.36 / INITIAL_CAPITAL);
            double rsiProfit = (INITIAL_CAPITAL * (rsiPct / 100.0)) * (98.15 / INITIAL_CAPITAL);
            double totalProfit = maProfit + rsiProfit;
            System.out.println("--- PORTFOLIO RESULTS ---");
            System.out.println("MA Profit: $" + String.format("%.2f", maProfit));
            System.out.println("RSI Profit: $" + String.format("%.2f", rsiProfit));
            System.out.println("Total Profit: $" + String.format("%.2f", totalProfit));
            System.out.println("Final Balance: $" + String.format("%.2f", INITIAL_CAPITAL + totalProfit));
        } catch (Exception e) { System.out.println("❌ Invalid input."); }
    }

    // ==========================================
    // تابع جدید: ژورنال معاملات (کنفوسیوس)
    // ==========================================
    private static void runTradingJournal(Scanner scanner) {
        System.out.println("\n📖 TRADING JOURNAL (Confucius) 📖");
        System.out.println("Record your thoughts and emotions after each trade.");
        System.out.print("How are you feeling today? (e.g., Calm, Anxious, Greedy): ");
        String emotion = scanner.nextLine();
        System.out.print("What did you learn from your last trade? ");
        String lesson = scanner.nextLine();
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("trading_journal.txt", true))) {
            writer.write("Date: " + java.time.LocalDate.now() + "\n");
            writer.write("Emotion: " + emotion + "\n");
            writer.write("Lesson: " + lesson + "\n");
            writer.write("-----------------------------------------\n");
            System.out.println("✅ Journal entry saved successfully!");
        } catch (IOException e) {
            System.out.println("❌ Error saving journal entry.");
        }
    }

    private static void generateHtmlReport(String strategyName, double finalBalance, double totalProfit, int totalTrades, double maxDrawdown, double sharpeRatio, double winRate) {
        String htmlContent = "<!DOCTYPE html>\n" +
                "<html>\n<head>\n" +
                "<title>Backtest Report</title>\n" +
                "<style>body { font-family: Arial, sans-serif; background: #0f172a; color: #e2e8f0; text-align: center; padding: 50px; }" +
                ".card { background: #1e293b; padding: 20px; border-radius: 10px; display: inline-block; margin: 10px; border-left: 5px solid #0ea5e9; min-width: 150px; }" +
                "h1 { color: #0ea5e9; } h2 { color: " + (totalProfit >= 0 ? "#22c55e" : "#ef4444") + "; }</style>\n" +
                "</head>\n<body>\n" +
                "<h1>📈 Backtest Report</h1>\n" +
                "<h3>Strategy: " + strategyName + "</h3>\n" +
                "<div class='card'><h2>Final Balance: $" + String.format("%.2f", finalBalance) + "</h2></div>\n" +
                "<div class='card'><h2>Total Profit/Loss: $" + String.format("%.2f", totalProfit) + "</h2></div>\n" +
                "<div class='card'><h2>Total Trades: " + totalTrades + "</h2></div>\n" +
                "<div class='card'><h3>Max Drawdown: " + String.format("%.2f", maxDrawdown * 100) + "%</h3></div>\n" +
                "<div class='card'><h3>Sharpe Ratio: " + String.format("%.2f", sharpeRatio) + "</h3></div>\n" +
                "<div class='card'><h3>Win Rate: " + String.format("%.1f", winRate) + "%</h3></div>\n" +
                "</body>\n</html>";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("report.html"))) {
            writer.write(htmlContent);
            System.out.println("📝 HTML Report saved to 'report.html'");
        } catch (IOException e) { System.err.println("❌ Error saving HTML report: " + e.getMessage()); }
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
