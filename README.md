# E-Commerce Shopping Cart System

## Project overview

A Core Java application, with a console demo and a simple graphical window, that models a small online shop. It sells grocery, electronics and clothing products, each with its own discount, and lets a customer manage a shopping cart. Its main purpose is to show object-oriented programming (OOP) concepts in a practical example.

## Features

- Three product categories with different discounts: Grocery 5%, Electronics 10%, Clothing 15%
- Add, update and remove cart items, show the cart, and clear it
- Adding the same product again increases its quantity instead of creating a duplicate
- Stock checks whenever a quantity is added or changed
- Refunds for clothing products only
- Clear error messages for invalid operations
- A graphical window for using the shop with buttons and tables

## Technology stack

| Item | Choice |
|---|---|
| Language | Java 17 or later |
| Build tool | Maven |
| Graphical window | Swing (included with Java) |
| Tests | JUnit 5 (the only dependency, used for tests only) |
| IDE | IntelliJ IDEA |

## Package structure

The project root is the folder that contains `pom.xml` (here `ecommerce_activity`). The Maven project itself is named `ECommerceSystem`.

```text
├── pom.xml
├── README.md
├── sample-output.txt
└── src/
    ├── main/java/com/ecommerce/
    │   ├── interfaces/
    │   │   ├── Discountable.java
    │   │   └── Refundable.java
    │   ├── model/
    │   │   ├── Product.java
    │   │   ├── Grocery.java
    │   │   ├── Electronics.java
    │   │   └── Clothing.java
    │   ├── cart/
    │   │   ├── CartItem.java
    │   │   └── ShoppingCart.java
    │   ├── ui/
    │   │   ├── ShopApp.java
    │   │   └── ShopPanel.java
    │   └── main/
    │       └── Main.java
    └── test/java/com/ecommerce/
        ├── model/ProductTest.java
        └── cart/ShoppingCartTest.java
```

## OOP concepts demonstrated

| Concept | Where to look |
|---|---|
| Abstraction | `Product` is abstract: it says every product has a category and a discount, but not what they are |
| Inheritance | `Grocery`, `Electronics` and `Clothing` extend `Product` and reuse its fields and methods |
| Polymorphism | `Product tShirt = new Clothing(...)` uses the parent type, but Java runs the `Clothing` version of `calculateDiscount()` |
| Encapsulation | Fields are private. Cart quantities can only change through methods that check them first |
| Interfaces | `Discountable` applies to every product, `Refundable` only to clothing |
| Composition | A `ShoppingCart` has many `CartItem` objects, and each `CartItem` has a `Product` |
| Collections | `ShoppingCart` stores its items in an `ArrayList<CartItem>` |

## Explanation of each class and interface

| Type | Responsibility |
|---|---|
| `Discountable` | Promises a `calculateDiscount()` method that returns the discount amount for one unit |
| `Refundable` | Promises `isRefundable()` and `processRefund()` |
| `Product` | Holds and validates the shared product data, and calculates the final price |
| `Grocery` | Product with a 5% discount |
| `Electronics` | Product with a 10% discount |
| `Clothing` | Product with a 15% discount that also implements `Refundable` |
| `CartItem` | One product plus the quantity the customer wants; calculates the subtotal |
| `ShoppingCart` | Manages the cart items and calculates the total |
| `Main` | Creates sample data, demonstrates every operation and prints error messages |
| `ShopApp` | Opens the graphical window with the sample products |
| `ShopPanel` | Shows the products and the cart, and connects the buttons to `ShoppingCart` |

## Design decisions

- **Why are there two interfaces?** Every product has a discount, but only clothing can be refunded. With a separate `Refundable` interface, grocery and electronics classes have no refund method to call by mistake.
- **Why check `instanceof Refundable` and not `instanceof Clothing`?** The refund code cares about what a product can do, not which class it is. A new refundable category would work without changing that code.
- **Why are there two quantities?** `Product.stockQuantity` is what the shop has. `CartItem.quantity` is what the customer wants. Adding to the cart checks the stock but does not reduce it, because that would happen at checkout, which this project does not include.
- **Why throw exceptions?** Invalid input throws an `IllegalArgumentException`, and updating an empty cart throws an `IllegalStateException`, so mistakes cannot be silently ignored. `Main` catches them and prints the message.
- **What happens when removing a product that is not in the cart, or when the cart is empty?** `removeItem()` prints a message and returns `false`.
- **Can a quantity be set to zero?** No. `updateQuantity(id, 0)` is rejected; use `removeItem(id)` instead.
- **What does `getTotalItems()` count?** Units, not cart lines: 2 bags of rice and 3 T-shirts give 5.
- **Why `double` for money?** It keeps the example simple. Real payment systems normally use `BigDecimal`, because `double` can have tiny rounding errors.

