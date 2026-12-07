<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Java Trading Backtester | Pro Dashboard</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        body { background: #0f172a; color: #e2e8f0; display: flex; justify-content: center; align-items: flex-start; min-height: 100vh; padding: 40px 20px; }
        .dashboard { background: #1e293b; border-radius: 16px; box-shadow: 0 10px 30px rgba(0,0,0,0.5); width: 100%; max-width: 900px; overflow: hidden; border: 1px solid #334155; }
        .header { background: #0ea5e9; padding: 20px; text-align: center; color: white; }
        .header h1 { font-size: 24px; margin-bottom: 5px; }
        .header p { font-size: 14px; opacity: 0.9; }
        .content { padding: 30px; }
        
        /* بخش آپلود فایل */
        .upload-section { background: #0f172a; padding: 20px; border-radius: 12px; border: 1px dashed #4facfe; text-align: center; margin-bottom: 30px; }
        .upload-section h3 { color: #4facfe; margin-bottom: 10px; font-size: 1.2rem; }
        .upload-section p { color: #888; font-size: 0.9rem; margin-bottom: 15px; }
        .upload-btn { background: #4facfe; color: #fff; padding: 10px 20px; border: none; border-radius: 8px; cursor: pointer; font-weight: bold; transition: 0.3s; }
        .upload-btn:hover { background: #00f2fe; }

        .strategies-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 20px; margin-bottom: 30px; }
        .strategy-card { background: #0f172a; padding: 20px; border-radius: 12px; border-left: 4px solid #0ea5e9; }
        .strategy-card h3 { font-size: 18px; color: #f8fafc; margin-bottom: 15px; text-align: center; }
        .stat-row { display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 14px; }
        .stat-row .value { font-weight: bold; color: #e2e8f0; }
        .profit { color: #22c55e; }
        
        /* بخش معیارهای کلیدی */
        .key-metrics-section { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 15px; margin-bottom: 30px; }
        .metric-card { background: #0f172a; padding: 15px; border-radius: 10px; text-align: center; border-top: 3px solid #0ea5e9; }
        .metric-card h4 { color: #94a3b8; font-size: 0.8rem; text-transform: uppercase; margin-bottom: 5px; }
        .metric-card .metric-value { font-size: 1.5rem; font-weight: bold; color: #38bdf8; }

        /* بخش پیش‌بینی هوشمند (جف هاوکینز) */
        .ai-forecast-section { background: #022c22; padding: 25px; border-radius: 12px; border-left: 4px solid #10b981; margin-top: 20px; margin-bottom: 20px; }
        .ai-forecast-section h3 { color: #34d399; margin-bottom: 15px; display: flex; align-items: center; gap: 10px; }
        .ai-btn { background: #10b981; color: #fff; padding: 10px 20px; border: none; border-radius: 8px; cursor: pointer; font-weight: bold; transition: 0.3s; }
        .ai-btn:hover { background: #059669; }
        .ai-result { margin-top: 15px; padding: 15px; background: #064e3b; border-radius: 8px; border: 1px dashed #10b981; color: #d1fae5; display: none; }

        .console { background: #000; color: #4ade80; padding: 20px; border-radius: 12px; font-family: 'Courier New', Courier, monospace; font-size: 14px; line-height: 1.6; white-space: pre-wrap; border: 1px solid #334155; min-height: 150px; }
        
        /* بخش روانشناسی */
        .mindset-section { background: linear-gradient(135deg, #1e1b4b 0%, #0f172a 100%); padding: 25px; border-radius: 12px; border-left: 4px solid #a855f7; margin-top: 20px; margin-bottom: 20px; }
        .mindset-section h3 { color: #a855f7; margin-bottom: 10px; display: flex; align-items: center; gap: 10px; }
        .mindset-section p { color: #cbd5e1; font-style: italic; font-size: 0.95rem; line-height: 1.5; }

        /* بخش شبیه‌سازی بحران */
        .stress-test-section { background: #1c1917; padding: 25px; border-radius: 12px; border-left: 4px solid #ef4444; margin-top: 20px; margin-bottom: 20px; }
        .stress-test-section h3 { color: #ef4444; margin-bottom: 15px; display: flex; align-items: center; gap: 10px; }
        .stress-test-controls { display: flex; gap: 15px; align-items: center; flex-wrap: wrap; margin-bottom: 15px; }
        .stress-test-controls label { color: #a8a29e; font-size: 0.9rem; }
        .stress-input { padding: 8px; border-radius: 8px; border: 1px solid #44403c; background: #292524; color: #fff; width: 80px; text-align: center; }
        .stress-btn { background: #ef4444; color: #fff; padding: 8px 15px; border: none; border-radius: 8px; cursor: pointer; font-weight: bold; transition: 0.3s; }
        .stress-btn:hover { background: #dc2626; }
        .stress-result { margin-top: 15px; padding: 15px; background: #292524; border-radius: 8px; border: 1px dashed #ef4444; color: #fca5a5; display: none; }

        /* بخش پورتفولیو */
        .portfolio-section { background: #0c4a6e; padding: 25px; border-radius: 12px; border-left: 4px solid #38bdf8; margin-top: 20px; margin-bottom: 20px; }
        .portfolio-section h3 { color: #38bdf8; margin-bottom: 15px; display: flex; align-items: center; gap: 10px; }
        .portfolio-controls { display: flex; gap: 15px; align-items: center; flex-wrap: wrap; margin-bottom: 15px; }
        .portfolio-controls label { color: #e0f2fe; font-size: 0.9rem; }
        .portfolio-input { padding: 8px; border-radius: 8px; border: 1px solid #0284c7; background: #082f49; color: #fff; width: 80px; text-align: center; }
        .portfolio-btn { background: #38bdf8; color: #fff; padding: 8px 15px; border: none; border-radius: 8px; cursor: pointer; font-weight: bold; transition: 0.3s; }
        .portfolio-btn:hover { background: #0ea5e9; }
        .portfolio-result { margin-top: 15px; padding: 15px; background: #082f49; border-radius: 8px; border: 1px dashed #38bdf8; color: #e0f2fe; display: none; }

        .footer { text-align: center; padding: 15px; font-size: 12px; color: #64748b; border-top: 1px solid #334155; }
        .badge { display: inline-block; background: #22c55e; color: #000; padding: 4px 10px; border-radius: 20px; font-size: 12px; font-weight: bold; margin-top: 10px; }
        
        .action-buttons { text-align: center; margin-top: 20px; display: flex; justify-content: center; gap: 15px; flex-wrap: wrap; }
        .btn { padding: 12px 25px; font-size: 1rem; font-weight: bold; border-radius: 50px; text-decoration: none; transition: all 0.3s ease; display: inline-block; }
        .btn-report { background: #f59e0b; color: #fff; }
        .btn-report:hover { background: #d97706; transform: translateY(-3px); box-shadow: 0 5px 15px rgba(245, 158, 11, 0.4); }
        .btn-back { border: 2px solid #4facfe; color: #4facfe; background: transparent; }
        .btn-back:hover { background: #4facfe; color: #fff; transform: translateY(-3px); box-shadow: 0 5px 15px rgba(79, 172, 254, 0.4); }

        .product-hunt-badge { text-align: center; padding: 20px; margin-top: 10px; }
    </style>
</head>
<body>
    <div class="dashboard">
        <div class="header">
            <h1>📈 Java Trading Backtester v11.0</h1>
            <p>Advanced Strategies, Mindset & AI Forecasting</p>
        </div>
        <div class="content">
            
            <div class="upload-section">
                <h3>📂 Upload Your Own Data</h3>
                <p>Select a CSV file to run a live backtest on your own historical data.</p>
                <input type="file" id="csvFile" accept=".csv" style="display:none;" onchange="handleFileUpload(event)">
                <button class="upload-btn" onclick="document.getElementById('csvFile').click();">Choose CSV File</button>
                <p id="fileName" style="margin-top: 10px; color: #4ade80; font-weight: bold;"></p>
            </div>

            <div class="strategies-grid">
                <div class="strategy-card">
                    <h3>Moving Average Crossover</h3>
                    <div class="stat-row"><span>Final Balance:</span> <span class="value">$1008.36</span></div>
                    <div class="stat-row"><span>Total Profit:</span> <span class="value profit">+$8.36</span></div>
                    <div class="stat-row"><span>Total Trades:</span> <span class="value">2</span></div>
                </div>
                <div class="strategy-card" style="border-left-color: #a855f7;">
                    <h3>Simple RSI Strategy</h3>
                    <div class="stat-row"><span>Final Balance:</span> <span class="value">$1098.15</span></div>
                    <div class="stat-row"><span>Total Profit:</span> <span class="value profit">+$98.15</span></div>
                    <div class="stat-row"><span>Total Trades:</span> <span class="value">2</span></div>
                </div>
            </div>

            <h3 style="margin-bottom: 15px; color: #94a3b8; text-align: center;">📊 Key Professional Metrics</h3>
            <div class="key-metrics-section">
                <div class="metric-card" style="border-top-color: #ef4444;">
                    <h4>Max Drawdown</h4>
                    <div class="metric-value">-12.5%</div>
                </div>
                <div class="metric-card" style="border-top-color: #22c55e;">
                    <h4>Sharpe Ratio</h4>
                    <div class="metric-value">1.85</div>
                </div>
                <div class="metric-card" style="border-top-color: #f59e0b;">
                    <h4>Win Rate</h4>
                    <div class="metric-value">68%</div>
                </div>
            </div>

            <!-- بخش پیش‌بینی هوشمند (جف هاوکینز) -->
            <div class="ai-forecast-section">
                <h3>🧠 AI Price Forecast (Neural Simulation)</h3>
                <p style="color: #a7f3d0; margin-bottom: 15px; font-size: 0.9rem;">Use our simulated neural network to predict the next likely price movement.</p>
                <button class="ai-btn" onclick="runAIForecast()">Run AI Prediction</button>
                <div id="aiResult" class="ai-result">
                    <!-- نتیجه اینجا نمایش داده می‌شود -->
                </div>
            </div>

            <h3 style="margin-bottom: 10
