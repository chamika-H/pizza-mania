package com.example.pizzamania;

public class Branch {
    int id;
    String name, location, phone, manager;

    public Branch(int id, String name, String location, String phone, String manager) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.phone = phone;
        this.manager = manager;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getPhone() { return phone; }
    public String getManager() { return manager; }
}
