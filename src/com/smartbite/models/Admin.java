package com.smartbite.models;

public class Admin extends User {
    private String roleTitle;

    public Admin(String adminId, String name, String password, String roleTitle) {
        super(adminId, name, password);
        this.roleTitle = roleTitle;
    }

    @Override
    public void displayDashboardHeader() {
        System.out.println("\n==========================================");
        System.out.println(" CANTEEN ADMIN | " + name + " [" + roleTitle + "]");
        System.out.println("==========================================");
    }
}