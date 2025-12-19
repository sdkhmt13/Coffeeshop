import java.util.*;
import java.text.SimpleDateFormat;

public class CoffeeShop {
    private static CoffeeShop instance;
    private Scanner scanner;
    private Order currentOrder;
    private List<Order> orderHistory;

    private CoffeeShop() {
        scanner = new Scanner(System.in);
        orderHistory = new ArrayList<>();
    }

    public static CoffeeShop getInstance() {
        if (instance == null) {
            instance = new CoffeeShop();
        }
        return instance;
    }

    public void run() {
        System.out.println("╔══════════════════════════════╗");
        System.out.println("║      ☕ JAVA COFFEE SHOP     ║");
        System.out.println("║      Version 2.0             ║");
        System.out.println("╚══════════════════════════════╝");

        while (true) {
            showMainMenu();
        }
    }

    private void showMainMenu() {
        System.out.println("\n═══════════ MAIN MENU ═══════════");
        System.out.println("1. Create new order");
        System.out.println("2. View current order");
        System.out.println("3. Order history");
        System.out.println("4. Exit");

        int choice = getValidIntInput("Choose: ", 1, 4);

        switch (choice) {
            case 1:
                createNewOrder();
                break;
            case 2:
                viewCurrentOrder();
                break;
            case 3:
                viewOrderHistory();
                break;
            case 4:
                System.out.println("Thank you for visiting! Goodbye!");
                System.exit(0);
        }
    }

