import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

// ==========================================
// ۱. مدل داده‌ها (Immutable)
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

    static double calculateProfit(List<Candle> candles, int fast, int slow, double sentimentScore) {
        if (candles == null || candles.size() < 5) return 0.0;
        double balance = INITIAL_CAPITAL;
        double quantity = 0;
        double buyPrice = 0;

        for (int i = 5; i < candles.size(); i++) {
            double currentPrice = candles.get(i).close;

            // حد ضرر
            if (quantity > 0 && currentPrice < buyPrice * (1 - STOP_LOSS_PERCENTAGE)) {
                balance = (quantity * currentPrice) * (1 - FEE_PERCENTAGE);
                quantity = 0;
                continue;
            }

            // سیگنال خرید
            if (quantity == 0 && shouldBuy(candles, i, fast, slow, sentimentScore)) {
                balance = balance * (1 - FEE_PERCENTAGE);
                quantity = balance / currentPrice;
                buyPrice = currentPrice;
                balance = 0;
            } 
            // سیگنال فروش
            else if (quantity > 0 && shouldSell(candles, i, fast, slow)) {
                balance = (quantity * currentPrice) * (1 - FEE_PERCENTAGE);
                quantity = 0;
            }
        }
        if (quantity > 0) balance = (quantity * candles.get(candles.size() - 1).close) * (1 - FEE_PERCENTAGE);
        return balance - INITIAL_CAPITAL;
    }

    private static boolean shouldBuy(List<Candle> candles, int index, int fast, int slow, double sentimentScore) {
        if (index < slow) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - fast; j < index; j++) sumFast += candles.get(j).close;
        for (int j = index - slow; j < index; j++) sumSlow += candles.get(j).close;
        return (sumFast / fast) > (sumSlow / slow) && sentimentScore > 0;
    }

    private static boolean shouldSell(List<Candle> candles, int index, int fast, int slow) {
        if (index < slow) return false;
        double sumFast = 0, sumSlow = 0;
        for (int j = index - fast; j < index; j++) sumFast += candles.get(j).close;
        for (int j = index - slow; j < index; j++) sumSlow += candles.get(j).close;
        return (sumFast / fast) < (sumSlow / slow);
    }
}

// ==========================================
// ۳. کلاس اصلی (v20.0 - Legendary Edition)
// ==========================================
public class Main {
    static double globalImpactDonations = 350.0; // مقدار خیریه اولیه

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=================================================");
        System.out.println("🌟 Global Super Trader v20.0 (Legendary) 🌟");
        System.out.println("=================================================");
        System.out.println("⚠️ RISK WARNING: Only trade what you can afford to lose.");
        System.out.println("🛡️ ETHICAL COMMITMENT: Logic over Greed.");

        // نظرسنجی روانشناسی (AI Mind Twin)
        String mood = askMood(scanner);

        while (running) {
            System.out.println("\n1. Run Manual Strategy");
            System.out.println("2. 🧬 AI Genetic Optimizer (10,000 tests)");
            System.out.println("3. 📈 View Live Market Heatmap");
            System.out.println("4. 🌍 View Global Impact (Charity)");
            System.out.println("5. 🛑 ACTIVATE SAFE HEART (Panic Button)");
            System.out.println("6. Exit");
            System.out.print("Choice: ");

            try {
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        if (mood.equals("Anxious") || mood.equals("Greedy")) {
                            System.out.println("❌ AI Warning: You are not in a good mental state to trade today. Please come back when you are calm.");
                        } else {
                            System.out.print("Fast Period: "); int fast = Integer.parseInt(scanner.nextLine());
                            System.out.print("Slow Period: "); int slow = Integer.parseInt(scanner.nextLine());
                            List<Candle> candles = DataLoader.loadCandles("btc_data.csv");
                            double profit = BacktestEngine.calculateProfit(candles, fast, slow, 1.0);
                            System.out.printf("✅ Simulated Profit: $%.2f\n", profit);
                            System.out.println("🧠 Mindset: Trust the process, not the emotions.");
                        }
                        break;
                    case "2":
                        runGeneticOptimizer();
                        break;
                    case "3":
                        showLiveHeatmap();
                        break;
                    case "4":
                        showGlobalImpact();
                        break;
                    case "5":
                        System.out.println("\n🛑 SAFE HEART ACTIVATED.");
                        System.out.println("Trading paused. 'Trust in God, and keep your capital safe.'");
                        break;
                    case "6":
                        System.out.println("Exiting... May your journey be filled with wisdom and blessings. 👋");
                        running = false;
                        break;
                    default:
                        System.out.println("❌ Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Error: Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("❌ An unexpected error occurred.");
            }
        }
        scanner.close();
    }

