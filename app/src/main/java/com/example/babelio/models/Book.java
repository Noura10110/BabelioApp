package com.example.babelio.models;

import java.io.Serializable;

public class Book implements Serializable {

    private String id;
    private String title;
    private String author;
    private String summary;
    private String coverUrl;
    private float rating;
    private boolean isFavorite;

    // Constructeur vide
    public Book() {}

    // Constructeur complet
    public Book(String id, String title, String author,
                String summary, String coverUrl) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.summary = summary;
        this.coverUrl = coverUrl;
        this.rating = 0;
        this.isFavorite = false;
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getSummary() { return summary; }
    public String getCoverUrl() { return coverUrl; }
    public float getRating() { return rating; }
    public boolean isFavorite() { return isFavorite; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setSummary(String summary) { this.summary = summary; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public void setRating(float rating) { this.rating = rating; }
    public void setFavorite(boolean favorite) { this.isFavorite = favorite; }
}