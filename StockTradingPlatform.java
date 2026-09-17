import java.util.*;

/**
 * StockTradingPlatform.java
 *
 * A simple console-based stock trading simulator.
 * Demonstrates: classes, encapsulation, collections (HashMap),
 * loops, switch statements, and basic input handling.
 *
 * Run with:
 *   javac StockTradingPlatform.java
 *   java StockTradingPlatform
 */
public class StockTradingPlatform {

    // ==========================================================
    // 1. STOCK CLASS
    // ==========================================================
    static class Stock {
        private String symbol;
        private String name;
        private double price;

        public Stock(String symbol, String name, double price) {
            this.symbol = symbol;
            this.name = name;
            this.price = price;
        }

        public String getSymbol() {
            return symbol;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        // Simulates market movement by randomly changing the price
        // by up to +/- 5% each time it's called.
        public void fluctuatePrice() {
            double changePercent = (Math.random() * 10) - 5; // range: -5 to +5
            double newPrice = price + (price * changePercent / 100.0);
            // Keep price from going below 1.0 to avoid unrealistic values
            price = Math.max(1.0, round2(newPrice));
        }

        private double round2(double value) {
            return Math.round(value * 100.0) / 100.0;
        }
    }

    // ==========================================================
    // 2. PORTFOLIO / USER CLASS
    // ==========================================================
    static class Portfolio {
        private double cashBalance;
        // Maps stock symbol -> number of shares owned
        private Map<String, Integer> holdings;

        public Portfolio(double startingCash) {
            this.cashBalance = startingCash;
            this.holdings = new HashMap<>();
        }

        public double getCashBalance() {
            return cashBalance;
        }

        public int getSharesOwned(String symbol) {
            return holdings.getOrDefault(symbol, 0);
        }

        public boolean buy(Stock stock, int quantity) {
            double totalCost = stock.getPrice() * quantity;
            if (totalCost > cashBalance) {
                System.out.println("❌ Not enough cash. You need $" + String.format("%.2f", totalCost)
                        + " but only have $" + String.format("%.2f", cashBalance) + ".");
                return false;
            }
            cashBalance -= totalCost;
            holdings.put(stock.getSymbol(), holdings.getOrDefault(stock.getSymbol(), 0) + quantity);
            System.out.println("✅ Bought " + quantity + " share(s) of " + stock.getSymbol()
                    + " for $" + String.format("%.2f", totalCost));
            return true;
        }

        public boolean sell(Stock stock, int quantity) {
            int owned = holdings.getOrDefault(stock.getSymbol(), 0);
            if (quantity > owned) {
                System.out.println("❌ You only own " + owned + " share(s) of " + stock.getSymbol() + ".");
                return false;
            }
            double totalGain = stock.getPrice() * quantity;
            cashBalance += totalGain;
            int remaining = owned - quantity;
            if (remaining == 0) {
                holdings.remove(stock.getSymbol());
            } else {
                holdings.put(stock.getSymbol(), remaining);
            }
            System.out.println("✅ Sold " + quantity + " share(s) of " + stock.getSymbol()
                    + " for $" + String.format("%.2f", totalGain));
            return true;
        }

        // Calculates total portfolio value: cash + value of all held shares
        public double getTotalValue(Map<String, Stock> market) {
            double total = cashBalance;
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                Stock stock = market.get(entry.getKey());
                if (stock != null) {
                    total += stock.getPrice() * entry.getValue();
                }
            }
            return total;
        }

