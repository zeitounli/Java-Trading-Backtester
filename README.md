# Java Trading Backtester 📈

A from-scratch Java backtesting engine for a Moving Average Crossover strategy, featuring realistic position sizing, fees, and CSV data loading.

## 🚀 Features
- **CSV Data Loader:** Reads historical price data from a `btc_data.csv` file.
- **Moving Average Crossover:** Implements a classic trading strategy using Fast (3-period) and Slow (5-period) moving averages.
- **Realistic Position Sizing:** Uses full capital to buy assets instead of a fixed unit size.
- **Realistic Fees:** Simulates 0.1% trading fees on buy and sell orders.
- **Open Position Handling:** Automatically closes any open position at the end of the data.

## 🛠️ How to Run
1. Clone the repository.
2. Compile the Java files: `javac Main.java`
3. Run the engine: `java Main`

## 📊 Sample Output
```text
🚀 شروع موتور بک‌تست (استراتژی تقاطع میانگین‌ها)...
✅ تعداد کندل‌های خوانده شده: 8
---------------------------------
🟢 سیگنال خرید (FastMA > SlowMA) | قیمت: 28900.0
🔴 سیگنال فروش (FastMA < SlowMA) | قیمت: 29200.0 | موجودی: 1008.36
---------------------------------
📊 تعداد کل معاملات: 2
💰 سرمایه نهایی: 1008.36 دلار
📈 سود/ضرر کل: 8.36 دلار
