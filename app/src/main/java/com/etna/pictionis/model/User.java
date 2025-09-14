package com.etna.pictionis.model;

public class User {
    private String userId;
    private String email;
    private String firstName;
    private String lastName;
    private int score;

    public User() {}

    public User(String userId, String email, String firstName, String lastName, int score) {
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.score = score;
    }

    public String getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }
    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }

    public int getScore(){ return score; }
}
