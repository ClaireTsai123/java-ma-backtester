# Java Moving Average Backtester

A lightweight Java command-line application for backtesting a **simple moving average (SMA) crossover strategy** using historical price data from a CSV file.

The application reads daily closing prices, calculates short- and long-window moving averages, detects crossover signals, simulates long-only trades, calculates daily strategy returns, and exports the results to CSV files.

## Features

- Read historical price data from CSV
- Calculate short and long simple moving averages using a sliding window
- Detect bullish and bearish moving-average crossovers
- Simulate long-only BUY/SELL trades
- Close any remaining open position at the final available price
- Calculate per-trade profit and return
- Calculate daily asset return, strategy return, and cumulative return
- Export trades and daily returns to CSV
- Print a backtest summary to the console
- Configure input/output paths and MA windows through command-line arguments
- Run automated unit tests with JUnit 5
- Run CI automatically with GitHub Actions
- Create GitHub releases automatically from version tags

## Strategy

The strategy uses two simple moving averages:

- **Short moving average** — reacts more quickly to recent price changes
- **Long moving average** — represents the longer-term price trend

### BUY signal

A BUY signal is generated when the short moving average crosses **above** the long moving average:

```text
previous day: short MA <= long MA
current day:  short MA >  long MA
```

### SELL signal

A SELL signal is generated when the short moving average crosses **below** the long moving average:

```text
previous day: short MA >= long MA
current day:  short MA <  long MA
```

The backtester is **long-only**. It does not open short positions.

If a position is still open when the input data ends, the position is closed using the final available closing price.

## Return Calculation

Daily asset return is calculated as:

```text
(currentClose - previousClose) / previousClose
```

Strategy return is calculated using the position that already existed before the current day's price movement:

```text
strategyReturn = positionForToday * assetReturn
```

where:

```text
0 = no position
1 = long position
```

Cumulative return is compounded over time:

```text
cumulativeGrowth *= (1 + strategyReturn)
cumulativeReturn = cumulativeGrowth - 1
```

Using the previously established position avoids assigning a full day's price movement to a signal that is only known after the current closing price is observed.

## Input

The application expects a CSV file with this format:

```csv
date,close
2026-01-01,100
2026-01-02,101
2026-01-03,102
2026-01-04,103
```

### Input columns

| Column | Description |
| --- | --- |
| `date` | Trading date in `yyyy-MM-dd` format |
| `close` | Closing price for that date |

A sample input file is included at:

```text
input/prices.csv
```

## Output

The application generates two CSV files.

### `trades.csv`

Contains completed trades:

```text
buyDate,buyPrice,sellDate,sellPrice,profit,returnRate
```

Example:

```csv
buyDate,buyPrice,sellDate,sellPrice,profit,returnRate
2026-01-12,102.00,2026-01-15,108.00,6.00,0.058824
```

### `returns.csv`

Contains daily backtest results:

```text
date,close,shortMa,longMa,position,assetReturn,strategyReturn,cumulativeReturn
```

The fields represent:

| Column             | Description                                                  |
|--------------------|--------------------------------------------------------------|
| `date`             | Trading date                                                 |
| `close`            | Closing price                                                |
| `shortMa`          | Short-window simple moving average                           |
| `longMa`           | Long-window simple moving average                            |
| `position`         | Position used for that day's return calculation (`0` or `1`) |
| `assetReturn`      | Daily return of the underlying asset                         |
| `strategyReturn`   | Daily return produced by the strategy                        |
| `cumulativeReturn` | Compounded strategy return through that date                 |

## Console Summary

After a successful run, the application prints a summary similar to:

```text
===== Backtest Summary =====
Total trades: 1
Win rate: 100.00%
Cumulative return: 3.85%

Backtest completed.
Trades output: output/trades.csv
Returns output: output/returns.csv
```

## Requirements

- Java 21
- Maven
- Git (for development workflow)

The application itself does not require an external CSV library.

## Build

From the project root, run:

```bash
mvn clean package
```

This compiles the project, runs the unit tests, and creates an executable JAR under:

```text
target/
```

## Run from IntelliJ IDEA

Run `BacktestApplication` and provide five program arguments:

```text
<inputFile> <shortWindow> <longWindow> <tradesOutput> <returnsOutput>
```

Example:

