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
        this.size = size;
        this.crust = crust;
        this.toppings = new ArrayList<>(toppings);
        this.quantity = quantity;
    }

    public Pizza getPizza() { return pizza; }
    public String getSize() { return size; }
    public String getCrust() { return crust; }
    public List<String> getToppings() { return toppings; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int q) { this.quantity = Math.max(1, q); }

    public double getUnitPrice() {
        double base = pizza.getPrice(); // make sure Pizza has getPrice()
        double sizeAdj = 0;
        if ("Medium".equals(size)) sizeAdj = 200;
        else if ("Large".equals(size)) sizeAdj = 400;

        double crustAdj = 0;
        if ("Thick".equals(crust)) crustAdj = 100;
        else if ("Cheese Burst".equals(crust)) crustAdj = 200;

        double toppingAdj = toppings.size() * 100; // each extra topping cost
        return base + sizeAdj + crustAdj + toppingAdj;
    }

    public double getLineTotal() {
        return getUnitPrice() * quantity;
    }

    // For merging identical items in cart
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CartItem)) return false;
        CartItem other = (CartItem) o;
        return Objects.equals(pizza.getName(), other.pizza.getName()) &&
                Objects.equals(size, other.size) &&
                Objects.equals(crust, other.crust) &&
                Objects.equals(new ArrayList<>(toppings), new ArrayList<>(other.toppings));
    }

    @Override
    public int hashCode() {
        return Objects.hash(pizza.getName(), size, crust, new ArrayList<>(toppings));
    }
}