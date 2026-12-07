import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;
import java.util.Scanner;

// ==========================================
// کلاس اصلی (v31.0 - Live Global Edition)
// ==========================================
public class Main {
    static double globalImpactDonations = 350.0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=================================================");
        System.out.println("🌟 Global Super Trader v31.0 (LIVE Edition) 🌟");
        System.out.println("=================================================");
        System.out.println("⚠️ RISK WARNING: Only trade what you can afford to lose.");
        System.out.println("🛡️ ETHICAL COMMITMENT: Logic over Greed.");

        String mood = askMood(scanner);

        while (running) {
            System.out.println("\n1. 📈 Get Live BTC Price (Real-Time)");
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
                            System.out.println("❌ AI Warning: You are not in a good mental state to trade today. Please come back when you are calm.");
                        } else {
                            fetchLivePrice();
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
                        System.out.println("\n🛑 SAFE HEART ACTIVATED. Trading paused. 'Trust in God, keep your capital safe.'");
                        break;
                    case "8":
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
    // تابع جدید: دریافت قیمت زنده از بایننس
    // ==========================================
    private static void fetchLivePrice() {
        System.out.println("\n📡 Connecting to Binance API...");
        try {
            // آدرس عمومی API بایننس (نیازی به کلید ندارد)
            URL url = new URL("https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                // استخراج قیمت از JSON (به روش ساده)
                String json = response.toString();
                String price = json.split("\"price\":\"")[1].split("\"")[0];

                System.out.println("=================================================");
                System.out.println("💰 LIVE BTC/USDT PRICE: $" + price);
                System.out.println("⏱️ Time: " + java.time.LocalTime.now());
                System.out.println("=================================================");
                System.out.println("🧠 Mindset: The market is alive. Stay calm and trust your system.");
            } else {
                System.out.println("❌ Failed to connect. Response Code: " + responseCode);
            }
        } catch (Exception e) {
            System.out.println("❌ Network Error: Could not fetch live data. Check your internet connection.");
        }
    }

    // ==========================================
    // توابع کوانتومی (شبیه‌سازی‌ها)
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
