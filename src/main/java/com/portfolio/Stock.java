package com.portfolio;

import java.util.List;

public class Stock {

    private final String ticker;
    private final String companyName;
    private final String sector;
    private final List<Double> prices;

    public Stock(String ticker, String companyName,
                 String sector, List<Double> prices) {

        if (prices == null || prices.size() < 2) {
            throw new IllegalArgumentException("Not enough price data");
        }

        for (double price : prices) {
            if (!Double.isFinite(price) || price <= 0) {
                throw new IllegalArgumentException("Invalid stock price");
            }
        }

        this.ticker = ticker;
        this.companyName = companyName;
        this.sector = sector;
        this.prices = List.copyOf(prices);
    }

    public String getTicker() {
        return ticker;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getSector() {
        return sector;
    }

    public double getInitialPrice() {
        return prices.getFirst();
    }

    public double getFinalPrice() {
        return prices.getLast();
    }

    public double getHistoricalReturn() {
        return (getFinalPrice() - getInitialPrice())
                / getInitialPrice();
    }

    public double getHistoricalReturnPercentage() {
        return getHistoricalReturn() * 100;
    }

    public double getVolatility() {

        double[] returns = new double[prices.size() - 1];
        double sum = 0;

        for (int i = 1; i < prices.size(); i++) {

            returns[i - 1] =
                    (prices.get(i) - prices.get(i - 1))
                            / prices.get(i - 1);

            sum += returns[i - 1];
        }

        double average = sum / returns.length;
        double variance = 0;

        for (double dailyReturn : returns) {
            variance += Math.pow(dailyReturn - average, 2);
        }

        return Math.sqrt(variance / returns.length);
    }

    public double getVolatilityPercentage() {
        return getVolatility() * 100;
    }
}
