package com.ecommerce.model;

import com.ecommerce.interfaces.Refundable;

/**
 * A clothing product: 15% discount, and the only category that can be refunded.
 *
 * <p>A Java class can extend one parent but implement many interfaces, so Clothing
 * is a Product and is also Refundable.</p>
 */
public class Clothing extends Product implements Refundable {

    private static final double DISCOUNT_RATE = 0.15;

    public Clothing(int productId, String productName, double price, int stockQuantity) {
        super(productId, productName, price, stockQuantity);
    }

    @Override
    public String getCategory() {
        return "Clothing";
    }

    @Override
    public double calculateDiscount() {
        return getPrice() * DISCOUNT_RATE;
    }

    @Override
    public boolean isRefundable() {
        return true;
    }

    /**
     * Kept simple for this example: a real shop would also return the money and restock.
     */
    @Override
    public void processRefund() {
        System.out.printf("SUCCESS: Refund of %,.2f per unit processed for %s.%n", getFinalPrice(), getProductName());
    }
}
