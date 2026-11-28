package com.portfolio;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class StockTest {

    @Test
    void testStockInformation() {
        Stock stock = new Stock(
                "AAPL", "Apple", "Technology",
                List.of(100.0, 110.0, 120.0)
        );

        assertEquals("AAPL", stock.getTicker());
        assertEquals("Apple", stock.getCompanyName());
        assertEquals("Technology", stock.getSector());
    }

    @Test
    void testInitialAndFinalPrice() {
        Stock stock = new Stock(
                "AAPL", "Apple", "Technology",
                List.of(100.0, 110.0, 120.0)
        );

        assertEquals(100.0, stock.getInitialPrice(), 0.0001);
        assertEquals(120.0, stock.getFinalPrice(), 0.0001);
    }

    @Test
    void testPositiveHistoricalReturn() {
        Stock stock = new Stock(
                "AAPL", "Apple", "Technology",
                List.of(100.0, 110.0, 120.0)
        );

        assertEquals(0.20, stock.getHistoricalReturn(), 0.0001);
        assertEquals(20.0, stock.getHistoricalReturnPercentage(), 0.0001);
    }

    @Test
    void testNegativeHistoricalReturn() {
        Stock stock = new Stock(
                "AAPL", "Apple", "Technology",
                List.of(100.0, 90.0, 80.0)
        );

        assertEquals(-0.20, stock.getHistoricalReturn(), 0.0001);
    }

    @Test
    void testZeroHistoricalReturn() {
        Stock stock = new Stock(
                "AAPL", "Apple", "Technology",
                List.of(100.0, 110.0, 100.0)
        );

        assertEquals(0.0, stock.getHistoricalReturn(), 0.0001);
    }

    @Test
    void testZeroVolatility() {
        Stock stock = new Stock(
                "AAPL", "Apple", "Technology",
                List.of(100.0, 100.0, 100.0)
        );

        assertEquals(0.0, stock.getVolatility(), 0.0001);
    }

    @Test
    void testVolatilityCalculation() {
        Stock stock = new Stock(
                "AAPL", "Apple", "Technology",
                List.of(100.0, 120.0, 120.0)
        );

        assertEquals(0.10, stock.getVolatility(), 0.0001);
        assertEquals(10.0, stock.getVolatilityPercentage(), 0.0001);
    }

    @Test
    void testInsufficientPriceData() {
        assertThrows(IllegalArgumentException.class, () ->
                new Stock("AAPL", "Apple", "Technology",
                        List.of(100.0))
        );
    }

    @Test
    void testNegativePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Stock("AAPL", "Apple", "Technology",
                        List.of(100.0, -50.0))
        );
    }

    @Test
    void testZeroPrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Stock("AAPL", "Apple", "Technology",
                        List.of(100.0, 0.0))
        );
    }

    @Test
    void testNaNPrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Stock("AAPL", "Apple", "Technology",
                        List.of(100.0, Double.NaN))
        );
    }

    @Test
    void testInfinityPrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Stock("AAPL", "Apple", "Technology",
                        List.of(100.0, Double.POSITIVE_INFINITY))
        );
    }

    @Test
    void testSectorCount() throws IOException {
        List<Stock> stocks = DataLoader.loadStocks();
        Set<String> sectors = new HashSet<>();

        for (Stock stock : stocks) {
            sectors.add(stock.getSector());
        }

        assertEquals(7, sectors.size());
    }

    @Test
    void testRealStockCalculations() throws IOException {
        List<Stock> stocks = DataLoader.loadStocks();

        for (Stock stock : stocks) {
            assertTrue(stock.getInitialPrice() > 0);
            assertTrue(stock.getFinalPrice() > 0);
            assertTrue(Double.isFinite(stock.getHistoricalReturn()));
            assertTrue(Double.isFinite(stock.getVolatility()));
            assertTrue(stock.getVolatility() >= 0);
        }
    }
}