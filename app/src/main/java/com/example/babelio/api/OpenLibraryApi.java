package com.example.babelio.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OpenLibraryApi {

    // هذا يعني : ابحث في الموقع
    // مثال : openlibrary.org/search.json?q=roman&limit=20
    @GET("search.json")
    Call<BookSearchResponse> searchBooks(
            @Query("q") String query,      // كلمة البحث
            @Query("limit") int limit,     // عدد النتائج
            @Query("fields") String fields // البيانات المطلوبة
    );
}
