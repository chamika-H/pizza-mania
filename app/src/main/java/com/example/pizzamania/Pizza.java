package com.example.pizzamania;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;

public class Pizza implements Parcelable {

    private int id;
    private String name;
    private double price;
    private String description;
    private Bitmap image;     // DB image (nullable)
    private int defaultImage; // drawable resource ID fallback

    // Constructor for DB pizza
    public Pizza(int id, String name, double price, String description, Bitmap image) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.image = image;
        this.defaultImage = 0; // no default
    }

    // Constructor for default pizza (drawable resource)
    public Pizza(String name, String description, double price, int defaultImage) {
        this.id = -1; // not yet in DB
        this.name = name;
        this.price = price;
        this.description = description;
        this.defaultImage = defaultImage;
        this.image = null;
    }

    // ================== Getters ==================
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }
    public Bitmap getImage() { return image; }
    public int getDefaultImage() { return defaultImage; }

    // ================== Parcelable ==================
    protected Pizza(Parcel in) {
        id = in.readInt();
        name = in.readString();
        price = in.readDouble();
        description = in.readString();
        image = in.readParcelable(Bitmap.class.getClassLoader());
        defaultImage = in.readInt();
    }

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
        parcel.writeParcelable(image, flags);
        parcel.writeInt(defaultImage);
    }
}
