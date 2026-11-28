
package com.portfolio;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class DataLoader {

    public static List<Stock> loadStocks() throws IOException {

        Map<String, String[]> stockInfo = new HashMap<>();
        Map<String, TreeMap<LocalDate, Double>> prices = new HashMap<>();

        try (BufferedReader reader = openFile("stock_sectors.csv")) {

            reader.readLine();
            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != 3) {
                    throw new IOException("Invalid stock information: " + line);
                }

                stockInfo.put(data[0].trim(), new String[]{
                        data[1].trim(),
                        data[2].trim()
                });
            }
        }

        try (BufferedReader reader = openFile("stock_prices.csv")) {

            reader.readLine();
            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != 3) {
                    throw new IOException("Invalid stock data: " + line);
                }

                LocalDate date = LocalDate.parse(data[0].trim());
                String ticker = data[1].trim();
                double price = Double.parseDouble(data[2].trim());

                if (!Double.isFinite(price) || price <= 0) {
                    throw new IOException("Invalid price for " + ticker);
                }

                prices.computeIfAbsent(ticker, key -> new TreeMap<>())
                        .put(date, price);
            }
        }

        List<Stock> stocks = new ArrayList<>();

        for (String ticker : stockInfo.keySet()) {

            TreeMap<LocalDate, Double> history = prices.get(ticker);

            if (history == null || history.size() < 3) {
                throw new IOException("Missing price history for " + ticker);
            }

            String[] info = stockInfo.get(ticker);

            Stock stock = new Stock(
                    ticker,
                    info[0],
                    info[1],
                    new ArrayList<>(history.values())
            );

            stocks.add(stock);
        }

        stocks.sort((a, b) -> a.getTicker().compareTo(b.getTicker()));

        if (stocks.isEmpty()) {
            throw new IOException("No stock data found.");
        }

        return stocks;
    }

    private static BufferedReader openFile(String fileName)
            throws IOException {

        InputStream input = DataLoader.class.getResourceAsStream(
                "/data/" + fileName
        );

        if (input == null) {
            throw new IOException("File not found: " + fileName);
        }

        return new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8)
        );
    }
}
