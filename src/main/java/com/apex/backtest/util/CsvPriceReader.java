package com.apex.backtest.util;

import com.apex.backtest.model.PriceBar;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CsvPriceReader {
    public List<PriceBar> read(String filePath) throws IOException {
        List<PriceBar> prices = new ArrayList<>();
        try(BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            String line;
            //skip header (date, close)
            reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] parts = line.split(",");

                LocalDate date = LocalDate.parse(parts[0].trim());
                double close = Double.parseDouble(parts[1].trim());

                prices.add(new PriceBar(date,close));
            }
        }
        return prices;
    }
}
