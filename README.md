# Java Trading Backtester 📈

A from-scratch Java backtesting engine for Multiple Strategies (Moving Average Crossover & RSI), featuring realistic position sizing, fees, and CSV data loading.
*یک موتور بک‌تست جاوا از صفر برای چند استراتژی (تقاطع میانگین‌های متحرک و RSI)، با قابلیت مدیریت حجم معامله، کارمزد و بارگذاری داده از فایل CSV.*

> 🧠 **New to the project?** [Click here to see how it works step-by-step!](HOW_IT_WORKS.md)
> *تازه وارد هستید؟ [اینجا کلیک کنید تا قدم‌به‌قدم نحوه کار را ببینید!](HOW_IT_WORKS.md)*

> 🌐 **Want to see it in action?** Check out the [Live Dashboard](https://zeitounli.github.io/Java-Trading-Backtester/index.html) or visit the [Landing Page](https://zeitounli.github.io/Java-Trading-Backtester/landing.html)!
> *می‌خواهید آن را در عمل ببینید؟ [داشبورد زنده](https://zeitounli.github.io/Java-Trading-Backtester/index.html) را ببینید یا به [صفحه فرود](https://zeitounli.github.io/Java-Trading-Backtester/landing.html) سر بزنید!*

## 🚀 Features (ویژگی‌ها)
- **CSV Data Loader:** Reads historical price data from a `btc_data.csv` file.
  *بارگذاری داده CSV: داده‌های تاریخی قیمت را از فایل `btc_data.csv` می‌خواند.*
- **Moving Average Crossover:** Implements a classic trading strategy using Fast (3-period) and Slow (5-period) moving averages.
  *تقاطع میانگین‌های متحرک: یک استراتژی کلاسیک معاملاتی با استفاده از میانگین سریع (۳ دوره) و کند (۵ دوره) پیاده‌سازی می‌کند.*
- **Simple RSI Strategy:** Implements an RSI strategy to identify oversold/overbought conditions.
  *استراتژی RSI ساده: یک استراتژی RSI برای شناسایی شرایط اشباع فروش/خرید پیاده‌سازی می‌کند.*
- **Realistic Position Sizing:** Uses full capital to buy assets instead of a fixed unit size.
  *مدیریت واقعی حجم: از کل سرمایه برای خرید دارایی استفاده می‌کند.*
- **Realistic Fees:** Simulates 0.1% trading fees on buy and sell orders.
  *کارمزد واقعی: ۰.۱٪ کارمزد معاملاتی را روی سفارش‌های خرید و فروش شبیه‌سازی می‌کند.*
- **Open Position Handling:** Automatically closes any open position at the end of the data.
  *مدیریت پوزیشن باز: هر پوزیشن بازی را در پایان داده‌ها به طور خودکار می‌بندد.*
- **Sentiment Analysis (v3.0):** The bot reads news headlines. It only buys if the technical signal is present AND the market sentiment is positive.
  *تحلیل احساسات (نسخه ۳.۰): ربات عناوین خبری را می‌خواند. فقط زمانی می‌خرد که سیگنال تکنیکال وجود داشته باشد و احساسات بازار مثبت باشد.*
- **Price Forecasting (v3.1):** Uses a 5-period moving average to predict the next likely price movement.
  *پیش‌بینی قیمت (نسخه ۳.۱): از میانگین متحرک ۵ دوره‌ای برای پیش‌بینی حرکت قیمتی بعدی استفاده می‌کند.*
- **Smart Stop-Loss (v4.0):** Automatically sells an asset if the price drops by 5% from the buy price to protect capital.
  *حد ضرر هوشمند (نسخه ۴.۰): اگر قیمت ۵٪ از قیمت خرید کاهش یابد، دارایی را به طور خودکار می‌فروشد تا از سرمایه محافظت کند.*
- **Trade Logging (v4.5):** Automatically saves every buy, sell, and stop-loss decision into a `trade_log.txt` file for later analysis.
  *ثبت لاگ معاملات (نسخه ۴.۵): به طور خودکار هر تصمیم خرید، فروش و حد ضرر را در یک فایل `trade_log.txt` برای تحلیل‌های بعدی ذخیره می‌کند.*
- **Multiple Strategies (v5.0):** Choose between Moving Average Crossover and Simple RSI strategies.
  *چند استراتژی (نسخه ۵.۰): انتخاب بین استراتژی تقاطع میانگین‌ها و RSI ساده.*
- **HTML Report Generation (v6.0):** Automatically generates a `report.html` file with a visual summary of the backtest results.
  *تولید گزارش HTML (نسخه ۶.۰): به طور خودکار یک فایل `report.html` با خلاصه تصویری از نتایج بک‌تست تولید می‌کند.*
- **Professional Landing Page:** A sleek, modern landing page to present the project and attract investors.
  *صفحه فرود حرفه‌ای: یک صفحه فرود مدرن و شیک برای معرفی پروژه و جذب سرمایه‌گذار.*
- **Liquidation Hunter (v37.0):** Simulates Hawkes-process liquidation cascades and microprice signals on the AI & Live dashboard.
  *شکارچی لیکوئیدیشن (نسخه ۳۷.۰): شبیه‌سازی آبشارهای لیکوئیدیشن با فرایند هاوکس و سیگنال‌های Microprice در داشبورد AI & Live.*

## 🛠️ How to Run (نحوه اجرا)

### Using Command Line (Simple) - استفاده از خط فرمان (ساده)
1. Clone the repository. *(مخزن را کلون کنید)*
2. Compile the Java files: `javac Main.java` *(فایل‌های جاوا را کامپایل کنید)*
3. Run the engine: `java Main` *(موتور را اجرا کنید)*

### Using Maven (Professional) - استفاده از Maven (حرفه‌ای)
1. Clone the repository. *(مخزن را کلون کنید)*
2. Build the project: `mvn clean package` *(پروژه را بسازید)*
3. Run the generated JAR: `java -cp target/java-trading-backtester-2.1.0.jar Main` *(فایل JAR تولید شده را اجرا کنید)*

## 📚 Documentation (مستندات)
For detailed API documentation (bilingual: English/Farsi), including class descriptions and method signatures, please see the [API.md](API.md) file.
*برای مشاهده مستندات کامل API (دوزبانه: انگلیسی/فارسی)، شامل توضیحات کلاس‌ها و امضای متدها، لطفاً فایل [API.md](API.md) را ببینید.*

## 📊 Live Dashboard (داشبورد زنده)
View the live comparison of different trading strategies on our web dashboard:
*مشاهده مقایسه زنده استراتژی‌های مختلف معاملاتی در داشبورد وب ما:*

🔗 **[View Live Dashboard](https://zeitounli.github.io/Java-Trading-Backtester/index.html)**
🔗 **[View Landing Page](https://zeitounli.github.io/Java-Trading-Backtester/landing.html)**

## 📰 Latest from the Academy (آخرین مقاله)
Read how the Liquidation Hunter uses Hawkes processes and microprice signals to study forced-selling cascades:
*مقاله جدید درباره شکار لیکوئیدیشن با فرایند هاوکس و Microprice:*

🔗 **[Hunting Liquidations with Earthquake Mathematics](https://zeitounli.github.io/Java-Trading-Backtester/blog.html#liquidation-hunter)**

## 📊 Sample Output (خروجی نمونه)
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
