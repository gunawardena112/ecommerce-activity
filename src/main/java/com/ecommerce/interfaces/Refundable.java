package com.ecommerce.interfaces;

/**
 * A contract for products that a customer may return for a refund.
 *
 * <p>This is separate from {@link Discountable} because every product has a discount,
 * but only some products can be refunded.</p>
 */
public interface Refundable {

    /**
     * @return true if this product can currently be refunded
     */
    boolean isRefundable();

    /**
     * Carries out the refund.
     */
    void processRefund();
}
