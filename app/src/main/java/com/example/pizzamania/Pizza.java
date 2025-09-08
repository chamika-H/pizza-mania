package com.example.pizzamania;

import android.os.Parcel;
import android.os.Parcelable;

public class Pizza implements Parcelable {
    private int id;
    private String name;
    private double price;
    private String description;
    private int imageResId;  // ✅ Drawable resource ID (safe for Parcelable)
    private String imageUrl; // ✅ Optional (for network images)

    // ---- Constructors ----
    public Pizza(int id, String name, double price, String description, int imageResId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageResId = imageResId;
        this.imageUrl = null;
    }

    public Pizza(int id, String name, double price, String description, String imageUrl) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.imageResId = 0;
    }

    // ---- Parcelable Constructor ----
    protected Pizza(Parcel in) {
        id = in.readInt();
        name = in.readString();
        price = in.readDouble();
        description = in.readString();
        imageResId = in.readInt();
        imageUrl = in.readString();
    }

    // ---- Parcelable Creator ----
    public static final Creator<Pizza> CREATOR = new Creator<Pizza>() {
        @Override
        public Pizza createFromParcel(Parcel in) {
            return new Pizza(in);
        }

        @Override
        public Pizza[] newArray(int size) {
            return new Pizza[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeInt(id);
        parcel.writeString(name);
        parcel.writeDouble(price);
        parcel.writeString(description);
        parcel.writeInt(imageResId);
        parcel.writeString(imageUrl);
    }

    // ---- Getters ----
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
    public int getImageResId() { return imageResId; }
    public String getImageUrl() { return imageUrl; }

    // ---- Setters (optional) ----
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}