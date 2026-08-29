package com.apex.backtest.model;

import java.time.LocalDate;

public record PriceBar(
        LocalDate date,
        double close
) {
}
