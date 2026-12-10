import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// ==========================================
// ۱. مدل داده‌ها
// ==========================================
class Candle {
    final double close;
    Candle(double close) { this.close = close; }
}

// ==========================================
// ۲. موتور بک‌تست
// ==========================================
class BacktestEngine {
    static double calculateProfit(List<Candle> candles, int fast, int slow) {
        if (candles == null || candles.size() < 5) return 0.0;
        double balance = 1000.0, quantity = 0, buyPrice = 0, fee = 0.001;

        for (int i = slow; i < candles.size(); i++) {
            double currentPrice = candles.get(i).close;
            double sumFast = 0, sumSlow = 0;
            for (int j = i - fast; j < i; j++) sumFast += candles.get(j).close;
            for (int j = i - slow; j < i; j++) sumSlow += candles.get(j).close;
            
            double fastMA = sumFast / fast;
            double slowMA = sumSlow / slow;

            if (quantity == 0 && fastMA > slowMA) {
                quantity = (balance * (1 - fee)) / currentPrice;
                buyPrice = currentPrice;
                balance = 0;
            } else if (quantity > 0 && (fastMA < slowMA || currentPrice < buyPrice * 0.98)) {
                balance = (quantity * currentPrice) * (1 - fee);
                quantity = 0;
            }
        }
        if (quantity > 0) balance = (quantity * candles.get(candles.size() - 1).close) * (1 - fee);
        return balance - 1000.0;
    }
}

// ==========================================
// ۳. شکارچی لیکوئیدیشن (Hawkes + Microprice)
// ==========================================
class LiquidationHunter {
    static class Result {
        final double totalPnl;
        final int trades;
        final double winRate;
        final double maxDrawdown;
        final int liquidationEvents;
        final String lastSignal;

        Result(double totalPnl, int trades, double winRate, double maxDrawdown,
               int liquidationEvents, String lastSignal) {
            this.totalPnl = totalPnl;
            this.trades = trades;
            this.winRate = winRate;
            this.maxDrawdown = maxDrawdown;
            this.liquidationEvents = liquidationEvents;
            this.lastSignal = lastSignal;
        }
    }

    private final Random random;

    LiquidationHunter(long seed) {
        this.random = new Random(seed);
    }

    Result run(int steps) {
        double price = 65000.0;
        double balance = 1000.0;
        double peakBalance = balance;
        double maxDrawdown = 0.0;
        double totalPnl = 0.0;
        int trades = 0;
        int wins = 0;
        int liquidationEvents = 0;

        double excitation = 0.0;
        final double mu = 0.02;
        final double alpha = 0.35;
        final double beta = 0.15;
        final double feeRate = 0.0004;
        final double riskBuffer = 0.0002;
        final double notional = 1000.0;
        final int holdingPeriod = 3;

        boolean inPosition = false;
        int positionDirection = 0;
        double entryPrice = 0.0;
        int entryStep = 0;
        int cascadeDirection = 0;
        int cascadeSteps = 0;
        String lastSignal = "HOLD";

        for (int step = 0; step < steps; step++) {
            double intensity = Math.min(0.6, mu + excitation);
            boolean liquidation = random.nextDouble() < intensity;

            if (liquidation) {
                liquidationEvents++;
                excitation += alpha;
                int side = random.nextBoolean() ? 1 : -1;
                cascadeDirection = side;
                cascadeSteps = 5;
                double move = 0.0015 + random.nextDouble() * 0.005;
                price *= (1.0 + side * move);
            } else {
                price *= (1.0 + (random.nextDouble() - 0.5) * 0.0004);
            }
            excitation *= (1.0 - beta);

            if (cascadeSteps > 0) {
                price *= (1.0 + cascadeDirection * 0.0008);
                cascadeSteps--;
            }

            double spread = price * (0.0002 + random.nextDouble() * 0.0004);
            double bid = price - spread / 2.0;
            double ask = price + spread / 2.0;
            double bidSize = 1.0 + random.nextDouble() * 10.0;
            double askSize = 1.0 + random.nextDouble() * 10.0;
            double microprice = (bid * askSize + ask * bidSize) / (bidSize + askSize);
            double imbalance = (bidSize - askSize) / (bidSize + askSize);
            double expectedMove = Math.abs(microprice - price) + Math.abs(imbalance) * price * 0.0012;
            double cost = price * (2.0 * feeRate + riskBuffer);

            if (!inPosition && expectedMove > cost) {
                positionDirection = cascadeSteps > 0 ? cascadeDirection : (microprice >= price ? 1 : -1);
                entryPrice = price;
                entryStep = step;
                inPosition = true;
                lastSignal = positionDirection > 0 ? "BUY" : "SELL";
            }

            if (inPosition && step - entryStep >= holdingPeriod) {
                double pnl = positionDirection * (price - entryPrice) / entryPrice * notional
                        - 2.0 * feeRate * notional;
                totalPnl += pnl;
                balance += pnl;
                trades++;
                if (pnl > 0) wins++;
                peakBalance = Math.max(peakBalance, balance);
                maxDrawdown = Math.max(maxDrawdown, peakBalance - balance);
                inPosition = false;
            }
        }

        if (inPosition) {
            double pnl = positionDirection * (price - entryPrice) / entryPrice * notional
                    - 2.0 * feeRate * notional;
            totalPnl += pnl;
            balance += pnl;
            trades++;
            if (pnl > 0) wins++;
            peakBalance = Math.max(peakBalance, balance);
            maxDrawdown = Math.max(maxDrawdown, peakBalance - balance);
        }

        double winRate = trades == 0 ? 0.0 : (wins * 100.0 / trades);
        return new Result(totalPnl, trades, winRate, maxDrawdown, liquidationEvents, lastSignal);
    }
}

