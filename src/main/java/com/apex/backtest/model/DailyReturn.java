package com.apex.backtest.model;

import java.time.LocalDate;
import java.util.Locale;

public record DailyReturn(
        LocalDate date,
        double close,
        double shortMa,
        double longMa,
        int position,
        double assetReturn,
        double strategyReturn,
        double cumulativeReturn
) {
}
