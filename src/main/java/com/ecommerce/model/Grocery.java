package com.ecommerce.model;

/**
 * A grocery product: 5% discount, not refundable.
 *
 * <p>"Not refundable" is expressed by simply not implementing Refundable.</p>
 */
public class Grocery extends Product {

    private static final double DISCOUNT_RATE = 0.05;

    public Grocery(int productId, String productName, double price, int stockQuantity) {
        super(productId, productName, price, stockQuantity);
    }

    @Override
    public String getCategory() {
        return "Grocery";
    }

    @Override
    public double calculateDiscount() {
        return getPrice() * DISCOUNT_RATE;
    }
}
