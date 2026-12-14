package com.smartbite.models;

public class Student extends User {
    private String branch;

    public Student(String usn, String name, String password, String branch) {
        super(usn, name, password);
        this.branch = branch;
    }

    public String getUsn() { return userId; }
    public String getBranch() { return branch; }

    @Override
    public void displayDashboardHeader() {
        System.out.println("\n==========================================");
        System.out.println(" STUDENT PORTAL | " + name + " (" + userId + " - " + branch + ")");
        System.out.println("==========================================");
    }
}