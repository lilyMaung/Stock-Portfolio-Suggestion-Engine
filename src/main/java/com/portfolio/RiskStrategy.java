package com.portfolio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface RiskStrategy {

    List<Stock> rankStocks(List<Stock> stocks);

    double[] getWeights();

    String getDescription();

    static RiskStrategy create(RiskProfile profile) {

        return switch (profile) {
            case CONSERVATIVE -> new ConservativeStrategy();
            case BALANCED -> new BalancedStrategy();
            case GROWTH -> new GrowthStrategy();
        };
    }
}

class ConservativeStrategy implements RiskStrategy {

    @Override
    public List<Stock> rankStocks(List<Stock> stocks) {

        List<Stock> ranked = new ArrayList<>(stocks);

        ranked.sort(Comparator.comparingDouble(
                Stock::getVolatility));

        return ranked;
    }

    @Override
    public double[] getWeights() {
        return new double[]{0.35, 0.30, 0.20, 0.15};
    }

    @Override
    public String getDescription() {
        return "Prioritizes stocks with lower historical volatility.";
    }
}

class BalancedStrategy implements RiskStrategy {

    @Override
    public List<Stock> rankStocks(List<Stock> stocks) {

        List<Stock> returnRank = new ArrayList<>(stocks);
        List<Stock> riskRank = new ArrayList<>(stocks);

        returnRank.sort(Comparator.comparingDouble(
                Stock::getHistoricalReturn).reversed());

        riskRank.sort(Comparator.comparingDouble(
                Stock::getVolatility));

        Map<Stock, Integer> scores = new HashMap<>();

        for (int i = 0; i < stocks.size(); i++) {
            scores.merge(returnRank.get(i), i, Integer::sum);
            scores.merge(riskRank.get(i), i, Integer::sum);
        }

        List<Stock> ranked = new ArrayList<>(stocks);

        ranked.sort(Comparator.comparingInt(scores::get));

        return ranked;
    }

    @Override
    public double[] getWeights() {
        return new double[]{0.30, 0.25, 0.25, 0.20};
    }

    @Override
    public String getDescription() {
        return "Balances historical returns and volatility.";
    }
}

class GrowthStrategy implements RiskStrategy {

    @Override
    public List<Stock> rankStocks(List<Stock> stocks) {

        List<Stock> ranked = new ArrayList<>(stocks);

        ranked.sort(Comparator.comparingDouble(
                Stock::getHistoricalReturn).reversed());

        return ranked;
    }

    @Override
    public double[] getWeights() {
        return new double[]{0.40, 0.30, 0.20, 0.10};
    }

    @Override
    public String getDescription() {
        return "Prioritizes stocks with higher historical returns.";
    }
}

