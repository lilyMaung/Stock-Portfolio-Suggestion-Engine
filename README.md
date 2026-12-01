# Stock Portfolio Suggestion Engine

An educational desktop application that suggests a four-stock portfolio from a user's investment amount and risk profile, using about one year of historical price data. It is built to help beginners see how return, risk, and diversification relate to each other.

> **Educational use only.** This application does not execute trades, does not give financial advice, and does not guarantee returns. Historical performance does not predict future results.

CMPE 165 final project (150 marks).

## Quick links

| Deliverable | Link |
|---|---|
| Final report | [docs/Final_Report.pdf](docs/Final_Report.pdf) *(TODO: confirm file name)* |
| Presentation slides |  **Presentation slides:** [Stock Portfolio Final Presentation](https://github.com/lilyMaung/Stock-Portfolio-Suggestion-Engine/blob/main/Stock%20Portfolio%20Final%20Presentation.pptx) |
| 1-minute Loom demo | **TODO: paste Loom URL here** |
| AI-use disclosure |  **AI-use disclosure:** [AI_USE_DISCLOSURE.md](https://github.com/lilyMaung/Stock-Portfolio-Suggestion-Engine/blob/main/AI_USE_DISCLOSURE.md)

## Team

| Name | Main responsibility |
|---|---|
| Khyber Quraishi | Code |
| Mareli Valverde | Presentation + Report|
| Lily Maung | Presentation + Report |

## What it does

1. The user enters an **investment amount** and picks a **risk profile** (Conservative, Balanced, or Growth).
2. The app analyzes historical prices for 15 stocks across 7 sectors.
3. It suggests **four stocks from at least three sectors**, with a percentage and dollar allocation that totals 100% of the investment.
4. It explains why each stock was chosen and how the risk profile shaped the choice.
5. It compares the suggestion to an equal-weight portfolio, and shows what happens if every selected stock falls 10%.

No login or account is needed.

## Features

- Input validation: blank, negative, zero, and non-numeric amounts show a clear error message.
- Stock table: ticker, company name, sector, historical return, and daily volatility for every available stock.
- Portfolio suggestion: four stocks, percentage and dollar allocations, a pie chart, and a plain-language explanation per stock.
- Comparison with an equal-weight portfolio by historical return and estimated final value (table and bar chart).
- 10% decline scenario showing the estimated loss and the remaining value.
- Educational disclaimer shown on screen.
- No AI API is called while the app runs. All stock selection is done by documented rules in the code.

## Risk profiles and strategy

Each profile ranks all stocks, then picks the top stock from each new sector until three sectors are covered, and fills the fourth slot with the next-best stock. The highest-ranked stock gets the largest weight.

| Profile | How stocks are ranked | Weights (1st to 4th) |
|---|---|---|
| Conservative | Lowest historical volatility first | 35% / 30% / 20% / 15% |
| Balanced | Combined rank of high return and low volatility | 30% / 25% / 25% / 20% |
| Growth | Highest historical return first | 40% / 30% / 20% / 10% |

**Definitions used**

- Historical return = (final adjusted close − initial adjusted close) / initial adjusted close
- Portfolio return = sum of (weight × stock return)
- Volatility = standard deviation of daily returns
- Equal-weight portfolio = the same four selected stocks at 25% each
- 10% decline scenario = loss of 10% of the amount invested, which leaves 90% remaining

## Data source

- **Prices:** Yahoo Finance chart endpoint (`query1.finance.yahoo.com/v8/finance/chart`), daily **adjusted closing prices**, downloaded by `DataDownloader.java`.
- **Period:** 2025-11-01 up to (not including) 2026-11-01.
- **Sectors and company names:** TODO: state exactly how these were obtained. They are currently written into `DataDownloader.java`, using Yahoo Finance sector names.
- **Saved files** (so results are repeatable): `src/main/resources/data/stock_prices.csv` and `src/main/resources/data/stock_sectors.csv`.

**Stocks used (15)**

| Sector | Tickers |
|---|---|
| Technology | AAPL, MSFT, NVDA, AMD |
| Communication Services | GOOGL, META |
| Consumer Cyclical | AMZN, TSLA |
| Financial Services | JPM, BAC |
| Healthcare | JNJ, PFE |
| Consumer Defensive | KO, PG |
| Energy | XOM |

**Data-cleaning steps** (applied in `DataDownloader.java` and `DataLoader.java`)

1. Rows with a missing (null) adjusted close are skipped.
2. Prices that are not finite or not greater than zero are skipped.
3. Only dates inside the stated period are kept.
4. A download is rejected if a stock has fewer than 200 price records.
5. When loading, malformed rows, invalid prices, and stocks with too little history stop the load with an error.
6. Duplicate dates for one ticker keep the last value, and prices are ordered by date.

## Project structure

```
.
├── pom.xml
├── src
│   ├── main
│   │   ├── java/com/portfolio
│   │   │   ├── Main.java              JavaFX entry point
│   │   │   ├── Dashboard.java         user interface
│   │   │   ├── DataDownloader.java    one-time data download (run separately)
│   │   │   ├── DataLoader.java        reads the saved CSV files
│   │   │   ├── Stock.java             stock data, return, volatility
│   │   │   ├── Portfolio.java         allocations, comparison, scenario
│   │   │   ├── PortfolioEngine.java   selects stocks and builds the portfolio
│   │   │   ├── RiskProfile.java       Conservative / Balanced / Growth
│   │   │   ├── RiskStrategy.java      Strategy pattern, one class per profile
│   │   │   └── InputValidator.java    checks the investment amount
│   │   └── resources
│   │       ├── data/                  stock_prices.csv, stock_sectors.csv
│   │       └── style.css
│   └── test/java/com/portfolio        JUnit tests
├── docs                               report, slides, AI-use disclosure, screenshots
└── tests                              saved test results and calculation verification
```

## Setup and run

**Requirements**

- JDK 21 or newer (the code uses `List.getFirst()` and `List.getLast()`)
- Maven 3.8 or newer
- An internet connection only for the first Maven dependency download (and for `DataDownloader` if you refresh the data)

**Steps**

```bash
git clone https://github.com/lilyMaung/Stock-Portfolio-Suggestion-Engine.git
cd Stock-Portfolio-Suggestion-Engine

mvn clean compile
mvn javafx:run          # TODO: confirm this matches the plugin set up in pom.xml
```

The saved CSV files are already in the repo, so the app runs without downloading anything.

**Refresh the data (optional)**

`DataDownloader` writes new CSV files into `src/main/resources/data`. Run its `main` method from your IDE, or:

```bash
mvn compile exec:java -Dexec.mainClass=com.portfolio.DataDownloader   # TODO: confirm exec plugin is configured
```

## Dependencies

| Dependency | Used for |
|---|---|
| JavaFX (controls, graphics) | User interface, tables, charts |
| Gson | Reading the Yahoo Finance JSON in `DataDownloader` |
| JUnit 5 (`junit-jupiter`) | Unit tests |

TODO: copy the exact versions from `pom.xml`.

## Testing

```bash
mvn test
```

- Unit tests are in `src/test/java/com/portfolio`.
- They cover the return and volatility formulas, the weighted portfolio return, 100% allocation, four stocks and three sectors for every profile, the equal-weight comparison, the 10% decline scenario, repeatable results, and invalid input handling.
- Test results are saved in `tests/` (TODO: copy `target/surefire-reports` here after running `mvn test`).
- Hand calculations that check the app's numbers are in `tests/calculation_verification` (TODO: add the spreadsheet).
- Screenshots of each profile and of an invalid-input message are in `docs/screenshots` (TODO: add).

## Limitations

- Suggestions use only past prices from one year, which do not predict the future.
- The stock universe is limited to 15 stocks, and the same stocks are always considered.
- Volatility is measured on daily returns only. It does not account for correlation between stocks.
- Sector labels depend on the data source's naming and are entered by the team.
- The 10% decline scenario applies the same drop to every stock and does not model real market events.

## AI-assisted development

AI tools were used to help with coding, debugging, testing, and documentation. The application does not call any AI service while running, and it does not use AI to select stocks or generate recommendations. See  **AI-use disclosure:** [AI_USE_DISCLOSURE.md](https://github.com/lilyMaung/Stock-Portfolio-Suggestion-Engine/blob/main/AI_USE_DISCLOSURE.md) for details.
