# Java Trading Backtester 📈

A simple, from-scratch backtesting engine for a moving average crossover strategy, built entirely in Java.

## 🚀 Features
- **Immutability:** Uses immutable `Candle` objects for safe data handling.
- **No Look-ahead Bias:** Decisions are made using only historical data (previous 3 candles).
- **Realistic Position Sizing:** Uses full capital to buy assets instead of a fixed unit size.
- **Open Position Handling:** Automatically closes any open position at the end of the data to reflect true portfolio value.
- **Realistic Fees:** Simulates 0.1% trading fees on buy and sell orders.

## 🛠️ How to Run
1. Clone the repository.
2. Compile the Java files: `javac Main.java`
3. Run the engine: `java Main`

## 📊 Sample Output
```text
🚀 شروع موتور بک‌تست (نسخه نهایی)...
...
⚠️ پوزیشن باز در پایان داده‌ها بسته شد. قیمت فروش: 130.0
---------------------------------
💰 سرمایه نهایی: 1203.70 دلار
📊 سود کل: 203.70 دلار