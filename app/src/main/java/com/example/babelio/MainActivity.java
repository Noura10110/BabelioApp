package com.example.babelio;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.babelio.adapters.BookAdapter;
import com.example.babelio.api.BookSearchResponse;
import com.example.babelio.api.RetrofitClient;
import com.example.babelio.database.DatabaseHelper;
import com.example.babelio.models.Book;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText etSearch;
    private BookAdapter adapter;
    private final List<Book> bookList = new ArrayList<>();
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        etSearch = findViewById(R.id.etSearch);
        RecyclerView rvBooks = findViewById(R.id.rvBooks);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        // إنشاء الـ adapter
        adapter = new BookAdapter(this, bookList, new BookAdapter.OnBookClickListener() {
            @Override
            public void onBookClick(Book book) {
                Intent intent = new Intent(MainActivity.this, BookDetailActivity.class);
                intent.putExtra("book", book);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Book book, int position) {
                book.setFavorite(!book.isFavorite());
                dbHelper.setFavorite(book.getId(), book.isFavorite());
                adapter.notifyItemChanged(position);
            }
        });

        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        rvBooks.setAdapter(adapter);

        // تحميل الكتب عند البدء
        searchBooks("roman");

        // botton navigationn
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                etSearch.setVisibility(View.GONE);
                searchBooks("roman");
                return true;
            } else if (id == R.id.nav_search) {
                etSearch.setVisibility(View.VISIBLE);
                etSearch.requestFocus();
                return true;
            } else if (id == R.id.nav_favorites) {
                etSearch.setVisibility(View.GONE);
                showFavorites();
                return true;
            } else if (id == R.id.nav_profile) {
                etSearch.setVisibility(View.GONE);
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        // البحث في الوقت الفعلي
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if (s.length() >= 2) {
                    searchBooks(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable e) {}
        });
    }

    private void searchBooks(String query) {
        RetrofitClient.getInstance().getApi()
                .searchBooks(query, 20, "key,title,author_name,cover_i,first_sentence")
                .enqueue(new Callback<BookSearchResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<BookSearchResponse> call,
                                           @NonNull Response<BookSearchResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            bookList.clear();
                            for (BookSearchResponse.BookDoc doc : response.body().docs) {
                                Book book = new Book(
                                        doc.key,
                                        doc.title != null ? doc.title : "Sans titre",
                                        doc.getAuthor(),
                                        doc.getSummary(),
                                        doc.getCoverUrl()
                                );
                                bookList.add(book);
                                dbHelper.insertOrUpdateBook(book);
                            }
                            adapter.updateList(bookList);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<BookSearchResponse> call,
                                          @NonNull Throwable t) {
                        // بدون إنترنت → من SQLite
                        bookList.clear();
                        bookList.addAll(dbHelper.getAllBooks());
                        adapter.updateList(bookList);
                    }
                });
    }

    private void showFavorites() {
        bookList.clear();
        bookList.addAll(dbHelper.getFavoriteBooks());
        adapter.updateList(bookList);
    }
}