package com.apex.backtest.service;

import com.apex.backtest.model.BacktestResult;
import com.apex.backtest.model.DailyReturn;
import com.apex.backtest.model.PriceBar;
import com.apex.backtest.model.Trade;

import java.util.ArrayList;
import java.util.List;

public class MovingAverageBacktester {
    public BacktestResult backtest(
            List<PriceBar> prices,
            int shortWindow,
            int longWindow
    ) {
        List<Trade> trades = new ArrayList<>();
        List<DailyReturn> dailyReturns = new ArrayList<>();
        if (prices.size() < longWindow) {
            return new BacktestResult(trades, dailyReturns);
        }
        double[] shortMa = calculateMovingAverage(prices, shortWindow);
        double[] longMa = calculateMovingAverage(prices, longWindow);

        PriceBar entry = null;

        int position = 0;
        double cumulativeGrowth = 1.0;

        for (int i = 1; i < prices.size(); i++) {
            double previousClose = prices.get(i - 1).close();
            double currentClose = prices.get(i).close();
            double assetReturn = (currentClose - previousClose) / previousClose;
            // use the position that already existed before today's price movement
            int positionForToday = position;
            double strategyReturn =
                    positionForToday * assetReturn;
            cumulativeGrowth *= (1 + strategyReturn);
            double cumulativeReturn = cumulativeGrowth - 1;
            dailyReturns.add(new DailyReturn(
                    prices.get(i).date(),
                    currentClose,
                    shortMa[i],
                    longMa[i],
                    positionForToday,
                    assetReturn,
                    strategyReturn,
                    cumulativeReturn
            ));

            if (i >= longWindow) {

                boolean crossUp = shortMa[i - 1] <= longMa[i - 1]
                        && shortMa[i] > longMa[i];
                boolean crossDown = shortMa[i - 1] >= longMa[i - 1]
                        && shortMa[i] < longMa[i];
                if (crossUp && entry == null) {
                    entry = prices.get(i);
                    position = 1;
                }
                if (crossDown && entry != null) {
                    PriceBar exit = prices.get(i);
                    double profit =
                            exit.close() - entry.close();
                    double returnRate = profit / entry.close();

                    trades.add(new Trade(
                            entry.date(),
                            entry.close(),
                            exit.date(),
                            exit.close(),
                            profit,
                            returnRate
                    ));
                    entry = null;
                    position = 0;
                }
            }
            dailyReturns.add(new DailyReturn(
                    prices.get(i).date(),
                    currentClose,
                    shortMa[i],
                    longMa[i],
                    positionForToday,
                    assetReturn,
                    strategyReturn,
                    cumulativeReturn
            ));
        }
        if (entry != null) {
            PriceBar exit = prices.get(prices.size() - 1);
            double profit = exit.close() - entry.close();
            double returnRate = profit / entry.close();
            trades.add(new Trade(
                    entry.date(),
                    entry.close(),
                    exit.date(),
                    exit.close(),
                    profit,
                    returnRate
            ));
        }
        return new BacktestResult(trades,dailyReturns);
    }

    private double[] calculateMovingAverage(List<PriceBar> prices, int window) {
        double[] movingAverage =
                new double[prices.size()];
        double sum = 0.0;

        for (int i = 0; i < prices.size(); i++) {
            sum += prices.get(i).close();
            if (i >= window) {
                sum -= prices.get(i - window).close();
            }
            if (i >= window - 1) {
                movingAverage[i] = sum / window;
            } else {
                movingAverage[i] = Double.NaN;
            }
        }
        return movingAverage;
    }
}
