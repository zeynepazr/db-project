package com.buyticket.dto.auth;

import java.util.UUID;

public class AuthResponse {
    private UUID userId;
    private String name;
    private String surname;
    private String email;
    private double credit;

    public AuthResponse() {
    }

    public AuthResponse(UUID userId, String name, String surname, String email, double credit) {
        this.userId = userId;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.credit = credit;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getCredit() {
        return credit;
    }

    public void setCredit(double credit) {
        this.credit = credit;
    }
}

