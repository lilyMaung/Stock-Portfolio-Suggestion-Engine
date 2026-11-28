package com.portfolio;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PortfolioEngineTest {

    private static PortfolioEngine engine;
    private static final double AMOUNT = 10000;
    private static final double DELTA = 0.000001;

    @BeforeAll
    static void setup() throws IOException {
        List<Stock> stocks = DataLoader.loadStocks();
        engine = new PortfolioEngine(stocks);
    }

    @Test
    void testConservativePortfolio() {
        Portfolio portfolio = engine.generatePortfolio(
                AMOUNT, RiskProfile.CONSERVATIVE);

        assertEquals(RiskProfile.CONSERVATIVE,
                portfolio.getRiskProfile());

        double[] expected = {0.35, 0.30, 0.20, 0.15};

        for (int i = 0; i < 4; i++) {
            assertEquals(expected[i],
                    portfolio.getWeight(i), DELTA);
        }
    }

    @Test
    void testBalancedPortfolio() {
        Portfolio portfolio = engine.generatePortfolio(
                AMOUNT, RiskProfile.BALANCED);

        assertEquals(RiskProfile.BALANCED,
                portfolio.getRiskProfile());

        double[] expected = {0.30, 0.25, 0.25, 0.20};

        for (int i = 0; i < 4; i++) {
            assertEquals(expected[i],
                    portfolio.getWeight(i), DELTA);
        }
    }

    @Test
    void testGrowthPortfolio() {
        Portfolio portfolio = engine.generatePortfolio(
                AMOUNT, RiskProfile.GROWTH);

        assertEquals(RiskProfile.GROWTH,
                portfolio.getRiskProfile());

        double[] expected = {0.40, 0.30, 0.20, 0.10};

        for (int i = 0; i < 4; i++) {
            assertEquals(expected[i],
                    portfolio.getWeight(i), DELTA);
        }
    }

    @Test
    void testStockCount() {
        for (RiskProfile profile : RiskProfile.values()) {
            Portfolio portfolio =
                    engine.generatePortfolio(AMOUNT, profile);

            assertEquals(4, portfolio.getStocks().size());
        }
    }

    @Test
    void testSectorDiversification() {
        for (RiskProfile profile : RiskProfile.values()) {
            Portfolio portfolio =
                    engine.generatePortfolio(AMOUNT, profile);

            long sectors = portfolio.getStocks().stream()
                    .map(Stock::getSector)
                    .distinct()
                    .count();

            assertTrue(sectors >= 3);
        }
    }

    @Test
    void testUniqueStocks() {
        for (RiskProfile profile : RiskProfile.values()) {
            Portfolio portfolio =
                    engine.generatePortfolio(AMOUNT, profile);

            long uniqueStocks = portfolio.getStocks().stream()
                    .map(Stock::getTicker)
                    .distinct()
                    .count();

            assertEquals(4, uniqueStocks);
        }
    }

    @Test
    void testTotalWeights() {
        for (RiskProfile profile : RiskProfile.values()) {
            Portfolio portfolio =
                    engine.generatePortfolio(AMOUNT, profile);

            double total = 0;

            for (int i = 0; i < 4; i++) {
                assertTrue(portfolio.getWeight(i) > 0);
                total += portfolio.getWeight(i);
            }

            assertEquals(1.0, total, DELTA);
        }
    }

    @Test
    void testInvestmentAllocation() {
        for (RiskProfile profile : RiskProfile.values()) {
            Portfolio portfolio =
                    engine.generatePortfolio(AMOUNT, profile);

            double total = 0;

            for (int i = 0; i < 4; i++) {
                total += portfolio.getAllocation(i);
            }

            assertEquals(AMOUNT, total, DELTA);
            assertEquals(AMOUNT,
                    portfolio.getInvestmentAmount(), DELTA);
        }
    }

    @Test
    void testPortfolioReturn() {
        Portfolio portfolio = createSamplePortfolio();

        assertEquals(0.175,
                portfolio.getPortfolioReturn(), DELTA);
    }

    @Test
    void testEstimatedValue() {
        Portfolio portfolio = createSamplePortfolio();

        assertEquals(11750,
                portfolio.getEstimatedValue(), DELTA);
    }

    @Test
    void testEqualWeightReturn() {
        Portfolio portfolio = createSamplePortfolio();

        assertEquals(0.25,
                portfolio.getEqualWeightReturn(), DELTA);
    }

    @Test
    void testEqualWeightValue() {
        Portfolio portfolio = createSamplePortfolio();

        assertEquals(12500,
                portfolio.getEqualWeightValue(), DELTA);
    }

    @Test
    void testScenarioLoss() {
        for (RiskProfile profile : RiskProfile.values()) {
            Portfolio portfolio =
                    engine.generatePortfolio(AMOUNT, profile);

            assertEquals(1000,
                    portfolio.getScenarioLoss(), DELTA);
        }
    }

    @Test
    void testScenarioRemainingValue() {
        for (RiskProfile profile : RiskProfile.values()) {
            Portfolio portfolio =
                    engine.generatePortfolio(AMOUNT, profile);

            assertEquals(9000,
                    portfolio.getScenarioRemainingValue(), DELTA);
        }
    }

    @Test
    void testNegativeInvestment() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.generatePortfolio(
                        -500, RiskProfile.GROWTH));
    }

    @Test
    void testZeroInvestment() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.generatePortfolio(
                        0, RiskProfile.GROWTH));
    }

    @Test
    void testNaNInvestment() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.generatePortfolio(
                        Double.NaN, RiskProfile.GROWTH));
    }

    @Test
    void testInfinityInvestment() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.generatePortfolio(
                        Double.POSITIVE_INFINITY,
                        RiskProfile.GROWTH));
    }

    @Test
    void testMissingRiskProfile() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.generatePortfolio(AMOUNT, null));
    }

    @Test
    void testStockExplanations() {
        for (RiskProfile profile : RiskProfile.values()) {
            Portfolio portfolio =
                    engine.generatePortfolio(AMOUNT, profile);

            for (Stock stock : portfolio.getStocks()) {
                String explanation =
                        engine.getStockExplanation(stock, profile);

                assertNotNull(explanation);
                assertFalse(explanation.isBlank());
                assertTrue(explanation.contains(stock.getTicker()));
                assertTrue(explanation.contains("diversification"));

                switch (profile) {
                    case CONSERVATIVE ->
                            assertTrue(explanation.contains("volatility"));

                    case BALANCED -> {
                        assertTrue(explanation.contains("return"));
                        assertTrue(explanation.contains("volatility"));
                    }

                    case GROWTH ->
                            assertTrue(explanation.contains("return"));
                }
            }
        }
    }

    private Portfolio createSamplePortfolio() {

        List<Stock> stocks = List.of(
                new Stock("AAA", "Company A", "Technology",
                        List.of(100.0, 110.0)),
                new Stock("BBB", "Company B", "Healthcare",
                        List.of(100.0, 120.0)),
                new Stock("CCC", "Company C", "Energy",
                        List.of(100.0, 130.0)),
                new Stock("DDD", "Company D", "Financial Services",
                        List.of(100.0, 140.0))
        );

        double[] weights = {0.40, 0.45, 0.15, 0.0};

        return new Portfolio(
                AMOUNT,
                RiskProfile.GROWTH,
                stocks,
                new double[]{0.50, 0.30, 0.15, 0.05}
        );
    }
}