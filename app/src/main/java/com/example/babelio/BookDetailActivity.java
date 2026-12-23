package com.example.babelio;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.example.babelio.adapters.ReviewAdapter;
import com.example.babelio.database.DatabaseHelper;
import com.example.babelio.databinding.ActivityBookDetailBinding;
import com.example.babelio.models.Book;
import com.example.babelio.models.Review;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class BookDetailActivity extends AppCompatActivity {

    private ActivityBookDetailBinding binding;
    private Book book;
    private FirebaseFirestore db;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        dbHelper = new DatabaseHelper(this);
        book = (Book) getIntent().getSerializableExtra("book");

        if (book != null) {
            setupBookDetails();
            setupReviews();
            updateFavoriteButton();
        }

        binding.btnSubmitReview.setOnClickListener(v -> submitReview());
        binding.btnFavorite.setOnClickListener(v -> toggleFavorite());
    }

    private void setupBookDetails() {
        binding.tvDetailTitle.setText(book.getTitle());
        binding.tvDetailAuthor.setText(book.getAuthor());
        binding.tvDetailSummary.setText(book.getSummary());
        binding.detailRatingBar.setRating(book.getRating());

        Glide.with(this)
                .load(book.getCoverUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.ivDetailCover);
    }

    private void setupReviews() {
        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(reviewList);
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReviews.setAdapter(reviewAdapter);

        // Fetch all reviews for this book
        db.collection("reviews")
                .whereEqualTo("bookTitle", book.getTitle())
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        reviewList.clear();
                        reviewList.addAll(value.toObjects(Review.class));
                        reviewAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void toggleFavorite() {
        boolean newStatus = !book.isFavorite();
        book.setFavorite(newStatus);
        dbHelper.setFavorite(book.getId(), newStatus);
        updateFavoriteButton();
        Toast.makeText(this, newStatus ? "Ajouté aux favoris" : "Retiré des favoris", Toast.LENGTH_SHORT).show();
    }

    private void updateFavoriteButton() {
        if (book.isFavorite()) {
            binding.btnFavorite.setText("❤ Favori");
        } else {
            binding.btnFavorite.setText("🤍 Ajouter aux favoris");
        }
    }

    private void submitReview() {
        String comment = binding.etReview.getText().toString().trim();
        float rating = binding.detailRatingBar.getRating();

        if (TextUtils.isEmpty(comment)) {
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String userName = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        Review review = new Review(userId, userName, comment, rating, book.getTitle());

        db.collection("reviews").add(review)
                .addOnSuccessListener(documentReference -> {
                    binding.etReview.setText("");
                    Toast.makeText(this, "Avis ajouté !", Toast.LENGTH_SHORT).show();
                });
    }
}