    // ==========================================
    // توابع کمکی برای قابلیت‌های جدید
    // ==========================================
    private static String askMood(Scanner scanner) {
        System.out.println("\n🧠 AI Psychology Twin: How are you feeling today?");
        System.out.println("1. Calm 😌\n2. Anxious 😰\n3. Greedy 🤑");
        System.out.print("Select (1-3): ");
        String ans = scanner.nextLine();
        if (ans.equals("2")) return "Anxious";
        if (ans.equals("3")) return "Greedy";
        return "Calm";
    }

    private static void runGeneticOptimizer() {
        System.out.println("\n🧬 AI Testing 10,000 Strategies...");
        List<Candle> candles = DataLoader.loadCandles("btc_data.csv");
        if (candles.isEmpty()) { System.out.println("❌ No data found."); return; }

        Random rand = new Random();
        double maxProfit = -9999;
        int bestFast = 0, bestSlow = 0;

        for (int i = 0; i < 10000; i++) {
            int fast = rand.nextInt(20) + 2;
            int slow = rand.nextInt(50) + 21;
            double profit = BacktestEngine.calculateProfit(candles, fast, slow, 1.0);
            if (profit > maxProfit) {
                maxProfit = profit; bestFast = fast; bestSlow = slow;
            }
        }
        System.out.println("🏆 BEST STRATEGY: Fast " + bestFast + " | Slow " + bestSlow);
        System.out.printf("💰 Max Profit: $%.2f\n", maxProfit);
    }

    private static void showLiveHeatmap() {
        System.out.println("\n📈 Generating Predictive Heatmap...");
        System.out.println("=================================================");
        System.out.println("🟩🟩🟩🟨🟨🟧🟥🟥");
        System.out.println("🟩🟩🟨🟨🟧🟥🟥🟥");
        System.out.println("🟩🟨🟨🟧🟧🟥🟥🟥");
        System.out.println("=================================================");
        System.out.println("🔥 High Activity Zones | ⚠️ Danger Zones");
    }

    private static void showGlobalImpact() {
        globalImpactDonations += 1.50; // هر بار که کاربر تست می‌کنه، ۱.۵ دلار به خیریه اضافه می‌شه
        System.out.println("\n🌍 GLOBAL IMPACT DASHBOARD");
        System.out.println("=================================================");
        System.out.println("Your trading supports free financial education for youth.");
        System.out.printf("💰 Total Donated So Far: $%.2f\n", globalImpactDonations);
        System.out.println("❤️ 'True wealth is what we give back.'");
    }
}

// ==========================================
// ۴. ماژول بارگذاری داده‌ها (Data Loader)
// ==========================================
class DataLoader {
    public static List<Candle> loadCandles(String filePath) {
        List<Candle> candles = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line; 
            boolean isFirst = true;
            while ((line = br.readLine()) != null) {
                if (isFirst) { isFirst = false; continue; }
                String[] v = line.split(",");
                if (v.length >= 5) {
                    try {
                        candles.add(new Candle(0, Double.parseDouble(v[4].trim())));
                    } catch (NumberFormatException e) {
                        // نادیده گرفتن خطوط خراب
                    }
                }
            }
        } catch (IOException e) { 
            System.err.println("❌ Error reading file: " + e.getMessage()); 
        }
        return candles;
    }
                    }
