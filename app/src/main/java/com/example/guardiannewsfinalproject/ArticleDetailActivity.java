package com.example.guardiannewsfinalproject;

import android.os.Bundle;

/**
 * Activity hosting ArticleDetailFragment to display full information for a selected article.
 */
public class ArticleDetailActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupBaseLayout(R.layout.activity_article_detail, getString(R.string.detail_title));

        if (savedInstanceState == null) {
            Article article = (Article) getIntent().getSerializableExtra("article");
            boolean isSaved = getIntent().getBooleanExtra("isSaved", false);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, ArticleDetailFragment.newInstance(article, isSaved))
                    .commit();
        }
    }

    @Override
    protected String getHelpMessage() {
        return getString(R.string.help_detail);
    }
}