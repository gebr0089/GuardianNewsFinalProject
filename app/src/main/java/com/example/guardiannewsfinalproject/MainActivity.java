package com.example.guardiannewsfinalproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * Main screen allowing users to search The Guardian API and browse matching news articles.
 */
public class MainActivity extends BaseActivity {

    /** SharedPreferences file name for saving the last search query. */
    private static final String PREFS_NAME = "GuardianPrefs";
    /** Key for storing the last searched keyword. */
    private static final String KEY_LAST_QUERY = "last_query";
    /** Guardian API key provided in the project specification. */
    private static final String API_KEY = "b6564134-81f7-40fe-b2e3-5dc938640fa7";

    /** Input field for entering the search keyword. */
    private EditText etSearchQuery;
    /** Progress indicator shown while fetching API results. */
    private ProgressBar progressBar;
    /** Backing list of search result articles. */
    private final List<Article> articleList = new ArrayList<>();
    /** Adapter binding articleList to the ListView. */
    private ArticleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupBaseLayout(R.layout.activity_main, getString(R.string.menu_search));

        etSearchQuery = findViewById(R.id.etSearchQuery);
        Button btnSearch = findViewById(R.id.btnSearch);
        progressBar = findViewById(R.id.progressBar);
        ListView lvArticles = findViewById(R.id.lvArticles);

        adapter = new ArticleAdapter(this, articleList);
        lvArticles.setAdapter(adapter);

        // Restore last search query from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedQuery = prefs.getString(KEY_LAST_QUERY, "");
        etSearchQuery.setText(savedQuery);

        btnSearch.setOnClickListener(v -> {
            String query = etSearchQuery.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, R.string.empty_search_warning, Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString(KEY_LAST_QUERY, query).apply();
            new GuardianSearchTask().execute(query);
        });

        lvArticles.setOnItemClickListener((parent, view, position, id) -> {
            Article selected = articleList.get(position);
            Intent intent = new Intent(MainActivity.this, ArticleDetailActivity.class);
            intent.putExtra("article", selected);
            intent.putExtra("isSaved", false);
            startActivity(intent);
        });
    }

    @Override
    protected String getHelpMessage() {
        return getString(R.string.help_search);
    }

    /**
     * AsyncTask that queries The Guardian Content API on a background thread and parses JSON results.
     */
    private class GuardianSearchTask extends AsyncTask<String, Void, List<Article>> {
        private String errorMessage = null;

        @Override
        protected void onPreExecute() {
            progressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected List<Article> doInBackground(String... params) {
            List<Article> results = new ArrayList<>();
            try {
                String encodedQuery = URLEncoder.encode(params[0], "UTF-8");
                String urlString = "https://content.guardianapis.com/search?api-key="
                        + API_KEY + "&q=" + encodedQuery;

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int code = conn.getResponseCode();
                if (code != 200) {
                    errorMessage = "HTTP Error " + code + ": " + conn.getResponseMessage();
                    return results;
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                StringBuilder responseBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    responseBuilder.append(line);
                }
                reader.close();

                JSONObject root = new JSONObject(responseBuilder.toString());
                JSONObject response = root.getJSONObject("response");
                JSONArray items = response.getJSONArray("results");

                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    String title = item.optString("webTitle");
                    String webUrl = item.optString("webUrl");
                    String section = item.optString("sectionName");
                    results.add(new Article(title, webUrl, section));
                }
            } catch (Exception e) {
                errorMessage = e.getClass().getSimpleName() + ": " + e.getMessage();
            }
            return results;
        }

        @Override
        protected void onPostExecute(List<Article> results) {
            progressBar.setVisibility(View.GONE);
            articleList.clear();
            articleList.addAll(results);
            adapter.notifyDataSetChanged();

            if (errorMessage != null) {
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            } else if (results.isEmpty()) {
                Toast.makeText(MainActivity.this, R.string.no_results, Toast.LENGTH_SHORT).show();
            }
        }
    }}