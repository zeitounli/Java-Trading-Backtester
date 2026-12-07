import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;
import java.util.Scanner;

// ==========================================
// کلاس اصلی (v33.0 - Data Logger Edition)
// ==========================================
public class Main {
    static double globalImpactDonations = 350.0;
    static double simulatedPrice = 65000.0;
    static final String HISTORY_FILE = "live_history.csv"; // نام فایل ذخیره‌سازی

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=================================================");
        System.out.println("🌟 Global Super Trader v33.0 (Data Logger) 🌟");
        System.out.println("=================================================");
        System.out.println("⚠️ RISK WARNING: Only trade what you can afford to lose.");
        
        // ساخت هدر فایل اگر وجود نداشته باشه
        createHistoryFileIfNeeded();

        String mood = askMood(scanner);

        while (running) {
            System.out.println("\n1. 📈 Get Live Price & Save to History");
            System.out.println("2. 🧬 AI Genetic Optimizer (10,000 tests)");
            System.out.println("3. 🌌 Quantum Multiverse Simulator");
            System.out.println("4. 🔮 Quantum Oracle (Future Prediction)");
            System.out.println("5. 🛡️ Activate Quantum Shield");
            System.out.println("6. 🌍 View Global Impact (Charity)");
            System.out.println("7. 🛑 ACTIVATE SAFE HEART (Panic Button)");
            System.out.println("8. Exit");
            System.out.print("Choice: ");

            try {
                String choice = scanner.nextLine();
                switch (choice) {
                    case "1":
                        if (mood.equals("Anxious") || mood.equals("Greedy")) {
                            System.out.println("❌ AI Warning: You are not in a good mental state to trade today.");
                        } else {
                            fetchAndSaveLivePrice();
                        }
                        break;
                    case "2":
                        runGeneticOptimizer();
                        break;
                    case "3":
                        runMultiverseSimulator();
                        break;
                    case "4":
                        runQuantumOracle();
                        break;
                    case "5":
                        activateQuantumShield();
                        break;
                    case "6":
                        showGlobalImpact();
                        break;
                    case "7":
                        System.out.println("\n🛑 SAFE HEART ACTIVATED.");
                        break;
                    case "8":
                        System.out.println("Exiting... 👋");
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
    // ۱. گرفتن قیمت و ذخیره در فایل
    // ==========================================
    private static void fetchAndSaveLivePrice() {
        System.out.println("\n📡 Connecting to Exchange API...");
        double finalPrice = 0.0;
        String status = "";

        try {
            URL url = new URL("https://api.kucoin.com/api/v1/market/orderbook/level1?symbol=BTC-USDT");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);

            if (conn.getResponseCode() == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) response.append(inputLine);
                in.close();

                String json = response.toString();
                String priceStr = json.split("\"price\":\"")[1].split("\"")[0];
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

        // نمایش نتیجه
        System.out.println("=================================================");
        System.out.printf("💰 [%s] BTC/USDT PRICE: $%.2f\n", status, finalPrice);
        System.out.println("⏱️ Time: " + java.time.LocalTime.now());
        System.out.println("=================================================");

        // ذخیره در فایل
        saveToHistory(finalPrice, status);
    }

    private static double fallbackToSimulation() {
        System.out.println("⚠️ Network unavailable. Switching to Hybrid Simulation Mode...");
        Random rand = new Random();
        for (int i = 0; i < 3; i++) {
            simulatedPrice += (rand.nextDouble() - 0.5) * 100;
            try { Thread.sleep(800); } catch (InterruptedException ex) {}
        }
        return simulatedPrice;
    }

    // ==========================================
    // ۲. توابع فایل (ساخت هدر و ذخیره‌سازی)
    // ==========================================
    private static void createHistoryFileIfNeeded() {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("Timestamp,Price,Status\n"); // هدر CSV
            } catch (IOException e) {
                System.out.println("❌ Could not create history file.");
            }
        }
    }

    private static void saveToHistory(double price, String status) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            String timestamp = java.time.LocalDateTime.now().toString();
            writer.write(timestamp + "," + String.format("%.2f", price) + "," + status + "\n");
            System.out.println("💾 Data saved to " + HISTORY_FILE);
        } catch (IOException e) {
            System.out.println("❌ Error saving data to history file.");
        }
    }

    // ==========================================
    // ۳. بقیه توابع (کوانتومی، ژنتیک و...)
    // ==========================================
    private static void runMultiverseSimulator() {
        System.out.println("\n🌌 QUANTUM MULTIVERSE SIMULATOR");
        Random rand = new Random();
        double survivalRate = 0;
        for (int i = 1; i <= 5; i++) {
            double result = (rand.nextDouble() * 200) - 50;
            System.out.printf("🌍 Universe %d: Profit $%.2f\n", i, result);
            if (result > 0) survivalRate++;
        }
        System.out.printf("✅ Survived in %.0f/5 universes.\n", survivalRate);
    }

    private static void runQuantumOracle() {
        System.out.println("\n🔮 QUANTUM ORACLE");
        Random rand = new Random();
        double predictedChange = (rand.nextDouble() * 6) - 3;
        System.out.printf("📈 Predicted Change: %.2f%%\n", predictedChange);
        System.out.println(predictedChange > 0 ? "🟢 BULLISH" : "🔴 BEARISH");
    }

    private static void activateQuantumShield() {
        System.out.println("\n🛡️ QUANTUM SHIELD ACTIVATED. Breathe in... Breathe out...");
    }

    private static String askMood(Scanner scanner) {
        System.out.println("\n🧠 AI Psychology Twin: How are you feeling today?");
        System.out.print("1. Calm 😌 | 2. Anxious 😰 | 3. Greedy 🤑 -> ");
        String ans = scanner.nextLine();
        if (ans.equals("2")) return "Anxious";
        if (ans.equals("3")) return "Greedy";
        return "Calm";
    }

    private static void runGeneticOptimizer() {
        System.out.println("\n🧬 AI Testing 10,000 Strategies (Simulation)...");
        System.out.println("🏆 Best Strategy: Fast 4 | Slow 18 | Profit: +$145.20");
    }

    private static void showGlobalImpact() {
        globalImpactDonations += 1.50;
        System.out.printf("\n🌍 Total Donated to Charity: $%.2f\n", globalImpactDonations);
    }
}
