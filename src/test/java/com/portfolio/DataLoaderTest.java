package com.portfolio;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class DataLoaderTest {

    @Test
    void testLoadStocks() throws IOException {
        List<Stock> stocks = DataLoader.loadStocks();

        assertNotNull(stocks);
        assertFalse(stocks.isEmpty());
    }

    @Test
    void testStockCount() throws IOException {
        List<Stock> stocks = DataLoader.loadStocks();

        assertEquals(15, stocks.size());
    }

    @Test
    void testUniqueTickers() throws IOException {
        List<Stock> stocks = DataLoader.loadStocks();
        Set<String> tickers = new HashSet<>();

        for (Stock stock : stocks) {
            assertTrue(tickers.add(stock.getTicker()));
        }

        assertEquals(15, tickers.size());
    }

    @Test
    void testTickerOrder() throws IOException {
        List<Stock> stocks = DataLoader.loadStocks();

        for (int i = 1; i < stocks.size(); i++) {
            assertTrue(
                    stocks.get(i - 1).getTicker()
                            .compareTo(stocks.get(i).getTicker()) < 0
            );
        }
    }

    @Test
    void testRequiredStocks() throws IOException {
        List<Stock> stocks = DataLoader.loadStocks();
        Set<String> tickers = new HashSet<>();

        for (Stock stock : stocks) {
            tickers.add(stock.getTicker());
        }

        Set<String> expected = Set.of(
                "AAPL", "MSFT", "NVDA", "AMD",
                "GOOGL", "META", "AMZN", "TSLA",
                "JPM", "BAC", "JNJ", "PFE",
                "KO", "PG", "XOM"
        );

        assertEquals(expected, tickers);
    }
}