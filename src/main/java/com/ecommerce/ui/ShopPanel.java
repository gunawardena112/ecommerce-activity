package com.ecommerce.ui;

import com.ecommerce.cart.CartItem;
import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.interfaces.Refundable;
import com.ecommerce.model.Product;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * The content of the shop window: products at the top, the cart below, messages at the bottom.
 *
 * <p>This class only shows data and reacts to buttons. All shop rules (stock, quantities,
 * discounts) stay in ShoppingCart and Product, so the console and the window share them.</p>
 */
public class ShopPanel extends JPanel {

    private static final Color SUCCESS_COLOR = new Color(0, 110, 50);
    private static final Color ERROR_COLOR = new Color(180, 30, 30);

    private final List<Product> products;
    private final ShoppingCart cart;

    private final DefaultTableModel productModel = createModel(
            "ID", "Name", "Category", "Price", "Discount", "Final Price", "Stock");
    private final DefaultTableModel cartModel = createModel(
            "ID", "Name", "Category", "Unit Price", "Discount", "Final Price", "Quantity", "Subtotal");
    private final JTable productTable = createTable(productModel);
    private final JTable cartTable = createTable(cartModel);

    private final JTextField addQuantityField = new JTextField("1", 5);
    private final JTextField newQuantityField = new JTextField("1", 5);
    private final JLabel totalLabel = new JLabel();
    private final JLabel messageLabel = new JLabel("Select a product, enter a quantity and click Add to Cart.");

    public ShopPanel(List<Product> products, ShoppingCart cart) {
        this.products = products;
        this.cart = cart;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(900, 560));

        JPanel sections = new JPanel(new GridLayout(2, 1, 10, 10));
        sections.add(createProductSection());
        sections.add(createCartSection());
        add(sections, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        for (Product product : products) {
            productModel.addRow(new Object[]{
                    product.getProductId(), product.getProductName(), product.getCategory(),
                    money(product.getPrice()), money(product.calculateDiscount()),
                    money(product.getFinalPrice()), product.getStockQuantity()});
        }
        productTable.setRowSelectionInterval(0, 0);
        refreshCart();
    }

    private JPanel createProductSection() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(new JLabel("Quantity:"));
        buttons.add(addQuantityField);
        buttons.add(createButton("Add to Cart", this::addSelectedProduct));
        buttons.add(createButton("Request Refund", this::refundSelectedProduct));
        return createSection("Products", productTable, buttons);
    }

    private JPanel createCartSection() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(new JLabel("New quantity:"));
        buttons.add(newQuantityField);
        buttons.add(createButton("Update Quantity", this::updateSelectedItem));
        buttons.add(createButton("Remove", this::removeSelectedItem));
        buttons.add(createButton("Clear Cart", this::clearCart));

        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 15f));
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(buttons, BorderLayout.WEST);
        footer.add(totalLabel, BorderLayout.EAST);
        return createSection("Shopping Cart", cartTable, footer);
    }

    // ----- Button actions -----

    private void addSelectedProduct() {
        Product product = getSelectedProduct();
        int quantity = readQuantity(addQuantityField);
        cart.addItem(product, quantity);
        refreshCart();
        selectCartRow(product.getProductId());
        showSuccess("Added " + quantity + " x " + product.getProductName() + ".");
    }

    private void refundSelectedProduct() {
        Product product = getSelectedProduct();
        // Same check as the console demo: ask what the product can do, not which class it is.
        if (product instanceof Refundable refundable && refundable.isRefundable()) {
            refundable.processRefund();
            showSuccess("Refund of " + money(product.getFinalPrice()) + " per unit processed for "
                    + product.getProductName() + ".");
        } else {
            showError(product.getProductName() + " cannot be refunded ("
                    + product.getCategory() + " products are not refundable).");
        }
    }

    private void updateSelectedItem() {
        Product product = getSelectedCartItem().getProduct();
        int quantity = readQuantity(newQuantityField);
        if (quantity == 0) {
            throw new IllegalArgumentException("Quantity cannot be zero. Use the Remove button instead.");
        }
        cart.updateQuantity(product.getProductId(), quantity);
        refreshCart();
        selectCartRow(product.getProductId());
        showSuccess(product.getProductName() + " quantity updated to " + quantity + ".");
    }

    private void removeSelectedItem() {
        Product product = getSelectedCartItem().getProduct();
        cart.removeItem(product.getProductId());
        refreshCart();
        showSuccess(product.getProductName() + " was removed from the cart.");
    }

    private void clearCart() {
        if (cart.isEmpty()) {
            throw new IllegalStateException("The shopping cart is already empty.");
        }
        cart.clearCart();
        refreshCart();
        showSuccess("The shopping cart was cleared.");
    }

    // ----- Reading input -----

    private Product getSelectedProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select a product first.");
        }
        return products.get(row);
    }

    private CartItem getSelectedCartItem() {
        if (cart.isEmpty()) {
            throw new IllegalStateException("The shopping cart is empty.");
        }
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Select an item in the cart first.");
        }
        return cart.getCartItems().get(row);
    }

    private int readQuantity(JTextField field) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number.");
        }
    }

    // ----- Updating the screen -----

    /** Rebuilds the cart table and the total from the ShoppingCart object. */
    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem item : cart.getCartItems()) {
            Product product = item.getProduct();
            cartModel.addRow(new Object[]{
                    product.getProductId(), product.getProductName(), product.getCategory(),
                    money(product.getPrice()), money(product.calculateDiscount()),
                    money(product.getFinalPrice()), item.getQuantity(), money(item.calculateSubtotal())});
        }
        totalLabel.setText("Items: " + cart.getTotalItems() + "   Total: " + money(cart.calculateTotal()));
    }

    private void selectCartRow(int productId) {
        List<CartItem> items = cart.getCartItems();
        for (int row = 0; row < items.size(); row++) {
            if (items.get(row).getProduct().getProductId() == productId) {
                cartTable.setRowSelectionInterval(row, row);
            }
        }
    }

    private void showSuccess(String message) {
        messageLabel.setForeground(SUCCESS_COLOR);
        messageLabel.setText(message);
    }

    private void showError(String message) {
        messageLabel.setForeground(ERROR_COLOR);
        messageLabel.setText("Error: " + message);
    }

    // ----- Small helpers for building the screen -----

    /** Creates a button. If its action is rejected, the reason is shown in the window. */
    private JButton createButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> {
            try {
                action.run();
            } catch (IllegalArgumentException | IllegalStateException e) {
                showError(e.getMessage());
            }
        });
        return button;
    }

    private static JPanel createSection(String title, JTable table, JComponent footer) {
        JPanel section = new JPanel(new BorderLayout(5, 5));
        section.setBorder(BorderFactory.createTitledBorder(title));
        section.add(new JScrollPane(table), BorderLayout.CENTER);
        section.add(footer, BorderLayout.SOUTH);
        return section;
    }

    private static DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // changes must go through the buttons
            }
        };
    }

    private static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);

        // Numbers are easier to compare when right-aligned. Columns 0-2 are ID, name, category.
        DefaultTableCellRenderer rightAligned = new DefaultTableCellRenderer();
        rightAligned.setHorizontalAlignment(DefaultTableCellRenderer.RIGHT);
        for (int column = 3; column < table.getColumnCount(); column++) {
            table.getColumnModel().getColumn(column).setCellRenderer(rightAligned);
        }
        return table;
    }

    private static String money(double amount) {
        return String.format("%,.2f", amount);
    }
}
