package com.ecommerce.cart;

import com.ecommerce.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Holds the products a customer wants to buy.
 *
 * <p>The cart only checks stock; it never reduces it. Stock would go down at checkout,
 * which is not part of this project.</p>
 */
public class ShoppingCart {

    private static final String LINE = "-".repeat(91);

    private final ArrayList<CartItem> cartItems;

    public ShoppingCart() {
        this.cartItems = new ArrayList<>();
    }

    /**
     * Adds a product. If it is already in the cart, its quantity is increased instead of
     * creating a second entry. Products are matched by product ID.
     *
     * @throws IllegalArgumentException if the product is null, the quantity is not
     *                                  positive, or there is not enough stock
     */
    public void addItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }

        CartItem existingItem = findItem(product.getProductId());
        if (existingItem == null) {
            // The CartItem constructor validates the quantity and the stock.
            cartItems.add(new CartItem(product, quantity));
            return;
        }

        // Check the added amount itself: adding -1 to 3 would otherwise look like a valid 2.
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero, but was " + quantity + ".");
        }
        int availableToAdd = existingItem.getProduct().getStockQuantity() - existingItem.getQuantity();
        if (quantity > availableToAdd) {
            throw new IllegalArgumentException("Not enough stock for " + product.getProductName()
                    + ": " + existingItem.getQuantity() + " already in cart, only "
                    + availableToAdd + " more can be added, but requested " + quantity + ".");
        }
        existingItem.setQuantity(existingItem.getQuantity() + quantity);
    }

    /**
     * Removes a product from the cart and prints what happened.
     *
     * @return true if the product was removed, false if it was not in the cart
     * @throws IllegalArgumentException if the product ID is not positive
     */
    public boolean removeItem(int productId) {
        validateProductId(productId);
        if (isEmpty()) {
            System.out.println("The shopping cart is empty. Nothing was removed.");
            return false;
        }

        CartItem item = findItem(productId);
        if (item == null) {
            System.out.println("Product ID " + productId + " is not in the cart. Nothing was removed.");
            return false;
        }
        cartItems.remove(item);
        System.out.println(item.getProduct().getProductName() + " was removed from the cart.");
        return true;
    }

    /**
     * Replaces the quantity of a product already in the cart. Zero is rejected; use
     * {@link #removeItem(int)} to take a product out.
     *
     * @throws IllegalArgumentException if the ID is invalid or not in the cart, the
     *                                  quantity is not positive, or there is not enough stock
     * @throws IllegalStateException    if the cart is empty
     */
    public void updateQuantity(int productId, int newQuantity) {
        validateProductId(productId);
        if (isEmpty()) {
            throw new IllegalStateException("The shopping cart is empty. There is nothing to update.");
        }

        CartItem item = findItem(productId);
        if (item == null) {
            throw new IllegalArgumentException("Product ID " + productId + " is not in the cart.");
        }
        if (newQuantity == 0) {
            throw new IllegalArgumentException("Quantity cannot be zero. Use removeItem() to remove a product.");
        }
        item.setQuantity(newQuantity);
    }

    /**
     * @return the sum of all subtotals, with discounts included (0.0 for an empty cart)
     */
    public double calculateTotal() {
        double total = 0.0;
        for (CartItem item : cartItems) {
            total += item.calculateSubtotal();
        }
        return total;
    }

    /**
     * @return the total number of UNITS, e.g. 2 bags of rice and 3 T-shirts gives 5
     */
    public int getTotalItems() {
        int totalItems = 0;
        for (CartItem item : cartItems) {
            totalItems += item.getQuantity();
        }
        return totalItems;
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    public void clearCart() {
        cartItems.clear();
    }

    /**
     * Returns a read-only view, so other classes can look at the items but cannot add or
     * remove them without going through the checks in this class.
     */
    public List<CartItem> getCartItems() {
        return Collections.unmodifiableList(cartItems);
    }

    /**
     * Prints every cart item and the total, or a message if the cart is empty.
     */
    public void displayCart() {
        if (isEmpty()) {
            System.out.println("The shopping cart is empty.");
            return;
        }

        System.out.println(LINE);
        System.out.printf("%-5s %-12s %-12s %12s %12s %12s %5s %14s%n",
                "ID", "Name", "Category", "Unit Price", "Discount", "Final Price", "Qty", "Subtotal");
        System.out.println(LINE);
        for (CartItem item : cartItems) {
            item.displayCartItem();
        }
        System.out.println(LINE);
        System.out.printf("Total items: %d | Total cart amount: %,.2f%n", getTotalItems(), calculateTotal());
    }

    /** Returns the cart item with this product ID, or null if there is none. */
    private CartItem findItem(int productId) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getProductId() == productId) {
                return item;
            }
        }
        return null;
    }

    private void validateProductId(int productId) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Product ID must be greater than zero, but was " + productId + ".");
        }
    }
}