        public void printHoldings(Map<String, Stock> market) {
            if (holdings.isEmpty()) {
                System.out.println("You don't own any shares yet.");
                return;
            }
            System.out.println("-----------------------------------------------------");
            System.out.printf("%-8s %-20s %-8s %-12s %-12s%n",
                    "Symbol", "Name", "Shares", "Price", "Value");
            System.out.println("-----------------------------------------------------");
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                Stock stock = market.get(entry.getKey());
                if (stock == null) continue;
                double value = stock.getPrice() * entry.getValue();
                System.out.printf("%-8s %-20s %-8d $%-11.2f $%-11.2f%n",
                        stock.getSymbol(), stock.getName(), entry.getValue(),
                        stock.getPrice(), value);
            }
            System.out.println("-----------------------------------------------------");
        }
    }

    // ==========================================================
    // MAIN CLASS WITH MENU LOOP
    // ==========================================================
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 3. MARKET DATA SETUP
        Map<String, Stock> market = new LinkedHashMap<>();
        addStock(market, "AAPL", "Apple Inc.", 180.00);
        addStock(market, "GOOG", "Alphabet Inc.", 140.00);
        addStock(market, "MSFT", "Microsoft Corp.", 330.00);
        addStock(market, "AMZN", "Amazon.com Inc.", 145.00);
        addStock(market, "TSLA", "Tesla Inc.", 250.00);

        Portfolio portfolio = new Portfolio(10000.00); // starting cash: $10,000

        boolean running = true;
        while (running) {
            // Simulate live market movement before showing the menu each time
            for (Stock stock : market.values()) {
                stock.fluctuatePrice();
            }

            printMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewMarket(market);
                    break;
                case "2":
                    buyStock(scanner, market, portfolio);
                    break;
                case "3":
                    sellStock(scanner, market, portfolio);
                    break;
                case "4":
                    viewPortfolio(market, portfolio);
                    break;
                case "5":
                    System.out.println("Thanks for trading! Goodbye 👋");
                    running = false;
                    break;
                default:
                    System.out.println("⚠️  Invalid choice. Please enter a number from 1 to 5.");
            }
            System.out.println(); // spacing between actions
        }

        scanner.close();
    }

    // ---------------- Helper methods ----------------

    private static void addStock(Map<String, Stock> market, String symbol, String name, double price) {
        market.put(symbol, new Stock(symbol, name, price));
    }

    private static void printMenu() {
        System.out.println("============ STOCK TRADING PLATFORM ============");
        System.out.println("1. View Market");
        System.out.println("2. Buy Stock");
        System.out.println("3. Sell Stock");
        System.out.println("4. View Portfolio");
        System.out.println("5. Exit");
        System.out.println("==================================================");
    }

    // 3. MARKET DATA DISPLAY
    private static void viewMarket(Map<String, Stock> market) {
        System.out.println("\n---------------- MARKET DATA ----------------");
        System.out.printf("%-8s %-20s %-10s%n", "Symbol", "Name", "Price");
        System.out.println("-----------------------------------------------");
        for (Stock stock : market.values()) {
            System.out.printf("%-8s %-20s $%-9.2f%n", stock.getSymbol(), stock.getName(), stock.getPrice());
        }
        System.out.println("-----------------------------------------------");
    }

    // 4. BUY ACTION
    private static void buyStock(Scanner scanner, Map<String, Stock> market, Portfolio portfolio) {
        viewMarket(market);
        System.out.print("Enter the stock symbol to buy: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.get(symbol);
        if (stock == null) {
            System.out.println("❌ Stock symbol not found.");
            return;
        }

        System.out.print("Enter quantity to buy: ");
        int quantity = readPositiveInt(scanner);
        if (quantity <= 0) {
            System.out.println("❌ Quantity must be greater than zero.");
            return;
        }

        portfolio.buy(stock, quantity);
    }

    // 4. SELL ACTION
    private static void sellStock(Scanner scanner, Map<String, Stock> market, Portfolio portfolio) {
        System.out.print("Enter the stock symbol to sell: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.get(symbol);
        if (stock == null) {
            System.out.println("❌ Stock symbol not found.");
            return;
        }

        System.out.println("You currently own " + portfolio.getSharesOwned(symbol) + " share(s) of " + symbol + ".");
        System.out.print("Enter quantity to sell: ");
        int quantity = readPositiveInt(scanner);
        if (quantity <= 0) {
            System.out.println("❌ Quantity must be greater than zero.");
            return;
        }

        portfolio.sell(stock, quantity);
    }

    // View portfolio: cash, holdings, total value
    private static void viewPortfolio(Map<String, Stock> market, Portfolio portfolio) {
        System.out.println("\n---------------- YOUR PORTFOLIO ----------------");
        System.out.printf("Cash Balance: $%.2f%n", portfolio.getCashBalance());
        System.out.println();
        portfolio.printHoldings(market);
        System.out.printf("Total Portfolio Value: $%.2f%n", portfolio.getTotalValue(market));
        System.out.println("-------------------------------------------------");
    }

    // Safely reads a positive integer from the console, re-prompting on invalid input
    private static int readPositiveInt(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                return value;
            } catch (NumberFormatException e) {
                System.out.print("⚠️  Please enter a valid whole number: ");
            }
        }
    }
}
