import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
        System.out.println("🚀 شروع موتور بک‌تست (نسخه فایل CSV)...");

        List<Candle> candles = loadCandles("btc_data.csv");

        if (candles.isEmpty()) {
            System.out.println("❌ خطا: فایل داده خالی است یا پیدا نشد.");
            return;
        }

        System.out.println("✅ تعداد کندل‌های خوانده شده: " + candles.size());
        System.out.println("---------------------------------");

        double balance = INITIAL_CAPITAL;
        double quantity = 0;
        int totalTrades = 0;

        for (int i = 3; i < candles.size(); i++) {
            double sum = 0;
            for (int j = i - 3; j < i; j++) {
                sum += candles.get(j).getClose();
            }
            double avg3 = sum / 3.0;
            double currentPrice = candles.get(i).getClose();

            // منطق خرید
            if (quantity == 0 && currentPrice > avg3) {
                double fee = balance * FEE_PERCENTAGE;
                double availableCapital = balance - fee;
                quantity = availableCapital / currentPrice;
                balance = 0;
                totalTrades++;
                System.out.println("🟢 خرید در قیمت " + currentPrice + " | تعداد: " + String.format("%.4f", quantity));
            }
            // منطق فروش
            else if (quantity > 0 && currentPrice < avg3) {
                double grossValue = quantity * currentPrice;
                double fee = grossValue * FEE_PERCENTAGE;
                balance = grossValue - fee;
                totalTrades++;
                System.out.println("🔴 فروش در قیمت " + currentPrice + " | موجودی: " + String.format("%.2f", balance));
                quantity = 0;
            }
        }

        // بستن پوزیشن باز در پایان
        if (quantity > 0) {
            double lastPrice = candles.get(candles.size() - 1).getClose();
            double grossValue = quantity * lastPrice;
            double fee = grossValue * FEE_PERCENTAGE;
            balance = grossValue - fee;
            totalTrades++;
            System.out.println("⚠️ بستن پوزیشن باز در پایان. قیمت فروش: " + lastPrice);
            quantity = 0;
        }

        System.out.println("---------------------------------");
        System.out.println("📊 تعداد کل معاملات: " + totalTrades);
        System.out.println("💰 سرمایه نهایی: " + String.format("%.2f", balance) + " دلار");
        
        double totalProfit = balance - INITIAL_CAPITAL;
        System.out.println("📈 سود/ضرر کل: " + String.format("%.2f", totalProfit) + " دلار");
    }

    // متد جدید برای خواندن فایل CSV
    private static List<Candle> loadCandles(String filePath) {
        List<Candle> candles = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] values = line.split(",");
                if (values.length >= 5) {
                    long timestamp = Long.parseLong(values[0].trim());
                    double close = Double.parseDouble(values[4].trim());
                    candles.add(new Candle(timestamp, close));
                }
            }
        } catch (IOException e) {
            System.err.println("خطا در خواندن فایل: " + e.getMessage());
        }
        return candles;
    }
}
