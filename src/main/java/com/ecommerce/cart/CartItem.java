package com.ecommerce.cart;

import com.ecommerce.model.Product;

/**
 * One line of the shopping cart: a product and how many units the customer wants.
 *
 * <p>Composition: a CartItem HAS a Product. The quantity here is the customer's quantity
 * and is completely separate from the product's stock quantity.</p>
 */
public class CartItem {

    private final Product product;
    private int quantity;

    /**
     * @throws IllegalArgumentException if the product is null, or the quantity is not
     *                                  positive or is more than the available stock
     */
    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        this.product = product;
        setQuantity(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /**
     * The one place where a cart quantity is checked and changed.
     *
     * <p>It has no "public" keyword, so only classes in the cart package can call it.
     * Other code must go through ShoppingCart.</p>
     */
    final void setQuantity(int newQuantity) {
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero, but was " + newQuantity + ".");
        }
        if (newQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException("Not enough stock for " + product.getProductName()
                    + ": requested " + newQuantity + ", available " + product.getStockQuantity() + ".");
        }
        this.quantity = newQuantity;
    }

    /**
     * Subtotal = Product Final Price x Cart Item Quantity.
     */
    public double calculateSubtotal() {
        return product.getFinalPrice() * quantity;
    }

    /**
     * Prints this item as one row of the table shown by ShoppingCart.displayCart().
     */
    public void displayCartItem() {
        System.out.printf("%-5d %-12s %-12s %,12.2f %,12.2f %,12.2f %5d %,14.2f%n",
                product.getProductId(), product.getProductName(), product.getCategory(),
                product.getPrice(), product.calculateDiscount(), product.getFinalPrice(),
                quantity, calculateSubtotal());
    }
}
