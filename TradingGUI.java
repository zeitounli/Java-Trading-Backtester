import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TradingGUI extends JFrame {
    private JTextArea outputArea;
    private JButton loadButton;

    public TradingGUI() {
        setTitle("Java Trading Backtester v2.0");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // دکمه برای بارگذاری فایل
        loadButton = new JButton("Load CSV & Run Backtest");
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                runBacktest();
            }
        });

        // ناحیه نمایش خروجی
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(outputArea);

        // اضافه کردن به پنجره
        add(loadButton, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void runBacktest() {
        outputArea.setText(""); // پاک کردن خروجی قبلی
        outputArea.append("🚀 Starting Backtest...\n");
        outputArea.append("--------------------------------------------------\n");

        // برای سادگی، فایل btc_data.csv رو از همون پوشه می‌خونیم
        List<Candle> candles = loadCandles("btc_data.csv");

        if (candles.isEmpty()) {
            outputArea.append("❌ Error: Data file empty or not found.\n");
            return;
        }

        outputArea.append("✅ Loaded " + candles.size() + " candles.\n");

        double balance = 1000.0;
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

            if (quantity == 0 && fastMA > slowMA) {
                double fee = balance * 0.001;
                double availableCapital = balance - fee;
                quantity = availableCapital / currentPrice;
                balance = 0;
                totalTrades++;
                outputArea.append("🟢 BUY at " + currentPrice + "\n");
            } else if (quantity > 0 && fastMA < slowMA) {
                double grossValue = quantity * currentPrice;
                double fee = grossValue * 0.001;
                balance = grossValue - fee;
                totalTrades++;
                outputArea.append("🔴 SELL at " + currentPrice + " | Balance: " + String.format("%.2f", balance) + "\n");
                quantity = 0;
            }
        }

        if (quantity > 0) {
            double lastPrice = candles.get(candles.size() - 1).getClose();
            double grossValue = quantity * lastPrice;
            double fee = grossValue * 0.001;
            balance = grossValue - fee;
            totalTrades++;
            outputArea.append("⚠️ Closed open position at " + lastPrice + "\n");
        }

        outputArea.append("--------------------------------------------------\n");
        outputArea.append("📊 Total Trades: " + totalTrades + "\n");
        outputArea.append("💰 Final Balance: " + String.format("%.2f", balance) + " USD\n");
        outputArea.append("📈 Total Profit: " + String.format("%.2f", (balance - 1000.0)) + " USD\n");
    }

    // منطق خواندن فایل CSV (کپی شده از Main.java)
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TradingGUI().setVisible(true);
        });
    }
}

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
