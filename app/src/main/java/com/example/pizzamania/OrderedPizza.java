package com.example.pizzamania;

import java.util.Collections;
import java.util.List;

public class OrderedPizza {
    private final Pizza pizza;
    private int quantity;            // mutable for cart updates
    private final double price;
    private final String name;
    private final String description;
    private final int imageResId;    // Drawable resource ID

    public OrderedPizza(Pizza pizza) {
        this.pizza = pizza;
        this.quantity = 1;           // default quantity
        this.price = pizza.getPrice();
        this.name = pizza.getName();
        this.description = pizza.getDescription();
        this.imageResId = pizza.getImageResId(); // use drawable ID
    }

    public Pizza getPizza() {
        return pizza;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 1) quantity = 1;  // prevent zero or negative quantities
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getLineTotal() {
        return price * quantity;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getImageResId() {
        return imageResId;
    }

    // Default example values for cart item
    public String getSize() {
        return "Medium";
    }

    public String getCrust() {
        return "Thin";
    }

    public List<String> getToppings() {
        return Collections.singletonList("Cheese"); // example, can be replaced later
    }
}
