package com.example.campuscanteen.Models;

public class Order {
    private String orderId;
    private String status;
    private String customerName;
    private String orderItemsSummary;
    private double total;

    public Order() {}

    public Order(String orderId, String status, String customerName, String orderItemsSummary, double total) {
        this.orderId = orderId;
        this.status = status;
        this.customerName = customerName;
        this.orderItemsSummary = orderItemsSummary;
        this.total = total;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getOrderItemsSummary() { return orderItemsSummary; }
    public void setOrderItemsSummary(String orderItemsSummary) { this.orderItemsSummary = orderItemsSummary; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}