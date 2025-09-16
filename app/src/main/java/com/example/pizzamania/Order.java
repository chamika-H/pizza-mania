package com.example.pizzamania;

public class Order {

    private int orderId;
    private String branch;
    private double total;
    private String time;
    private String status;
    private long userId;

    // New fields for customer details
    private String customerName;
    private String customerAddress;
    private String customerPhone;

    // Constructor with customer details
    public Order(int orderId, String branch, double total, String time, String status,
                 long userId, String customerName, String customerAddress, String customerPhone) {
        this.orderId = orderId;
        this.branch = branch;
        this.total = total;
        this.time = time;
        this.status = status;
        this.userId = userId;
        this.customerName = customerName;
        this.customerAddress = customerAddress;
        this.customerPhone = customerPhone;
    }

    // Getters
    public int getOrderId() { return orderId; }
    public String getBranch() { return branch; }
    public double getTotal() { return total; }
    public String getTime() { return time; }
    public String getStatus() { return status; }
    public long getUserId() { return userId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerAddress() { return customerAddress; }
    public String getCustomerPhone() { return customerPhone; }

    // Setter for status (used when updating order status)
    public void setStatus(String status) {
        this.status = status;
    }
}
