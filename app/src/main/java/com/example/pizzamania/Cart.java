package com.example.pizzamania;

import java.util.ArrayList;
import java.util.List;

public class Cart {
    private static final List<CartItem> ITEMS = new ArrayList<>();
    private static final double TAX_RATE = 0.08; // 8%

    private static double manualDeliveryFee = -1;
    private static String selectedBranch = "Colombo";

    // ---- Cart item management ----
    public static void addItem(CartItem newItem) {
        if (newItem == null || newItem.getPizza() == null) return;

        // merge if same configuration
        for (CartItem it : ITEMS) {
            if (it.equals(newItem)) {
                it.setQuantity(it.getQuantity() + newItem.getQuantity());
                return;
            }
        }
        ITEMS.add(newItem);
    }

    public static void removeAt(int index) {
        if (index >= 0 && index < ITEMS.size()) ITEMS.remove(index);
    }

    public static List<CartItem> getItems() {
        return ITEMS;
    }

    public static int getCount() {
        int c = 0;
        for (CartItem it : ITEMS) {
            if (it != null) c += it.getQuantity();
        }
        return c;
    }

    // ---- Totals ----
    public static double getSubtotal() {
        double s = 0;
        for (CartItem it : ITEMS) {
            if (it != null && it.getPizza() != null) s += it.getLineTotal();
        }
        return s;
    }

    public static double getTax() {
        return getSubtotal() * TAX_RATE;
    }

    public static double getDeliveryFee() {
        if (manualDeliveryFee >= 0) return manualDeliveryFee;
        return "Galle".equals(selectedBranch) ? 300 : 250;
    }

    public static double getTotal() {
        return getSubtotal() + getTax() + getDeliveryFee();
    }

    // ---- Branch ----
    public static void setBranch(String branch) {
        if ("Galle".equals(branch)) selectedBranch = "Galle";
        else selectedBranch = "Colombo";
    }

    public static String getBranch() {
        return selectedBranch;
    }

    public static void setDeliveryFee(double fee) {
        manualDeliveryFee = fee;
    }

    // ---- Reset ----
    public static void clear() {
        ITEMS.clear();
        manualDeliveryFee = -1; // reset delivery fee
        selectedBranch = "Colombo"; // reset branch
    }
}
