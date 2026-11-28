package com.portfolio;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PortfolioEngine {

    private final List<Stock> availableStocks;

    public PortfolioEngine(List<Stock> availableStocks) {
        this.availableStocks = List.copyOf(availableStocks);
    }

    public Portfolio generatePortfolio(double investmentAmount,
                                       RiskProfile riskProfile) {

        if (!Double.isFinite(investmentAmount)
                || investmentAmount <= 0) {
            throw new IllegalArgumentException(
                    "Please enter a valid investment amount.");
        }

        if (riskProfile == null) {
            throw new IllegalArgumentException(
                    "Please select a risk profile.");
        }

        RiskStrategy strategy = RiskStrategy.create(riskProfile);

        List<Stock> rankedStocks =
                strategy.rankStocks(availableStocks);

        List<Stock> selectedStocks = new ArrayList<>();

        Set<String> selectedSectors = new HashSet<>();
        Set<String> selectedTickers = new HashSet<>();

        for (Stock stock : rankedStocks) {

            if (!selectedSectors.contains(stock.getSector())
                    && !selectedTickers.contains(stock.getTicker())) {

                selectedStocks.add(stock);
                selectedSectors.add(stock.getSector());
                selectedTickers.add(stock.getTicker());
            }

            if (selectedSectors.size() == 3) {
                break;
            }
        }

        for (Stock stock : rankedStocks) {

            if (selectedStocks.size() == 4) {
                break;
            }

            if (!selectedTickers.contains(stock.getTicker())) {
                selectedStocks.add(stock);
                selectedTickers.add(stock.getTicker());
            }
        }

        if (selectedStocks.size() != 4
                || selectedSectors.size() < 3) {

            throw new IllegalStateException(
                    "Not enough stocks or sectors.");
        }

        selectedStocks.sort((a, b) -> Integer.compare(
                rankedStocks.indexOf(a),
                rankedStocks.indexOf(b)
        ));

        return new Portfolio(
                investmentAmount,
                riskProfile,
                selectedStocks,
                strategy.getWeights()
        );
    }

    public String getStockExplanation(Stock stock,
                                      RiskProfile riskProfile) {

        return switch (riskProfile) {

            case CONSERVATIVE -> String.format(
                    "%s was selected based on historical volatility "
                            + "of %.2f%% and sector diversification.",
                    stock.getTicker(),
                    stock.getVolatilityPercentage());

            case BALANCED -> String.format(
                    "%s was selected based on a historical return "
                            + "of %.2f%%, volatility of %.2f%% "
                            + "and sector diversification.",
                    stock.getTicker(),
                    stock.getHistoricalReturnPercentage(),
                    stock.getVolatilityPercentage());

            case GROWTH -> String.format(
                    "%s was selected based on a historical return "
                            + "of %.2f%% and sector diversification.",
                    stock.getTicker(),
                    stock.getHistoricalReturnPercentage());
        };
    }
}

