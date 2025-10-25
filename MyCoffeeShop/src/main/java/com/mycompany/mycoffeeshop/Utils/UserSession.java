package com.mycompany.mycoffeeshop.Utils;

public final class UserSession {

    private static UserSession instance;

    private String userName;
    private String role;

    private UserSession(String userName, String role) {
        this.userName = userName;
        this.role = role;
    }

    public static void startSession(String userName, String role) {
        instance = new UserSession(userName, role);
    }

    public static UserSession getInstance() {
        return instance;
    }

    public static void cleanUserSession() {
        instance = null;
    }

    public String getUserName() {
        return userName;
    }

    public String getRole() {
        return role;
    }
}