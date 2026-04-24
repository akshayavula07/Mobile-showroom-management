package com.showroom.model;

public class Customer {
    private int id;
    private String name;
    private String mobileNumber;
    private String email;
    private String aadharNumber;
    private String address;

    public Customer() {}

    public Customer(int id, String name, String mobileNumber, String email, String aadharNumber, String address) {
        this.id = id;
        this.name = name;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.aadharNumber = aadharNumber;
        this.address = address;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAadharNumber() { return aadharNumber; }
    public void setAadharNumber(String aadharNumber) { this.aadharNumber = aadharNumber; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