```text
input/prices.csv 3 5 output/trades.csv output/returns.csv
```

The short moving-average window must be smaller than the long moving-average window.

## Run the Executable JAR

After running `mvn clean package`, execute the generated JAR:

```bash
java -jar target/java-ma-backtester-*.jar \
  input/prices.csv \
  3 \
  5 \
  output/trades.csv \
  output/returns.csv
```

## Command-Line Arguments

| Position | Argument            | Example              |
|---------:|---------------------|----------------------|
|        1 | Input CSV file      | `input/prices.csv`   |
|        2 | Short MA window     | `3`                  |
|        3 | Long MA window      | `5`                  |
|        4 | Trades output file  | `output/trades.csv`  |
|        5 | Returns output file | `output/returns.csv` |

The application validates that the moving-average windows are positive integers and that the short window is smaller than the long window.

## Project Structure

```text
java-ma-backtester/
├── .github/
│   └── workflows/
│       ├── ci.yml
│       └── release.yml
├── input/
│   └── prices.csv
├── output/
│   └── .gitkeep
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/apex/backtest/
│   │           ├── BacktestApplication.java
│   │           ├── model/
│   │           │   ├── BacktestResult.java
│   │           │   ├── DailyReturn.java
│   │           │   ├── PriceBar.java
│   │           │   └── Trade.java
│   │           ├── service/
│   │           │   └── MovingAverageBacktester.java
│   │           └── util/
│   │               ├── CsvPriceReader.java
│   │               └── CsvResultWriter.java
│   └── test/
│       └── java/
│           └── com/apex/backtest/service/
│               └── MovingAverageBacktesterTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Main Components

### `CsvPriceReader`

Reads the input CSV and converts each row into a `PriceBar` record.

### `MovingAverageBacktester`

Contains the core backtesting logic:

- calculates moving averages
- detects crossover signals
- maintains position state
- creates completed trades
- calculates daily and cumulative strategy returns

The moving-average calculation uses a sliding-window sum, so each moving average series is calculated in **O(n)** time.

### `CsvResultWriter`

Writes trades and daily return data to the configured output CSV files. Output directories are created automatically when needed.

### `BacktestApplication`

Acts as the command-line entry point and coordinates the complete workflow:

```text
CSV input
   ↓
CsvPriceReader
   ↓
MovingAverageBacktester
   ↓
BacktestResult
   ├── trades
   └── daily returns
   ↓
CsvResultWriter
   ↓
CSV output + console summary
```

## Testing

The project uses **JUnit 5** for unit testing.

Run the tests locally with:

```bash
mvn test
```

The test suite covers core scenarios such as:

- generating a trade when the moving averages cross
- producing no trades when no crossover occurs
- returning an empty result when there is insufficient price data

## CI with GitHub Actions

The CI workflow is defined in:

```text
.github/workflows/ci.yml
```

It runs automatically for pushes and pull requests targeting `main`.

The CI pipeline performs:

```text
Checkout source code
        ↓
Set up Java 21
        ↓
Restore/use Maven dependency cache
        ↓
mvn clean package
        ↓
Compile + run tests + package JAR
```

A failed compilation or unit test causes the GitHub Actions workflow to fail.

## CD / GitHub Release

The release workflow is defined in:

```text
.github/workflows/release.yml
```

It is triggered by pushing a version tag matching `v*`, for example:

```bash
git tag v1.0.0
git push origin v1.0.0
```

The release workflow then:

```text
Version tag pushed
        ↓
Set up Java 21
        ↓
mvn clean package
        ↓
Run automated tests
        ↓
Build executable JAR
        ↓
Create GitHub Release
        ↓
Attach JAR to the release
```

This provides a small but complete CI/CD workflow for the project: normal code changes are validated by CI, while version tags create distributable release artifacts.

## Versioning

Releases use semantic-style version tags such as:

```text
v1.0.0
v1.0.1
v1.1.0
```

The first GitHub release for the project is `v1.0.0`.

## Current Scope and Limitations

This project intentionally keeps the strategy simple. It currently assumes:

- one asset per input file
- closing-price data only
- long-only trading
- no transaction fees or slippage
- no position sizing or portfolio allocation
- no dividends or corporate-action adjustments
- no intraday execution

These constraints keep the project focused on the fundamentals of strategy backtesting, Java implementation, testing, and CI/CD automation.