// ==========================================
// ۳. کلاس اصلی (v36.0 - Ultimate Edition)
// ==========================================
public class Main {
    static double simulatedPrice = 65000.0;
    static final String HISTORY_FILE = "live_history.csv";
    private static final List<String> strategyHistory = new ArrayList<>();
    private static final DateTimeFormatter HISTORY_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=================================================");
        System.out.println("🌟 Global Super Trader v36.0 (Ultimate) 🌟");
        System.out.println("=================================================");
        System.out.println("⚠️ RISK WARNING: Only trade what you can afford to lose.");

        while (running) {
            System.out.println("\n1. 📈 Get Live Price (CoinGecko) & Save");
            System.out.println("2. 🧪 Run Backtest on History");
            System.out.println("3. 🧬 Genetic Optimizer on Live Data");
            System.out.println("4. 🌌 Quantum Multiverse Simulator");
            System.out.println("5. 🔮 Quantum Oracle (Future Prediction)");
            System.out.println("6. 🛡️ Ethical Commitment & Charity");
            System.out.println("7. ⚡ Liquidation Hunter (Simulated)");
            System.out.println("8. 🧠 Strategy Analyzer (Reverse Engineering)");
            System.out.println("9. Exit");
            System.out.print("Choice: ");

            try {
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1": fetchAndSaveLivePrice(); break;
                    case "2": runBacktestOnHistory(); break;
                    case "3": runGeneticOptimizerOnHistory(); break;
                    case "4": runMultiverseSimulator(); break;
                    case "5": runQuantumOracle(); break;
                    case "6": showGlobalImpact(); break;
                    case "7": runLiquidationHunter(); break;
                    case "8": runStrategyAnalyzer(scanner); break;
                    case "9":
                        System.out.println("Exiting... May your journey be filled with wisdom and blessings. 👋");
                        running = false;
                        break;
                    default: System.out.println("❌ Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("❌ An unexpected error occurred.");
            }
        }
        scanner.close();
    }