    private int getValidIntInput(String prompt, int min, int max) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    System.out.println("❌ Input cannot be empty. Please try again.");
                    continue;
                }

                int value = Integer.parseInt(input);

                if (value < min || value > max) {
                    System.out.println("❌ Please enter a number between " + min + " and " + max);
                    continue;
                }

                return value;

            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number.");
            }
        }
    }

    private void createNewOrder() {
        try {
            currentOrder = new Order();
            System.out.println("\n═══════════ NEW ORDER ═══════════");

            while (true) {
                boolean addingDrinks = true;
                while (addingDrinks) {
                    System.out.println("\nAdd drink:");

                    Drink drink = createDrink();

                    if (drink == null) {
                        System.out.println("❌ Returning to order summary...");
                        break;
                    }

                    drink = addDecorations(drink);
                    if (drink != null) {
                        currentOrder.addDrink(drink);
                        System.out.println("✓ Drink added to order!");
                    } else {
                        System.out.println("❌ Drink canceled.");
                        continue;
                    }

                    System.out.println("\nAdd another drink?");
                    System.out.println("1. Yes");
                    System.out.println("2. No (Show order and options)");

                    int response = getValidIntInput("Choose: ", 1, 2);
                    addingDrinks = (response == 1);
                }

                if (currentOrder.getDrinks().isEmpty()) {
                    System.out.println("\nNo drinks in order. Order canceled.");
                    currentOrder = null;
                    return;
                }

                int result = showOrderSummaryAndOptions();

                switch (result) {
                    case 1:
                        return;
                    case 2:
                        continue;
                    case 3:
                        continue;
                    case 4:
                        currentOrder = null;
                        return;
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Unexpected error while creating order: " + e.getMessage());
            currentOrder = null;
        }
    }

    private int showOrderSummaryAndOptions() {
        System.out.println("\n═══════════ ORDER SUMMARY ═══════════");
        System.out.println(currentOrder);

        System.out.println("\nWhat would you like to do?");
        System.out.println("1. Proceed to payment");
        System.out.println("2. Add more drinks");
        System.out.println("3. Remove a drink from order");
        System.out.println("4. Cancel entire order and return to main menu");

        int confirmation = getValidIntInput("Choose: ", 1, 4);

        switch (confirmation) {
            case 1:
                boolean paymentSuccess = processPayment();
                if (paymentSuccess) {
                    orderHistory.add(currentOrder);
                    System.out.println("\n✅ Order completed! Order number: #" + orderHistory.size());
                    System.out.print("\nPress Enter to return to main menu...");
                    scanner.nextLine();
                    return 1;
                } else {
                    System.out.println("\n❌ Order canceled due to payment error.");
                    currentOrder = null;
                    System.out.print("\nPress Enter to return to main menu...");
                    scanner.nextLine();
                    return 4;
                }
            case 2:
                System.out.println("Adding more drinks...");
                return 2;
            case 3:
                removeDrinkFromOrder();
                if (currentOrder == null) {
                    System.out.print("\nPress Enter to return to main menu...");
                    scanner.nextLine();
                    return 4;
                }
                return 3;
            case 4:
                System.out.println("❌ Entire order canceled. Returning to main menu...");
                currentOrder = null;
                System.out.print("\nPress Enter to return to main menu...");
                scanner.nextLine();
                return 4;
            default:
                return 2;
        }
    }
    private Drink createDrink() {
        System.out.println("\nChoose drink type:");
        System.out.println("1. Espresso - 150tg");
        System.out.println("2. Cappuccino - 180tg");
        System.out.println("3. Latte - 200tg");
        System.out.println("4. Americano - 160tg");
        System.out.println("5. Mochaccino - 220tg");
        System.out.println("0. Cancel and return to order summary");

        int choice = getValidIntInput("Your choice: ", 0, 5);

        if (choice == 0) {
            return null;
        }

        DrinkFactory factory = new BasicDrinkFactory();

        try {
            switch (choice) {
                case 1:
                    return factory.createDrink("espresso", "Espresso", 150);
                case 2:
                    return factory.createDrink("cappuccino", "Cappuccino", 180);
                case 3:
                    return factory.createDrink("latte", "Latte", 200);
                case 4:
                    return factory.createDrink("americano", "Americano", 160);
                case 5:
                    return factory.createDrink("mocha", "Mochaccino", 220);
                default:
                    return null;
            }
        } catch (Exception e) {
            System.out.println("❌ Error creating drink: " + e.getMessage());
            return null;
        }
    }

    private Drink addDecorations(Drink drink) {
        boolean addingDecorations = true;

        while (addingDecorations) {
            System.out.println("\nCurrent drink: " + drink.getDescription());
            System.out.println("Price: " + drink.getCost() + "tg");

            System.out.println("\nAdd topping:");
            System.out.println("1. Milk (+30tg)");
            System.out.println("2. Sugar (+10tg)");
            System.out.println("3. Syrup (+40tg)");
            System.out.println("4. Cinnamon (+20tg)");
            System.out.println("5. Whipped cream (+50tg)");
            System.out.println("6. Finish toppings");
            System.out.println("0. Cancel drink (remove from order)");

            int choice = getValidIntInput("Your choice: ", 0, 6);

            switch (choice) {
                case 0:
                    System.out.println("❌ Drink canceled and removed from order.");
                    return null;
                case 1:
                    drink = new MilkDecorator(drink);
                    System.out.println("✓ Milk added!");
                    break;
                case 2:
                    drink = new SugarDecorator(drink);
                    System.out.println("✓ Sugar added!");
                    break;
                case 3:
                    drink = selectSyrup(drink);
                    if (drink == null) {
                        System.out.println("❌ Syrup selection canceled.");
                    }
                    break;
                case 4:
                    drink = new CinnamonDecorator(drink);
                    System.out.println("✓ Cinnamon added!");
                    break;
                case 5:
                    drink = new WhippedCreamDecorator(drink);
                    System.out.println("✓ Whipped cream added!");
                    break;
                case 6:
                    addingDecorations = false;
                    break;
            }
        }

        return drink;
    }

    private Drink selectSyrup(Drink drink) {
        while (true) {
            System.out.println("\nChoose syrup:");
            System.out.println("1. Vanilla");
            System.out.println("2. Caramel");
            System.out.println("3. Chocolate");
            System.out.println("0. Cancel syrup");

            try {
                System.out.print("Your choice: ");
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    System.out.println("❌ Input cannot be empty.");
                    continue;
                }

                int choice = Integer.parseInt(input);

                switch (choice) {
                    case 0:
                        System.out.println("❌ Syrup selection canceled.");
                        return drink;
                    case 1:
                        drink = new SyrupDecorator(drink, "vanilla");
                        System.out.println("✓ Vanilla syrup added!");
                        return drink;
                    case 2:
                        drink = new SyrupDecorator(drink, "caramel");
                        System.out.println("✓ Caramel syrup added!");
                        return drink;
                    case 3:
                        drink = new SyrupDecorator(drink, "chocolate");
                        System.out.println("✓ Chocolate syrup added!");
                        return drink;
                    default:
                        System.out.println("❌ Please enter a number between 0 and 3");
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Please enter a valid number.");
            }
        }
    }

    private void removeDrinkFromOrder() {
        if (currentOrder == null || currentOrder.getDrinks().isEmpty()) {
            System.out.println("❌ No drinks to remove.");
            return;
        }

        System.out.println("\n═══════════ REMOVE DRINK ═══════════");
        System.out.println(currentOrder);

        System.out.println("\nWhich drink would you like to remove?");
        System.out.println("0. Cancel (go back to order summary)");

        List<Drink> drinks = currentOrder.getDrinks();
        for (int i = 0; i < drinks.size(); i++) {
            System.out.println((i + 1) + ". " + drinks.get(i).getDescription() + " - " + drinks.get(i).getCost() + "tg");
        }

        int choice = getValidIntInput("Your choice: ", 0, drinks.size());

        if (choice == 0) {
            System.out.println("❌ Drink removal canceled.");
            return;
        }

        Drink removedDrink = drinks.get(choice - 1);
        drinks.remove(choice - 1);

        System.out.println("❌ Removed: " + removedDrink.getDescription());

        if (drinks.isEmpty()) {
            System.out.println("\nNo drinks left in order. Order canceled.");
            currentOrder = null;
        } else {
            System.out.println("\nReturning to order summary...");
        }
    }

    private boolean processPayment() {
        System.out.println("\n═══════════ PAYMENT ═══════════");
        System.out.println("Total amount: " + currentOrder.getTotalCost() + "tg");

        System.out.println("\n═══════════ FINAL ORDER REVIEW ═══════════");
        System.out.println(currentOrder);

        System.out.println("\nChoose payment method:");
        System.out.println("1. Cash");
        System.out.println("2. Card");
        System.out.println("3. Mobile payment");
        System.out.println("0. Cancel order and return to main menu");

        int choice = getValidIntInput("Your choice: ", 0, 3);

        if (choice == 0) {
            System.out.println("❌ Order payment canceled. Returning to main menu...");
            return false;
        }

        PaymentStrategy strategy;

        switch (choice) {
            case 1:
                strategy = new CashPayment();
                break;
            case 2:
                strategy = new CardPayment();
                break;
            case 3:
                strategy = new MobilePayment();
                break;
            default:
                System.out.println("❌ Invalid choice, using cash payment.");
                strategy = new CashPayment();
        }

        boolean success = strategy.pay(currentOrder.getTotalCost());

        if (success) {
            currentOrder.setPaymentMethod(strategy.getMethodName());
            System.out.println("✅ Payment successful!");
            return true;
        } else {
            System.out.println("❌ Payment error.");

            System.out.println("\nTry another payment method?");
            System.out.println("1. Yes");
            System.out.println("2. No (cancel order)");

            int retry = getValidIntInput("Choose: ", 1, 2);

            if (retry == 1) {
                return processPayment();
            } else {
                return false;
            }
        }
    }

    private void viewCurrentOrder() {
        if (currentOrder == null || currentOrder.getDrinks().isEmpty()) {
            System.out.println("❌ No active order.");
        } else {
            System.out.println("\n═══════════ CURRENT ORDER ═══════════");
            System.out.println(currentOrder);
        }

        System.out.print("\nPress Enter to return to main menu...");
        scanner.nextLine();
    }

    private void viewOrderHistory() {
        if (orderHistory.isEmpty()) {
            System.out.println("❌ Order history is empty.");
        } else {
            System.out.println("\n═══════════ ORDER HISTORY ═══════════");
            for (int i = 0; i < orderHistory.size(); i++) {
                System.out.println("\nOrder #" + (i + 1) + ":");
                System.out.println(orderHistory.get(i));
                System.out.println("─".repeat(40));
            }
        }

        System.out.print("\nPress Enter to return to main menu...");
        scanner.nextLine();
    }

    public static void main(String[] args) {
        CoffeeShop shop = CoffeeShop.getInstance();
        shop.run();
    }
}

class Order {
    private List<Drink> drinks;
    private String paymentMethod;
    private Date orderDate;

    public Order() {
        drinks = new ArrayList<>();
        orderDate = new Date();
    }

    public void addDrink(Drink drink) {
        drinks.add(drink);
    }

    public List<Drink> getDrinks() {
        return drinks;
    }

    public int getTotalCost() {
        int total = 0;
        for (Drink drink : drinks) {
            total += drink.getCost();
        }
        return total;
    }

    public void setPaymentMethod(String method) {
        this.paymentMethod = method;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
        sb.append("Date: ").append(sdf.format(orderDate)).append("\n");
        sb.append("═".repeat(40)).append("\n");

        for (int i = 0; i < drinks.size(); i++) {
            sb.append(i + 1).append(". ").append(drinks.get(i).getDescription())
                    .append(" - ").append(drinks.get(i).getCost()).append("tg\n");
        }

        sb.append("═".repeat(40)).append("\n");
        sb.append("Total: ").append(getTotalCost()).append("tg\n");

        if (paymentMethod != null) {
            sb.append("Payment method: ").append(paymentMethod);
        }

        return sb.toString();
    }
}

interface Drink {
    String getDescription();
    int getCost();
}

abstract class BaseDrink implements Drink {
    protected String description;
    protected int cost;

    public BaseDrink(String description, int cost) {
        this.description = description;
        this.cost = cost;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public int getCost() {
        return cost;
    }
}

class Espresso extends BaseDrink {
    public Espresso() {
        super("Espresso", 150);
    }
}

class Cappuccino extends BaseDrink {
    public Cappuccino() {
        super("Cappuccino", 180);
    }
}

class Latte extends BaseDrink {
    public Latte() {
        super("Latte", 200);
    }
}

class Americano extends BaseDrink {
    public Americano() {
        super("Americano", 160);
    }
}

class Mocha extends BaseDrink {
    public Mocha() {
        super("Mochaccino", 220);
    }
}

//FACTORY METHOD
interface DrinkFactory {
    Drink createDrink(String type, String name, int basePrice);
}

class BasicDrinkFactory implements DrinkFactory {
    @Override
    public Drink createDrink(String type, String name, int basePrice) {
        switch (type.toLowerCase()) {
            case "espresso":
                return new Espresso();
            case "cappuccino":
                return new Cappuccino();
            case "latte":
                return new Latte();
            case "americano":
                return new Americano();
            case "mocha":
                return new Mocha();
            default:
                throw new IllegalArgumentException("Unknown drink type: " + type);
        }
    }
}

//DECORATOR
abstract class DrinkDecorator implements Drink {
    protected Drink decoratedDrink;

    public DrinkDecorator(Drink drink) {
        this.decoratedDrink = drink;
    }

    @Override
    public String getDescription() {
        return decoratedDrink.getDescription();
    }

    @Override
    public int getCost() {
        return decoratedDrink.getCost();
    }
}

class MilkDecorator extends DrinkDecorator {
    public MilkDecorator(Drink drink) {
        super(drink);
    }

    @Override
    public String getDescription() {
        return decoratedDrink.getDescription() + ", milk";
    }

    @Override
    public int getCost() {
        return decoratedDrink.getCost() + 30;
    }
}

class SugarDecorator extends DrinkDecorator {
    public SugarDecorator(Drink drink) {
        super(drink);
    }

    @Override
    public String getDescription() {
        return decoratedDrink.getDescription() + ", sugar";
    }

    @Override
    public int getCost() {
        return decoratedDrink.getCost() + 10;
    }
}

class SyrupDecorator extends DrinkDecorator {
    private String syrupType;

    public SyrupDecorator(Drink drink, String syrupType) {
        super(drink);
        this.syrupType = syrupType;
    }

    @Override
    public String getDescription() {
        return decoratedDrink.getDescription() + ", " + syrupType + " syrup";
    }

    @Override
    public int getCost() {
        return decoratedDrink.getCost() + 40;
    }
}

class CinnamonDecorator extends DrinkDecorator {
    public CinnamonDecorator(Drink drink) {
        super(drink);
    }

    @Override
    public String getDescription() {
        return decoratedDrink.getDescription() + ", cinnamon";
    }

    @Override
    public int getCost() {
        return decoratedDrink.getCost() + 20;
    }
}

class WhippedCreamDecorator extends DrinkDecorator {
    public WhippedCreamDecorator(Drink drink) {
        super(drink);
    }

    @Override
    public String getDescription() {
        return decoratedDrink.getDescription() + ", whipped cream";
    }

    @Override
    public int getCost() {
        return decoratedDrink.getCost() + 50;
    }
}

//STRATEGY
interface PaymentStrategy {
    boolean pay(int amount);
    String getMethodName();
}

class CashPayment implements PaymentStrategy {
    @Override
    public boolean pay(int amount) {
        System.out.println("\n--- Cash Payment ---");
        System.out.println("Cash payment: " + amount + "tg");
        System.out.println("✅ Payment accepted!");
        return true;
    }

    @Override
    public String getMethodName() {
        return "Cash";
    }
}

class CardPayment implements PaymentStrategy {
    private Scanner scanner = new Scanner(System.in);

    @Override
    public boolean pay(int amount) {
        try {
            System.out.println("\n--- Card Payment ---");

            String cardNumber;
            while (true) {
                System.out.print("Enter card number (16 digits): ");
                cardNumber = scanner.nextLine().replaceAll("\\s+", "");

                if (cardNumber.length() == 16 && cardNumber.matches("\\d+")) {
                    break;
                }
                System.out.println("❌ Invalid card number. Must be 16 digits.");
            }

            String expiryDate;
            while (true) {
                System.out.print("Enter expiry date (MM/YY): ");
                expiryDate = scanner.nextLine();

                if (expiryDate.matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
                    break;
                }
                System.out.println("❌ Invalid format. Use MM/YY (e.g., 12/25)");
            }

            String cvv;
            while (true) {
                System.out.print("Enter CVV (3 digits): ");
                cvv = scanner.nextLine();

                if (cvv.matches("\\d{3}")) {
                    break;
                }
                System.out.println("❌ Invalid CVV. Must be 3 digits.");
            }

            System.out.println("Processing payment " + amount + "tg...");

            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println("✅ Card ****" + cardNumber.substring(cardNumber.length() - 4) + " paid successfully!");
            return true;

        } catch (Exception e) {
            System.out.println("❌ Card payment error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getMethodName() {
        return "Card";
    }
}

class MobilePayment implements PaymentStrategy {
    @Override
    public boolean pay(int amount) {
        try {
            System.out.println("\n--- Mobile Payment ---");
            System.out.println("Amount to pay: " + amount + "tg");
            System.out.println("Generated QR code for payment:");
            System.out.println("┌──────────────────┐");
            System.out.println("│ ██  ████ ██ ████ │");
            System.out.println("│ ████  ██  ██  ██ │");
            System.out.println("│ ██  ████ ██ ████ │");
            System.out.println("│ ████  ██  ██  ██ │");
            System.out.println("└──────────────────┘");
            System.out.println("Scan QR code through banking app");

            System.out.println("\nConfirm payment:");
            System.out.println("1. Payment completed");
            System.out.println("2. Cancel payment");

            Scanner scanner = new Scanner(System.in);
            int response = 0;

            while (true) {
                try {
                    System.out.print("Choose: ");
                    response = Integer.parseInt(scanner.nextLine());
                    if (response == 1 || response == 2) {
                        break;
                    }
                    System.out.println("❌ Please choose 1 or 2");
                } catch (NumberFormatException e) {
                    System.out.println("❌ Please enter number 1 or 2");
                }
            }

            if (response == 1) {
                System.out.println("✅ Mobile payment successful!");
                return true;
            } else {
                System.out.println("❌ Mobile payment canceled");
                return false;
            }

        } catch (Exception e) {
            System.out.println("❌ Mobile payment error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getMethodName() {
        return "Mobile Payment";
    }
}