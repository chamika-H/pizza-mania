package com.example.pizzamania;

import android.graphics.Bitmap;

public class OrderedPizza {
    private final Pizza pizza;
    private int quantity;            // make mutable for cart updates
    private final double price;
    private final String name;
    private final String description;
    private final Bitmap image;      // Bitmap instead of drawable ID

    public OrderedPizza(Pizza pizza) {
        this.pizza = pizza;
        this.quantity = 1;           // default quantity
        this.price = pizza.getPrice();
        this.name = pizza.getName();
        this.description = pizza.getDescription();
        this.image = pizza.getImage(); // get Bitmap from Pizza
    }

    public Pizza getPizza() {
        return pizza;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;    // allow quantity updates in cart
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

    public Bitmap getImage() {
        return image;
    }

    // Default example values for cart item
    public String getSize() {
        return "Medium";
    }

    public String getCrust() {
        return "Thin";
    }

    public java.util.List<String> getToppings() {
        return java.util.Collections.singletonList("Cheese"); // example
    }

    public double getBasePrice() {
        return price;
    }
}
