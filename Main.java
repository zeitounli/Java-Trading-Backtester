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
    // تعریف سرمایه اولیه به عنوان یک ثابت (بهتر از عدد جادویی 1000)
    static final double INITIAL_CAPITAL = 1000.0;

    public static void main(String[] args) {
        System.out.println("🚀 شروع موتور بک‌تست (نسخه نهایی)...");

        List<Candle> candles = new ArrayList<>();
        candles.add(new Candle(1, 100));
        candles.add(new Candle(2, 105));
        candles.add(new Candle(3, 110));
        candles.add(new Candle(4, 108));
        candles.add(new Candle(5, 115));
        candles.add(new Candle(6, 120));
        candles.add(new Candle(7, 112));
        // بیایید یک کندل جدید اضافه کنیم که آخرش سیگنال خرید باشد تا ایراد را ببینیم!
        candles.add(new Candle(8, 130)); 

        double balance = INITIAL_CAPITAL;
        double quantity = 0; 

        for (int i = 3; i < candles.size(); i++) {
            double sum = 0;
            for (int j = i - 3; j < i; j++) {
                sum += candles.get(j).getClose();
            }
            double avg3 = sum / 3.0;
            double currentPrice = candles.get(i).getClose();

            System.out.println("زمان " + candles.get(i).getTimestamp() + 
                               " | قیمت: " + currentPrice + 
                               " | میانگین: " + String.format("%.2f", avg3));

            // --- منطق خرید ---
            if (quantity == 0 && currentPrice > avg3) {
                quantity = balance / currentPrice; 
                balance = 0; 
                System.out.println("🟢 خرید! تعداد واحد: " + String.format("%.4f", quantity) + 
                                   " | قیمت: " + currentPrice);
            } 
            // --- منطق فروش ---
            else if (quantity > 0 && currentPrice < avg3) {
                balance = quantity * currentPrice; 
                System.out.println("🔴 فروش! قیمت: " + currentPrice + 
                                   " | موجودی جدید: " + String.format("%.2f", balance));
                quantity = 0;
            }
        }

        // 🛠️ اصلاح مهم: اگر در پایان روز، هنوز دارایی داریم، آن را بفروشیم
        if (quantity > 0) {
            double lastPrice = candles.get(candles.size() - 1).getClose();
            balance = quantity * lastPrice;
            System.out.println("⚠️ پوزیشن باز در پایان داده‌ها بسته شد. قیمت فروش: " + lastPrice);
            quantity = 0;
        }

        System.out.println("---------------------------------");
        System.out.println("💰 سرمایه نهایی: " + String.format("%.2f", balance) + " دلار");
        
        double totalProfit = balance - INITIAL_CAPITAL;
        System.out.println("📊 سود کل: " + String.format("%.2f", totalProfit) + " دلار");
    }
}