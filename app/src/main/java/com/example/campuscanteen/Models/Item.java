package com.example.campuscanteen.Models;

public class Item {
    private String itemUid;
    private String name;
    private double price;
    private String desc;
    private boolean isSelectedInCart;

    public Item() {
        // Default constructor required for calls to DataSnapshot.getValue(Item.class)
    }

    public Item(String desc, String itemUid, String name, double price) {
        this.desc = desc;
        this.itemUid = itemUid;
        this.name = name;
        this.price = price;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getItemUid() {
        return itemUid;
    }

    public void setItemUid(String itemUid) {
        this.itemUid = itemUid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isSelectedInCart() {
        return isSelectedInCart;
    }

    public void setSelectedInCart(boolean selectedInCart) {
        isSelectedInCart = selectedInCart;
    }
}