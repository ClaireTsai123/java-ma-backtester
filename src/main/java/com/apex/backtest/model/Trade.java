package com.apex.backtest.model;

import java.time.LocalDate;

public record Trade(
        LocalDate buyDate,
        double buyPrice,
        LocalDate sellDate,
        double sellPrice,
        double profit,
        double returnRate
) {
}
