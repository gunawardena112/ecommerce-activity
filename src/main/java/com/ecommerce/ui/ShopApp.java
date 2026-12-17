package com.ecommerce.ui;

import com.ecommerce.cart.ShoppingCart;
import com.ecommerce.model.Clothing;
import com.ecommerce.model.Electronics;
import com.ecommerce.model.Grocery;
import com.ecommerce.model.Product;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.List;

/**
 * Starts the graphical version of the shop. The console demo is in com.ecommerce.main.Main.
 */
public class ShopApp {

    public static void main(String[] args) {
        // Swing windows must be created on Swing's own thread.
        SwingUtilities.invokeLater(ShopApp::openWindow);
    }

    private static void openWindow() {
        List<Product> products = List.of(
                new Grocery(101, "Rice 5KG", 2500, 100),
                new Electronics(102, "HP Laptop", 250000, 10),
                new Clothing(103, "T-Shirt", 3000, 50));

        JFrame window = new JFrame("E-Commerce Shopping Cart");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setContentPane(new ShopPanel(products, new ShoppingCart()));
        window.pack();
        window.setLocationRelativeTo(null); // centre of the screen
        window.setVisible(true);
    }
}
