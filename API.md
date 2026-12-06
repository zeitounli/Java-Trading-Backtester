# Java Trading Backtester - API Documentation

This document describes the core components and how to use the backtesting engine in your own Java projects.

## 1. The `Candle` Class

The `Candle` class represents a single price point in time.

### Constructor
```java
public Candle(long timestamp, double close)
