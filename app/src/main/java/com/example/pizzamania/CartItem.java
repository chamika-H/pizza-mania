package com.example.pizzamania;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CartItem implements Serializable {

    private final Pizza pizza;
    private final String size;
    private final String crust;
    private final List<String> toppings;
    private int quantity;

    public CartItem(Pizza pizza, String size, String crust, List<String> toppings, int quantity) {
        if (pizza == null) {
            throw new IllegalArgumentException("Pizza cannot be null");
        }
        this.pizza = pizza;
        this.size = (size != null && !size.isEmpty()) ? size : "Medium";
        this.crust = (crust != null && !crust.isEmpty()) ? crust : "Thin";
        this.toppings = (toppings != null) ? new ArrayList<>(toppings) : new ArrayList<>();
        this.quantity = Math.max(1, quantity);
    }

    public Pizza getPizza() {
        return pizza;
    }

    public String getSize() {
        return size;
    }

    public String getCrust() {
        return crust;
    }

    public List<String> getToppings() {
        return new ArrayList<>(toppings); // return copy to avoid external mutation
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(1, quantity);
    }

    /**
     * Calculate the unit price considering size, crust, and toppings.
     * Ensure Pizza has a valid getPrice() method.
     */
    public double getUnitPrice() {
        double base = pizza.getPrice();
        double sizeAdj = 0;

        switch (size.toLowerCase()) {
            case "medium": sizeAdj = 200; break;
            case "large": sizeAdj = 400; break;
            // small/default = 0
        }

        double crustAdj = 0;
        switch (crust.toLowerCase()) {
            case "thick": crustAdj = 100; break;
            case "cheese burst": crustAdj = 200; break;
        }

        double toppingAdj = toppings.size() * 100; // 100 per topping

        return base + sizeAdj + crustAdj + toppingAdj;
    }

    /** Total price for this cart item (unit price * quantity) */
    public double getLineTotal() {
        return getUnitPrice() * quantity;
    }

    /** Equals & hashCode for merging identical items in cart */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CartItem)) return false;
        CartItem other = (CartItem) o;
        return Objects.equals(pizza.getName(), other.pizza.getName()) &&
                Objects.equals(size, other.size) &&
                Objects.equals(crust, other.crust) &&
                Objects.equals(toppings, other.toppings);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pizza.getName(), size, crust, toppings);
    }
}
