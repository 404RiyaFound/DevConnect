package com.example.devconnect.model;

import java.io.Serializable;

import jakarta.persistence.Embeddable;

@Embeddable
public class DeveloperPrimaryKey implements Serializable {
    private String email;
    private String phoneNumber;

    public DeveloperPrimaryKey() {}

    public DeveloperPrimaryKey(String email, String phoneNumber) {
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}