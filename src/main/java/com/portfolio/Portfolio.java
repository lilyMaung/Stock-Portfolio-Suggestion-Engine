
package com.portfolio;

import java.util.List;

public class Portfolio {

    private final double investmentAmount;
    private final RiskProfile riskProfile;
    private final List<Stock> stocks;
    private final double[] weights;

    public Portfolio(double investmentAmount,
                     RiskProfile riskProfile,
                     List<Stock> stocks,
                     double[] weights) {

        if (!Double.isFinite(investmentAmount)
                || investmentAmount <= 0) {
            throw new IllegalArgumentException(
                    "Invalid investment amount");
        }

        if (stocks.size() != 4 || weights.length != 4) {
            throw new IllegalArgumentException(
                    "Portfolio must contain four stocks");
        }

        if (stocks.stream().map(Stock::getTicker)
                .distinct().count() != 4) {
            throw new IllegalArgumentException(
                    "Stocks must be different");
        }

        if (stocks.stream().map(Stock::getSector)
                .distinct().count() < 3) {
            throw new IllegalArgumentException(
                    "At least three sectors are required");
        }

        double totalWeight = 0;

        for (double weight : weights) {
            if (!Double.isFinite(weight) || weight <= 0) {
                throw new IllegalArgumentException(
                        "Invalid allocation weight");
            }

            totalWeight += weight;
        }

        if (Math.abs(totalWeight - 1.0) > 0.000001) {
            throw new IllegalArgumentException(
                    "Total allocation must be 100%");
        }

        this.investmentAmount = investmentAmount;
        this.riskProfile = riskProfile;
        this.stocks = List.copyOf(stocks);
        this.weights = weights.clone();
    }

    public double getInvestmentAmount() {
        return investmentAmount;
    }

    public RiskProfile getRiskProfile() {
        return riskProfile;
    }

    public List<Stock> getStocks() {
        return stocks;
    }

    public double getWeight(int index) {
        return weights[index];
    }

    public double getAllocation(int index) {
        return investmentAmount * weights[index];
    }

    public double getPortfolioReturn() {

        double totalReturn = 0;

        for (int i = 0; i < stocks.size(); i++) {
            totalReturn += weights[i]
                    * stocks.get(i).getHistoricalReturn();
        }

        return totalReturn;
    }

    public double getEstimatedValue() {
        return investmentAmount * (1 + getPortfolioReturn());
    }

    public double getEqualWeightReturn() {

        double totalReturn = 0;

        for (Stock stock : stocks) {
            totalReturn += stock.getHistoricalReturn();
        }

        return totalReturn / stocks.size();
    }

    public double getEqualWeightValue() {
        return investmentAmount * (1 + getEqualWeightReturn());
    }

    public double getScenarioLoss() {
        return investmentAmount * 0.10;
    }

    public double getScenarioRemainingValue() {
        return investmentAmount - getScenarioLoss();
    }
}

