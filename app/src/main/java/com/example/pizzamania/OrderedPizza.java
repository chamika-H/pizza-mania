package com.example.pizzamania;

public class OrderedPizza {
    private final Pizza pizza;
    private final int quantity;
    private final double price;
    private final String name;
    private final String description;
    private final int imageResId;

    public OrderedPizza(Pizza pizza) {
        this.pizza = pizza;
        this.quantity = 1; // Default quantity
        this.price = pizza.getPrice();
        this.name = pizza.getName();
        this.description = pizza.getDescription();
        this.imageResId = pizza.getImageResId();
    }

    public Pizza getPizza() {
        return pizza;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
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

    public String getSize() {
        return "Medium"; // Example default value
    }

    public String getCrust() {
        return "Thin"; // Example default value
    }

    public String getToppings() {
        return "Cheese, Tomato"; // Example default value
    }

    public double getBasePrice() {
        return price; // Assuming `price` is already defined
    }

    public int getImageRes() {
        return imageResId; // Assuming `imageResId` is already defined
    }
}