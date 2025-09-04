package com.example.pizzamania;

import android.graphics.Bitmap;

public class Pizza {
    public int id;
    public String name;
    public double price;
    public String description;  // Must match the adapter
    public Bitmap image;

    public Pizza(int id, String name, double price, String description, Bitmap image) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.image = image;
    }
}
