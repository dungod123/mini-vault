package com.vault.model;

public class User {
    public int id;
    public String username;
    public String password;
    public String role; // "USER" hoặc "ADMIN"

    public User(int id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }
}