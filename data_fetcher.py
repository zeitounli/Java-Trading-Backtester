#!/usr/bin/env python3
"""Fetch historical Bitcoin price data from Yahoo Finance and save it as CSV."""

import argparse
import sys
from pathlib import Path

try:
    import yfinance as yf
except ImportError:
    yf = None


def fetch_data(period: str, interval: str):
    """Download BTC-USD history, raising an error if no data is returned."""
    if yf is None:
        raise RuntimeError(
            "The yfinance package is not installed. Install it with: "
            "python -m pip install yfinance"
        )

    data = yf.download(
        "BTC-USD",
        period=period,
        interval=interval,
        progress=False,
        auto_adjust=False,
    )

    if data is None or data.empty:
        raise RuntimeError(
            "Yahoo Finance returned no data. Check your network connection "
            "and the requested period and interval."
        )

    return data


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Fetch historical BTC-USD price data and save it to CSV."
    )
    parser.add_argument(
        "-o",
        "--output",
        default="btc_data.csv",
        help="Output CSV file path (default: btc_data.csv).",
    )
    parser.add_argument(
        "-p",
        "--period",
        default="1y",
        help="History period, such as 1mo, 1y, or max (default: 1y).",
    )
    parser.add_argument(
        "-i",
        "--interval",
        default="1d",
        help="Data interval, such as 1h, 1d, or 1wk (default: 1d).",
    )
    args = parser.parse_args()

    output_path = Path(args.output)

    try:
        data = fetch_data(args.period, args.interval)
        output_path.parent.mkdir(parents=True, exist_ok=True)
        data.to_csv(output_path)
    except (OSError, RuntimeError, ValueError, Exception) as error:
        print(f"Error: {error}", file=sys.stderr)
        return 1

    print(f"Saved {len(data)} rows of BTC-USD data to {output_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
