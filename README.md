# Java Moving Average Backtester

A simple Java application for backtesting a moving average crossover trading strategy using historical price data from a CSV file.

## Strategy

The strategy uses two simple moving averages:

- Short moving average
- Long moving average

Trading signals:

- BUY when the short moving average crosses above the long moving average
- SELL when the short moving average crosses below the long moving average

If a position is still open at the end of the input data, it is closed using the final available price.

## Input

The application reads historical prices from a CSV file.

Example:

```csv
date,close
2026-01-01,100
2026-01-02,101
2026-01-03,102