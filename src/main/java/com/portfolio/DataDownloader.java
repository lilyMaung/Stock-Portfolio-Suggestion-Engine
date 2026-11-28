package com.portfolio;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class DataDownloader {

    private static final String[][] STOCKS = {
            {"AAPL", "Apple", "Technology"},
            {"MSFT", "Microsoft", "Technology"},
            {"NVDA", "NVIDIA", "Technology"},
            {"AMD", "Advanced Micro Devices", "Technology"},
            {"GOOGL", "Alphabet", "Communication Services"},
            {"META", "Meta Platforms", "Communication Services"},
            {"AMZN", "Amazon", "Consumer Cyclical"},
            {"TSLA", "Tesla", "Consumer Cyclical"},
            {"JPM", "JPMorgan Chase", "Financial Services"},
            {"BAC", "Bank of America", "Financial Services"},
            {"JNJ", "Johnson & Johnson", "Healthcare"},
            {"PFE", "Pfizer", "Healthcare"},
            {"KO", "Coca-Cola", "Consumer Defensive"},
            {"PG", "Procter & Gamble", "Consumer Defensive"},
            {"XOM", "ExxonMobil", "Energy"}
    };

    public static void main(String[] args) throws Exception {

        ZoneId zone = ZoneId.of("America/New_York");

        LocalDate startDate = LocalDate.of(2025, 11, 1);
        LocalDate endDate = LocalDate.of(2026, 11, 1);

        long start = startDate.atStartOfDay(zone)
                .toEpochSecond();

        long end = endDate.atStartOfDay(zone)
                .toEpochSecond();

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();

        List<String> priceRows = new ArrayList<>();
        List<String> sectorRows = new ArrayList<>();

        priceRows.add("Date,Ticker,AdjustedClose");
        sectorRows.add("Ticker,Company,Sector");

        int totalRecords = 0;

        for (String[] stock : STOCKS) {

            String ticker = stock[0];

            System.out.println("Downloading " + ticker + "...");

            String url =
                    "https://query1.finance.yahoo.com/v8/finance/chart/"
                            + ticker
                            + "?period1=" + start
                            + "&period2=" + end
                            + "&interval=1d&includeAdjustedClose=true";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "Mozilla/5.0")
                    .timeout(Duration.ofSeconds(30))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "Download failed for " + ticker
                                + ". HTTP status: " + response.statusCode());
            }

            JsonObject chart = JsonParser
                    .parseString(response.body())
                    .getAsJsonObject()
                    .getAsJsonObject("chart");

            if (!chart.get("error").isJsonNull()) {
                throw new IllegalStateException(
                        "Yahoo Finance error for " + ticker);
            }

            JsonObject result = chart
                    .getAsJsonArray("result")
                    .get(0)
                    .getAsJsonObject();

            JsonArray timestamps =
                    result.getAsJsonArray("timestamp");

            JsonArray adjustedPrices = result
                    .getAsJsonObject("indicators")
                    .getAsJsonArray("adjclose")
                    .get(0)
                    .getAsJsonObject()
                    .getAsJsonArray("adjclose");

            if (timestamps.size() != adjustedPrices.size()) {
                throw new IllegalStateException(
                        "Invalid price history for " + ticker);
            }

            int records = 0;

            for (int i = 0; i < timestamps.size(); i++) {

                if (adjustedPrices.get(i).isJsonNull()) {
                    continue;
                }

                LocalDate date = Instant.ofEpochSecond(
                                timestamps.get(i).getAsLong())
                        .atZone(zone)
                        .toLocalDate();

                double price =
                        adjustedPrices.get(i).getAsDouble();

                if (!Double.isFinite(price) || price <= 0) {
                    continue;
                }

                if (date.isBefore(startDate)
                        || !date.isBefore(endDate)) {
                    continue;
                }

                priceRows.add(
                        date + "," + ticker + "," + price);

                records++;
            }

            if (records < 200) {
                throw new IllegalStateException(
                        "Incomplete historical data for " + ticker);
            }

            sectorRows.add(
                    ticker + "," + stock[1] + "," + stock[2]);

            totalRecords += records;

            System.out.println(
                    ticker + ": " + records + " records downloaded");

            Thread.sleep(1500);
        }

        Path folder = Path.of("src/main/resources/data");

        Files.createDirectories(folder);

        Files.write(
                folder.resolve("stock_prices.csv"),
                priceRows);

        Files.write(
                folder.resolve("stock_sectors.csv"),
                sectorRows);

        System.out.println();
        System.out.println("Download completed successfully!");
        System.out.println("Total stocks: " + STOCKS.length);
        System.out.println("Total price records: " + totalRecords);
        System.out.println("Both CSV files have been created.");
        System.out.println("Location: " + folder.toAbsolutePath());
    }
}
