package com.example.babelio.network;

import java.util.List;

public class GoogleBookResponse {
    public List<BookItem> items;

    public static class BookItem {
        public String id;
        public VolumeInfo volumeInfo;
    }

    public static class VolumeInfo {
        public String title;
        public List<String> authors;
        public String description;
        public ImageLinks imageLinks;
    }

    public static class ImageLinks {
        public String thumbnail;
    }
}