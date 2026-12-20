package com.example.campuscanteen.Models;

public class User {
    private String uid;
    private String fullName;
    private String email;
    private String password;

    private boolean isCanteenManager;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public boolean isCanteenManager() {
        return isCanteenManager;
    }

    public void setCanteenManager(boolean canteenManager) {
        isCanteenManager = canteenManager;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public User(String uid, String fullName, String email, String password, boolean isCanteenManager) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.isCanteenManager = isCanteenManager;
    }
}