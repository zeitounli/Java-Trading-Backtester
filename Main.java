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
    static final double FEE_PERCENTAGE = 0.001; // 0.1% کارمزد

    public static void main(String[] args) {
        System.out.println("🚀 شروع موتور بک‌تست (نسخه حرفه‌ای با کارمزد)...");

        List<Candle> candles = new ArrayList<>();
        candles.add(new Candle(1, 100));
        candles.add(new Candle(2, 105));
        candles.add(new Candle(3, 110));
        candles.add(new Candle(4, 108));
        candles.add(new Candle(5, 115));
        candles.add(new Candle(6, 120));
        candles.add(new Candle(7, 112));
        candles.add(new Candle(8, 130)); 

        double balance = INITIAL_CAPITAL;
        double quantity = 0; 
        int totalTrades = 0; // تعداد کل معاملات (خرید و فروش)

        for (int i = 3; i < candles.size(); i++) {
            double sum = 0;
            for (int j = i - 3; j < i; j++) {
                sum += candles.get(j).getClose();
            }
            double avg3 = sum / 3.0;
            double currentPrice = candles.get(i).getClose();

            // --- منطق خرید ---
            if (quantity == 0 && currentPrice > avg3) {
                // محاسبه کارمزد خرید
                double fee = balance * FEE_PERCENTAGE;
                double availableCapital = balance - fee;
                
                quantity = availableCapital / currentPrice; 
                balance = 0; 
                totalTrades++;
                
                System.out.println("🟢 خرید در قیمت " + currentPrice + 
                                   " | تعداد: " + String.format("%.4f", quantity) + 
                                   " | کارمزد: " + String.format("%.2f", fee));
            } 
            // --- منطق فروش ---
            else if (quantity > 0 && currentPrice < avg3) {
                double grossValue = quantity * currentPrice;
                double fee = grossValue * FEE_PERCENTAGE;
                balance = grossValue - fee;
                totalTrades++;

                System.out.println("🔴 فروش در قیمت " + currentPrice + 
                                   " | کارمزد: " + String.format("%.2f", fee) + 
                                   " | موجودی: " + String.format("%.2f", balance));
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
            System.out.println("⚠️ بستن پوزیشن باز در پایان. کارمزد: " + String.format("%.2f", fee));
            quantity = 0;
        }

        System.out.println("---------------------------------");
        System.out.println("📊 تعداد کل معاملات: " + totalTrades);
        System.out.println("💰 سرمایه نهایی: " + String.format("%.2f", balance) + " دلار");
        
        double totalProfit = balance - INITIAL_CAPITAL;
        System.out.println("📈 سود/ضرر کل: " + String.format("%.2f", totalProfit) + " دلار");
    }
}