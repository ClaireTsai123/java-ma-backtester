package com.apex.backtest.util;

import com.apex.backtest.model.DailyReturn;
import com.apex.backtest.model.Trade;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvResultWriter {
    public void writeTrades(String filePath, List<Trade> trades) throws IOException {
        Path path = Path.of(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write(
                    "buyDate,buyPrice,sellDate,sellPrice,profit,returnRate"
            );
            writer.newLine();
            for (Trade trade: trades) {
                writer.write(String.format(
                        "%s,%.2f,%s,%.2f,%.2f,%.6f",
                        trade.buyDate(),
                        trade.buyPrice(),
                        trade.sellDate(),
                        trade.sellPrice(),
                        trade.profit(),
                        trade.returnRate()
                ));
                writer.newLine();
            }
        }
    }

    public void writeReturns(String filePath, List<DailyReturn> dailyReturns) throws  IOException {
        Path path = Path.of(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path )) {
            writer.write(
                    "date,close,shortMa,longMa,position,assetReturn,strategyReturn,cumulativeReturn"
            );
            writer.newLine();

            for (DailyReturn dailyReturn : dailyReturns) {
                writer.write(String.format(
                        "%s,%.2f,%.6f,%.6f,%d,%.6f,%.6f,%.6f",
                        dailyReturn.date(),
                        dailyReturn.close(),
                        dailyReturn.shortMa(),
                        dailyReturn.longMa(),
                        dailyReturn.position(),
                        dailyReturn.assetReturn(),
                        dailyReturn.strategyReturn(),
                        dailyReturn.cumulativeReturn()
                ));

                writer.newLine();
            }
        }
    }
}
