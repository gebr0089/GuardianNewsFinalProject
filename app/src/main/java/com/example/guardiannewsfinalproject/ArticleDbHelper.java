package com.example.guardiannewsfinalproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLiteOpenHelper managing persistent storage of favourite Guardian news articles.
 */
public class ArticleDbHelper extends SQLiteOpenHelper {

    /** SQLite database file name. */
    private static final String DB_NAME = "guardian_favourites.db";
    /** Database schema version. */
    private static final int DB_VERSION = 1;

    /** Name of the favourites table. */
    public static final String TABLE_NAME = "favourites";
    /** Primary key column name. */
    public static final String COL_ID = "_id";
    /** Article title column name. */
    public static final String COL_TITLE = "title";
    /** Article URL column name. */
    public static final String COL_URL = "url";
    /** Article section column name. */
    public static final String COL_SECTION = "section";

    /**
     * Constructs an ArticleDbHelper instance.
     *
     * @param context The application or Activity context.
     */
    public ArticleDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT, "
                + COL_URL + " TEXT, "
                + COL_SECTION + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    /**
     * Inserts a new favourite article into the database.
     *
     * @param article The Article to save.
     * @return The newly generated row ID.
     */
    public long insertArticle(Article article) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, article.getTitle());
        values.put(COL_URL, article.getUrl());
        values.put(COL_SECTION, article.getSection());
        return db.insert(TABLE_NAME, null, values);
    }

    /**
     * Deletes a saved article from the database by its primary key ID.
     *
     * @param id The row ID of the article to remove.
     * @return The number of rows deleted.
     */
    public int deleteArticle(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    /**
     * Retrieves all saved favourite articles from the database.
     *
     * @return A List of all stored Article records.
     */
    public List<Article> getAllArticles() {
        List<Article> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NAME, null, null, null, null, null, COL_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE));
                String url = cursor.getString(cursor.getColumnIndexOrThrow(COL_URL));
                String section = cursor.getString(cursor.getColumnIndexOrThrow(COL_SECTION));
                list.add(new Article(id, title, url, section));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}