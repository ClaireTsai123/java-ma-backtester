package com.apex.backtest.service;

import com.apex.backtest.model.BacktestResult;
import com.apex.backtest.model.PriceBar;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MovingAverageBacktesterTest {
    private final MovingAverageBacktester backtester =
            new MovingAverageBacktester();

    @Test
    void shouldCreateTradeWhenMovingAveragesCross() {
        List<PriceBar> prices = List.of(
                new PriceBar(LocalDate.of(2026, 1, 1), 100),
                new PriceBar(LocalDate.of(2026, 1, 2), 99),
                new PriceBar(LocalDate.of(2026, 1, 3), 98),
                new PriceBar(LocalDate.of(2026, 1, 4), 99),
                new PriceBar(LocalDate.of(2026, 1, 5), 101),
                new PriceBar(LocalDate.of(2026, 1, 6), 103),
                new PriceBar(LocalDate.of(2026, 1, 7), 102),
                new PriceBar(LocalDate.of(2026, 1, 8), 100),
                new PriceBar(LocalDate.of(2026, 1, 9), 98)
        );
        BacktestResult result = backtester.backtest(prices, 2, 3);
        assertFalse(result.trades().isEmpty());
    }
    @Test
    void shouldReturnNoTradesWhenThereIsNoCrossover() {
        List<PriceBar> prices = List.of(
                new PriceBar(LocalDate.of(2026, 1, 1), 100),
                new PriceBar(LocalDate.of(2026, 1, 2), 100),
                new PriceBar(LocalDate.of(2026, 1, 3), 100),
                new PriceBar(LocalDate.of(2026, 1, 4), 100),
                new PriceBar(LocalDate.of(2026, 1, 5), 100)
        );

        BacktestResult result =
                backtester.backtest(prices, 2, 3);

        assertTrue(result.trades().isEmpty());
    }

    @Test
    void shouldReturnEmptyResultWhenPriceDataIsTooSmall() {

        List<PriceBar> prices = List.of(
                new PriceBar(LocalDate.of(2026, 1, 1), 100),
                new PriceBar(LocalDate.of(2026, 1, 2), 101)
        );

        BacktestResult result =
                backtester.backtest(prices, 2, 5);

        assertTrue(result.trades().isEmpty());
        assertTrue(result.dailyReturns().isEmpty());
    }
}
