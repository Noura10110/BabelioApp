package com.example.babelio;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.example.babelio.adapters.BookAdapter;
import com.example.babelio.adapters.ReviewAdapter;
import com.example.babelio.database.DatabaseHelper;
import com.example.babelio.databinding.ActivityProfileBinding;
import com.example.babelio.models.Book;
import com.example.babelio.models.Review;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity implements BookAdapter.OnBookClickListener {

    private ActivityProfileBinding binding;
    private DatabaseHelper dbHelper;
    private BookAdapter favoriteAdapter;
    private ReviewAdapter reviewAdapter;
    private List<Review> myReviews = new ArrayList<>();
    
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        dbHelper = new DatabaseHelper(this);

        setupUserInfo();
        setupFavoritesList();
        setupMyReviewsList();

        binding.btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        binding.btnEditProfilePic.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(intent);
        });
    }

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    uploadImageToFirebase(imageUri);
                }
            }
    );

    private void uploadImageToFirebase(Uri imageUri) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;
        
        String uid = currentUser.getUid();
        StorageReference fileRef = storage.getReference().child("profile_pics/" + uid + ".jpg");

        fileRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
            fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String downloadUrl = uri.toString();
                db.collection("users").document(uid).update("profileImageUrl", downloadUrl)
                        .addOnSuccessListener(aVoid -> {
                            Glide.with(this).load(downloadUrl).circleCrop().into(binding.ivProfilePic);
                            Toast.makeText(this, "Photo mise à jour !", Toast.LENGTH_SHORT).show();
                        });
            });
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Erreur lors de l'upload", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupUserInfo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            binding.tvProfileEmail.setText(user.getEmail());
            db.collection("users").document(user.getUid())
                    .get().addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            binding.tvProfileName.setText(documentSnapshot.getString("name"));
                            String photoUrl = documentSnapshot.getString("profileImageUrl");
                            if (photoUrl != null && !photoUrl.isEmpty()) {
                                Glide.with(this).load(photoUrl).circleCrop().into(binding.ivProfilePic);
                            }
                        }
                    });
        }
    }

    private void setupFavoritesList() {
        List<Book> favoriteBooks = dbHelper.getFavoriteBooks();
        favoriteAdapter = new BookAdapter(this, favoriteBooks, this);
        binding.rvProfileFavorites.setLayoutManager(new LinearLayoutManager(this));
        binding.rvProfileFavorites.setAdapter(favoriteAdapter);
    }

    private void setupMyReviewsList() {
        reviewAdapter = new ReviewAdapter(myReviews);
        binding.rvMyReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMyReviews.setAdapter(reviewAdapter);

        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            db.collection("reviews")
                    .whereEqualTo("userId", user.getUid())
                    .addSnapshotListener((value, error) -> {
                        if (value != null) {
                            myReviews.clear();
                            myReviews.addAll(value.toObjects(Review.class));
                            reviewAdapter.notifyDataSetChanged();
                        }
                    });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (favoriteAdapter != null) {
            favoriteAdapter.updateList(dbHelper.getFavoriteBooks());
        }
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(this, BookDetailActivity.class);
        intent.putExtra("book", book);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Book book, int position) {
        boolean newStatus = !book.isFavorite();
        book.setFavorite(newStatus);
        dbHelper.setFavorite(book.getId(), newStatus);
        favoriteAdapter.notifyItemChanged(position);
        
        if (!newStatus) {
            favoriteAdapter.updateList(dbHelper.getFavoriteBooks());
        }
    }
}