## Open the project in IntelliJ IDEA

1. Choose **File > Open** and select the folder that contains `pom.xml`.
2. If IntelliJ asks, choose to load it as a **Maven project**. If the folder is already open, right-click `pom.xml` and choose **Add as Maven Project**.
3. In **File > Project Structure > Project**, select an SDK of version 17 or later.
4. Open `src/main/java/com/ecommerce/main/Main.java` and click the green run arrow next to `main`. For the graphical window, do the same with `src/main/java/com/ecommerce/ui/ShopApp.java`.

## Compile and run with Maven

Run these commands in the folder that contains `pom.xml`:

```bash
mvn clean compile        # compile
mvn test                 # run the unit tests
mvn compile exec:java    # compile and run the application
```

To open the graphical window instead of the console demo:

```bash
mvn compile exec:java -Dmain.class=com.ecommerce.ui.ShopApp
```

To build and run a JAR file:

```bash
mvn clean package
java -jar target/ECommerceSystem-1.0.0.jar
```

## Sample console output

This is the output of a real run, also saved in `sample-output.txt`.

```text
=== 1. Create product objects ===
3 products created.

=== 2. Display all products ===
ID: 101 | Rice 5KG   | Grocery     | Price: 2,500.00 | Discount: 125.00 | Final: 2,375.00 | Stock: 100
ID: 102 | HP Laptop  | Electronics | Price: 250,000.00 | Discount: 25,000.00 | Final: 225,000.00 | Stock: 10
ID: 103 | T-Shirt    | Clothing    | Price: 3,000.00 | Discount: 450.00 | Final: 2,550.00 | Stock: 50

=== 3. Create a shopping cart ===
The shopping cart is empty.

=== 4-6. Add products to the cart ===
Added 2 x Rice 5KG.
Added 1 x HP Laptop.
Added 3 x T-Shirt.

=== 7. Add the same product again (quantity goes from 2 to 5) ===
Added 3 x Rice 5KG.

=== 8. Display the shopping cart ===
-------------------------------------------------------------------------------------------
ID    Name         Category       Unit Price     Discount  Final Price   Qty       Subtotal
-------------------------------------------------------------------------------------------
101   Rice 5KG     Grocery          2,500.00       125.00     2,375.00     5      11,875.00
102   HP Laptop    Electronics    250,000.00    25,000.00   225,000.00     1     225,000.00
103   T-Shirt      Clothing         3,000.00       450.00     2,550.00     3       7,650.00
-------------------------------------------------------------------------------------------
Total items: 9 | Total cart amount: 244,525.00

=== 9. Calculate the total ===
Cart total: 244,525.00

=== 10. Update a quantity (T-Shirt from 3 to 5) ===
Quantity of product 103 updated to 5.

=== 11. Remove a product ===
HP Laptop was removed from the cart.

=== 12. Display the updated cart ===
-------------------------------------------------------------------------------------------
ID    Name         Category       Unit Price     Discount  Final Price   Qty       Subtotal
-------------------------------------------------------------------------------------------
101   Rice 5KG     Grocery          2,500.00       125.00     2,375.00     5      11,875.00
103   T-Shirt      Clothing         3,000.00       450.00     2,550.00     5      12,750.00
-------------------------------------------------------------------------------------------
Total items: 10 | Total cart amount: 24,625.00

=== 13. Refund a clothing product ===
SUCCESS: Refund of 2,550.00 per unit processed for T-Shirt.

=== 14. Try to refund grocery and electronics products ===
FAILED: Rice 5KG cannot be refunded (Grocery products are not refundable).
FAILED: HP Laptop cannot be refunded (Electronics products are not refundable).

=== Extra: invalid operations are reported, not ignored ===
ERROR: Not enough stock for HP Laptop: requested 11, available 10.
ERROR: Not enough stock for Rice 5KG: 5 already in cart, only 95 more can be added, but requested 96.
ERROR: Quantity must be greater than zero, but was -1.
ERROR: Product must not be null.
ERROR: Quantity cannot be zero. Use removeItem() to remove a product.
Product ID 999 is not in the cart. Nothing was removed.
ERROR: Price must be zero or more, but was -300.0.

=== 15. Clear the shopping cart ===
The shopping cart is empty.
Cart total: 0.00
ERROR: The shopping cart is empty. There is nothing to update.
The shopping cart is empty. Nothing was removed.
```
