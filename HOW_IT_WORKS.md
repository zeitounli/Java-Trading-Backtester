# 🧠 How It Works (نحوه کار ربات)

This document explains the step-by-step process of the Java Trading Backtester.
*این سند فرآیند گام‌به‌گام موتور بک‌تست جاوا را توضیح می‌دهد.*

## 1. Data Loading (بارگذاری داده)
The engine reads historical price data from a CSV file (`btc_data.csv`).
*موتور داده‌های تاریخی قیمت را از فایل CSV می‌خواند.*

```text
[CSV File] ➡️ [Data Loader] ➡️ [List of Candle Objects]
