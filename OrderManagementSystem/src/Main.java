import java.util.List;
import java.util.Scanner;
import store.*;
import product.*;
import order.*;
import payment.*;
void main() {
        Store store = new Store();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            String choiceLine = scanner.nextLine().trim();

            int choice;
            try {
                choice = Integer.parseInt(choiceLine);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
                System.out.println();
                continue;
            }

            if (choice == 0) {
                System.out.println("Goodbye!");
                break;
            }

            try {
                switch (choice) {
                    case 1 -> handleViewProducts(store);
                    case 2 -> handleCreateOrder(store, scanner);
                    case 3 -> handleAddProductToOrder(store, scanner);
                    case 4 -> handleRemoveProductFromOrder(store, scanner);
                    case 5 -> handleViewOrderDetails(store, scanner);
                    case 6 -> handlePayForOrder(store, scanner);
                    case 7 -> handleShipOrder(store, scanner);
                    case 8 -> handleDeliverOrder(store, scanner);
                    case 9 -> handleCancelOrder(store, scanner);
                    case 10 -> handleViewAllOrders(store);
                    default -> System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }

            System.out.println();
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void handleViewProducts(Store store) {
        System.out.println("--- Product Catalog ---");
        System.out.println("ID Name Price Pricing");
        for (Product p : store.getCatalog()) {
            System.out.printf("%s %s %.2f %s%n",
                    p.getId(),
                    p.getName(),
                    p.getBasePrice(),
                    p.getPricingNote());
        }
    }

    private static void handleCreateOrder(Store store, Scanner scanner) {
        System.out.print("Customer name: ");
        String customerName = scanner.nextLine();
        Order order = store.createOrder(customerName);
        System.out.println("Order " + order.getOrderId() + " created for "
                + order.getCustomerName() + ". Status: " + order.getStatus());
    }

    private static void handleAddProductToOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());

        System.out.print("Product ID: ");
        Product product = store.findProduct(scanner.nextLine());

        System.out.print("Quantity: ");
        int quantity = readInt(scanner);

        OrderItem item = order.addItem(product, quantity);
        System.out.printf("Added %d x %s to %s. Now: quantity %d, line total %.2f%n",
                quantity,
                product.getName(),
                order.getOrderId(),
                item.getQuantity(),
                item.getTotal());
    }

    private static void handleRemoveProductFromOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());

        System.out.print("Product ID: ");
        String productId = scanner.nextLine().trim();

        order.removeItem(productId);
        System.out.printf("Removed %s from %s. New total: %.2f%n",
                productId.toUpperCase(),
                order.getOrderId(),
                order.calculateTotal());
    }

    private static void handleViewOrderDetails(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());

        System.out.println("--------------------------------------------------");
        System.out.println("Order: " + order.getOrderId() + " Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
        System.out.println("--------------------------------------------------");

        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            System.out.println("# Product Qty Line Total");
            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                System.out.printf("%d %s %d %.2f%n",
                        i + 1,
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getTotal());
            }
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Order Total: %.2f%n", order.calculateTotal());

        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.printf("Fee: %.2f | Amount charged: %.2f%n",
                    order.getPaymentFee(),
                    order.getAmountPaid());
        }
    }

    private static void handlePayForOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());

        double orderTotal = order.calculateTotal();
        System.out.printf("Order total: %.2f%n", orderTotal);
        System.out.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
        System.out.print("Choose method: ");

        int methodChoice = readInt(scanner);
        PaymentMethod method;

        switch (methodChoice) {
            case 1 -> method = new CashOnDelivery();
            case 2 -> {
                System.out.print("Card holder name: ");
                String holderName = scanner.nextLine();
                System.out.print("Card number: ");
                String cardNumber = scanner.nextLine().trim();
                System.out.print("Available limit: ");
                double limit = readDouble(scanner);
                method = new CardPayment(holderName, cardNumber, limit);
            }
            case 3 -> {
                System.out.print("Phone number: ");
                String phone = scanner.nextLine().trim();
                System.out.print("Balance: ");
                double balance = readDouble(scanner);
                method = new WalletPayment(phone, balance);
            }
            default -> throw new IllegalArgumentException("Invalid payment method choice.");
        }

        boolean accepted = order.pay(method);
        if (accepted) {
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.printf("Order total: %.2f | Fee: %.2f | Amount charged: %.2f%n",
                    orderTotal,
                    order.getPaymentFee(),
                    order.getAmountPaid());
            System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        } else {
            System.out.println("Payment declined by " + method.getName()
                    + ". Order " + order.getOrderId() + " is still " + order.getStatus() + ".");
        }
    }

    private static void handleShipOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void handleDeliverOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
    }

    private static void handleCancelOrder(Store store, Scanner scanner) {
        System.out.print("Order ID: ");
        Order order = store.findOrder(scanner.nextLine());
        double feeBeforeCancel = order.getPaymentFee();
        double refund = order.cancel();

        System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        if (refund > 0) {
            System.out.printf("Refund: %.2f (the payment fee of %.2f is not refunded)%n",
                    refund,
                    feeBeforeCancel);
        } else {
            System.out.println("No refund is needed.");
        }
    }

    private static void handleViewAllOrders(Store store) {
        List<Order> orders = store.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("--- All Orders ---");
        System.out.println("Order ID Customer Lines Total Status");
        for (Order order : orders) {
            System.out.printf("%s %s %d %.2f %s%n",
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getItems().size(),
                    order.calculateTotal(),
                    order.getStatus());
        }
    }
    private static int readInt(Scanner scanner) {
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }
    private static double readDouble(Scanner scanner) {
        String input = scanner.nextLine().trim();
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }