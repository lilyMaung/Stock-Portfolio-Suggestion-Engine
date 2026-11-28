package com.portfolio;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class Dashboard {

    private final TextField amountField = new TextField();

    private final ComboBox<RiskProfile> riskBox =
            new ComboBox<>();

    private final Label errorLabel =
            new Label();

    private final VBox results =
            new VBox(20);

    private final VBox marketData =
            new VBox(10);

    public Parent createView() {

        VBox root = new VBox(20);
        root.setPadding(new Insets(25));

        Label title = label(
                "Stock Portfolio Suggestion Engine",
                "page-title");

        Label subtitle = label(
                "Historical Data | Risk Analysis | Portfolio Suggestions",
                "subtitle");

        VBox header = new VBox(5, title, subtitle);

        amountField.setPromptText("Enter investment amount");
        amountField.setText("10000");
        amountField.setMaxWidth(Double.MAX_VALUE);

        riskBox.getItems().setAll(RiskProfile.values());
        riskBox.setValue(RiskProfile.BALANCED);
        riskBox.setMaxWidth(Double.MAX_VALUE);

        VBox amountBox = new VBox(8,
                new Label("Investment Amount ($)"),
                amountField);

        VBox riskInput = new VBox(8,
                new Label("Risk Profile"),
                riskBox);

        HBox.setHgrow(amountBox, Priority.ALWAYS);
        HBox.setHgrow(riskInput, Priority.ALWAYS);

        HBox inputs = new HBox(20, amountBox, riskInput);

        Button generateButton =
                new Button("Generate Portfolio");

        generateButton.setMaxWidth(Double.MAX_VALUE);
        generateButton.setOnAction(e -> generatePortfolio());

        errorLabel.getStyleClass().add("error-message");
        errorLabel.setWrapText(true);

        VBox inputCard = card(
                label("Investment Preferences", "section-title"),
                inputs,
                generateButton,
                errorLabel
        );

        Label disclaimer = label(
                "For educational purposes only. Historical performance "
                        + "does not guarantee future results. "
                        + "This application does not provide financial advice.",
                "disclaimer");

        disclaimer.setWrapText(true);

        root.getChildren().addAll(
                header,
                inputCard,
                marketData,
                results,
                disclaimer
        );

        loadMarketData();

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        return scrollPane;
    }

    private void loadMarketData() {

        marketData.getChildren().clear();

        try {

            List<Stock> stocks = DataLoader.loadStocks();

            TableView<Stock> table = new TableView<>();

            table.getColumns().add(
                    column("Ticker", Stock::getTicker));

            table.getColumns().add(
                    column("Company", Stock::getCompanyName));

            table.getColumns().add(
                    column("Sector", Stock::getSector));

            table.getColumns().add(
                    column("Historical Return",
                            s -> percent(s.getHistoricalReturn())));

            table.getColumns().add(
                    column("Daily Volatility",
                            s -> percent(s.getVolatility())));

            table.getItems().setAll(stocks);

            table.setColumnResizePolicy(
                    TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

            table.setPrefHeight(300);

            marketData.getChildren().add(card(
                    label("Available Stocks", "section-title"),
                    table
            ));

        } catch (Exception e) {

            marketData.getChildren().add(card(
                    label("Historical Stock Data", "section-title"),
                    label("Stock data is not available yet.",
                            "subtitle")
            ));
        }
    }

    private void generatePortfolio() {

        errorLabel.setText("");
        results.getChildren().clear();

        try {

            double amount = Double.parseDouble(
                    amountField.getText().trim());

            if (!Double.isFinite(amount) || amount <= 0) {
                throw new IllegalArgumentException(
                        "Please enter a positive investment amount.");
            }

            RiskProfile profile = riskBox.getValue();

            List<Stock> stocks = DataLoader.loadStocks();

            PortfolioEngine engine =
                    new PortfolioEngine(stocks);

            Portfolio portfolio =
                    engine.generatePortfolio(amount, profile);

            showResults(portfolio, engine);

        } catch (NumberFormatException e) {

            errorLabel.setText(
                    "Please enter a valid numeric investment amount.");

        } catch (Exception e) {

            errorLabel.setText(
                    "Unable to generate portfolio: " + e.getMessage());
        }
    }

    private void showResults(Portfolio portfolio,
                             PortfolioEngine engine) {

        RiskStrategy strategy =
                RiskStrategy.create(portfolio.getRiskProfile());

        Label strategyDescription = label(
                strategy.getDescription(), "subtitle");

        strategyDescription.setWrapText(true);

        HBox metrics = new HBox(15);

        VBox investmentCard = metric(
                "Total Investment",
                money(portfolio.getInvestmentAmount()),
                "");

        VBox returnCard = metric(
                "Historical Portfolio Return",
                percent(portfolio.getPortfolioReturn()),
                portfolio.getPortfolioReturn() >= 0
                        ? "positive" : "negative");

        VBox valueCard = metric(
                "Historical Estimated Value",
                money(portfolio.getEstimatedValue()),
                "");

        metrics.getChildren().addAll(
                investmentCard,
                returnCard,
                valueCard
        );

        for (var node : metrics.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        TableView<Integer> table = new TableView<>();

        table.getColumns().add(column("Ticker",
                i -> portfolio.getStocks().get(i).getTicker()));

        table.getColumns().add(column("Company",
                i -> portfolio.getStocks().get(i).getCompanyName()));

        table.getColumns().add(column("Sector",
                i -> portfolio.getStocks().get(i).getSector()));

        table.getColumns().add(column("Return",
                i -> percent(portfolio.getStocks()
                        .get(i).getHistoricalReturn())));

        table.getColumns().add(column("Weight",
                i -> percent(portfolio.getWeight(i))));

        table.getColumns().add(column("Allocation",
                i -> money(portfolio.getAllocation(i))));

        table.getItems().addAll(0, 1, 2, 3);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.setPrefHeight(220);

        VBox stockCard = card(
                label("Recommended Stocks", "section-title"),
                table
        );

        PieChart pieChart = new PieChart();
        pieChart.setTitle("Portfolio Allocation");
        pieChart.setAnimated(false);
        pieChart.setPrefHeight(320);

        for (int i = 0; i < portfolio.getStocks().size(); i++) {

            Stock stock = portfolio.getStocks().get(i);

            pieChart.getData().add(new PieChart.Data(
                    stock.getTicker() + " "
                            + percent(portfolio.getWeight(i)),
                    portfolio.getWeight(i) * 100
            ));
        }

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        yAxis.setLabel("Historical Return (%)");

        BarChart<String, Number> barChart =
                new BarChart<>(xAxis, yAxis);

        barChart.setTitle("Return Comparison");
        barChart.setAnimated(false);
        barChart.setLegendVisible(false);
        barChart.setPrefHeight(320);

        XYChart.Series<String, Number> suggested =
                new XYChart.Series<>();

        suggested.getData().add(new XYChart.Data<>(
                "Suggested",
                portfolio.getPortfolioReturn() * 100));

        XYChart.Series<String, Number> equalWeight =
                new XYChart.Series<>();

        equalWeight.getData().add(new XYChart.Data<>(
                "Equal Weight",
                portfolio.getEqualWeightReturn() * 100));

        barChart.getData().add(suggested);
        barChart.getData().add(equalWeight);

        VBox pieCard = card(pieChart);
        VBox barCard = card(barChart);

        HBox.setHgrow(pieCard, Priority.ALWAYS);
        HBox.setHgrow(barCard, Priority.ALWAYS);

        HBox charts = new HBox(15, pieCard, barCard);

        VBox comparison = card(
                label("Equal-Weight Comparison", "section-title"),

                new Label("Suggested Portfolio Return: "
                        + percent(portfolio.getPortfolioReturn())),

                new Label("Equal-Weight Portfolio Return: "
                        + percent(portfolio.getEqualWeightReturn())),

                new Label("Suggested Portfolio Value: "
                        + money(portfolio.getEstimatedValue())),

                new Label("Equal-Weight Portfolio Value: "
                        + money(portfolio.getEqualWeightValue()))
        );

        VBox scenario = card(
                label("10% Market Decline Scenario", "section-title"),

                label("Investment Loss: -"
                                + money(portfolio.getScenarioLoss()),
                        "negative"),

                new Label("Remaining Investment: "
                        + money(portfolio.getScenarioRemainingValue()))
        );

        VBox explanations = card(
                label("Why These Stocks?", "section-title")
        );

        for (Stock stock : portfolio.getStocks()) {

            Label explanation = new Label(
                    engine.getStockExplanation(
                            stock, portfolio.getRiskProfile()));

            explanation.setWrapText(true);

            explanations.getChildren().add(explanation);
        }

        results.getChildren().addAll(
                label(portfolio.getRiskProfile()
                        + " Portfolio", "section-title"),
                strategyDescription,
                metrics,
                stockCard,
                charts,
                comparison,
                scenario,
                explanations
        );
    }

    private <T> TableColumn<T, String> column(
            String title, Function<T, String> function) {

        TableColumn<T, String> column =
                new TableColumn<>(title);

        column.setCellValueFactory(data ->
                new SimpleStringProperty(
                        function.apply(data.getValue())));

        return column;
    }

    private VBox card(javafx.scene.Node... nodes) {

        VBox box = new VBox(12, nodes);
        box.getStyleClass().add("card");
        box.setMaxWidth(Double.MAX_VALUE);

        return box;
    }

    private VBox metric(String title,
                        String value,
                        String extraStyle) {

        Label heading = label(title, "metric-title");
        Label number = label(value, "metric-value");

        if (!extraStyle.isEmpty()) {
            number.getStyleClass().add(extraStyle);
        }

        VBox box = card(heading, number);
        box.setAlignment(Pos.CENTER_LEFT);

        return box;
    }

    private Label label(String text, String style) {

        Label label = new Label(text);
        label.getStyleClass().add(style);

        return label;
    }

    private String money(double value) {
        return String.format(Locale.US, "$%,.2f", value);
    }

    private String percent(double value) {
        return String.format(Locale.US, "%.2f%%", value * 100);
    }
}