    // ==========================================
    // دریافت قیمت از CoinGecko
    // ==========================================
    private static void fetchAndSaveLivePrice() {
        System.out.println("\n📡 Connecting to CoinGecko API...");
        double finalPrice = 0.0;
        String status = "";

        try {
            URL url = new URL("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin&vs_currencies=usd");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) response.append(inputLine);
                in.close();

                String json = response.toString();
                String priceStr = json.split("\"usd\":")[1].replace("}", "").replace("}", "").trim();
                finalPrice = Double.parseDouble(priceStr);
                status = "ONLINE";
                simulatedPrice = finalPrice;
            } else {
                finalPrice = fallbackToSimulation();
                status = "SIMULATION";
            }
        } catch (Exception e) {
            finalPrice = fallbackToSimulation();
            status = "SIMULATION";
        }

        System.out.printf("\n💰 [%s] BTC/USDT: $%.2f\n", status, finalPrice);
        saveToHistory(finalPrice, status);
    }

    private static double fallbackToSimulation() {
        System.out.println("⚠️ Network unavailable. Switching to Simulation Mode...");
        Random rand = new Random();
        for (int i = 0; i < 2; i++) {
            simulatedPrice += (rand.nextDouble() - 0.5) * 100;
            try { Thread.sleep(500); } catch (InterruptedException ex) {}
        }
        return simulatedPrice;
    }

    private static void saveToHistory(double price, String status) {
        try (FileWriter writer = new FileWriter(HISTORY_FILE, true)) {
            writer.write(java.time.LocalDateTime.now().toString() + "," + String.format("%.2f", price) + "," + status + "\n");
            System.out.println("💾 Data saved to " + HISTORY_FILE);
        } catch (IOException e) { System.out.println("❌ Error saving."); }
    }

    private static void runBacktestOnHistory() {
        System.out.println("\n🧪 RUNNING BACKTEST ON LIVE HISTORY...");
        List<Candle> candles = loadHistoryData();
        if (candles.size() < 5) { System.out.println("❌ Not enough data."); return; }
        
        double profit = BacktestEngine.calculateProfit(candles, 3, 5);
        System.out.println("📊 Result (Fast:3, Slow:5): " + (profit >= 0 ? "+$" : "-$") + String.format("%.2f", Math.abs(profit)));
    }

    private static void runGeneticOptimizerOnHistory() {
        System.out.println("\n🧬 AI TESTING 10,000 STRATEGIES ON LIVE DATA...");
        List<Candle> candles = loadHistoryData();
        if (candles.size() < 10) { System.out.println("❌ Need at least 10 data points."); return; }

        Random rand = new Random();
        double maxProfit = -9999;
        int bestFast = 0, bestSlow = 0;

        for (int i = 0; i < 10000; i++) {
            int fast = rand.nextInt(5) + 2;
            int slow = rand.nextInt(10) + 7;
            double profit = BacktestEngine.calculateProfit(candles, fast, slow);
            if (profit > maxProfit) {
                maxProfit = profit; bestFast = fast; bestSlow = slow;
            }
        }
        System.out.println("🏆 BEST STRATEGY: Fast " + bestFast + " | Slow " + bestSlow);
        System.out.printf("💰 Max Profit: $%.2f\n", maxProfit);
    }

    private static void runMultiverseSimulator() {
        System.out.println("\n🌌 QUANTUM MULTIVERSE SIMULATOR");
        Random rand = new Random();
        for (int i = 1; i <= 3; i++) {
            System.out.printf("🌍 Universe %d: Profit $%.2f\n", i, (rand.nextDouble() * 200) - 50);
        }
    }

    private static void runQuantumOracle() {
        System.out.println("\n🔮 QUANTUM ORACLE");
        Random rand = new Random();
        double change = (rand.nextDouble() * 6) - 3;
        System.out.printf("📈 Predicted Change: %.2f%%\n", change);
        System.out.println(change > 0 ? "🟢 BULLISH" : "🔴 BEARISH");
    }

    private static void runLiquidationHunter() {
        System.out.println("\n⚡ LIQUIDATION HUNTER (SIMULATED)");
        System.out.println("Hawkes process + microprice signals. No real orders.");
        LiquidationHunter.Result result = new LiquidationHunter(1L).run(500);
        System.out.printf("📊 Trades: %d | Win rate: %.1f%% | P&L: $%.2f%n",
                result.trades, result.winRate, result.totalPnl);
        System.out.printf("📉 Max drawdown: $%.2f | Liquidation events: %d | Last signal: %s%n",
                result.maxDrawdown, result.liquidationEvents, result.lastSignal);
        System.out.println("Simulation only — not financial advice.");
    }

    private static void runStrategyAnalyzer(Scanner scanner) {
        System.out.println("\n🧠 STRATEGY ANALYZER (REVERSE ENGINEERING)");
        System.out.print("Enter your strategy description: ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty()) {
            System.out.println("❌ Please enter a strategy description.");
            return;
        }

        String lower = description.toLowerCase();
        String strategyName;
        String javaCode;
        int confidence;

        if (lower.contains("rsi") || lower.contains("oversold") || lower.contains("overbought")) {
            strategyName = "RSI Reversal";
            javaCode = "if (rsi(14) < 30) { buy(); } else if (rsi(14) > 70) { sell(); }";
            confidence = 88;
        } else if (lower.contains("macd") || lower.contains("signal line")) {
            strategyName = "MACD Crossover";
            javaCode = "if (macdLine > signalLine) { buy(); }";
            confidence = 85;
        } else if (lower.contains("breakout") || lower.contains("breaks")
                || lower.contains("resistance") || lower.contains("support")) {
            strategyName = "Breakout Strategy";
            javaCode = "if (price > resistance && volume > avgVol * 1.5) { buy(); }";
            confidence = 90;
        } else if (lower.contains("grid") || lower.contains("buy orders") || lower.contains("sell orders")) {
            strategyName = "Grid Trading";
            javaCode = "for (int i = 0; i < 10; i++) { placeOrder(price * (1 - 0.01 * i), BUY); }";
            confidence = 95;
        } else if (lower.contains("liquidation")) {
            strategyName = "Liquidation Hunt";
            javaCode = "if (liquidations > 5000000) { executeContrarian(); }";
            confidence = 89;
        } else if (lower.contains("sma") || lower.contains("moving average") || lower.contains("crosses")) {
            strategyName = "Moving Average Crossover";
            javaCode = "if (fastMA > slowMA) { buy(); } else { sell(); }";
            confidence = 92;
        } else {
            strategyName = "Unknown";
            javaCode = null;
            confidence = 0;
        }

        List<String> numbers = new ArrayList<>();
        Matcher matcher = Pattern.compile("\\d+(?:\\.\\d+)?").matcher(description);
        while (matcher.find()) {
            if (!numbers.contains(matcher.group())) {
                numbers.add(matcher.group());
            }
        }

        if (javaCode == null) {
            System.out.println("\nWARNING: Could not identify a specific strategy pattern. Try mentioning SMA, RSI, MACD, breakout, grid, or liquidation.");
        } else {
            System.out.println("\n✅ Analysis complete!");
            System.out.println("Extracted Logic: " + strategyName + ".");
            System.out.println("Generated Java Code: " + javaCode);
            System.out.println("Confidence: " + confidence + "%");
        }
        System.out.println("Detected Parameters: " + (numbers.isEmpty() ? "none" : String.join(", ", numbers)));

        String historyEntry = strategyName + " - " + LocalDateTime.now().format(HISTORY_TIME_FORMAT);
        strategyHistory.removeIf(entry -> entry.startsWith(strategyName + " - "));
        strategyHistory.add(0, historyEntry);
        if (strategyHistory.size() > 3) {
            strategyHistory.subList(3, strategyHistory.size()).clear();
        }
        printRecentAnalyses(3);
    }

    private static void printRecentAnalyses(int limit) {
        System.out.println("\n🕘 Recent Analyses (most recent first):");
        if (strategyHistory.isEmpty()) {
            System.out.println("   (none yet)");
            return;
        }
        int count = Math.min(limit, strategyHistory.size());
        for (int i = 0; i < count; i++) {
            System.out.println("   " + (i + 1) + ". " + strategyHistory.get(i));
        }
    }

    private static void showGlobalImpact() {
        System.out.println("\n🌍 GLOBAL IMPACT DASHBOARD");
        System.out.println("=================================================");
        System.out.println("Your trading supports free financial education for youth.");
        System.out.println("❤️ 'True wealth is what we give back.'");
    }

    private static List<Candle> loadHistoryData() {
        List<Candle> candles = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(HISTORY_FILE))) {
            String line; boolean isFirst = true;
            while ((line = br.readLine()) != null) {
                if (isFirst) { isFirst = false; continue; }
                String[] parts = line.split(",");
                if (parts.length >= 2) candles.add(new Candle(Double.parseDouble(parts[1])));
            }
        } catch (Exception e) { }
        return candles;
    }
}
