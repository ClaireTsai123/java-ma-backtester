package com.apex.backtest.model;

import java.util.List;

public record BacktestResult(
        List<Trade> trades,
        List<DailyReturn> dailyReturns
) {
}
