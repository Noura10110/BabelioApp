package com.example.babelio.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    //3newen maw9a3 el asesii 
    private static final String BASE_URL = "https://openlibrary.org/";

    private static RetrofitClient instance;
    private final OpenLibraryApi api;

    private RetrofitClient() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        api = retrofit.create(OpenLibraryApi.class);
    }


    public static synchronized RetrofitClient getInstance() {
        if (instance == null) {
            instance = new RetrofitClient();
        }
        return instance;
    }

    public OpenLibraryApi getApi() {
        return api;
    }
}