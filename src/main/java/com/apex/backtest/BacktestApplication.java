package com.apex.backtest;

import com.apex.backtest.model.BacktestResult;
import com.apex.backtest.model.PriceBar;
import com.apex.backtest.model.Trade;
import com.apex.backtest.service.MovingAverageBacktester;
import com.apex.backtest.util.CsvPriceReader;
import com.apex.backtest.util.CsvResultWriter;

import java.util.List;

public class BacktestApplication {
    public static void main(String[] args) {
        if (args.length != 5) {
            System.out.println(
                    "Usage: java BacktestApplication " +
                            "<inputFile> <shortWindow> <longWindow> " +
                            "<tradesOutput> <returnsOutput>"
            );
            return;
        }

        String inputFile = args[0];
        int shortWindow;
        int longWindow;
        try {
            shortWindow = Integer.parseInt(args[1]);
            longWindow = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            System.out.println(
                    "Short and long windows must be valid integers."
            );
            return;
        }
        String tradesOutput = args[3];
        String returnsOutput = args[4];

        if (shortWindow <= 0 || longWindow <= 0) {
            System.out.println(
                    "Moving average windows must be positive."
            );
            return;
        }

        if (shortWindow >= longWindow) {
            System.out.println(
                    "Short window must be smaller than long window."
            );
            return;
        }

        CsvPriceReader reader = new CsvPriceReader();
        MovingAverageBacktester backtester =
                new MovingAverageBacktester();
        CsvResultWriter writer =
                new CsvResultWriter();

        try {

            List<PriceBar> prices = reader.read(inputFile);

            BacktestResult result =
                    backtester.backtest(
                            prices,
                            shortWindow,
                            longWindow
                    );

            writer.writeTrades(
                    tradesOutput,
                    result.trades()
            );

            writer.writeReturns(
                    returnsOutput,
                    result.dailyReturns()
            );

            printSummary(result);

            System.out.println();
            System.out.println("Backtest completed.");
            System.out.println("Trades output: " + tradesOutput);
            System.out.println("Returns output: " + returnsOutput);

        } catch (Exception e) {
            System.err.println(
                    "Backtest failed: " + e.getMessage()
            );
        }
    }

    private static void printSummary(BacktestResult result) {
        List<Trade> trades = result.trades();

        int totalTrades = trades.size();

        long winningTrades = trades.stream()
                .filter(trade -> trade.profit() > 0)
                .count();

        double winRate =
                totalTrades == 0
                        ? 0.0
                        : (double) winningTrades / totalTrades;

        double cumulativeReturn =
                result.dailyReturns().isEmpty()
                        ? 0.0
                        : result.dailyReturns()
                        .get(result.dailyReturns().size() - 1)
                        .cumulativeReturn();

        System.out.println("===== Backtest Summary =====");

        System.out.println(
                "Total trades: " + totalTrades
        );

        System.out.printf(
                "Win rate: %.2f%%%n",
                winRate * 100
        );

        System.out.printf(
                "Cumulative return: %.2f%%%n",
                cumulativeReturn * 100
        );

    }
}