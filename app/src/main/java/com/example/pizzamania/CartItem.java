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
        this.pizza = pizza;
        this.size = size != null ? size : "Medium";
        this.crust = crust != null ? crust : "Thin";
        this.toppings = toppings != null ? new ArrayList<>(toppings) : new ArrayList<>();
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
        return new ArrayList<>(toppings);
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(1, quantity);
    }

    // Calculate unit price considering size, crust, and toppings
    public double getUnitPrice() {
        double base = pizza.getPrice(); // ensure Pizza has getPrice()
        double sizeAdj = 0;
        if ("Medium".equalsIgnoreCase(size)) sizeAdj = 200;
        else if ("Large".equalsIgnoreCase(size)) sizeAdj = 400;

        double crustAdj = 0;
        if ("Thick".equalsIgnoreCase(crust)) crustAdj = 100;
        else if ("Cheese Burst".equalsIgnoreCase(crust)) crustAdj = 200;

        double toppingAdj = toppings.size() * 100; // each extra topping
        return base + sizeAdj + crustAdj + toppingAdj;
    }

    // Total price for this cart item
    public double getLineTotal() {
        return getUnitPrice() * quantity;
    }

    // Equals & hashCode for merging identical items in cart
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
