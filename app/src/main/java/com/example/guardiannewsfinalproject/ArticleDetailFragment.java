package com.example.guardiannewsfinalproject;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.snackbar.Snackbar;

/**
 * Fragment displaying full details of a selected Guardian article, allowing the user
 * to open its URL in the browser and save or delete it from Favourites.
 */
public class ArticleDetailFragment extends Fragment {

    /** The article currently displayed by this fragment. */
    private Article article;
    /** Indicates whether the article is already stored in the Favourites database. */
    private boolean isSaved;

    /**
     * Creates a configured instance of ArticleDetailFragment.
     *
     * @param article The Article object to display.
     * @param isSaved True if opened from Favourites; false if opened from Search.
     * @return A new ArticleDetailFragment instance.
     */
    public static ArticleDetailFragment newInstance(Article article, boolean isSaved) {
        ArticleDetailFragment fragment = new ArticleDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable("article", article);
        args.putBoolean("isSaved", isSaved);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_article_detail, container, false);

        if (getArguments() != null) {
            article = (Article) getArguments().getSerializable("article");
            isSaved = getArguments().getBoolean("isSaved", false);
        }

        TextView tvTitle = view.findViewById(R.id.tvDetailTitle);
        TextView tvSection = view.findViewById(R.id.tvDetailSection);
        TextView tvUrl = view.findViewById(R.id.tvDetailUrl);
        Button btnAction = view.findViewById(R.id.btnActionFavourite);

        if (article != null) {
            tvTitle.setText(article.getTitle());
            tvSection.setText(article.getSection());
            tvUrl.setText(article.getUrl());
            tvUrl.setPaintFlags(tvUrl.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

            // Clicking URL launches built-in Android web browser
            tvUrl.setOnClickListener(v -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(article.getUrl()));
                startActivity(browserIntent);
            });

            btnAction.setText(isSaved ? R.string.delete_favourite : R.string.save_favourite);

            btnAction.setOnClickListener(v -> {
                ArticleDbHelper dbHelper = new ArticleDbHelper(requireContext());
                if (isSaved) {
                    dbHelper.deleteArticle(article.getId());
                    Snackbar.make(view, R.string.deleted_snackbar, Snackbar.LENGTH_SHORT).show();
                    btnAction.setEnabled(false);
                } else {
                    dbHelper.insertArticle(article);
                    Toast.makeText(requireContext(), R.string.saved_toast, Toast.LENGTH_SHORT).show();
                    btnAction.setEnabled(false);
                }
            });
        }

        return view;
    }
}