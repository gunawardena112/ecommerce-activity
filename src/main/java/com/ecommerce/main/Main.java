package com.ecommerce.main;

import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.interfaces.Refundable;
import com.ecommerce.model.Clothing;
import com.ecommerce.model.Electronics;
import com.ecommerce.model.Grocery;
import com.ecommerce.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs a step-by-step demonstration of the shopping cart system.
 *
 * <p>Main only tells the story. The rules live in the model and cart classes.</p>
 */
public class Main {

    public static void main(String[] args) {
        // Polymorphism: each variable has the parent type but holds a child object.
        printStep("1. Create product objects");
        Product rice = new Grocery(101, "Rice 5KG", 2500, 100);
        Product laptop = new Electronics(102, "HP Laptop", 250000, 10);
        Product tShirt = new Clothing(103, "T-Shirt", 3000, 50);

        List<Product> products = new ArrayList<>();
        products.add(rice);
        products.add(laptop);
        products.add(tShirt);
        System.out.println(products.size() + " products created.");

        printStep("2. Display all products");
        for (Product product : products) {
            product.displayProduct();
        }

        printStep("3. Create a shopping cart");
        ShoppingCart cart = new ShoppingCart();
        cart.displayCart();

        printStep("4-6. Add products to the cart");
        addToCart(cart, rice, 2);
        addToCart(cart, laptop, 1);
        addToCart(cart, tShirt, 3);

        printStep("7. Add the same product again (quantity goes from 2 to 5)");
        addToCart(cart, rice, 3);

        printStep("8. Display the shopping cart");
        cart.displayCart();

        printStep("9. Calculate the total");
        System.out.printf("Cart total: %,.2f%n", cart.calculateTotal());

        printStep("10. Update a quantity (T-Shirt from 3 to 5)");
        updateCart(cart, tShirt.getProductId(), 5);

        printStep("11. Remove a product");
        cart.removeItem(laptop.getProductId());

        printStep("12. Display the updated cart");
        cart.displayCart();

        printStep("13. Refund a clothing product");
        requestRefund(tShirt);

        printStep("14. Try to refund grocery and electronics products");
        requestRefund(rice);
        requestRefund(laptop);

        printStep("Extra: invalid operations are reported, not ignored");
        addToCart(cart, laptop, 11);
        addToCart(cart, rice, 96);
        addToCart(cart, rice, -1);
        addToCart(cart, null, 1);
        updateCart(cart, rice.getProductId(), 0);
        cart.removeItem(999);
        createInvalidProduct();

        printStep("15. Clear the shopping cart");
        cart.clearCart();
        cart.displayCart();
        System.out.printf("Cart total: %,.2f%n", cart.calculateTotal());
        updateCart(cart, rice.getProductId(), 1);
        cart.removeItem(rice.getProductId());
    }

    /** Adds a product and prints either a success message or the reason it was rejected. */
    private static void addToCart(ShoppingCart cart, Product product, int quantity) {
        try {
            cart.addItem(product, quantity);
            System.out.println("Added " + quantity + " x " + product.getProductName() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /** Updates a quantity and prints either a success message or the reason it was rejected. */
    private static void updateCart(ShoppingCart cart, int productId, int newQuantity) {
        try {
            cart.updateQuantity(productId, newQuantity);
            System.out.println("Quantity of product " + productId + " updated to " + newQuantity + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Refunds a product only if it is Refundable.
     *
     * <p>The check is about what the product CAN DO (the interface), not which class it is.
     * A new refundable category would work here without changing this method.</p>
     */
    private static void requestRefund(Product product) {
        // If the check passes, "refundable" is the same object seen as a Refundable.
        if (product instanceof Refundable refundable && refundable.isRefundable()) {
            refundable.processRefund();
        } else {
            System.out.println("FAILED: " + product.getProductName() + " cannot be refunded ("
                    + product.getCategory() + " products are not refundable).");
        }
    }

    /** Shows that the Product constructor refuses invalid data. */
    private static void createInvalidProduct() {
        try {
            new Grocery(104, "Sugar 1KG", -300, 20);
        } catch (IllegalArgumentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void printStep(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
