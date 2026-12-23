package com.example.babelio.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookSearchResponse {


    @SerializedName("docs")
    public List<BookDoc> docs;
    public static class BookDoc {

        @SerializedName("key")
        public String key;

        @SerializedName("title")
        public String title;

        @SerializedName("author_name")
        public List<String> authorName;

        @SerializedName("cover_i")
        public Integer coverId;

        @SerializedName("first_sentence")
        public List<String> firstSentence;


        public String getCoverUrl() {
            if (coverId != null) {
                return "https://covers.openlibrary.org/b/id/"
                        + coverId + "-M.jpg";
            }
            return null;
        }

        public String getAuthor() {
            if (authorName != null && !authorName.isEmpty()) {
                return authorName.get(0);
            }
            return "Auteur inconnu";
        }

        public String getSummary() {
            if (firstSentence != null && !firstSentence.isEmpty()) {
                return firstSentence.get(0);
            }
            return "Pas de résumé disponible.";
        }
    }
}