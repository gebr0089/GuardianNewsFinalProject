package com.example.guardiannewsfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.List;

/**
 * Displays saved favourite articles loaded from the local SQLite database.
 */
public class FavouritesActivity extends BaseActivity {

    /** Database helper for querying saved articles. */
    private ArticleDbHelper dbHelper;
    /** Backing list of saved favourite articles. */
    private final List<Article> savedArticles = new ArrayList<>();
    /** Adapter binding savedArticles to the ListView. */
    private ArticleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupBaseLayout(R.layout.activity_favourites, getString(R.string.menu_favourites));

        dbHelper = new ArticleDbHelper(this);
        ListView lvFavourites = findViewById(R.id.lvFavourites);
        adapter = new ArticleAdapter(this, savedArticles);
        lvFavourites.setAdapter(adapter);

        lvFavourites.setOnItemClickListener((parent, view, position, id) -> {
            Article selected = savedArticles.get(position);
            Intent intent = new Intent(FavouritesActivity.this, ArticleDetailActivity.class);
            intent.putExtra("article", selected);
            intent.putExtra("isSaved", true);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        savedArticles.clear();
        savedArticles.addAll(dbHelper.getAllArticles());
        adapter.notifyDataSetChanged();
    }

    @Override
    protected String getHelpMessage() {
        return getString(R.string.help_favourites);
    }
}