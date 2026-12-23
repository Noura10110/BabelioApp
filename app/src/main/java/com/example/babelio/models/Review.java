package com.example.babelio.models;

public class Review {
    private String userId;
    private String userName;
    private String comment;
    private float rating;
    private String bookTitle;

    public Review() {}

    public Review(String userId, String userName, String comment, float rating, String bookTitle) {
        this.userId = userId;
        this.userName = userName;
        this.comment = comment;
        this.rating = rating;
        this.bookTitle = bookTitle;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
}