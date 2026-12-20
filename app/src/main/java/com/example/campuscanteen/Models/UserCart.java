package com.example.campuscanteen.Models;

public class UserCart {
    private String cartUid;
    private String userUid;
    private String itemUid;

    public String getCartUid() {
        return cartUid;
    }

    public void setCartUid(String cartUid) {
        this.cartUid = cartUid;
    }

    public String getItemUid() {
        return itemUid;
    }

    public void setItemUid(String itemUid) {
        this.itemUid = itemUid;
    }

    public String getUserUid() {
        return userUid;
    }

    public void setUserUid(String userUid) {
        this.userUid = userUid;
    }

    public UserCart(String cartUid, String itemUid, String userUid) {
        this.cartUid = cartUid;
        this.itemUid = itemUid;
        this.userUid = userUid;
    }
}