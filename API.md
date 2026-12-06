# Java Trading Backtester - API Documentation (مستندات API)

This document describes the core components and how to use the backtesting engine in your own Java projects.
*این سند اجزای اصلی و نحوه استفاده از موتور بک‌تست را در پروژه‌های جاوا توضیح می‌دهد.*

## 1. The `Candle` Class (کلاس کندل)

The `Candle` class represents a single price point in time.
*کلاس `Candle` یک نقطه قیمتی در زمان را نشان می‌دهد.*

### Constructor (سازنده)
```java
public Candle(long timestamp, double close)
