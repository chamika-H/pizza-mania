package com.example.pizzamania;

public class Order {

    private int orderId;
    private String branch;
    private double total;
    private String time;
    private String status;
    private long userId;

    public Order(int orderId, String branch, double total, String time, String status, long userId) {
        this.orderId = orderId;
        this.branch = branch;
        this.total = total;
        this.time = time;
        this.status = status;
        this.userId = userId;
    }

    // Getters
    public int getOrderId() { return orderId; }
    public String getBranch() { return branch; }
    public double getTotal() { return total; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
    public long getUserId() { return userId; }

    // ✅ Setter for status
    public void setStatus(String status) {
        this.status = status;
    }
}
