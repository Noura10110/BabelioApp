package com.example.babelio.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.babelio.models.Book;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "babelio.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_BOOKS = "books";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BOOKS + " (" +
                "id TEXT PRIMARY KEY, " +
                "title TEXT, " +
                "author TEXT, " +
                "summary TEXT, " +
                "cover_url TEXT, " +
                "rating REAL DEFAULT 0, " +
                "is_favorite INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    public void insertOrUpdateBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("id", book.getId());
        cv.put("title", book.getTitle());
        cv.put("author", book.getAuthor());
        cv.put("summary", book.getSummary());
        cv.put("cover_url", book.getCoverUrl());
        cv.put("rating", book.getRating());
        cv.put("is_favorite", book.isFavorite() ? 1 : 0);
        db.insertWithOnConflict(TABLE_BOOKS, null, cv,
                SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public boolean isFavorite(String bookId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id FROM " + TABLE_BOOKS + " WHERE id = ? AND is_favorite = 1", new String[]{bookId});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BOOKS, null);
        if (cursor.moveToFirst()) {
            do {
                Book book = new Book(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4)
                );
                book.setRating(cursor.getFloat(5));
                book.setFavorite(cursor.getInt(6) == 1);
                books.add(book);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return books;
    }

    public List<Book> getFavoriteBooks() {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BOOKS + " WHERE is_favorite = 1", null);
        if (cursor.moveToFirst()) {
            do {
                Book book = new Book(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4)
                );
                book.setFavorite(true);
                books.add(book);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return books;
    }

    public void setFavorite(String bookId, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("is_favorite", isFavorite ? 1 : 0);
        db.update(TABLE_BOOKS, cv, "id=?", new String[]{bookId});
        db.close();
    }
}